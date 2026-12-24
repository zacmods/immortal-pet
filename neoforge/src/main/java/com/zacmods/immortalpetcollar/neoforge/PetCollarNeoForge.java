package com.zacmods.immortalpetcollar.neoforge;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.zacmods.immortalpetcollar.CollarUse;
import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.VoidRescue;
import com.zacmods.immortalpetcollar.WeakPetGoal;

/** Starts the mod on NeoForge. The game code itself is in ../shared, the same as the Forge version. */
@Mod(PetCollar.MOD_ID)
public final class PetCollarNeoForge {
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PetCollar.MOD_ID);
	private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, PetCollar.MOD_ID);

	public static final DeferredItem<Item> COLLAR = ITEMS.register("pet_collar",
			id -> new Item(new Item.Properties().stacksTo(16).setId(ResourceKey.create(Registries.ITEM, id))));

	/** Present on every pet that wears the collar. Saved with the pet, and sent to players' games. */
	public static final Supplier<AttachmentType<Boolean>> COLLARED = ATTACHMENTS.register("collared",
			() -> AttachmentType.builder(() -> Boolean.TRUE).serialize(Codec.BOOL.fieldOf("collared")).sync(ByteBufCodecs.BOOL).build());

	public PetCollarNeoForge(IEventBus modBus) {
		ITEMS.register(modBus);
		ATTACHMENTS.register(modBus);
		modBus.addListener(PetCollarNeoForge::addToCreativeTab);

		// Runs before other right-click features, so taking the collar off isn't mistaken for a pet command.
		NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PetCollarNeoForge::onInteract);
		NeoForge.EVENT_BUS.addListener(PetCollarNeoForge::onEntityJoin);
		NeoForge.EVENT_BUS.addListener(PetCollarNeoForge::onDamage);
		NeoForge.EVENT_BUS.addListener(PetCollarNeoForge::onServerTick);
		NeoForge.EVENT_BUS.addListener(PetCollarNeoForge::onServerStopped);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(COLLAR);
		}
	}

	private static void onInteract(PlayerInteractEvent.EntityInteract event) {
		InteractionResult result = CollarUse.onUseEntity(event.getEntity(), event.getEntity().level(), event.getHand(), event.getTarget());

		if (result != InteractionResult.PASS) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}

	private static void onEntityJoin(EntityJoinLevelEvent event) {
		if (!event.getLevel().isClientSide()) {
			WeakPetGoal.addTo(event.getEntity());
		}
	}

	private static void onDamage(LivingIncomingDamageEvent event) {
		if (!VoidRescue.allowDamage(event.getEntity(), event.getSource(), event.getAmount())) {
			event.setCanceled(true);
		}
	}

	private static void onServerTick(ServerTickEvent.Post event) {
		VoidRescue.tick(event.getServer());
	}

	private static void onServerStopped(ServerStoppedEvent event) {
		VoidRescue.clear();
	}
}
