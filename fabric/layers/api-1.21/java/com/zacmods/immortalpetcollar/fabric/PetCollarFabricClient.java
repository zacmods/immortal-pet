package com.zacmods.immortalpetcollar.fabric;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.network.chat.Component;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;

import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.client.CollarLayer;

/**
 * Draws collars on pets, and adds the short "how to use it" lines under the collar's name. The text is in
 * lang/en_us.json. This copy is for Fabric API on Minecraft 1.21.x, which still used the older name for the layer
 * callback (Fabric API 26.1 renamed it to LivingEntityRenderLayerRegistrationCallback).
 */
public final class PetCollarFabricClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			// Raw, because the renderer's and layer's type parameters differ between Minecraft versions.
			RenderLayer layer = CollarLayer.create(type, renderer);

			if (layer != null) {
				helper.register(layer);
			}
		});

		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.is(PetCollar.collar())) {
				lines.add(Component.translatable("tooltip.zacs_immortal_pet_collar.put_on").withStyle(ChatFormatting.GRAY));
				lines.add(Component.translatable("tooltip.zacs_immortal_pet_collar.take_off").withStyle(ChatFormatting.GRAY));
			}
		});
	}
}
