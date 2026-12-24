package com.zacmods.immortalpetcollar;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.item.Item;

import com.zacmods.immortalpetcollar.neoforge.PetCollarNeoForge;

/**
 * The NeoForge side of the few things the shared code can't do by itself. The Forge version has its own Platform.
 * On NeoForge the collar is a data attachment: it's saved with the pet and sent to every player who can see it.
 */
public final class Platform {
	private Platform() {
	}

	public static boolean isCollared(Entity entity) {
		return entity.hasData(PetCollarNeoForge.COLLARED);
	}

	public static void setCollared(Entity entity, boolean collared) {
		if (collared) {
			entity.setData(PetCollarNeoForge.COLLARED, Boolean.TRUE);
		} else {
			entity.removeData(PetCollarNeoForge.COLLARED);
		}
	}

	public static Item collar() {
		return PetCollarNeoForge.COLLAR.get();
	}

	/** NeoForge makes the field public. */
	public static GoalSelector goalSelector(Mob mob) {
		return mob.goalSelector;
	}
}
