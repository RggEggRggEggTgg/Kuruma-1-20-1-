# Porting status

Date: 2026-12-30

## Verified upstream layout

Upstream repository: https://github.com/jdmmc/kuruma

The upstream build currently separates:
- `core/`: shared vehicle physics, car data, UI, and assets
- `versions/1.20.1/forge/`: Minecraft 1.20.1 Forge integration
- `versions/1.21.1/common/`: Minecraft 1.21.1 shared integration
- `versions/1.21.1/fabric/`: Minecraft 1.21.1 Fabric integration

The upstream project currently publishes Minecraft 1.20.1 for Forge, while its Fabric build targets 1.21.1. There is no upstream Fabric 1.20.1 subproject.

## Work completed in this repository

- Added the initial project README and porting notes.
- Added a standalone Fabric Loom 1.7.4 project under `fabric-port/`, targeting Minecraft 1.20.1, Fabric Loader, Fabric API, and Java 17.
- Added a Fabric mod metadata file and a minimal Fabric entry point. It clearly reports that gameplay integration is not complete.
- Configured the port build to compile the real upstream `core/src/main/java` sources and include upstream core resources. The build fetches a pinned upstream source commit and preserves the upstream GPL-3.0 license in the JAR.
- Replaced the preliminary core-only workflow with a GitHub Actions workflow that attempts to build this Fabric scaffold and uploads the resulting JAR as an artifact.

## Current verification state

The new workflow has been committed but has **not yet been observed running**. Therefore the Gradle build, remapping, and artifact upload remain unverified.

Even if the scaffold build succeeds, the resulting JAR is **not a playable vehicle mod**. It only proves that the initial Fabric 1.20.1 project can be built with the upstream game-independent core included.

## Remaining port work

1. Resolve any Gradle/Loom or upstream-core compilation issues revealed by the first CI run.
2. Port the 1.20.1 Forge entity implementation to Fabric: vehicle entity, physics tick integration, collision, persistence, and synchronization.
3. Port item and creative-tab registration, networking, configuration, server lifecycle/tick hooks, commands, and datapack reload listeners.
4. Port client rendering, model/animation handling, particles, sounds, key mappings, tuning screens, and input handling.
5. Keep upstream car-pack data and identifiers compatible where possible.
6. Add client/server test coverage and verify driving, suspension, grip, collisions, multiplayer synchronization, and car-pack loading in Minecraft 1.20.1 Fabric.

## Current release status

This repository now contains a **build scaffold**, not a completed port. No playable Fabric 1.20.1 release or successful CI build has been claimed.
