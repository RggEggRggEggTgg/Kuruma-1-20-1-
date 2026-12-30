# Fabric 1.20.1 port notes

This document records verified upstream structure and the implementation work still required. It is not evidence of a completed port.

## Verified upstream layout

- `core/src/main/java` contains shared simulation and game-independent code.
- `core/src/main/resources` contains shared assets and data.
- `versions/1.20.1/forge` is the existing Minecraft 1.20.1 Forge integration.
- `versions/1.21.1/common` is the shared Minecraft 1.21.1 integration.
- `versions/1.21.1/fabric` is the existing Fabric entry point, but it targets Minecraft 1.21.1.

The upstream root Gradle settings include Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, and a feedback add-on. There is no upstream Fabric 1.20.1 subproject.

## Porting approach

1. Bring the upstream GPL-3.0-only source and its license notices into this repository, preserving attribution and marking all changes.
2. Create a dedicated `versions/1.20.1/fabric` Loom project using Java 17 and Minecraft 1.20.1-compatible Fabric Loader/API versions.
3. Reuse `core` physics/resources where their APIs permit it; do not rewrite the vehicle simulation as a simplified imitation.
4. Port the 1.20.1 Forge integration to Fabric API equivalents. Key areas include entity/item/creative-tab registration, config loading, networking, server lifecycle/tick events, datapack reload listeners, renderer/model registration, particle providers, sound registration, client screens, and key/input hooks.
5. Add Fabric 1.20.1 metadata and mixin configuration, then build with GitHub Actions.
6. Test in a Fabric 1.20.1 client and dedicated server, including vehicle spawning, driving, collision, suspension, wheel grip, multiplayer sync, resource reload, and car-pack loading.

## API compatibility warning

The upstream Fabric entry point imports 1.21.1-era Minecraft/Fabric APIs (for example, `ResourceLocation.fromNamespaceAndPath` and the newer Fabric lifecycle/resource APIs). These must not be copied blindly into 1.20.1. The 1.20.1 Forge integration is the reference for Minecraft-side behavior, while the 1.21.1 Fabric integration is the reference for Fabric-side event wiring.

## Current repository status

This repository still contains only the initial scaffold and porting notes. It does not yet contain the upstream source tree, a Fabric 1.20.1 implementation, a build workflow, or a downloadable JAR. No successful build or in-game test has been claimed.
