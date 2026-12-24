package com.zacmods.immortalpetcollar.fabric;

import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import com.zacmods.immortalpetcollar.CollarUse;
import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.VoidRescue;
import com.zacmods.immortalpetcollar.WeakPetGoal;

/** Starts the mod on Fabric. The game code itself is in ../shared, the same as the NeoForge and Forge versions. */
public final class PetCollarFabric implements ModInitializer {
	/** Present on every pet that wears the collar. Saved with the pet, and sent to players' games. */
	public static final AttachmentType<Boolean> COLLARED = AttachmentRegistry.create(PetCollar.id("collared"),
			builder -> builder.persistent(Codec.BOOL).syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	public static final ResourceKey<Item> COLLAR_KEY = ResourceKey.create(Registries.ITEM, PetCollar.id("pet_collar"));
	public static final Item COLLAR = PetCollar.newCollar(COLLAR_KEY);

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.ITEM, COLLAR_KEY, COLLAR);
		CreativeTab.addToToolsTab(COLLAR);

		// Runs before other right-click features, so taking the collar off isn't mistaken for a pet command.
		Identifier first = PetCollar.id("before_other_mods");
		UseEntityCallback.EVENT.addPhaseOrdering(first, Event.DEFAULT_PHASE);
		UseEntityCallback.EVENT.register(first, (player, level, hand, entity, hit) -> CollarUse.onUseEntity(player, level, hand, entity));

		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> WeakPetGoal.addTo(entity));

		ServerLivingEntityEvents.ALLOW_DAMAGE.register(VoidRescue::allowDamage);
		ServerTickEvents.END_SERVER_TICK.register(VoidRescue::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> VoidRescue.clear());
	}
}
