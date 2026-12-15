# Hide Armor Toggle — short design

Date: 2026-12-15. Status: awaiting approval.

## Intent and why
A player wants to keep wearing armor (protection unchanged) but not have it drawn. The hiding must be real for everyone: other players must not see the hidden armor, even if their client has no mod installed.

## Goals
- Toggle button in the survival inventory screen, bottom-left of the player preview, immediately right of the boot slot.
- Button shows only while at least one armor piece is worn.
- Toggle hides all worn armor pieces at once (one button, no per-piece control).
- Other players never see the hidden armor: modded or unmodded viewers.
- The player's own view of themselves also hides the armor.
- State persists across relogs, death and respawn.

## Non-goals / anti-goals
- No change to armor stats, durability, enchantments or damage reduction.
- Creative inventory screen: not covered in this version.
- Elytra, skulls, carved pumpkins and other non-armor items in armor slots stay visible.
- Must not break or desync inventories. Anything that makes the real inventory contents differ from the server's is a failure.
- No per-piece toggles, commands, config screens or keybinds.

## Constraints
- Minecraft Java 26.3 (unobfuscated, Mojang names), Fabric loader 0.20.1, Fabric API 0.169.4+26.3, Java 25.
- Mod must be installed on server and client. Server-only: no button, so nobody can toggle. Client-only: button hidden because the server has no matching channel.
- Mod id `hide-armor`, project dir `/Users/adiiaryasutaa/Dev/minecraft/hide-armor-fabric`.

## Approaches considered
- **A. Server flag synced to clients, every modded client skips the armor render layer.** Simple, but unmodded viewers still see the armor, which fails the goal.
- **B. Server strips armor from equipment packets sent to other players.** Works for any viewer. Alone it leaves the player's own view showing their armor, because their own render reads the local inventory.
- **Chosen: B plus a small client-side hide for the player's own render.** The server owns a persistent per-player flag and filters equipment packets for viewers. The owner's client reads the same flag, synced to them, and skips the armor layer when rendering them. User confirmed hiding must apply to other players.

## Design
- **Server state:** per-player boolean via Fabric data attachment, persistent, copied on respawn, synced to the owner so the button and own render stay correct.
- **Toggle:** client sends a small custom C2S payload. Server validates it (sender is the player, wearing armor) and flips the flag.
- **Viewers:** mixin on equipment packet creation. For a player whose flag is set, armor slots are sent empty to every other player. It covers both tracking start and later changes. After a toggle, the server re-sends equipment so viewers update at once.
- **Own view:** client mixin skips the armor layer for the local player when the flag is set.
- **Button:** added to the survival inventory screen in `init` at `leftPos + ~27, topPos + ~61`, so it follows the screen when the recipe book shifts it. A small icon button with a tooltip showing the current state.

## Left to the builder
- Exact "is armor" test (for example: head, chest, legs and feet slots holding an item with the armor equippable component, excluding elytra and head decorations).
- Button texture and exact pixel offsets, to be checked against the real screen.
- Exact mixin targets in 26.3, and Fabric API names for attachment sync and payload registration.
