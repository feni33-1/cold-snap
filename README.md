# Cold Snap

A NeoForge mod for **Minecraft 26.3** ("Wilderness Bound"). Temperature matters: cold slows you
and eventually hurts, warmth gives it back, and winter changes the world around you.

## Status

This repository is a **working scaffold**, not a finished, build-tested mod.

- The Gradle setup, metadata, registration, the temperature model and the language files are
  written against the API confirmed for NeoForge 26.3.
- The effect classes and the player-tick wiring are **stubs marked with `TODO(26.3)`** - the 26.x
  effect and event APIs changed, and those exact signatures have not been verified against the
  26.3 sources.
- **Nothing here has been compiled.** Run the build first, then work through the `TODO(26.3)`
  markers.

The safest place to start reading is `event/TemperatureHandler.java`: `computeWarmth(...)` is plain
logic over blocks and biomes and is the part least likely to have moved.

## Requirements

| | |
|---|---|
| Minecraft | 26.3 |
| NeoForge | 26.3.0.119 (the 26.3.0.x line is stable since 26.3.0.76) |
| Java | **25** (JDK, not just a JRE) |
| Gradle | 9.2.1 (via the wrapper) |
| ModDevGradle | 2.0.148 |

Mojang ships the 26.x jar unobfuscated, so there is no Parchment or mappings line in
`build.gradle`. Do not add one.

Worth knowing: Minecraft **26.4** ("Deep Freeze") shipped its own ice caves, a **Frostbite** mob
and a **Freezing** mob effect. If you later port to 26.4, check what vanilla now covers before
duplicating it - some of this mod may overlap.

## Build

```bash
./gradlew build
```

The jar lands in `build/libs/`. Drop it into your `mods/` folder alongside NeoForge 26.3.0.119.

To try it in a dev environment:

```bash
./gradlew runClient
./gradlew runServer
```

## The temperature model

One number, "warmth", recomputed once a second:

| Condition | Warmth |
|---|---|
| Night | -1 |
| Rain or thunder | -1 |
| Taiga biome | -1 |
| Snowy biome | -2 |
| Above sea level + 64 | -1 |
| Heat source within 6 blocks | +5 |
| Wearing 2+ leather armour pieces | +2 |

- **0 or below** -> the Cold Snap effect builds. Amplifier 2 and above deals 1 freezing damage a
  second; below that it only slows you.
- **4 or above** -> the cold clears and Warmed heals 1 HP every three seconds.
- **In between** -> the cold neither builds nor clears quickly.

Heat sources: campfire, soul campfire, fire, soul fire, lava, magma block, torch, wall torch,
lantern.

There is no thirst bar and no hunger-style HUD. The design rule is that the player notices the
cold through the slowing and through a message, not through a new gauge.

## First steps after the build

Each is a `TODO(26.3)` in the source.

1. **`event/TemperatureHandler.java`** - confirm the tick event class. `PlayerTickEvent.Post` with
   `getEntity()` is the 1.21 shape and may have moved.
2. **`effect/ModEffects.java`** - confirm the `MobEffect` constructor and
   `addAttributeModifier(Holder<Attribute>, ...)`. The holder-based form is 1.21+; verify it in 26.3.
3. **`effect/ColdSnapEffect.java` / `WarmedEffect.java`** - confirm `applyEffectTick(ServerLevel, ...)`
   and `shouldApplyEffectTickThisTick(...)`, and check `damageSources().freeze()` against
   `hurtServer(...)`.
4. **Cold escalation** - `applyCold` currently applies a flat amplifier. Implement the timer that
   makes a long exposure genuinely dangerous.
5. **Messages** - the language keys exist; send them on transitions only, not every tick.

## Not implemented yet

- The seasonal system (30 in-game days per season, changing grass colour, water temperature,
  available crops and mob spawns). Winter as a real season is left out of this scaffold
  deliberately - it needs worldgen and biome work, and it may collide with vanilla 26.4 ice caves.
- Any custom rendering, HUD or particle effects.

## Language

`en_us.json` and `pl_pl.json` are both included.

## Licence

MIT. See `LICENSE`.
