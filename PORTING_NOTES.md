# Fabric 1.20.1 port notes

This document records verified upstream structure and the implementation work still required. A build scaffold is not evidence of a completed port.

## Verified upstream layout

- core/src/main/java contains shared simulation and game-independent code.
- core/src/main/resources contains shared assets and data.
- versions/1.20.1/forge is the existing Minecraft 1.20.1 Forge integration.
- versions/1.21.1/common is the shared Minecraft 1.21.1 integration.
- versions/1.21.1/fabric is the existing Fabric entry point, but it targets Minecraft 1.21.1.

The upstream root Gradle settings include Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, and a feedback add-on. There is no upstream Fabric 1.20.1 subproject.

## Current scaffold

- fabric-port/ is a standalone Fabric Loom 1.7.4 project targeting Minecraft 1.20.1 and Java 17.
- It uses Fabric Loader 0.16.14 and Fabric API 0.92.13+1.20.1.
- It compiles the actual upstream core source and resources only. It intentionally does not compile the 1.21.1 Minecraft/Fabric adapters against a 1.20.1 game dependency.
- A JUnit smoke test advances the upstream CarPhysics.step routine for five seconds on flat ground and checks that core state remains finite.
- CI checks out a pinned upstream revision, runs the Gradle build and test, and uploads a port-skeleton JAR.
- The upstream GPL-3.0 license is copied into the built JAR.

The test is not a game integration test. The mod entry point still only logs that gameplay integration is incomplete. This project does not yet register or spawn cars, tick a Minecraft vehicle entity, render models, process driving controls, detect collisions in a Minecraft world, synchronize multiplayer vehicles, or load car packs. Do not install or describe the skeleton artifact as a playable mod.

## Vehicle architecture discovered

The upstream 1.20.1 Forge CarEntity is the Minecraft adapter around the shared CarCore. CarCore depends on the CarHost interface to ask the game layer for:
- authoritative simulation ownership and client/server state
- entity position and yaw access
- ground raycasts and tire-edge samples
- block collision boxes and world-border handling
- movement against other car entities
- rain state and collision feedback

The vehicle entity also owns synchronized rendering data, passenger/seat behavior, NBT persistence, and the spawn/spec/part state of a vehicle. Porting only the physics class cannot yield a drivable vehicle.

The Forge entity currently uses Forge's additional spawn-data interface, Forge's entity-spawn packet, Forge packet distribution, and physical-side helpers. These are the integration points that need Fabric replacements. The 1.21.1 Fabric implementation shows a Fabric payload/mixin approach, but its Minecraft APIs are not 1.20.1-compatible without adaptation.

## Next implementation stages

1. Implement the Minecraft 1.20.1 Fabric CarHost entity bridge by adapting the 1.20.1 Forge entity's game-layer methods.
2. Replace Forge spawn-data and packet distribution with Fabric 1.20.1 networking and a spawn-payload strategy compatible with that version's APIs.
3. Register entity, item, creative tab, sounds, particles, and server lifecycle hooks.
4. Port client renderers, models, particles, sounds, controls, and tuning screens.
5. Test in a Minecraft 1.20.1 Fabric client and dedicated server, including vehicle spawning, driving, collision, suspension, wheel grip, multiplayer sync, resource reload, and car-pack loading.

## API compatibility warning

The upstream Fabric entry point imports 1.21.1-era Minecraft/Fabric APIs (for example, ResourceLocation.fromNamespaceAndPath and newer payload/resource APIs). These must not be copied blindly into 1.20.1. The 1.20.1 Forge integration is the reference for game behavior, while the 1.21.1 Fabric integration is the reference for loader-side architecture.

## License

Upstream Kuruma is GPL-3.0-only. Preserve original copyright/license notices, include the license text with redistributed builds, and mark modified files and dates.