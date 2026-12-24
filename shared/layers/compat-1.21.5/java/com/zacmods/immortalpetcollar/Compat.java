package com.zacmods.immortalpetcollar;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Things Minecraft does differently from version to version, for Minecraft 1.21.5 to 1.21.11 (the copy in
 * shared/src is for 26.x).
 */
public final class Compat {
	private Compat() {
	}

	/** Shows a short message above the player's hotbar. */
	public static void overlay(ServerPlayer player, Component message) {
		player.displayClientMessage(message, true);
	}

	/** The owner's player ID, or null if the animal is wild. */
	public static @Nullable UUID ownerId(OwnableEntity pet) {
		var owner = pet.getOwnerReference();
		return owner == null ? null : owner.getUUID();
	}

	/** Moves the pet to a spot in any dimension. Returns the pet as it is after the move, or null if it failed. */
	public static @Nullable Entity teleport(Entity pet, ServerLevel level, Vec3 to) {
		return pet.teleport(new TeleportTransition(level, to, Vec3.ZERO, pet.getYRot(), pet.getXRot(), TeleportTransition.DO_NOTHING));
	}

	public static Item.Properties itemProperties(ResourceKey<Item> key) {
		return new Item.Properties().setId(key);
	}

	public static boolean getBoolean(CompoundTag tag, String key) {
		return tag.getBooleanOr(key, false);
	}
}
