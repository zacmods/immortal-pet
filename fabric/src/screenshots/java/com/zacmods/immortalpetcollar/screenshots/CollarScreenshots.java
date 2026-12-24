package com.zacmods.immortalpetcollar.screenshots;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.lang.reflect.Method;
import java.util.function.Consumer;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import com.zacmods.immortalpetcollar.CollarUse;
import com.zacmods.immortalpetcollar.PetCollar;

/**
 * Only for CI, never shipped. Started straight into a flat world (--quickPlaySingleplayer), it checks the
 * collar in a real game, photographs every kind of pet with and without it, and closes the game.
 * The results are in collar-check.txt in the run folder ("COLLAR CHECK PASSED" or a list of what failed),
 * the pictures in screenshots/. Written only with commands and long-standing game calls, so the same code
 * works on every Minecraft 1.21.x version.
 */
public final class CollarScreenshots implements ClientModInitializer {
	private final List<String> results = new ArrayList<>();
	private final List<Step> steps = new ArrayList<>();
	private int tick;
	private int next;
	private double x;
	private double y;
	private double z;
	private String tame = "";

	private record Step(int delay, Runnable action) {
	}

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.getSingleplayerServer() == null) {
				return;
			}

			if (steps.isEmpty()) {
				plan(client);
			}

			if (next < steps.size() && ++tick >= steps.get(next).delay()) {
				tick = 0;
				Step step = steps.get(next++);

				try {
					step.action().run();
				} catch (Throwable e) {
					fail("step " + next + " threw " + e);
				}
			}
		});
	}

	private void plan(Minecraft client) {
		x = Math.floor(client.player.getX()) + 0.5;
		y = Math.floor(client.player.getY());
		z = Math.floor(client.player.getZ()) + 0.5;
		int[] id = UUIDUtil.uuidToIntArray(client.player.getUUID());
		tame = "Tame:1b,Owner:[I;" + id[0] + "," + id[1] + "," + id[2] + "," + id[3] + "]";

		steps.add(new Step(60, () -> {
			client.options.hideGui = true;
			client.options.fov().set(30);
			command("time set noon");
			command("weather clear");
			command("kill @e[type=!player]");
			command("summon minecraft:wolf " + (x + 2) + " " + y + " " + z + " {Tags:[\"check\"],NoAI:1b," + tame + "}");
		}));
		steps.add(new Step(10, () -> checkPutOn(client)));
		steps.add(new Step(5, () -> healthAfter(client, "damage @e[tag=check,limit=1] 4", "half damage")));
		steps.add(new Step(20, () -> command("kill @e[tag=check]")));
		steps.add(new Step(40, () -> checkStillAlive(client)));
		steps.add(new Step(5, () -> command("tp @e[tag=check] " + (x + 2) + " -200 " + z)));
		steps.add(new Step(80, () -> checkBackFromVoid(client)));
		steps.add(new Step(5, () -> command("kill @e[type=!player]")));

		// No collar first, then the collar with vanilla's red, and blue, yellow, white and black.
		lineUp(client, "dogs", 0, 1.6, "wolf", "-", "wolf", "CollarColor:14b", "wolf", "CollarColor:11b", "wolf", "CollarColor:4b", "wolf", "CollarColor:15b");
		lineUp(client, "cats", 1, 1.3, "cat", "-", "cat", "CollarColor:14b", "cat", "CollarColor:11b", "cat", "CollarColor:4b", "cat", "CollarColor:15b");
		lineUp(client, "horses", 2, 2.6, "horse", "-", "horse", "", "donkey", "", "mule", "");
		lineUp(client, "llamas", 3, 2.2, "llama", "-", "llama", "", "trader_llama", "");
		lineUp(client, "parrots", 4, 0.9, "parrot", "-Variant:0", "parrot", "Variant:0", "parrot", "Variant:1", "parrot", "Variant:3", "parrot", "Variant:4");
		lineUp(client, "babies", 5, 1.5, "wolf", "Age:-24000", "cat", "Age:-24000", "horse", "Age:-24000", "donkey", "Age:-24000", "llama", "Age:-24000");

		steps.add(new Step(20, () -> {
			String text = results.isEmpty() ? "COLLAR CHECK PASSED" : "COLLAR CHECK FAILED\n" + String.join("\n", results);
			System.out.println(text.replace("\n", " | "));

			try {
				Files.writeString(client.gameDirectory.toPath().resolve("collar-check.txt"), text + "\n");
			} catch (IOException e) {
				System.out.println("COLLAR CHECK could not write its results: " + e);
			}

			System.out.println("COLLAR SCREENSHOTS DONE");
			client.stop();
		}));
	}

	/** Pairs of animal and extra data. Data starting with "-" means no collar. */
	private void lineUp(Minecraft client, String name, int row, double gap, String... animals) {
		int count = animals.length / 2;
		double rowX = x + 40 + row * 30;
		double back = 1.5 + count * gap;

		steps.add(new Step(10, () -> {
			command("kill @e[type=!player]");
			command("time set noon");

			for (int i = 0; i < count; i++) {
				String extra = animals[i * 2 + 1];
				String data = extra.startsWith("-") ? extra.substring(1)
						: "\"fabric:attachments\":{\"" + PetCollar.MOD_ID + ":collared\":1b}" + (extra.isEmpty() ? "" : "," + extra);
				command("summon minecraft:" + animals[i * 2] + " " + (rowX + (i - (count - 1) / 2.0) * gap) + " " + y + " " + (z + back)
						+ " {NoAI:1b,Silent:1b,Rotation:[130f,0f]," + tame + (data.isEmpty() ? "" : "," + data) + "}");
			}

			command("tp @p " + rowX + " " + y + " " + z + " 0 5");
		}));
		steps.add(new Step(60, () -> screenshot(client, "collar_" + name + ".png")));
	}

	/**
	 * Saves a picture of the screen in screenshots/. Minecraft 1.21.6 added a "downscale" number to the method,
	 * so it's found by its parameters rather than called directly.
	 */
	private void screenshot(Minecraft client, String name) {
		Consumer<Component> ignore = message -> {
		};

		try {
			for (Method method : Screenshot.class.getMethods()) {
				Class<?>[] types = method.getParameterTypes();

				if (!method.getName().equals("grab") || types.length < 4 || types[1] != String.class) {
					continue;
				}

				if (types.length == 4) {
					method.invoke(null, client.gameDirectory, name, client.getMainRenderTarget(), ignore);
				} else if (types.length == 5 && types[3] == int.class) {
					method.invoke(null, client.gameDirectory, name, client.getMainRenderTarget(), 1, ignore);
				} else {
					continue;
				}

				return;
			}

			fail("no screenshot method found for " + name);
		} catch (ReflectiveOperationException e) {
			fail("taking " + name + " threw " + e);
		}
	}

	private void checkPutOn(Minecraft client) {
		onServer(client, server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().get(0);
			Mob dog = (Mob) find(server, "check");
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(PetCollar.collar()));
			CollarUse.onUseEntity(player, player.level(), InteractionHand.MAIN_HAND, dog);
			check(PetCollar.isCollared(dog), "putting the collar on the owner's dog");
			return null;
		});
	}

	private void healthAfter(Minecraft client, String damageCommand, String what) {
		float before = onServer(client, server -> ((LivingEntity) find(server, "check")).getHealth());
		command(damageCommand);
		float after = onServer(client, server -> ((LivingEntity) find(server, "check")).getHealth());
		check(Math.abs(before - after - 2.0F) < 0.01F, what + ": 4 damage took " + (before - after) + " health, not 2");
	}

	private void checkStillAlive(Minecraft client) {
		onServer(client, server -> {
			Entity dog = find(server, "check");
			check(dog != null && dog.isAlive() && ((LivingEntity) dog).getHealth() == PetCollar.LOWEST_HEALTH,
					"after /kill the dog should be alive with half a heart, not " + (dog == null ? "gone" : ((LivingEntity) dog).getHealth()));
			return null;
		});
	}

	private void checkBackFromVoid(Minecraft client) {
		onServer(client, server -> {
			Entity dog = find(server, "check");
			ServerPlayer player = server.getPlayerList().getPlayers().get(0);
			check(dog != null && dog.isAlive() && dog.distanceToSqr(player) < 9,
					"the dog should be back next to its owner after falling into the void, not " + (dog == null ? "gone" : "at " + dog.position()));
			return null;
		});
	}

	private static Entity find(MinecraftServer server, String tag) {
		for (ServerLevel level : server.getAllLevels()) {
			for (Entity entity : level.getAllEntities()) {
				if (entity.getTags().contains(tag)) {
					return entity;
				}
			}
		}

		return null;
	}

	private void command(String command) {
		onServer(Minecraft.getInstance(), s -> {
			s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), command);
			return null;
		});
	}

	/** Runs on the game's built-in server and waits for the answer. */
	private <T> T onServer(Minecraft client, Function<MinecraftServer, T> action) {
		MinecraftServer server = client.getSingleplayerServer();
		CompletableFuture<T> result = new CompletableFuture<>();
		server.execute(() -> {
			try {
				result.complete(action.apply(server));
			} catch (Throwable e) {
				result.completeExceptionally(e);
			}
		});
		return result.join();
	}

	private void check(boolean ok, String what) {
		if (!ok) {
			fail(what);
		}
	}

	private void fail(String what) {
		results.add(what);
		System.out.println("COLLAR CHECK problem: " + what);
	}
}
