# Architecture

Past Echo is a single Fabric project with split main/client source sets. `RecordingManager` owns authoritative per-player session state. A recording is a bounded list of immutable `RecordedFrame` values plus sparse `RecordedAction` events. Clients request actions through registered commands; they never submit coordinates or timelines.

`EchoEntity` is a non-saveable `Avatar` with only a synced owner UUID. The server advances its position and pose from the timeline. `EchoEntityRenderer` exists only in the client source set and resolves the owner's cached skin with a vanilla fallback. No common class imports the renderer or Minecraft client.

Interaction replay verifies dimension, loaded chunk, expected block registry ID, echo distance, configured family, and exact event tick. Unsupported or changed targets are skipped. Echoes use `MISC`, have no loot table, cannot use portals, cannot deal/receive damage, and are removed on completion or owner cleanup.

Recordings deliberately remain in memory for 1.0. This avoids stale/corrupt timeline migration and guarantees that active echoes cannot survive a restart.
