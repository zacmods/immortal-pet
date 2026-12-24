package com.zacmods.immortalpetcollar.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import com.zacmods.immortalpetcollar.PetCollar;

/**
 * Tells players' games which pets wear the collar, so they can draw it. Sent when the collar goes on or comes
 * off, and whenever a player comes close enough to see a collared pet.
 */
public final class CollarSync {
	private static final SimpleChannel CHANNEL = ChannelBuilder.named(PetCollar.id("collar")).networkProtocolVersion(1).simpleChannel();

	private record Message(int entityId, boolean collared) {
	}

	private CollarSync() {
	}

	static void register() {
		CHANNEL.messageBuilder(Message.class, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((message, buf) -> {
					buf.writeVarInt(message.entityId());
					buf.writeBoolean(message.collared());
				})
				.decoder(buf -> new Message(buf.readVarInt(), buf.readBoolean()))
				.consumerMainThread((message, context) -> PetCollarForgeClient.receive(message.entityId(), message.collared()))
				.add();
	}

	/** Sends the pet's new state to every player who can see it. */
	public static void send(Entity pet, boolean collared) {
		CHANNEL.send(new Message(pet.getId(), collared), PacketDistributor.TRACKING_ENTITY.with(pet));
	}

	static void onStartTracking(Player player, Entity target) {
		if (player instanceof ServerPlayer serverPlayer && PetCollar.isCollared(target)) {
			CHANNEL.send(new Message(target.getId(), true), PacketDistributor.PLAYER.with(serverPlayer));
		}
	}
}
