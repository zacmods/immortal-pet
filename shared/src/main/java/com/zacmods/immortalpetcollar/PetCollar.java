package com.zacmods.immortalpetcollar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.Item;

/**
 * Immortal Pet Collar, NeoForge and Forge versions: a pet wearing the collar can't die.
 * (The Fabric version's copy of this file is src/main/java/com/zacmods/immortalpetcollar/PetCollar.java.)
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
}
