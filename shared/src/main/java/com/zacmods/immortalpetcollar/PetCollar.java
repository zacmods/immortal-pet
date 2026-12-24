package com.zacmods.immortalpetcollar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.Item;

/**
 * Immortal Pet Collar: a pet wearing the collar can't die. This code is shared by the Fabric, NeoForge and Forge
 * versions for every Minecraft version (see gradle/layers.gradle for how older versions get their own pieces).
 *
 * <ul>
 *   <li>It takes half damage, and its health never goes below half a heart (see LivingEntityMixin).</li>
 *   <li>When it's badly hurt it stops fighting, comes to its owner and rests there ({@link WeakPetGoal}).</li>
 *   <li>If it falls out of the world, it's brought back to its owner ({@link VoidRescue}).</li>
 * </ul>
 *
 * Whatever differs between NeoForge and Forge is in each one's Platform class.
 */
public final class PetCollar {
	public static final String MOD_ID = "zacs_immortal_pet_collar";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** A collared pet takes this share of any damage: 0.5 means it survives twice as many hits. */
	public static final float DAMAGE_TAKEN = 0.5F;

	/** A collared pet's health never goes below this. 1 = half a heart. */
	public static final float LOWEST_HEALTH = 1.0F;

	private PetCollar() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Only animals that can have an owner can wear the collar, so others aren't even looked at. */
	public static boolean isCollared(Entity entity) {
		return entity instanceof OwnableEntity && Platform.isCollared(entity);
	}

	public static Item collar() {
		return Platform.collar();
	}

	/** Makes the collar item. Each loader registers it under this key. */
	public static Item newCollar(ResourceKey<Item> key) {
		return new Item(Compat.itemProperties(key).stacksTo(16));
	}
}
