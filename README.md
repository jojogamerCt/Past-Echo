# Past Echo

Past Echo is a focused Fabric mod for Minecraft Java Edition 26.1.2. Record up to ten seconds of movement, then summon a translucent replay while you act elsewhere. The server owns every frame, cooldown, and replayed interaction.

> Promotional media placeholder: add manually captured gameplay GIFs and screenshots here before publishing. No AI-generated avatar or gallery imagery is included or recommended.

## Features

- Server-authoritative movement, rotation, pose, sprint, swim, swing, and item-use capture.
- One non-persistent, invulnerable, non-looting echo per player with the owner's skin.
- Buttons, levers, wooden doors, trapdoors, and fence gates replayed with block identity, range, dimension, chunk, and once-only timeline checks.
- Physical entity bounding box for compatible pressure plates and tripwire.
- Localized minimal HUD, feedback sounds, trail/fade particles, and reduced-effects option.
- In-memory recordings, automatic disconnect/death/dimension cleanup, request rate limiting, and a 12-second replay cooldown.

## Controls

| Key | Action |
| --- | --- |
| R | Start or stop recording |
| V | Replay the latest recording |
| B | Clear the recording |

All controls are remappable in Options > Controls > Past Echo.

## Requirements and installation

Install Minecraft 26.1.2, Fabric Loader 0.19.3 or newer, Fabric API 0.155.2+26.1.2 or newer on the same 26.1 patch line, and Java 25. Copy the Past Echo JAR and Fabric API to `mods` on both client and server.

## Configuration

The server creates `config/pastecho.json`. It documents recording duration/distance, cooldown, supported interaction families, owner name, opacity, particles, reduced effects, and debug logging. `/pastecho config reload` reloads validated values; malformed JSON is backed up before defaults are restored.

## Commands

Players: `/pastecho help`, `record`, `stop`, `replay`, `clear`, `status`.
Administrators: `/pastecho cooldown reset <player>`, `config reload`, `debug on|off`.

## Multiplayer and safety

Clients only issue normal command requests. Coordinates and timelines are sampled on the server. The echo cannot attack, receive damage, collect or drop items, enter portals, persist, push entities, open containers, place/break blocks, or load chunks. Recordings are session-only.

## Development

Use JDK 25 and run `./gradlew clean build` (or `gradlew.bat clean build` on Windows). See [TESTING.md](TESTING.md), [architecture](docs/ARCHITECTURE.md), and [map-maker notes](docs/MAP_MAKERS.md).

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
