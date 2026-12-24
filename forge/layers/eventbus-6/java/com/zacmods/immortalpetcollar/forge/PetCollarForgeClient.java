package com.zacmods.immortalpetcollar.forge;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.Platform;
import com.zacmods.immortalpetcollar.client.CollarLayer;

/**
 * Draws collars on pets, and adds the short "how to use it" lines under the collar's name. The text is in
 * lang/en_us.json. This copy is for Forge 52 to 55 (Minecraft 1.21.1 to 1.21.5).
 */
final class PetCollarForgeClient {
	private PetCollarForgeClient() {
	}

	static void init(IEventBus modBus) {
		modBus.addListener(PetCollarForgeClient::addLayers);
		MinecraftForge.EVENT_BUS.addListener(PetCollarForgeClient::addTooltip);
	}

	/** The server says a pet put on or took off its collar. */
	static void receive(int entityId, boolean collared) {
		ClientLevel level = Minecraft.getInstance().level;
		Entity entity = level == null ? null : level.getEntity(entityId);

		if (entity != null) {
			Platform.setCollaredHere(entity, collared);
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (EntityType<?> type : CollarLayer.TEXTURES.keySet()) {
			// Raw, because the renderer's type parameters differ between Minecraft versions.
			Object renderer = event.getEntityRenderer((EntityType) type);
			RenderLayer layer = CollarLayer.create(type, renderer);

			if (layer != null) {
				((LivingEntityRenderer) renderer).addLayer(layer); // public on NeoForge and Forge
			}
		}
	}

	private static void addTooltip(ItemTooltipEvent event) {
		if (event.getItemStack().is(PetCollar.collar())) {
			event.getToolTip().add(Component.translatable("tooltip.zacs_immortal_pet_collar.put_on").withStyle(ChatFormatting.GRAY));
			event.getToolTip().add(Component.translatable("tooltip.zacs_immortal_pet_collar.take_off").withStyle(ChatFormatting.GRAY));
		}
	}
}
