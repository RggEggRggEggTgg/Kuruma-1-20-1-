# Kuruma Fabric 1.20.1 Port

**Status: build and physics-test scaffold — not yet a playable mod.**

This repository is intended to host a Fabric 1.20.1 adaptation of [Kuruma](https://modrinth.com/project/kuruma), originally developed by [jdmmc](https://github.com/jdmmc/kuruma).

## Goal

Bring Kuruma's existing vehicle simulation to Minecraft 1.20.1 on Fabric while retaining the original driving model and content where technically possible:

- tyre grip and surface-dependent traction
- suspension, springs, dampers and anti-roll bars
- load transfer, body roll and drifting
- drivetrain, gearbox and differential tuning
- existing vehicle models, parts and car-pack format
- multiplayer synchronization

These are target features, not features already implemented in this repository.

## Upstream and license

- Upstream source: https://github.com/jdmmc/kuruma
- Upstream project: https://modrinth.com/project/kuruma
- License: GPL-3.0-only

Original copyright and license notices must be preserved. Modified files and dates must be identified. See the upstream repository for authoritative source and licensing information.

## Target environment

- Minecraft 1.20.1
- Fabric Loader and Fabric API
- Java 17

## Current status

The repository has a standalone Fabric Loom build scaffold that compiles the upstream shared physics/core source and contains a headless smoke test for the real physics engine. It still has only a minimal Fabric entry point: no vehicle entity is registered, and there is no driving gameplay yet.

The core test and build have not yet been verified by a completed GitHub Actions run. The next major stage is adapting the 1.20.1 vehicle entity and the game-facing CarHost interface to Fabric 1.20.1.