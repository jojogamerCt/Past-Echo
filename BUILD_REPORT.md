# Build Report

Date: 2026-07-26 (Europe/Rome)

## Verified toolchain

- Eclipse Temurin OpenJDK 25.0.3+9 LTS, 64-bit.
- Gradle Wrapper 9.5.1.
- Minecraft 26.1.2.
- Fabric Loader 0.19.3.
- Fabric Loom 1.17.17.
- Fabric API 0.155.2+26.1.2.

The component versions were checked against Fabric's official Develop page, official 26.1 migration guidance, official Maven index, and the Fabric example-mod 26.1.2 branch before implementation.

## Commands and results

- `java -version`: PASS; Temurin 25.0.3+9.
- `gradlew.bat --version`: PASS; Gradle 9.5.1 on Java 25.
- `gradlew.bat clean test`: PASS; 3 tests, 0 failures, 0 errors.
- `gradlew.bat clean build`: PASS; 9 tasks executed, no compiler warnings after final API cleanup.
- `gradlew.bat runServer`: PARTIAL LAUNCH PASS; Fabric SERVER loaded Minecraft 26.1.2, 43 Fabric modules, Java 25, and `pastecho 1.0.0`; `Past Echo 1.0.0 initialized` logged. The process then stopped normally because the generated development server EULA had not been accepted. No client class was loaded and no mod exception occurred.
- `gradlew.bat runClient`: LAUNCH PASS; Fabric CLIENT loaded `pastecho 1.0.0`, the render thread initialized Past Echo and Indigo, and LWJGL backend startup completed. The bounded process was terminated after 40 seconds. Mojang profile/key HTTPS requests warned about this machine's Java certificate chain; this was external to the mod and did not prevent render-backend startup.

## Artifacts

- Release JAR: `build/libs/past-echo-1.0.0.jar`
- Sources JAR: `build/libs/past-echo-1.0.0-sources.jar`
- Delivery archive: `Past-Echo-1.0.0-source-and-jar.zip`

## Verification boundary and remaining limits

The build, automated tests, dedicated-server class-loading path, and client render-backend launch are verified. A live two-client multiplayer puzzle session was not performed in this environment, so real gameplay timing, pressure-plate/tripwire behavior, owner-skin appearance, and latency remain manual acceptance items in TESTING.md. The server development boot did not proceed past Mojang's EULA gate.

Version 1.0 keeps recordings in memory. The HUD uses bounded local request timers for immediate feedback; authoritative state/error text comes from the server. Safe interaction adapters intentionally support only configured buttons, levers, wooden doors, trapdoors, and fence gates; iron doors remain redstone-only. The optional third-party Java extension API and map-rule mutation commands were omitted to keep the 1.0 core stable.
