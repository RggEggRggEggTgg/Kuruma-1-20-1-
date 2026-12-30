# Fabric 1.20.1 port notes

This document records verified upstream structure and the implementation work still required. A build scaffold is not evidence of a completed port.

## Verified upstream layout

- `core/src/main/java` contains shared simulation and game-independent code.
- `core/src/main/resources` contains shared assets and data.
- `versions/1.20.1/forge` is the existing Minecraft 1.20.1 Forge integration.
- `versions/1.21.1/common` is the shared Minecraft 1.21.1 integration.
- `versions/1.21.1/fabric` is the existing Fabric entry point, but it targets Minecraft 1.21.1.

The upstream root Gradle settings include Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1, and a feedback add-on. There is no upstream Fabric 1.20.1 subproject.

## Scaffold added

- `fabric-port/` is a standalone Fabric Loom 1.7.4 project targeting Minecraft 1.20.1 and Java 17.
- It uses Fabric Loader 0.15.11 and Fabric API 0.92.2+1.20.1.
- The CI workflow checks out a pinned upstream Kuruma revision, compiles the actual shared `core/` Java sources and resources alongside the Fabric entry point, and uploads a clearly named port-skeleton JAR.
- The entry point is intentionally minimal and logs that the vehicle gameplay port is incomplete.
- The upstream GPL-3.0 license is copied into the built JAR.

This scaffold does not yet register or spawn cars. It does not implement vehicle physics ticking, rendering, controls, collision, networking, or car-pack loading. Do not install or describe the skeleton artifact as a playable mod.

## API compatibility warning

The upstream Fabric entry point imports 1.21.1-era Minecraft/Fabric APIs (for example, `ResourceLocation.fromNamespaceAndPath` and newer Fabric lifecycle/resource APIs). These must not be copied blindly into 1.20.1. The 1.20.1 Forge integration is the reference for Minecraft-side behavior, while the 1.21.1 Fabric integration is the reference for Fabric-side event wiring.

## Next implementation stages

1. Run the scaffold CI build and fix actual compiler/remapping errors.
2. Port the vehicle entity and physics tick bridge from the 1.20.1 Forge integration to Fabric 1.20.1.
3. Port registries, item/creative tab, config, networking, lifecycle events, commands, and data reload listeners.
4. Port client renderers, models, particles, sounds, controls, and tuning screens.
5. Test on a Minecraft 1.20.1 Fabric client and dedicated server, including vehicle spawning, driving, collision, suspension, wheel grip, multiplayer sync, resource reload, and car-pack loading.

## License

Upstream Kuruma is GPL-3.0-only. Preserve original copyright/license notices, include the license text with redistributed builds, and mark modified files and dates.
