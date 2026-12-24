package com.zacmods.immortalpetcollar.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;

/** NeoForge and Forge make Mob.goalSelector public. Fabric doesn't, so this reads it. */
@Mixin(Mob.class)
public interface MobAccessor {
	@Accessor("goalSelector")
	GoalSelector zacs_immortal_pet_collar$goalSelector();
}
