package com.zacmods.immortalpetcollar.test;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.wolf.Wolf;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.zacmods.immortalpetcollar.PetCollar;

/** Plays the real game: collars a dog with an actual right-click, hurts it, and takes screenshots. */
public class PetCollarClientGameTests implements FabricClientGameTest {
	private Wolf dog;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(creator -> creator.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL)).create()) {
			world.getClientLevel().waitForChunksRender();
			world.getServer().runCommand("time set noon");
			BlockPos spot = context.computeOnClient(client -> BlockPos.containing(client.player.position()).south(2));
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				dog = EntityType.WOLF.create(level, EntitySpawnReason.COMMAND);
				dog.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 180.0F, 0.0F);
				dog.setNoAi(true);
				level.addFreshEntity(dog);
				dog.tame(server.getPlayerList().getPlayers().getFirst());
			});
			world.getServer().runCommand("item replace entity @a weapon.mainhand with zacs_immortal_pet_collar:pet_collar 2");
			context.waitFor(client -> client.level != null && client.level.getEntity(dog.getId()) != null); // the dog has reached the client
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

			var player = context.computeOnClient(client -> client.player); // on 26.1 the screen is built on the client thread
			context.setScreen(() -> new InventoryScreen(player));
			context.waitTicks(5);
			context.takeScreenshot("petcollar_4_inventory");
			context.setScreen(() -> null);
			showEveryAnimal(context, world);
		}
	}

	/** Lines up every kind of pet, with and without the collar, and photographs them from close by. */
	private static void showEveryAnimal(ClientGameTestContext context, TestSingleplayerContext world) {
		int[] id = context.computeOnClient(client -> UUIDUtil.uuidToIntArray(client.player.getUUID()));
		String tame = "Tame:1b,Owner:[I;" + id[0] + "," + id[1] + "," + id[2] + "," + id[3] + "]";
		context.getInput().resizeWindow(1920, 1080);
		context.runOnClient(client -> {
			client.options.hideGui = true;
			client.options.fov().set(30);
		});

		// No collar, then red (vanilla's normal color), blue, yellow, white and black.
		lineUp(context, world, tame, "dogs", 0, 1.6, "wolf", "-", "wolf", "CollarColor:14b", "wolf", "CollarColor:11b", "wolf", "CollarColor:4b", "wolf", "CollarColor:15b");
		lineUp(context, world, tame, "cats", 1, 1.3, "cat", "-", "cat", "CollarColor:14b", "cat", "CollarColor:11b", "cat", "CollarColor:4b", "cat", "CollarColor:15b");
		lineUp(context, world, tame, "horses", 2, 2.6, "horse", "-", "horse", "", "donkey", "", "mule", "");
		lineUp(context, world, tame, "llamas", 3, 2.2, "llama", "-", "llama", "", "trader_llama", "");
		lineUp(context, world, tame, "parrots", 5, 0.9, "parrot", "-,Variant:0", "parrot", "Variant:0", "parrot", "Variant:1", "parrot", "Variant:3", "parrot", "Variant:4");
		lineUp(context, world, tame, "geared", 6, 2.4, "wolf", "equipment:{body:{id:\"minecraft:wolf_armor\"}}", "horse", "equipment:{body:{id:\"minecraft:iron_horse_armor\"},saddle:{id:\"minecraft:saddle\"}}",
				"llama", "equipment:{body:{id:\"minecraft:light_blue_carpet\"}}");
		lineUp(context, world, tame, "babies", 4, 1.5, "wolf", "Age:-24000", "cat", "Age:-24000", "horse", "Age:-24000", "donkey", "Age:-24000", "mule", "Age:-24000", "llama", "Age:-24000");
	}

	/** Pairs of animal and extra data. Data starting with "-" means no collar. */
	private static void lineUp(ClientGameTestContext context, TestSingleplayerContext world, String tame, String name, int row, double gap, String... animals) {
		int x = 200 + row * 60;
		int count = animals.length / 2;

		for (int i = 0; i < count; i++) {
			String extra = animals[i * 2 + 1];
			String data = extra.startsWith("-") ? extra.substring(1) : ",\"fabric:attachments\":{\"zacs_immortal_pet_collar:collared\":1b}" + (extra.isEmpty() ? "" : "," + extra);
			world.getServer().runCommand("execute as @p at @s run summon minecraft:" + animals[i * 2] + " " + (x + (i - (count - 1) / 2.0) * gap)
					+ " ~ 200 {NoAI:1b,Silent:1b,Rotation:[130f,0f]," + tame + data + "}");
		}

		double back = 1.5 + count * gap;
		world.getServer().runCommand("execute as @p at @s run tp @s " + x + " ~ " + (200 - back) + " 0 5");
		world.getClientLevel().waitForChunksRender();
		context.waitTicks(30);
		context.takeScreenshot("petcollar_show_" + name);
	}
}
