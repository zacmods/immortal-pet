package com.zacmods.immortalpetcollar.neoforge;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.client.CollarLayer;

/** Draws collars on pets, and adds the short "how to use it" lines under the collar's name. The text is in lang/en_us.json. */
@Mod(value = PetCollar.MOD_ID, dist = Dist.CLIENT)
public final class PetCollarNeoForgeClient {
	public PetCollarNeoForgeClient(IEventBus modBus) {
		modBus.addListener(PetCollarNeoForgeClient::addLayers);
		NeoForge.EVENT_BUS.addListener(PetCollarNeoForgeClient::addTooltip);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (EntityType<?> type : CollarLayer.TEXTURES.keySet()) {
			// Raw, because the renderer's type parameters differ between Minecraft versions.
			Object renderer = event.getRenderer((EntityType) type);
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
