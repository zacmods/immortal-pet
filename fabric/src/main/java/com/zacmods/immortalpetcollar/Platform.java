package com.zacmods.immortalpetcollar;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.item.Item;

import com.zacmods.immortalpetcollar.fabric.PetCollarFabric;
import com.zacmods.immortalpetcollar.fabric.mixin.MobAccessor;

/**
 * The Fabric side of the few things the shared code can't do by itself. NeoForge and Forge have their own.
 * On Fabric the collar is a data attachment: it's saved with the pet and sent to every player who can see it.
 */
public final class Platform {
	private Platform() {
	}

	public static boolean isCollared(Entity entity) {
		return entity.hasAttached(PetCollarFabric.COLLARED);
	}

	public static void setCollared(Entity entity, boolean collared) {
		if (collared) {
			entity.setAttached(PetCollarFabric.COLLARED, Boolean.TRUE);
		} else {
			entity.removeAttached(PetCollarFabric.COLLARED);
		}
	}

	public static Item collar() {
		return PetCollarFabric.COLLAR;
	}

	public static GoalSelector goalSelector(Mob mob) {
		return ((MobAccessor) mob).zacs_immortal_pet_collar$goalSelector();
	}
}
