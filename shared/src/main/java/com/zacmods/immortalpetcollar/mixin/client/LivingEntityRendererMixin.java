package com.zacmods.immortalpetcollar.mixin.client;

import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.client.CollaredRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
	/** Tells the collar layer whether this animal wears one. */
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void zacs_immortal_pet_collar$collared(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
		((CollaredRenderState) state).zacs_immortal_pet_collar$setCollared(PetCollar.isCollared(entity));
	}
}
