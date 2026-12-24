package com.zacmods.immortalpetcollar;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

/** The few spots where Minecraft 26.1 differs from the other versions. Each version folder has its own copy. */
public final class Mc {
	public static final EntityType<?> WOLF = EntityType.WOLF;
	public static final EntityType<?> CAT = EntityType.CAT;
	public static final EntityType<?> PARROT = EntityType.PARROT;
	public static final EntityType<?> HORSE = EntityType.HORSE;
	public static final EntityType<?> SKELETON_HORSE = EntityType.SKELETON_HORSE;
	public static final EntityType<?> ZOMBIE_HORSE = EntityType.ZOMBIE_HORSE;
	public static final EntityType<?> DONKEY = EntityType.DONKEY;
	public static final EntityType<?> MULE = EntityType.MULE;
	public static final EntityType<?> LLAMA = EntityType.LLAMA;
	public static final EntityType<?> TRADER_LLAMA = EntityType.TRADER_LLAMA;

	private Mc() {
	}

	/** Drops an item at the player's feet, as if they had thrown it. */
	public static void drop(ServerPlayer player, ItemStack stack) {
		player.drop(stack, false, false);
	}
}
