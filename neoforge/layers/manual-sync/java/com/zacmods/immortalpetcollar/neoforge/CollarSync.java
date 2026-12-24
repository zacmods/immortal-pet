package com.zacmods.immortalpetcollar.neoforge;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.Platform;

/**
 * Tells players' games which pets wear the collar, so they can draw it: when the collar goes on or comes off,
 * and whenever a player comes close enough to see a collared pet. This copy is for NeoForge versions that can't
 * sync attachments themselves.
 */
public final class CollarSync {
	private record Message(int entityId, boolean collared) implements CustomPacketPayload {
		static final Type<Message> TYPE = new Type<>(PetCollar.id("collar"));
		static final StreamCodec<ByteBuf, Message> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Message::entityId, ByteBufCodecs.BOOL, Message::collared, Message::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private CollarSync() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").playToClient(Message.TYPE, Message.CODEC, CollarSync::receive));
		NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) -> {
			if (event.getEntity() instanceof ServerPlayer player && PetCollar.isCollared(event.getTarget())) {
				PacketDistributor.sendToPlayer(player, new Message(event.getTarget().getId(), true));
			}
		});
	}

	/** Sends the pet's new state to every player who can see it. */
	public static void changed(Entity pet, boolean collared) {
		if (!pet.level().isClientSide()) {
			PacketDistributor.sendToPlayersTrackingEntity(pet, new Message(pet.getId(), collared));
		}
	}

	/** In a player's game: the server says a pet put on or took off its collar. Runs on the game's main thread. */
	private static void receive(Message message, IPayloadContext context) {
		Entity entity = context.player().level().getEntity(message.entityId());

		if (entity != null) {
			Platform.setCollaredHere(entity, message.collared());
		}
	}
}
