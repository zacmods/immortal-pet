package com.zacmods.immortalpetcollar;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Putting the collar on a pet (right-click) and taking it off (sneak + right-click with shears). */
public final class CollarUse {
	private CollarUse() {
	}

	public static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity) {
		if (player.isSpectator() || !(entity instanceof Mob pet) || !(entity instanceof OwnableEntity) || !pet.isAlive()) {
			return InteractionResult.PASS;
		}

		ItemStack held = player.getItemInHand(hand);
		boolean puttingOn = held.is(PetCollar.COLLAR);
		boolean takingOff = held.is(Items.SHEARS) && player.isShiftKeyDown() && PetCollar.isCollared(pet);

		if (!puttingOn && !takingOff) {
			return InteractionResult.PASS;
		}

		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS; // tells the server, which makes the real decision
		}

		return puttingOn ? putOn(serverLevel, serverPlayer, held, pet) : takeOff(serverLevel, serverPlayer, pet);
	}

	private static InteractionResult putOn(ServerLevel level, ServerPlayer player, ItemStack held, Mob pet) {
		var owner = ((OwnableEntity) pet).getOwnerReference();

		if (owner == null) {
			return refuse(player, "not_tamed", pet);
		}

		if (!owner.getUUID().equals(player.getUUID())) {
			return refuse(player, "not_yours", pet);
		}

		if (PetCollar.isCollared(pet)) {
			return refuse(player, "already_on", pet);
		}

		pet.setAttached(PetCollar.COLLARED, true);

		if (!player.hasInfiniteMaterials()) {
			held.shrink(1);
		}

		level.sendParticles(ParticleTypes.HEART, pet.getX(), pet.getY() + pet.getBbHeight(), pet.getZ(), 7, 0.4, 0.3, 0.4, 0.02);
		sound(level, pet, "item.armor.equip_leather");
		player.sendOverlayMessage(message("put_on", pet));
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult takeOff(ServerLevel level, ServerPlayer player, Mob pet) {
		var owner = ((OwnableEntity) pet).getOwnerReference();

		// Creative players can always do it: /kill doesn't work on a collared pet.
		if (!player.isCreative() && owner != null && !owner.getUUID().equals(player.getUUID())) {
			return refuse(player, "not_yours", pet);
		}

		pet.removeAttached(PetCollar.COLLARED);
		sound(level, pet, "entity.sheep.shear");
		player.sendOverlayMessage(message("take_off", pet));
		ItemStack collar = new ItemStack(PetCollar.COLLAR);

		// Checked first because adding to a full inventory in creative mode silently deletes the item.
		if (player.getInventory().getFreeSlot() < 0 || !player.getInventory().add(collar)) {
			player.drop(collar, false, Prediction.SERVER_ONLY);
		}

		return InteractionResult.SUCCESS;
	}

	private static InteractionResult refuse(ServerPlayer player, String why, Mob pet) {
		player.sendOverlayMessage(message(why, pet));
		return InteractionResult.FAIL;
	}

	static Component message(String key, Mob pet) {
		return Component.translatable("message." + PetCollar.MOD_ID + "." + key, pet.getName());
	}

	private static void sound(ServerLevel level, Entity at, String name) {
		BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.withDefaultNamespace(name))
				.ifPresent(sound -> level.playSound(null, at.getX(), at.getY(), at.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F));
	}
}
