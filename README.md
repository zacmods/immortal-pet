# Immortal Pet Collar

By **ZacMods**. A Fabric mod for **Minecraft 26.2** that adds a collar your pet can't die in.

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
- The server and every player need the mod and Fabric API.

## Changing things

- **Damage and lowest health:** the two numbers near the top of `PetCollar.java`
- **When a pet counts as weak, and how fast it moves:** the numbers at the top of `WeakPetGoal.java`
- **Recipe:** `src/main/resources/data/zacs_immortal_pet_collar/recipe/pet_collar.json`
- **Collar pictures:** `src/main/resources/assets/zacs_immortal_pet_collar/textures/entity/collar/`
- **Text:** `src/main/resources/assets/zacs_immortal_pet_collar/lang/en_us.json`
