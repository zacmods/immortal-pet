package com.zacmods.immortalpetcollar.mixin.client;

import com.zacmods.immortalpetcollar.client.CollaredRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

@Mixin(LivingEntityRenderState.class)
abstract class LivingEntityRenderStateMixin implements CollaredRenderState {
	@Unique
	private boolean zacs_immortal_pet_collar$collared;

	@Override
	public boolean zacs_immortal_pet_collar$isCollared() {
		return zacs_immortal_pet_collar$collared;
	}

	@Override
	public void zacs_immortal_pet_collar$setCollared(boolean collared) {
		zacs_immortal_pet_collar$collared = collared;
	}
}
