package com.zacmods.immortalpetcollar;

import java.util.EnumSet;

import org.jspecify.annotations.Nullable;

import com.zacmods.immortalpetcollar.mixin.MobAccessor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/**
 * A badly hurt pet with a collar gives up fighting and comes to its owner. It hurries when it's far away and
 * limps when it's close, then lies down next to them, whimpering, until it has been healed to half health.
 * A pet that was told to sit, is on a lead or is being ridden stays where it is.
 */
public class WeakPetGoal extends Goal {
	/** Weak at a quarter of full health (but at least one whole heart), and better again at half. */
	private static final float WEAK_BELOW = 0.25F;
	private static final float WEAK_AT_LEAST = 2.0F;
	private static final float BETTER_ABOVE = 0.5F;

	/** Horses can't teleport to their owner, so they only come when they're this close. */
	private static final double HORSE_RANGE = 32.0;
	private static final double LIMP_RANGE = 8.0;
	private static final double LIE_DOWN_RANGE = 2.5;
	private static final double GET_UP_RANGE = 4.0;
	private static final double HURRY_SPEED = 1.0;
	private static final double LIMP_SPEED = 0.6;

	private final Mob pet;
	private @Nullable LivingEntity owner;
	private boolean resting;
	private int ticks;

	public WeakPetGoal(Mob pet) {
		this.pet = pet;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	/** Gives the goal to every animal that can be a pet. It does nothing until the animal wears a collar. */
	static void addTo(Entity entity) {
		if (entity instanceof Mob mob && entity instanceof OwnableEntity) {
			GoalSelector goals = ((MobAccessor) mob).zacs_immortal_pet_collar$goalSelector();

			// The same animal can load more than once.
			if (goals.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof WeakPetGoal)) {
				goals.addGoal(0, new WeakPetGoal(mob));
			}
		}
	}

	public static boolean isWeak(LivingEntity pet) {
		return pet.getHealth() <= Math.max(WEAK_AT_LEAST, pet.getMaxHealth() * WEAK_BELOW);
	}

	@Override
	public boolean canUse() {
		return PetCollar.isCollared(pet) && isWeak(pet) && canCome();
	}

	@Override
	public boolean canContinueToUse() {
		return PetCollar.isCollared(pet) && (isWeak(pet) || pet.getHealth() < pet.getMaxHealth() * BETTER_ABOVE) && canCome();
	}

	private boolean canCome() {
		if (!pet.isAlive() || pet.isPassenger() || pet.isVehicle() || pet.isLeashed() || (pet instanceof TamableAnimal tamable && tamable.isOrderedToSit())) {
			return false;
		}

		owner = ((OwnableEntity) pet).getOwner();
		return owner != null && owner.isAlive() && !owner.isSpectator() && owner.level() == pet.level()
				&& (pet instanceof TamableAnimal || pet.distanceToSqr(owner) <= HORSE_RANGE * HORSE_RANGE);
	}

	@Override
	public void start() {
		ticks = 0;
		resting = false;
		pet.setTarget(null);
		pet.getNavigation().stop();

		if (owner instanceof ServerPlayer player) {
			player.sendOverlayMessage(CollarUse.message("weak", pet));
		}
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		if (owner == null) {
			return;
		}

		ticks++;
		pet.setTarget(null); // too hurt to fight
		pet.getLookControl().setLookAt(owner, 10.0F, 30.0F);

		if (pet instanceof TamableAnimal tamable && (tamable.shouldTryTeleportToOwner() || (tamable.isInLava() && ticks % 10 == 0))) {
			setResting(false);
			tamable.tryToTeleportToOwner();
		}

		double distance = Math.sqrt(pet.distanceToSqr(owner));

		if (resting ? distance > GET_UP_RANGE : distance <= LIE_DOWN_RANGE && !pet.isInWater()) {
			setResting(!resting);
		}

		if (!resting && ticks % 10 == 1) {
			pet.getNavigation().moveTo(owner, distance > LIMP_RANGE ? HURRY_SPEED : LIMP_SPEED);
		}

		if (resting && pet instanceof AbstractHorse horse && ticks % 20 == 0) {
			horse.setEating(true); // horses can't lie down, so they hang their head
		}

		if (ticks % 40 == 0 && pet.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, pet.getX(), pet.getY() + pet.getBbHeight(), pet.getZ(), 1, 0.1, 0.0, 0.1, 0.05);
		}

		if (ticks % 100 == 20) {
			pet.playAmbientSound(); // a hurt dog whines
		}
	}

	private void setResting(boolean rest) {
		resting = rest;

		if (rest) {
			pet.getNavigation().stop();
		}

		// Only the pose: the pet isn't "told to sit", so it gets up and follows when its owner walks away.
		if (pet instanceof TamableAnimal tamable) {
			tamable.setInSittingPose(rest);
		}
	}

	@Override
	public void stop() {
		pet.getNavigation().stop();
		owner = null;
		resting = false;

		if (pet instanceof TamableAnimal tamable) {
			tamable.setInSittingPose(tamable.isOrderedToSit());
		}
	}
}
