# Zac's Pet Collar

By **ZacMods**. A Fabric mod for **Minecraft 26.4** that adds a collar your pet can't die in.

**Recipe:** 5 leather in a helmet shape, with a golden apple in the bottom middle slot.

- **Right-click your pet** with the collar to put it on.
- **Sneak + right-click with shears** to take it off. You get the collar back.

## What it does

- The pet takes **half damage** from everything, so it survives twice as many hits.
- Its health never drops below **half a heart**. Nothing kills it, not even `/kill`.
- At a quarter health or less it stops fighting, limps to you and lies down, whimpering. It gets up and goes back to normal once it's healed to half health.
- If it falls into the void, it comes back to you once you're standing somewhere safe.

## Which pets

Dogs, cats, parrots, horses, donkeys, mules, llamas and anything else that has an owner. Only the owner can put the collar on.

## Good to know

- The collar doesn't heal. Feed the pet or use healing potions.
- A hurt pet stays put if you told it to sit, if it's on a lead, or if you're riding it.
- Horses, donkeys, mules and llamas can't teleport, so a hurt one only comes if you're within 32 blocks. They hang their head instead of lying down.
- The server and every player need the mod and Fabric API.

## Changing things

- **Damage and lowest health:** the two numbers near the top of `PetCollar.java`
- **When a pet counts as weak, and how fast it moves:** the numbers at the top of `WeakPetGoal.java`
- **Recipe:** `src/main/resources/data/zacs_pet_collar/recipe/pet_collar.json`
- **Text:** `src/main/resources/assets/zacs_pet_collar/lang/en_us.json`
