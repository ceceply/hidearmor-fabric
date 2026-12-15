# Hide Armor Toggle Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A Fabric mod (Minecraft 26.3) with an inventory button that hides the player's worn armor from every viewer, including unmodded clients.

**Architecture:** The server owns a persistent per-player boolean (Fabric data attachment, synced to the owner only). A mixin on `ServerEntity` empties armor slots in every `ClientboundSetEquipmentPacket` built for a hidden player, so any viewer sees no armor. The owner's client mixes into render-state extraction to clear armor for the local player, and adds a button to `InventoryScreen` that sends a no-field C2S payload.

**Tech Stack:** Java 25, Fabric Loom (`net.fabricmc.fabric-loom` 1.19-SNAPSHOT), Fabric Loader 0.20.1, Fabric API 0.169.4+26.3, Mojang names, Gradle 9.8.2 wrapper, JUnit 5 via `net.fabricmc:fabric-loader-junit`.

**Spec:** `docs/superpowers/specs/2026-12-15-hide-armor-toggle-design.md`

## Global Constraints

- Minecraft `26.3`, loader `>=0.20.1`, Java `>=25`, Fabric API `0.169.4+26.3`.
- Mod id `hide-armor`, base package `dev.ceceply.hidearmor`, project dir `/Users/adiiaryasutaa/Dev/minecraft/hide-armor-fabric`.
- Source sets split: `main` (common/server) and `client`. `fabric.mod.json` environment `*`.
- Only head/chest/legs/feet slots holding armor are hidden. Elytra, skulls, carved pumpkins and other non-armor items stay visible. Stats, durability and inventory contents never change.
- Button: survival `InventoryScreen` only, right of the boot slot at about `leftPos + 27, topPos + 61`, visible only while at least one hideable armor piece is worn.
- No git repo exists and none was requested: no commit steps. Do not add commands, config, keybinds or per-piece toggles.
- Use the template at `https://raw.githubusercontent.com/FabricMC/fabric-example-mod/master/` for `build.gradle`, `gradle.properties`, `settings.gradle` and the wrapper. Fabric API names in this plan (`AttachmentRegistry`, `AttachmentSyncPredicate`, `PayloadTypeRegistry`, `ServerPlayNetworking`, `ClientPlayNetworking`, `ScreenEvents`) come from memory of earlier versions: confirm each against the 26.3 sources jar (`./gradlew genSources`) before using it.

## Review Focus

- Toggle packet from a player wearing no armor whose flag is visible: server ignores it, flag unchanged. If the flag is hidden, the toggle back to visible is still allowed.
- Hidden player relogs, dies or respawns: flag persists, and a viewer who starts tracking them afterwards receives stripped equipment.
- Player swaps armor while hidden: viewers never receive the new pieces. Un-hiding sends the real items.
- Recipe book open shifts the inventory screen: the button stays right of the boot slot.
- Mod missing on one side: no button, no disconnect, no crash.

---

### Task 1: Project scaffold

**Files:**
- Create: `build.gradle`, `gradle.properties`, `settings.gradle`, `gradlew`, `gradle/wrapper/*`, `.gitignore`
- Create: `src/main/resources/fabric.mod.json`, `src/main/resources/hide-armor.mixins.json`, `src/client/resources/hide-armor.client.mixins.json`
- Create: `src/main/java/dev/ceceply/hidearmor/HideArmorMod.java` (`ModInitializer`, empty `onInitialize`), `src/client/java/dev/ceceply/hidearmor/client/HideArmorClient.java` (`ClientModInitializer`, empty)

**Interfaces:**
- Produces: a buildable project with entrypoints `dev.ceceply.hidearmor.HideArmorMod` and `dev.ceceply.hidearmor.client.HideArmorClient`, mixin configs `hide-armor.mixins.json` (package `dev.ceceply.hidearmor.mixin`) and `hide-armor.client.mixins.json` (package `dev.ceceply.hidearmor.client.mixin`), both with `"compatibilityLevel": "JAVA_25"` and empty `mixins` arrays.

- [ ] **Step 1:** Fetch the template files listed in Global Constraints. Set `gradle.properties` to `minecraft_version=26.3`, `loader_version=0.20.1`, `fabric_api_version=0.169.4+26.3`, `group=dev.ceceply.hidearmor`, `archives_base_name=hide-armor`, `version=1.0.0`. In `build.gradle` rename the loom mod to `"hide-armor"` and add `testImplementation "net.fabricmc:fabric-loader-junit:${project.loader_version}"` plus `test { useJUnitPlatform() }`.
- [ ] **Step 2:** Write `fabric.mod.json` with id `hide-armor`, entrypoints `main` and `client` above, both mixin configs (client one with `"environment": "client"`), `depends`: `fabricloader >=0.20.1`, `minecraft ~26.3`, `java >=25`, `fabric-api *`. Omit the `icon` field.
- [ ] **Step 3: Verify**
  Run: `./gradlew build` (first run via `gradle wrapper --gradle-version 9.8.2` if the wrapper is missing).
  Expected: `BUILD SUCCESSFUL`, jar in `build/libs/`.
