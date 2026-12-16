# Hide Armor

A Fabric mod for Minecraft Java that adds a button to the survival inventory which hides your worn armor. You keep full protection. Other players stop seeing the armor you hid, even if they don't have the mod.

Supported versions: **Minecraft 26.3** and **26.4**.

## Usage

Wear any armor and open your inventory. The button sits just right of the boot slot, at the bottom-left of the player preview. Click it to hide your armor, and click again to show it.

- The button only appears while you wear armor (or while your armor is hidden, so you can always undo it).
- The setting is saved per player and survives relogs and respawns.
- Armor stats, durability and inventory contents never change. Only how the armor is drawn changes.
- By default only helmets, chestplates, leggings and boots can be hidden. Elytra, mob heads and carved pumpkins stay visible unless the server turns that on (see Server options).
- The creative inventory has no button yet.

### Command

Run `/hidearmor` to toggle the same thing. It needs no permissions and works for players who don't have the mod on their client, so a server-only install is enough for them, including hiding the armor on their own screen (inventory preview and third-person view). It refuses to hide armor you aren't wearing, and it always lets you show armor again.

### Server options

The server creates `config/hide-armor.json` on first start. Both options are off by default, and a restart applies changes.

```json
{
  "hideElytra": false,
  "hideHeadItems": false
}
```

- `hideElytra`: players can hide their elytra as well.
- `hideHeadItems`: players can hide anything else they wear on their head: mob heads, carved pumpkins and so on.

With these on, hiding works for everything else exactly as for armor, with one exception: a player on a plain client still sees their **own** mob head. The game always draws a worn mob head from the item itself, which the server cannot change. Everyone else sees no head. A carved pumpkin's first-person screen overlay also stays, since it is part of how the item works.

The inventory button only appears for armor the client's own copy of the mod knows is hideable, so with these options on, a player wearing only an elytra or a mob head uses `/hidearmor`.

## Install

Download the jar for your Minecraft version from [Releases](../../releases) and put it in `mods/`.

Requirements: Fabric Loader 0.20.1 or newer, [Fabric API](https://modrinth.com/mod/fabric-api) (`0.169.4+<minecraft version>`) and Java 25.

Install the mod on the **server**. That is enough for `/hidearmor` to work for everyone, for everyone to see hidden armor as missing, and for you to see your own armor hidden. No resource pack is needed. Also install it on each **client** that should get the inventory button, which is drawn by the player's own game. Without the mod on the server there is no button.

## How it works

- The server keeps a saved per-player "armor hidden" flag (a Fabric data attachment).
- The button sends a small packet, and `/hidearmor` calls the same code. The server checks that you are wearing armor (or already hidden), flips the flag and re-sends your equipment.
- A mixin removes hideable armor from every equipment packet the server sends to other players, so any client sees you without it.
- A vanilla client draws you from your own inventory, so while your armor is hidden the server sends your four armor slots with an equipment model that doesn't exist. A client that can't find a model draws no armor, so no resource pack is needed. The real items on the server are never changed, and the model swap is undone if a creative-mode client sends such a stack back.
- If the mod is on your client too, the flag is synced to you and a client mixin also skips your own armor when drawing you.
- In the inventory the armor items still show in their slots and keep their normal tooltips. Only the drawn model changes.

## Building

Requires JDK 25.

| Branch | Target |
|---|---|
| `26.3` | Minecraft 26.3 only |
| `26.4` | Minecraft 26.4 only |
| `main` | both, chosen with `-Pmc` (default 26.3) |

```bash
./gradlew build            # on 26.3 / 26.4 branches, or main for 26.3
./gradlew build -Pmc=26.4  # on main, for 26.4
```

The jar is written to `build/libs/hidearmor-<version>+<minecraft version>.jar`. Run `./gradlew test` for the unit tests and `./gradlew runServer` or `./gradlew runClient` for a dev instance.

Per-version settings live in `versions/<mc>.properties`. The few client calls whose signatures differ between versions live in `src/compat/<mc>/`. To support another version, add those two things.

Maven coordinates: `dev.ceceply:hidearmor`. Java package: `dev.ceceply.hidearmor`. Mod id: `hide-armor`.

## License

[MIT](LICENSE)
