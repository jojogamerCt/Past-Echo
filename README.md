# Past Echo

Past Echo is a focused Fabric mod for Minecraft Java Edition 26.3. Record up to ten seconds of movement and actions, then summon a translucent replay while you act elsewhere. The server owns every frame, cooldown, and replayed world interaction.

## Features

- Server-authoritative movement, rotation, pose, sprint, swim, fall-flight, and action capture.
- The owner's live skin is ghost-colored at render time through a shader-compatible translucent layer; the source skin texture remains untouched.
- A complete inventory snapshot follows every recorded frame, including hotbar selection, armor inventory, main hand, and offhand. The echo equips the exact recorded items before replaying each action.
- Main-hand and offhand swings are broadcast for recorded left clicks, attacks, block breaking, right-click interactions, item use, and placement.
- Vanilla blocks can be placed or destroyed by the echo. In survival, placed blocks are taken from the owner's inventory, mined blocks drop only what the recorded tool would drop, and recorded attacks can damage the same entity if it remains alive and in range.
- Buttons, levers, wooden doors, trapdoors, and fence gates replay with block identity, range, dimension, loaded-chunk, and once-only timeline checks.
- Physical entity bounding box for compatible pressure plates and tripwire.
- One non-persistent, invulnerable, non-looting echo per player, with no blue trail particles.
- Localized minimal HUD with explicit recording, replay, 12-second cooldown, and ready states.
- In-memory recordings, automatic disconnect/death/dimension cleanup, request rate limiting, and a 12-second replay cooldown.

## Controls

| Key | Action |
| --- | --- |
| R | Start or stop recording |
| V | Replay the latest recording |
| B | Clear the recording |

All controls are remappable in Options > Controls > Past Echo.

## Requirements and installation

Install Minecraft 26.3, Fabric Loader 0.19.5 or newer, Fabric API 0.162.0+26.3 or newer, and Java 25. Copy the Past Echo JAR and Fabric API to `mods` on both client and server.

## Configuration

The server creates `config/pastecho.json`. It documents recording duration/distance, cooldown, supported redstone interaction families, whether placed blocks are paid for, owner name, opacity, reduced effects, and debug logging. `/pastecho config reload` reloads validated values; malformed JSON is backed up before defaults are restored.

## Commands

Players: `/pastecho help`, `record`, `stop`, `replay`, `clear`, `status`.
Administrators: `/pastecho cooldown reset <player>`, `config reload`, `debug on|off`.

## Multiplayer and safety

Clients issue normal command requests while coordinates and timelines are sampled on the server. World-changing actions only run in the recorded dimension, inside an already loaded chunk, and within six blocks of the echo. Break replay verifies the recorded block identity; attack replay requires the original target to remain alive and nearby. The echo cannot receive damage, collect or drop items, enter portals, persist, push entities, open containers, or load chunks. Adventure mode, spectator mode and spawn protection limit the echo like its owner. Recordings and copied item stacks are session-only. Set `echoConsumesItems` to `false` to let echoes place blocks for free (this allows duplicating blocks in survival).

## Development

Use JDK 25 or newer and run `./gradlew clean build` (or `gradlew.bat clean build` on Windows). See [TESTING.md](TESTING.md), [architecture](docs/ARCHITECTURE.md), and [map-maker notes](docs/MAP_MAKERS.md).

## ModJam 2026

Built for the “Echoes of the Past” theme around one polished mechanic: cooperating with your own recorded past.

## CurseForge release checklist

- Capture and upload a human-made avatar and gallery images.
- Record real gameplay showing solo and multiplayer timing puzzles.
- Verify the uploaded JAR hash and dependency metadata.
- Link this source repository, MIT license, changelog, and issue tracker.
- Do not use automatically generated promotional imagery.

## License

MIT © 2026 Giuseppe Privitera.
