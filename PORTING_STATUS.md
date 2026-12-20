# Speed Telly — Minecraft 26.2 port status

This tree is a **migration-in-progress**, not a verified working 26.2 build.

## Verified project selection

- The root project is the Fabric project (`fabric-loom`, `fabric.mod.json`, client mixin config, and access widener).
- `forge-1.8.9/` is a separate legacy Forge project and is intentionally excluded from this port tree.
- The `src/core` Java module has no Minecraft imports and its Java 8 bytecode target is preserved.

## Build and metadata updates applied

- Minecraft target: `26.2`.
- Fabric Loom plugin ID: `net.fabricmc.fabric-loom`, version `1.17`.
- Gradle wrapper target: `9.5.1`.
- Java toolchain: `25`; `src/core` remains compiled with `--release 8`.
- Fabric Loader: `0.19.3` (26.2 baseline from the official Fabric 26.2 announcement).
- Fabric API: `0.161.2+26.2` (published 13 December 2026).
- Removed Yarn mappings and split/remap-era dependency declarations from the build script.
- Updated mod metadata to Minecraft `~26.2`, Java `>=25`, and the key-mapping API module.
- Updated the mixin config compatibility level to `JAVA_25`.
- Updated the access widener namespace to `official` and migrated the SimpleOption callbacks interface name to `OptionInstance$ValueSet`.
- Added a GitHub Actions Java 25 build workflow.

## Source migration still required

The Java source has **not yet been fully ported**. The following old Yarn names and APIs remain in source and must be migrated against the actual 26.2 game classes before this project can compile:

- Core client types: `MinecraftClient`, `ClientPlayerEntity`, `ClientWorld`, `KeyBinding`, `Text`, `Vec3d`, `Box`, `RaycastContext`, `MathHelper`, `Identifier`.
- GUI/rendering: `DrawContext`, old `render` / `renderBackground` / `renderWidget` overrides, and texture/text drawing calls.
- Input: `Keyboard`, `Mouse`, `KeyInput`, `MouseInput`, mouse callback/accessor signatures, and the remaining input pipeline. Key-mapping conversion is only a first slice; it still needs compilation and behavior verification.
- World/player APIs: position, velocity, rotation, ground state, raycasting, placement contexts and collision methods.
- Mixins: all targets/descriptors must be checked against 26.2 bytecode. In particular `ClientTickMixin`, `ClientUseAccessor`, `MouseMixin`, `MouseButtonAccessor`, `CreditsKeyboardMixin`, `FrameLimitMixin`, `ServerJoinMixin`, and `UseKeyMixin` are still old-version implementations.
- `FrameLimitMixin`'s `OptionInstance` constructor descriptor and the accessible nested type need exact 26.2 verification; do not assume the old injection remains valid.
- The credit artwork texture/sampler path and `FinishView` crosshair-target access need a 26.2 implementation while preserving signed artwork assets.

## Verification status

- JSON syntax: checked locally.
- Gradle build: **not run to completion**. The execution environment only has Java 21 and cannot resolve `services.gradle.org` (`UnknownHostException`), so Gradle 9.5.1 and Java 25 are unavailable here.
- No JAR is claimed to have been built. The workflow is included to run a real Java 25 build in GitHub Actions once the remaining source migration is completed.

## Preservation

The legacy `forge-1.8.9` project is not included in this port tree. Original root-project notices, license files, credits, artwork, verification files, and the `src/core` module are retained. Do not regenerate or edit signed credit artwork without the author's authorization and signature workflow.
