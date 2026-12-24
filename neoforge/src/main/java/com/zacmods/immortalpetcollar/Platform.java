package com.zacmods.immortalpetcollar;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.item.Item;

import com.zacmods.immortalpetcollar.neoforge.CollarSync;
import com.zacmods.immortalpetcollar.neoforge.PetCollarNeoForge;

/**
 * The NeoForge side of the few things the shared code can't do by itself. The Forge version has its own Platform.
 * On NeoForge the collar is a data attachment, saved with the pet. CollarSync tells players' games about it.
 */
public final class Platform {
	private Platform() {
	}

	public static boolean isCollared(Entity entity) {
		return entity.hasData(PetCollarNeoForge.COLLARED);
	}

	public static void setCollared(Entity entity, boolean collared) {
		setCollaredHere(entity, collared);
		CollarSync.changed(entity, collared);
	}

	/** Only changes this copy of the pet: on the server, or in a player's game when the server says so. */
	public static void setCollaredHere(Entity entity, boolean collared) {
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
