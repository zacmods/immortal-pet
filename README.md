# Immortal Pet Collar

By **ZacMods**. A mod for **Minecraft 1.21.1 to 26.4** on **Fabric, NeoForge and Forge**, that adds a collar your pet can't die in.

**Recipe:** 5 leather in a helmet shape, with a golden apple in the bottom middle slot.

- **Right-click your pet** with the collar to put it on.
- **Sneak + right-click with shears** to take it off. You get the collar back.

## What it does

- The pet takes **half damage** from everything, so it survives twice as many hits.
- Its health never drops below **half a heart**. Nothing kills it, not even `/kill`.
- At a quarter health or less it stops fighting, limps to you and sits down, whimpering. It gets up and goes back to normal once it's healed to half health.
- If it falls into the void, it comes back to you once you're standing somewhere safe.

## How it looks

- **Dogs and cats** keep their own collar in whatever color you dyed it, with a thin gold trim added next to it.
- **Parrots, horses, donkeys, mules and llamas** get a small red leather collar with the same gold trim. Babies too.
- Wolf armor hides the trim, and a llama's carpet covers most of its collar. It also doesn't show on a parrot riding on your shoulder.

## Which pets

Dogs, cats, parrots, horses, donkeys, mules, llamas and anything else that has an owner. Only the owner can put the collar on.

## Good to know

- The collar doesn't heal. Feed the pet or use healing potions.
- A hurt pet stays put if you told it to sit, if it's on a lead, or if you're riding it.
- Horses, donkeys, mules and llamas can't teleport, so a hurt one only comes if you're within 32 blocks. They hang their head instead of sitting.
- The server and every player need the mod. On Fabric they also need Fabric API.

## Versions

There is one jar per loader and Minecraft version. Where one jar covers several Minecraft versions, it was built and
tested on the newest of them.

| Jar | Covers | Fabric API | NeoForge | Forge |
|---|---|---|---|---|
| 1.21.1 | 1.21, 1.21.1 (NeoForge, Forge: 1.21.1) | 0.116.19 | 21.1.268 | 52.1.22 |
| 1.21.3 | 1.21.2, 1.21.3 (NeoForge, Forge: 1.21.3) | 0.114.1 | 21.3.100 | 53.1.16 |
| 1.21.4 | 1.21.4 | 0.119.4 | 21.4.161 | 54.1.22 |
| 1.21.5 | 1.21.5 | 0.128.2 | 21.5.101 | 55.1.18 |
| 1.21.8 | 1.21.6 to 1.21.8 | 0.136.1 | 21.8.57 | 58.1.26 |
| 1.21.10 | 1.21.9, 1.21.10 | 0.138.4 | 21.10.64 | 60.1.18 |
| 1.21.11 | 1.21.11 | 0.141.7 | 21.11.48 | 61.2.6 |
| 26.1 | 26.1 to 26.1.2 (Forge: 26.1.2) | 0.155.5 | 26.1.2.130 | 64.1.8 |
| 26.2 | 26.2 | 0.161.2 | 26.2.0.95 | 65.1.10 |
| 26.3 | 26.3 | 0.170.0 | 26.3.0.119 | 66.1.13 |
| 26.4 | 26.4, 26.4.1 | 0.169.4 | 26.4.1.5-beta | 68.0.1 (also allows 67) |

To build one: `./gradlew -p fabric build -Pmc=1.21.1` (or `-p neoforge`, `-p forge`, and any version in the table).
The jar is in `fabric/build/libs`, `neoforge/build/libs` or `forge/build/libs`.

On every push, the workflow **All loaders and versions** builds all 33 jars and starts each one three ways: in a real
server installed the way players do it, and in a development server and client. **In-game check and screenshots**
(commits with `[screens]`) opens a real Fabric game on each 1.21.x version, checks the collar goes on, halves damage,
survives `/kill` and saves a pet from the void, and photographs every kind of pet wearing it (branch `ci/screens-all`).

How the code is laid out:

- `shared/` holds the game code for all three loaders, written for the newest Minecraft.
- Older versions swap in a few files of their own from `shared/layers/`. Which ones, and any names Mojang changed
  since (such as `ResourceLocation`, now `Identifier`), are listed in `shared/versions/<version>.properties`.
  `gradle/layers.gradle` puts each version together.
- `fabric/`, `neoforge/` and `forge/` start the mod on each loader, with their own `layers/` for loader changes. Their
  `versions/` folders have the loader and Minecraft version numbers.
- The pictures, recipe and text are in `src/main/resources`, shared by every version.
- The root project (`src/`, built by `build.yml`) is the original Fabric 26.4 version with its game tests.

## Changing things

- **Damage and lowest health:** the two numbers near the top of `PetCollar.java` (`shared/src/main/java/...`; the root Fabric 26.4 project has its own copy in `src/main/java/...`)
- **When a pet counts as weak, and how fast it moves:** the numbers at the top of `WeakPetGoal.java` (same two places)
- **Recipe:** `src/main/resources/data/zacs_immortal_pet_collar/recipe/pet_collar.json`
- **Collar pictures:** `src/main/resources/assets/zacs_immortal_pet_collar/textures/entity/collar/`
- **Text:** `src/main/resources/assets/zacs_immortal_pet_collar/lang/en_us.json`
