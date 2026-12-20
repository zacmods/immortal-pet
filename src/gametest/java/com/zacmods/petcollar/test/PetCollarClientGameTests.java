package com.zacmods.petcollar.test;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.zacmods.petcollar.PetCollar;

/** Plays the real game: collars a dog with an actual right-click, hurts it, and takes screenshots. */
public class PetCollarClientGameTests implements FabricClientGameTest {
	private Wolf dog;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(creator -> creator.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL)).create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("time set noon");
			BlockPos spot = context.computeOnClient(client -> BlockPos.containing(client.player.position()).south(2));
			world.getServer().runOnServer(server -> {
				ServerLevel level = world.getConnection().getServerLevel();
				dog = EntityTypes.WOLF.create(level, EntitySpawnReason.COMMAND);
				dog.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 180.0F, 0.0F);
				dog.setNoAi(true);
				level.addFreshEntity(dog);
				dog.tame(world.getConnection().getServerPlayer());
			});
			world.getServer().runCommand("item replace entity @a weapon.mainhand with zacs_pet_collar:pet_collar 2");
			world.getConnection().waitForClientboundEntityUpdates(EntityTypes.WOLF);
			context.getInput().lookAt(spot);
			context.waitTicks(20);
			context.takeScreenshot("petcollar_1_before");

			KeyMapping use = context.computeOnClient(client -> client.options.keyUse);
			context.getInput().holdKey(use);
			context.waitTicks(3);
			context.getInput().releaseKey(use);
			context.waitTicks(10);
			world.getServer().runOnServer(server -> {
				if (!PetCollar.isCollared(dog)) {
					throw new AssertionError("Right-clicking the dog didn't put the collar on");
				}
			});
			context.takeScreenshot("petcollar_2_collared");

			world.getServer().runCommand("kill @e[type=minecraft:wolf]");
			world.getServer().runOnServer(server -> dog.setNoAi(false));
			context.waitTicks(80);
			world.getServer().runOnServer(server -> {
				if (!dog.isAlive() || dog.getHealth() != PetCollar.LOWEST_HEALTH) {
					throw new AssertionError("The dog should have half a heart left after /kill, not " + dog.getHealth());
				}
			});
			context.takeScreenshot("petcollar_3_weak");

			context.setScreen(() -> new InventoryScreen(context.computeOnClient(client -> client.player)));
			context.waitTicks(5);
			context.takeScreenshot("petcollar_4_inventory");
		}
	}
}
