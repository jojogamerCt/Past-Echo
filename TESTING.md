# Testing Past Echo

## Automated

0. Run `gradlew.bat runClientGameTest`: it records and replays real actions in a survival world and checks the result.

1. Install JDK 25 and run `gradlew.bat clean test`.
2. Run `gradlew.bat clean build`; confirm `build/libs/past-echo-1.1.0.jar`.
3. Run `gradlew.bat runServer`, accept the EULA in the generated run directory only for local testing, and restart.
4. Run `gradlew.bat runClient` and inspect `run/logs/latest.log` for loader or resource errors.

The unit suite covers rate limiting/window reset, unsafe configuration clamping, and state-transition rejection/reset.

## Manual acceptance matrix

- R begins REC HUD and stops into READY; automatic stop occurs at 10 seconds.
- V produces exactly one translucent owner-skin echo and the player remains independently controllable.
- Walk, sprint, crouch, jump, swim, look, and swing; compare the replay at normal and 150 ms simulated latency.
- Record a stone button, wooden button, lever, wooden door, trapdoor, and fence gate. Confirm each fires once and a replaced block is ignored.
- Cross a pressure plate and tripwire; confirm the echo's physical presence can activate them without pushing mobs, players, boats, or minecarts.
- Attempt chests, inventory moves, block break/place, combat, portals, and item pickup. Confirm the echo has no resource or damage effect.
- Teleport more than 96 blocks, change dimension, die, and disconnect during recording/replay. Confirm cancellation and no orphan entity.
- Two clients record/replay independently. A third observer sees both echoes.
- Spam R/V/B and confirm throttling. Confirm V is unavailable for 12 seconds after a replay.
- Start a dedicated server with only common classes; confirm no client-class loading crash.
- Corrupt `config/pastecho.json`; reload and confirm timestamped backup plus validated defaults.
- Switch language between English and Italian; verify controls, HUD, messages, commands, and advancement text.
- Enable reduced effects; verify text remains and particles are suppressed.

## Performance

Profile 10 concurrent 200-frame echoes. The implementation performs no world scans and processes only each owner's bounded timeline and the events for the current tick.
