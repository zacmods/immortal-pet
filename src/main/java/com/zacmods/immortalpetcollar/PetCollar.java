package com.zacmods.immortalpetcollar;

import com.mojang.serialization.Codec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

/**
 * Immortal Pet Collar: a pet wearing the collar can't die.
 *
 * <ul>
 *   <li>It takes half damage, and its health never goes below half a heart (see LivingEntityMixin).</li>
 *   <li>When it's badly hurt it stops fighting, comes to its owner and rests there ({@link WeakPetGoal}).</li>
 *   <li>If it falls out of the world, it's brought back to its owner ({@link VoidRescue}).</li>
 * </ul>
 */
public class PetCollar implements ModInitializer {
	public static final String MOD_ID = "zacs_immortal_pet_collar";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** A collared pet takes this share of any damage: 0.5 means it survives twice as many hits. */
	public static final float DAMAGE_TAKEN = 0.5F;

	/** A collared pet's health never goes below this. 1 = half a heart. */
	public static final float LOWEST_HEALTH = 1.0F;

	/** Present on every pet that wears the collar. Saved with the pet, and sent to players' games. */
	public static final AttachmentType<Boolean> COLLARED = AttachmentRegistry.create(id("collared"),
			builder -> builder.persistent(Codec.BOOL).syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	public static final ResourceKey<Item> COLLAR_KEY = ResourceKey.create(Registries.ITEM, id("pet_collar"));
	public static final Item COLLAR = new Item(new Item.Properties().stacksTo(16).setId(COLLAR_KEY));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static boolean isCollared(Entity entity) {
		return entity.hasAttached(COLLARED);
	}

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.ITEM, COLLAR_KEY, COLLAR);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(COLLAR));

		// Runs before other right-click features, so taking the collar off isn't mistaken for a pet command.
		Identifier first = id("before_other_mods");
		UseEntityCallback.EVENT.addPhaseOrdering(first, Event.DEFAULT_PHASE);
		UseEntityCallback.EVENT.register(first, (player, level, hand, entity, hit) -> CollarUse.onUseEntity(player, level, hand, entity));

		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> WeakPetGoal.addTo(entity));

		ServerLivingEntityEvents.ALLOW_DAMAGE.register(VoidRescue::allowDamage);
		ServerTickEvents.END_SERVER_TICK.register(VoidRescue::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> VoidRescue.clear());
	}
}
