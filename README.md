# Kuruma Fabric 1.20.1 Port

**Status: porting scaffold only — not yet a working mod or downloadable JAR.**

This repository is intended to host a Fabric 1.20.1 adaptation of [Kuruma](https://modrinth.com/project/kuruma), originally developed by [jdmmc](https://github.com/jdmmc/kuruma).

## Goal

Bring Kuruma's existing vehicle simulation to Minecraft 1.20.1 on Fabric while retaining the original driving model and content where technically possible:

- tyre grip and surface-dependent traction
- suspension, springs, dampers and anti-roll bars
- load transfer, body roll and drifting
- drivetrain, gearbox and differential tuning
- existing vehicle models, parts and car-pack format
- multiplayer synchronization

This is a compatibility port, not a claim that those features have already been implemented here.

## Upstream and license

- Upstream source: https://github.com/jdmmc/kuruma
- Upstream project: https://modrinth.com/project/kuruma
- License: GPL-3.0-only

This project is intended to remain GPL-3.0-only. Original copyright and license notices must be preserved, and modifications must be clearly identified. See the upstream repository for the authoritative source and license text.

## Target environment

- Minecraft 1.20.1
- Fabric Loader
- Fabric API
- Java 17

## Current status

The upstream project currently has a Forge 1.20.1 implementation and a Fabric 1.21.1 implementation. The port requires adapting the Fabric loader integration and Minecraft-version-specific APIs to 1.20.1; simply renaming a JAR or changing its metadata is not sufficient.

No release JAR is available until the port compiles and is tested in-game.
