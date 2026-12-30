# Porting status

Date: 2026-12-30

## Verified upstream layout

Upstream repository: https://github.com/jdmmc/kuruma

The upstream build currently separates:
- `core/`: shared vehicle physics, car data, UI, and assets
- `versions/1.20.1/forge/`: Minecraft 1.20.1 Forge integration
- `versions/1.21.1/common/`: Minecraft 1.21.1 shared integration
- `versions/1.21.1/fabric/`: Minecraft 1.21.1 Fabric integration

The upstream `settings.gradle` currently includes `:forge-1.20.1`, `:neoforge-1.21.1`, `:fabric-1.21.1`, and the controller-feedback add-on. It does not include a Fabric 1.20.1 project.

## Porting approach

1. Preserve upstream `core/` physics and shared assets rather than rewriting the simulation.
2. Add a dedicated `versions/1.20.1/fabric/` Loom project targeting Java 17 and Fabric Loader for Minecraft 1.20.1.
3. Adapt the 1.20.1 Forge integration points to Fabric API equivalents: initialization, registries, networking, entity registration, client rendering, key mappings, screens, and resource loading.
4. Keep upstream car-pack data and identifiers compatible where possible.
5. Add GitHub Actions to build the remapped Fabric JAR.
6. Validate the build and test in a 1.20.1 Fabric client and dedicated server before publishing a release.

## Important

This repository currently contains only the project scaffold and this status document. It does **not** yet contain the upstream source tree, a completed Fabric 1.20.1 implementation, or a buildable JAR. A release must not be labelled usable until those steps are completed.