- [ ] **Step 4: Verify the mod loads**
  Run: `./gradlew runServer` (accept the EULA in `run/eula.txt`), then stop with `stop`.
  Expected: log shows `hide-armor` among loaded mods and no mixin errors.
- [ ] **Step 5:** Run `./gradlew genSources` and note in a scratch file the real 26.3 names for: `ServerEntity` equipment packet construction sites, `ClientboundSetEquipmentPacket` constructor, the avatar render-state extraction method, and `InventoryScreen`/`AbstractRecipeBookScreen` position fields. Later tasks use these.

### Task 2: Armor predicate

**Files:**
- Create: `src/main/java/dev/ceceply/hidearmor/ArmorVisibility.java`
- Test: `src/test/java/dev/ceceply/hidearmor/ArmorVisibilityTest.java`

**Interfaces:**
- Produces:
  - `static boolean isHideableSlot(EquipmentSlot slot)`: true for HEAD, CHEST, LEGS, FEET only.
  - `static boolean isHideableArmor(EquipmentSlot slot, ItemStack stack)`: slot hideable and stack is armor.
  - `static boolean wearsHideableArmor(Player player)`: any of the four slots holds hideable armor.

- [ ] **Step 1: Write failing tests** in `ArmorVisibilityTest` (bootstrap with `SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();` in `@BeforeAll`; the `fabric-loader-junit` setup is required): `ironChestplateInChestIsHideable`, `emptyStackIsNotHideable`, `elytraInChestIsNotHideable`, `carvedPumpkinInHeadIsNotHideable`, `skullInHeadIsNotHideable`, `armorStackInMainHandIsNotHideable`, `isHideableSlotRejectsMainhandOffhandBody`.
- [ ] **Step 2: Run** `./gradlew test --tests '*ArmorVisibilityTest'`. Expected: FAIL (class missing).
- [ ] **Step 3: Implement** the three methods. "Is armor" is your call: the item has an `EQUIPPABLE` data component whose slot equals the checked slot and whose asset id is present in the armor equipment-asset set, excluding elytra (no armor asset) and non-armor head items. Keep it one small file.
- [ ] **Step 4: Run** the same command. Expected: all PASS. If bootstrapping Minecraft inside JUnit cannot be made to work in 30 minutes, replace the tests with an in-game check in Task 5 and say so in the final report.

### Task 3: Server state, toggle packet, equipment stripping

**Files:**
- Create: `src/main/java/dev/ceceply/hidearmor/HideArmorState.java`, `ToggleArmorPayload.java`, `EquipmentFilter.java`
- Create: `src/main/java/dev/ceceply/hidearmor/mixin/ServerEntityMixin.java` and register it in `hide-armor.mixins.json`
- Modify: `HideArmorMod.java`
- Test: `src/test/java/dev/ceceply/hidearmor/EquipmentFilterTest.java`

**Interfaces:**
- Consumes: `ArmorVisibility.isHideableArmor`, `ArmorVisibility.wearsHideableArmor`.
- Produces:
  - `HideArmorState`: `static final AttachmentType<Boolean> HIDDEN` (id `hide-armor:hidden`, persistent Codec.BOOL, `copyOnDeath`, `syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly())`); `static boolean isHidden(Entity e)`; `static void setHidden(ServerPlayer p, boolean v)`.
  - `ToggleArmorPayload`: `record ToggleArmorPayload() implements CustomPacketPayload`, `TYPE` id `hide-armor:toggle`, `STREAM_CODEC` = unit codec.
  - `EquipmentFilter.filter(Entity holder, List<Pair<EquipmentSlot, ItemStack>> in) -> List<Pair<EquipmentSlot, ItemStack>>`: returns `in` unchanged unless `isHidden(holder)`; otherwise replaces each hideable-armor stack with `ItemStack.EMPTY`.
  - `EquipmentFilter.resendToViewers(ServerPlayer p)`: builds the four armor slots from the player's real equipment, runs `filter`, sends a `ClientboundSetEquipmentPacket` to tracking players excluding `p`.

