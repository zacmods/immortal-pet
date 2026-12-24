package com.zacmods.immortalpetcollar;

import java.util.LinkedHashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * A pet that can't die would fall out of the world forever. Instead it comes back to its owner, in whichever
 * dimension they are. While the owner is offline, dead or in mid-air, the pet waits below the world unharmed.
 */
public final class VoidRescue {
	private static final Set<LivingEntity> FALLEN = new LinkedHashSet<>();

	private VoidRescue() {
	}

	/** The void hurts an entity every tick, so a pet that has to wait gets another try on the next one. */
	public static boolean allowDamage(LivingEntity pet, DamageSource source, float amount) {
		if (!source.is(DamageTypes.FELL_OUT_OF_WORLD) || !PetCollar.isCollared(pet)) {
			return true;
		}

		FALLEN.add(pet); // moved at the end of the tick: the game is still busy with this pet right now
		return false;
	}

	public static void tick(MinecraftServer server) {
		if (FALLEN.isEmpty()) {
			return;
		}

		for (LivingEntity pet : Set.copyOf(FALLEN)) {
			if (!pet.isRemoved()) {
				rescue(server, pet);
			}
		}

		FALLEN.clear();
	}

	public static void clear() {
		FALLEN.clear();
	}

	private static void rescue(MinecraftServer server, LivingEntity pet) {
		LivingEntity owner = findOwner(server, pet);
		pet.ejectPassengers();
		pet.stopRiding();
		pet.setDeltaMovement(Vec3.ZERO);

		if (owner == null || !owner.isAlive() || owner.isSpectator() || !(owner.level() instanceof ServerLevel level)
				|| !(owner.onGround() || owner.isInWater() || owner.isPassenger())) {
			return;
		}

		Entity moved = pet.teleport(new TeleportTransition(level, owner.position(), Vec3.ZERO, pet.getYRot(), pet.getXRot(), TeleportTransition.DO_NOTHING));

		if (moved != null) {
			moved.resetFallDistance();

			if (moved instanceof TamableAnimal tamable) {
				tamable.setOrderedToSit(false);
				tamable.setInSittingPose(false);
			}
		}
	}

	private static @Nullable LivingEntity findOwner(MinecraftServer server, LivingEntity pet) {
		if (!(pet instanceof OwnableEntity ownable) || ownable.getOwnerReference() == null) {
			return null;
		}

		LivingEntity nearby = ownable.getOwner();
		return nearby != null ? nearby : server.getPlayerList().getPlayer(ownable.getOwnerReference().getUUID());
	}
}
