# Supersonic Flight (Fabric, Minecraft 1.21.4, Mojang mappings)

Hold Shift while flying (creative flight or elytra) to accelerate.
- Mach 1 = sound barrier: sonic boom, shock rings, thunder
- Keep holding: wind streaks, FOV stretch, camera shake, white-out
- Cap = "light speed": flash + light streaks
- Superman pose while boosting (third person, F5)

## Build
1. Easiest: generate a blank project at https://fabricmc.net/develop/template (1.21.4,
   Mojang mappings), then copy `src/` and `gradle.properties` values from here.
   Or, with Gradle 8.12 installed, run `gradle wrapper` in this folder first.
2. `./gradlew build`
3. The jar is in `build/libs/` (use the one WITHOUT `-sources`).
4. Test with `./gradlew runClient`.

## Tuning
Constants are at the top of `SupersonicClient.java`.