- [ ] **Step 1: Write failing tests** in `EquipmentFilterTest` against `filter` using a mock/test entity or by splitting the pure core into `static List<...> strip(List<...>)` and testing that: `stripsHideableArmorOnly`, `leavesElytraAndMainHandUntouched`, `emptyListStaysEmpty`, `returnsInputWhenNotHidden`.
- [ ] **Step 2: Run** `./gradlew test --tests '*EquipmentFilterTest'`. Expected: FAIL.
- [ ] **Step 3: Implement** `HideArmorState`, `ToggleArmorPayload`, `EquipmentFilter`.
- [ ] **Step 4: Implement `ServerEntityMixin`**: `@ModifyArg` at each `new ClientboundSetEquipmentPacket(int, List)` call in `ServerEntity` (both the pairing/start-tracking site and the change-broadcast site), replacing the list with `EquipmentFilter.filter(this.entity, list)`. Use the real method names from Task 1 Step 5.
- [ ] **Step 5: Implement the receiver in `HideArmorMod.onInitialize`**: register `ToggleArmorPayload` with `PayloadTypeRegistry.playC2S()`, and `ServerPlayNetworking.registerGlobalReceiver`: if `ArmorVisibility.wearsHideableArmor(player)` flip `HIDDEN`, then `EquipmentFilter.resendToViewers(player)`. If the flag is currently hidden, the toggle back to visible is allowed even with no armor worn, so the player can never get stuck hidden.
- [ ] **Step 6: Run** `./gradlew test build`. Expected: PASS, `BUILD SUCCESSFUL`.

### Task 4: Client render hiding and button

**Files:**
- Create: `src/client/java/dev/ceceply/hidearmor/client/mixin/AvatarRenderStateMixin.java` (name by the real target class), `src/client/java/dev/ceceply/hidearmor/client/mixin/InventoryScreenMixin.java`, `src/client/java/dev/ceceply/hidearmor/client/ArmorToggleButton.java`
- Modify: `HideArmorClient.java`, `hide-armor.client.mixins.json`

**Interfaces:**
- Consumes: `HideArmorState.isHidden(Entity)`, `ArmorVisibility.wearsHideableArmor(Player)`, `ToggleArmorPayload`.
- Produces: `ArmorToggleButton extends AbstractButton` (or the 26.3 equivalent), 12x12, constructor `(int x, int y, Player player)`. It sends `ClientPlayNetworking.send(new ToggleArmorPayload())` on press. Its `visible` is `ArmorVisibility.wearsHideableArmor(player) || HideArmorState.isHidden(player)`, re-evaluated in `renderWidget`/`tick`. Its tooltip text is "Armor: Visible" or "Armor: Hidden" via translation keys `hide_armor.tooltip.visible` and `hide_armor.tooltip.hidden` in `assets/hide-armor/lang/en_us.json`.

- [ ] **Step 1: Render mixin.** Inject at the end of the avatar render-state extraction method. If the entity is the local player and `HideArmorState.isHidden(entity)`, clear head/chest/legs/feet equipment in the state for slots where `ArmorVisibility.isHideableArmor` is true. This also hides armor in the inventory preview. Other players are not touched: the server already stripped them.
- [ ] **Step 2: Button.** Draw a small 12x12 icon (sprite `hide-armor:toggle`, two states, 12x12 PNG in `assets/hide-armor/textures/gui/sprites/`) with `tooltip`.
- [ ] **Step 3: Screen mixin.** In `InventoryScreenMixin`, after init add the button at `leftPos + 27, topPos + 61`, and reposition it each frame/tick from `leftPos`/`topPos` (they change when the recipe book opens). Only add it when `ClientPlayNetworking.canSend(ToggleArmorPayload.TYPE)` is true. Adjust the numbers once against a real screenshot.
- [ ] **Step 4: Run** `./gradlew build`. Expected: `BUILD SUCCESSFUL`.

### Task 5: End-to-end check

- [ ] **Step 1:** Run `./gradlew runServer` with `online-mode=false` in `run/server.properties`, and two `./gradlew runClient` instances with different usernames (`--username A`, `--username B`).
- [ ] **Step 2:** As A, `/give @s diamond_chestplate`, `elytra`, equip both. Verify, taking a screenshot of each: button shows right of the boot slot, click hides armor on A's own preview, B sees A without armor, armor points on A's HUD are unchanged.
- [ ] **Step 3:** Swap A's armor while hidden: B still sees none. Click again: B sees the real pieces. Remove all armor while hidden: button is still visible until toggled back.
- [ ] **Step 4:** A relogs, then dies and respawns: hidden state persists. B logs in after A's toggle: still sees none.
- [ ] **Step 5:** Open the recipe book: button follows the boot slot. Join with an unmodded client or vanilla server if available: no button, no crash.
- [ ] **Step 6:** Report the jar path `build/libs/hidearmor-1.0.0+<mc>.jar` and any check not done.
