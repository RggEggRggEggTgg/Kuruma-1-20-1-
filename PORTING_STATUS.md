# Porting status

Date: 2026-12-31

## Verified upstream layout

Upstream repository: https://github.com/jdmmc/kuruma

The upstream build currently separates:
- core/: shared vehicle physics, car data, UI, and assets
- versions/1.20.1/forge/: Minecraft 1.20.1 Forge integration
- versions/1.21.1/common/: Minecraft 1.21.1 shared integration
- versions/1.21.1/fabric/: Minecraft 1.21.1 Fabric integration

The upstream project currently publishes Minecraft 1.20.1 for Forge, while its Fabric build targets 1.21.1. There is no upstream Fabric 1.20.1 subproject.

## Work completed in this repository

- Added a standalone Fabric Loom 1.7.4 project under fabric-port/, targeting Minecraft 1.20.1, Fabric Loader, Fabric API, and Java 17.
- Added Fabric mod metadata and a Fabric entry point.
- Added Fabric 1.20.1 adapters for Kuruma's server-side car-type and car-part data-pack reload listeners, plus Minecraft/core identifier conversion.
- Configured the build to compile the actual upstream core Java sources and include core resources. It deliberately excludes the 1.21.1 Minecraft/Fabric adapters because their game APIs must be backported before they can be compiled for 1.20.1.
- Added a JUnit smoke test that advances the real upstream CarPhysics implementation for five simulated seconds on flat ground and checks for non-finite state.
- Updated Fabric API to 0.92.13+1.20.1, the latest 1.20.1 version shown in the December 2026 release listing.
- The GitHub Actions workflow checks out a pinned upstream source commit, runs the Fabric scaffold build and tests, and uploads the resulting JAR as an artifact.
- The build configuration preserves the upstream GPL-3.0 license in the JAR.

## Current verification state

The build/test changes have been committed but their GitHub Actions run has not yet been observed. The result remains unverified until CI reports a completed run.

Even if the scaffold build succeeds, the resulting JAR is not a playable vehicle mod. The smoke test validates only game-independent physics calculations; it does not validate a Minecraft entity, rendering, controls, collisions, or multiplayer.

## Porting implementation still required

1. Port the 1.20.1 Forge CarEntity implementation to Fabric 1.20.1, replacing Forge spawn packets and networking with Fabric-compatible code.
2. Implement the CarHost world bridge: block collision collection, ground raycasts, vehicle-to-vehicle movement, rain state, and simulation-authority checks.
3. Register the vehicle entity, spawn item, creative tab, particles, and sounds using Fabric registries.
4. Port packet registration and handlers, including driver-state validation, entity spawn data, parts/spec synchronization, and impact/push messages.
5. Port client rendering, models, animation, particles, sounds, key mappings, tuning screens, and input handling.
6. Test vehicle spawning, driving, suspension, grip, collisions, multiplayer sync, resource reload, and car-pack loading in a Minecraft 1.20.1 Fabric client and server.

## Current release status

This repository contains a build and physics-test scaffold, not a completed port. No playable Fabric 1.20.1 release has been produced. A successful CI build exists, but it is still a scaffold artifact rather than a playable mod.