# Changelog

## 1.1.0 - 2026-12-30

- Updated to Minecraft 26.3 (Fabric).
- The echo is now really drawn as a translucent ghost with its owner's skin; slim skins use the slim model.
- Held items, armor and arm swings are now visible on the echo.
- Fixed block duplication: in survival, blocks placed by an echo are taken from your inventory. Without the item, the echo skips that placement. Server owners can turn this off with `echoConsumesItems`.
- Mined blocks drop what the recorded tool would drop. Echoes respect adventure mode, spawn protection and unbreakable blocks.
- Levers and buttons pulled by an echo now power the block they are attached to, with the right button timing and sounds.
- Iron doors and iron trapdoors stay closed, as they do for players.
- Doors, beds and tall plants are placed whole, and never overwrite an occupied block.
- The HUD now follows the server: it no longer shows a recording or a replay that was refused, and follows custom durations.
- Fixed broken accented letters in the Italian translation.

## 1.0.1 - 2026-07-29

- Removed the blue soul-fire particle trail from echoes.
- Ghost-colored owner skins are now tinted at render time with a shader-compatible translucent render layer; the original skin asset is never overwritten.
- Recorded main-hand and offhand item snapshots now appear on the echo throughout replay.
- Added main-hand/offhand swing playback for recorded attacks, item use, block use, placement, and destruction actions.
- Added server-authoritative replay for vanilla block placement, block destruction, and entity attacks with dimension, loaded-chunk, identity, and six-block range validation.
- Added visual use playback for every vanilla item while preserving the recorded hand and item stack.
- Fixed the top-left HUD so it displays the 12-second cooldown and returns to `ECHO READY` when the cooldown ends.
- Echoes now receive a complete per-frame copy of the recorded player inventory, including selected hotbar slot, armor inventory, main hand, and offhand; replay never depends on the owner's current inventory.
- Fixed block actions recorded on the final frame being skipped, and aligned validated place/break reach with vanilla interaction distance.
- Forced server-broadcast swing animations for both hands and added explicit left-click block swing capture.
- Updated English and Italian documentation for the expanded replay system.

## 1.0.0 - 2026-07-26

- Initial Fabric release for Minecraft 26.1.2.
- Server-authoritative recording and translucent owner-skin echo replay.
- Safe redstone interaction replay, cooldown/rate limits, HUD, controls, config, commands, localization, and session cleanup.