package com.zacmods.immortalpetcollar.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

import com.zacmods.immortalpetcollar.PetCollar;

/** Draws collars on pets, and adds the short "how to use it" lines under the collar's name. The text is in lang/en_us.json. */
public class PetCollarClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CollarLayer.register();

		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.is(PetCollar.COLLAR)) {
				lines.add(Component.translatable("tooltip.zacs_immortal_pet_collar.put_on").withStyle(ChatFormatting.GRAY));
				lines.add(Component.translatable("tooltip.zacs_immortal_pet_collar.take_off").withStyle(ChatFormatting.GRAY));
			}
		});
	}
}
