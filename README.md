# ReDead — Fabric port for Minecraft Java 26.3

This repository is a first Java Edition port project based on the user-provided `REDEAD_3.0.mcaddon`.

## What is included in this first build

- A registered hostile `redead:redead` entity.
- The ReDead Bedrock geometry, texture, and animation JSON moved into GeckoLib 5 asset locations.
- Converted OGG versions of the six original ReDead sound files.
- 60 health, high knockback resistance, slow movement, player targeting, melee behavior, and a close-range scream cue.
- A registered `redead:redead_spawn_egg` item.
- A GitHub Actions workflow at `.github/workflows/main.yml` that builds the remapped mod JAR and uploads it as a downloadable workflow artifact.

This is an initial playable conversion, not yet a feature-for-feature port of every Bedrock component. The exact Bedrock grab/latch sequence, movement lock, all spawn filters, loot tables, Gibdo variant behavior, wearable ReDead Mask, and mask HUD overlay are retained as reference material or assets where available, but are not yet fully implemented in Java.

## Build it with GitHub Actions

1. Create a **private** GitHub repository for this project unless you have permission from the original asset creator to redistribute the pack's assets.
2. Upload the contents of this folder to the repository's `main` branch.
3. Open the repository's **Actions** tab.
4. Select **Build ReDead Java Mod** and run it with **Run workflow**, or push a commit to `main`.
5. When the workflow finishes, open the run and download the artifact named **ReDead-Fabric-Minecraft-26.3**.
6. Extract the downloaded artifact ZIP. The `.jar` inside `build/libs` is the mod.

The workflow uses Java 25 and Gradle 9.6.0, the toolchain specified for Fabric on Minecraft 26.3. It uses Fabric Loader 0.19.5, Fabric API 0.169.0+26.3, and GeckoLib 5.5.7.

## Install the mod

Install Minecraft Java 26.3 with Fabric Loader, then put both the ReDead mod JAR and the matching GeckoLib Fabric 26.3 JAR in your `.minecraft/mods` folder. Install Fabric API too. GeckoLib is a required dependency and is not bundled inside this mod JAR.

In a world with cheats enabled, use:

```text
/summon redead:redead
/give @s redead:redead_spawn_egg
```

## Local build

A local build needs JDK 25 and Gradle 9.6.0:

```bash
gradle --no-daemon clean build
```

The remapped mod JAR is written to `build/libs/`.

## Asset locations

GeckoLib 5 expects the model and animation files under `assets/redead/geckolib/`; the texture and OGG sound files are under `assets/redead/` in the normal Minecraft resource layout.

The original Bedrock JSON files and the extracted WAV source audio are kept in `conversion-source/` for reference. They are not included in the final mod JAR.
