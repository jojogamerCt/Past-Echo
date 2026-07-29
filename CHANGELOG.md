# Changelog

## 1.0.1 - 2026-07-29

- Removed the blue soul-fire particle trail from echoes.
- Ghost-colored owner skins are now tinted at render time with a shader-compatible translucent render layer; the original skin asset is never overwritten.
- Recorded main-hand and offhand item snapshots now appear on the echo throughout replay.
- Added main-hand/offhand swing playback for recorded attacks, item use, block use, placement, and destruction actions.
- Added server-authoritative replay for vanilla block placement, block destruction, and entity attacks with dimension, loaded-chunk, identity, and four-block range validation.
- Added visual use playback for every vanilla item while preserving the recorded hand and item stack.
- Fixed the top-left HUD so it displays the 12-second cooldown and returns to `ECHO READY` when the cooldown ends.
- Updated English and Italian documentation for the expanded replay system.

## 1.0.0 - 2026-07-26

- Initial Fabric release for Minecraft 26.1.2.
- Server-authoritative recording and translucent owner-skin echo replay.
- Safe redstone interaction replay, cooldown/rate limits, HUD, controls, config, commands, localization, and session cleanup.