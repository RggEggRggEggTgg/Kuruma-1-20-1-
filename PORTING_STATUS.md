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
- Added `.github/workflows/core-compatibility.yml`. It checks out the upstream repository and runs its `checkCore` Gradle task with Java 17. This is a preliminary shared-core compilation check only; it is not a Fabric mod build.
- The workflow run has not yet been observed, so its result is unverified.

## Remaining port work

1. Import the upstream GPL-3.0-only source tree and preserve its notices and attribution.
2. Add a dedicated `versions/1.20.1/fabric/` Loom project targeting Java 17 and Fabric Loader/API for Minecraft 1.20.1.
3. Reuse the shared vehicle physics and assets rather than replacing them with a simplified simulation.
4. Port the 1.20.1 Forge integration to Fabric API equivalents: initialization, registries, networking, entity registration, client rendering, key mappings, screens, resource loading, particles, sounds, and configuration.
5. Keep upstream car-pack data and identifiers compatible where possible.
6. Add a real remapped Fabric JAR build workflow.
7. Validate the JAR in a Minecraft 1.20.1 Fabric client and dedicated server before calling it usable.

## Current release status

This repository does **not** yet contain the upstream source tree, a completed Fabric 1.20.1 implementation, or a downloadable JAR. The new CI workflow checks only upstream shared-core compilation. No successful mod build or in-game test has been claimed.
