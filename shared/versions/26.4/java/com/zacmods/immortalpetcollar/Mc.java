package com.zacmods.immortalpetcollar;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;

/** The few spots where Minecraft 26.4 differs from the other versions. Each version folder has its own copy. */
public final class Mc {
	public static final EntityType<?> WOLF = EntityTypes.WOLF;
	public static final EntityType<?> CAT = EntityTypes.CAT;
	public static final EntityType<?> PARROT = EntityTypes.PARROT;
	public static final EntityType<?> HORSE = EntityTypes.HORSE;
	public static final EntityType<?> SKELETON_HORSE = EntityTypes.SKELETON_HORSE;
	public static final EntityType<?> ZOMBIE_HORSE = EntityTypes.ZOMBIE_HORSE;
	public static final EntityType<?> DONKEY = EntityTypes.DONKEY;
	public static final EntityType<?> MULE = EntityTypes.MULE;
	public static final EntityType<?> LLAMA = EntityTypes.LLAMA;
	public static final EntityType<?> TRADER_LLAMA = EntityTypes.TRADER_LLAMA;

	private Mc() {
	}

	/** Drops an item at the player's feet, as if they had thrown it. */
	public static void drop(ServerPlayer player, ItemStack stack) {
		player.drop(stack, false, Prediction.SERVER_ONLY);
	}
}
