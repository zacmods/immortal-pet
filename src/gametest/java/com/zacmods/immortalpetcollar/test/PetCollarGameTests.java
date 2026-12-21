package com.zacmods.immortalpetcollar.test;

import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.zacmods.immortalpetcollar.PetCollar;

/** In-game checks of the collar, run on a headless server during every build. */
public class PetCollarGameTests {
	/** An empty 12x8x12 area with a stone floor. */
	private static final String ARENA = "zacs_immortal_pet_collar_test:arena";
	private static final BlockPos DOG = new BlockPos(2, 1, 2);

	private static ServerPlayer player(GameTestHelper helper, ItemStack held) {
		ServerPlayer player = FakePlayer.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "CollarTest"));
		player.setPos(helper.absoluteVec(new Vec3(8, 1, 8)));
		player.setItemInHand(InteractionHand.MAIN_HAND, held);
		return player;
	}

	private static ServerPlayer playerWithCollar(GameTestHelper helper) {
		return player(helper, new ItemStack(PetCollar.COLLAR));
	}

	/** The same thing a real right-click on a mob does, including every other mod's say in it. */
	private static void click(ServerPlayer player, Entity entity) {
		UseEntityCallback.EVENT.invoker().interact(player, player.level(), InteractionHand.MAIN_HAND, entity, new EntityHitResult(entity));
	}

	private static void check(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, Component.literal(message));
	}

	@GameTest(structure = ARENA)
	public void onlyTheOwnerCanPutItOn(GameTestHelper helper) {
		Wolf dog = helper.spawnWithNoFreeWill(EntityTypes.WOLF, DOG);
		ServerPlayer owner = playerWithCollar(helper);
		ServerPlayer stranger = playerWithCollar(helper);
		click(owner, dog);
		check(helper, !PetCollar.isCollared(dog), "a wild wolf should not take a collar");
		dog.tame(owner);
		click(stranger, dog);
		check(helper, !PetCollar.isCollared(dog), "a stranger should not be able to collar the dog");
		check(helper, stranger.getMainHandItem().getCount() == 1, "the stranger should keep the collar");
		click(owner, dog);
		check(helper, PetCollar.isCollared(dog), "the owner should be able to collar the dog");
		check(helper, owner.getMainHandItem().isEmpty(), "putting the collar on should use it up");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void shearsTakeItOff(GameTestHelper helper) {
		Wolf dog = helper.spawnWithNoFreeWill(EntityTypes.WOLF, DOG);
		ServerPlayer owner = playerWithCollar(helper);
		dog.tame(owner);
		click(owner, dog);
		owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
		click(owner, dog);
		check(helper, PetCollar.isCollared(dog), "shears should do nothing without sneaking");
		owner.setShiftKeyDown(true);
		click(owner, dog);
		check(helper, !PetCollar.isCollared(dog), "sneaking with shears should take the collar off");
		int collars = 0;

		for (int slot = 0; slot < owner.getInventory().getContainerSize(); slot++) {
			ItemStack stack = owner.getInventory().getItem(slot);
			collars += stack.is(PetCollar.COLLAR) ? stack.getCount() : 0;
		}

		check(helper, collars == 1, "the owner should get one collar back, got " + collars);
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void damageIsHalved(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Wolf plain = helper.spawnWithNoFreeWill(EntityTypes.WOLF, DOG);
		Wolf collared = helper.spawnWithNoFreeWill(EntityTypes.WOLF, new BlockPos(5, 1, 2));
		ServerPlayer owner = playerWithCollar(helper);
		plain.tame(owner);
		collared.tame(owner);
		click(owner, collared);
		plain.setHealth(plain.getMaxHealth());
		collared.setHealth(collared.getMaxHealth());
		plain.hurtServer(level, level.damageSources().generic(), 8.0F);
		collared.hurtServer(level, level.damageSources().generic(), 8.0F);
		float plainLost = plain.getMaxHealth() - plain.getHealth();
		float collaredLost = collared.getMaxHealth() - collared.getHealth();
		check(helper, plainLost == 8.0F && collaredLost == 4.0F, "expected 8 and 4 damage, got " + plainLost + " and " + collaredLost);
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void nothingKillsIt(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Wolf dog = helper.spawnWithNoFreeWill(EntityTypes.WOLF, DOG);
		ServerPlayer owner = playerWithCollar(helper);
		dog.tame(owner);
		click(owner, dog);
		dog.hurtServer(level, level.damageSources().generic(), 1000.0F);
		check(helper, dog.isAlive() && dog.getHealth() == 1.0F, "a huge hit should leave half a heart, health " + dog.getHealth());
		dog.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE);
		check(helper, dog.isAlive() && dog.getHealth() == 1.0F, "/kill should leave half a heart, health " + dog.getHealth());
		dog.setHealth(0.0F);
		check(helper, dog.isAlive() && dog.getHealth() == 1.0F, "health should not go below half a heart");
		helper.succeed();
	}

	@GameTest(structure = ARENA, maxTicks = 300)
	public void hurtPetComesToItsOwnerAndLiesDown(GameTestHelper helper) {
		Wolf dog = helper.spawn(EntityTypes.WOLF, DOG);
		ServerPlayer owner = playerWithCollar(helper);
		dog.tame(owner);
		click(owner, dog);
		dog.setHealth(2.0F);
		helper.succeedWhen(() -> {
			check(helper, dog.distanceTo(owner) < 4.0F, "the hurt dog should come to its owner, distance " + dog.distanceTo(owner));
			check(helper, dog.isInSittingPose() && !dog.isOrderedToSit(), "the hurt dog should lie down next to its owner");
		});
	}

	@GameTest(structure = ARENA, maxTicks = 400)
	public void healedPetGetsUpAgain(GameTestHelper helper) {
		Wolf dog = helper.spawn(EntityTypes.WOLF, new BlockPos(7, 1, 7));
		ServerPlayer owner = playerWithCollar(helper);
		dog.tame(owner);
		click(owner, dog);
		dog.setHealth(2.0F);
		helper.runAtTickTime(150, () -> {
			check(helper, dog.isInSittingPose(), "the hurt dog should be lying down");
			dog.setHealth(dog.getMaxHealth());
		});
		helper.runAtTickTime(170, () -> {
			check(helper, !dog.isInSittingPose(), "the healed dog should get up");
			helper.succeed();
		});
	}

	@GameTest(structure = ARENA)
	public void petIsRescuedFromTheVoid(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Wolf dog = helper.spawnWithNoFreeWill(EntityTypes.WOLF, DOG);
		ServerPlayer owner = playerWithCollar(helper);
		owner.setOnGround(true);
		dog.tame(owner);
		click(owner, dog);
		float health = dog.getHealth();
		dog.hurtServer(level, level.damageSources().fellOutOfWorld(), 4.0F);
		helper.runAtTickTime(5, () -> {
			check(helper, dog.isAlive() && dog.getHealth() == health, "the void should not hurt the dog");
			check(helper, dog.distanceTo(owner) < 3.0F, "the dog should be back with its owner, distance " + dog.distanceTo(owner));
			helper.succeed();
		});
	}
}
