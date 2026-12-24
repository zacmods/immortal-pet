# Immortal Pet Collar

By **ZacMods**. A mod for **Minecraft 26.4** (Fabric), and **26.1 to 26.4** (NeoForge and Forge), that adds a collar your pet can't die in.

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

## NeoForge and Forge versions

There is one jar per loader and Minecraft version:

| | NeoForge | Forge |
|---|---|---|
| 26.1 | 26.1.2.130, works on 26.1 to 26.1.2 | 64.1.8, Minecraft 26.1.2 only (Forge has no 26.1 or 26.1.1) |
| 26.2 | 26.2.0.95 | 65.1.10 |
| 26.3 | 26.3.0.119 | 66.1.13 |
| 26.4 | 26.4.1.5-beta, works on 26.4 and 26.4.1 | 68.0.1 (26.4.1); also allows Forge 67 (26.4) |

The GitHub workflow **NeoForge and Forge** builds all 8 jars on every push, starts each one in a real server and
client, and attaches them to the run. To build one yourself: `./gradlew -p neoforge build -Pmc=26.1` (or `-p forge`,
and 26.1 to 26.4). The jar is in `neoforge/build/libs` or `forge/build/libs`.

- `shared/` holds the game code for the NeoForge and Forge versions. `shared/versions/` has the few lines that differ
  between Minecraft versions.
- `neoforge/` and `forge/` start the mod on each loader. The loader and Minecraft version numbers are in their
  `versions/` folders.
- The pictures, recipe and text are shared with the Fabric version, so change them only in `src/main/resources`.

## Changing things

- **Damage and lowest health:** the two numbers near the top of `PetCollar.java` (Fabric: `src/main/java/...`, NeoForge and Forge: `shared/src/main/java/...`)
- **When a pet counts as weak, and how fast it moves:** the numbers at the top of `WeakPetGoal.java` (same two places)
- **Recipe:** `src/main/resources/data/zacs_immortal_pet_collar/recipe/pet_collar.json`
- **Collar pictures:** `src/main/resources/assets/zacs_immortal_pet_collar/textures/entity/collar/`
- **Text:** `src/main/resources/assets/zacs_immortal_pet_collar/lang/en_us.json`
