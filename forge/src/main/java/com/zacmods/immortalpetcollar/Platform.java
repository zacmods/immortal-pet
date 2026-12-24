package com.zacmods.immortalpetcollar;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.item.Item;

import com.zacmods.immortalpetcollar.forge.CollarSync;
import com.zacmods.immortalpetcollar.forge.PetCollarForge;

/**
 * The Forge side of the few things the shared code can't do by itself. The NeoForge version has its own Platform.
 * On Forge the collar is a flag in the pet's saved Forge data. CollarSync tells players' games about it.
 */
public final class Platform {
	private static final String KEY = PetCollar.MOD_ID + ":collared";

	private Platform() {
	}

	public static boolean isCollared(Entity entity) {
		return Compat.getBoolean(entity.getPersistentData(), KEY);
	}

	public static void setCollared(Entity entity, boolean collared) {
		setCollaredHere(entity, collared);

		if (!entity.level().isClientSide()) {
			CollarSync.send(entity, collared);
		}
	}

	/** Only changes this copy of the pet: on the server, or in a player's game when the server says so. */
	public static void setCollaredHere(Entity entity, boolean collared) {
		if (collared) {
			entity.getPersistentData().putBoolean(KEY, true);
		} else {
			entity.getPersistentData().remove(KEY);
		}
	}

	public static Item collar() {
		return PetCollarForge.COLLAR.get();
	}

	/** Forge makes the field public. */
	public static GoalSelector goalSelector(Mob mob) {
		return mob.goalSelector;
	}
}
