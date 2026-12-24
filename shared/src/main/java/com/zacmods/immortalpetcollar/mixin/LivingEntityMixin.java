package com.zacmods.immortalpetcollar.mixin;

import com.zacmods.immortalpetcollar.PetCollar;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	/** Twice as tough: a collared pet takes half of every hit. */
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float zacs_immortal_pet_collar$halfDamage(float amount) {
		return PetCollar.isCollared((LivingEntity) (Object) this) ? amount * PetCollar.DAMAGE_TAKEN : amount;
	}

	/** Never below half a heart. Everything that lowers health goes through here, so nothing can kill the pet. */
	@ModifyVariable(method = "setHealth", at = @At("HEAD"), argsOnly = true)
	private float zacs_immortal_pet_collar$neverDie(float health) {
		LivingEntity self = (LivingEntity) (Object) this;
		return health < PetCollar.LOWEST_HEALTH && PetCollar.isCollared(self) && !self.level().isClientSide() ? PetCollar.LOWEST_HEALTH : health;
	}
}
