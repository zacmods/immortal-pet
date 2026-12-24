package com.zacmods.immortalpetcollar.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.zacmods.immortalpetcollar.CollarUse;
import com.zacmods.immortalpetcollar.PetCollar;
import com.zacmods.immortalpetcollar.VoidRescue;
import com.zacmods.immortalpetcollar.WeakPetGoal;

/**
 * Starts the mod on Forge. The game code itself is in ../shared, the same as the NeoForge version.
 * This copy is for Forge 52 to 55 (Minecraft 1.21.1 to 1.21.5), which still have one big event bus for the
 * game and one for the mod. Forge 56 and later give each event its own bus (see src/main).
 */
@Mod(PetCollar.MOD_ID)
public final class PetCollarForge {
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PetCollar.MOD_ID);

	public static final RegistryObject<Item> COLLAR = ITEMS.register("pet_collar",
			() -> PetCollar.newCollar(ResourceKey.create(Registries.ITEM, PetCollar.id("pet_collar"))));

	public PetCollarForge(FMLJavaModLoadingContext context) {
		IEventBus modBus = context.getModEventBus();
		ITEMS.register(modBus);
		CollarSync.register();
		modBus.addListener(PetCollarForge::addToCreativeTab);

		// Runs before other right-click features, so taking the collar off isn't mistaken for a pet command.
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, PetCollarForge::onInteract);
		MinecraftForge.EVENT_BUS.addListener(PetCollarForge::onEntityJoin);
		MinecraftForge.EVENT_BUS.addListener(PetCollarForge::onAttack);
		MinecraftForge.EVENT_BUS.addListener(PetCollarForge::onStartTracking);
		MinecraftForge.EVENT_BUS.addListener(PetCollarForge::onServerTick);
		MinecraftForge.EVENT_BUS.addListener(PetCollarForge::onServerStopped);

		if (FMLEnvironment.dist.isClient()) {
			PetCollarForgeClient.init(modBus);
		}
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(COLLAR);
		}
	}

	private static void onInteract(PlayerInteractEvent.EntityInteractSpecific event) {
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

	private static void onAttack(LivingAttackEvent event) {
		if (!VoidRescue.allowDamage(event.getEntity(), event.getSource(), event.getAmount())) {
			event.setCanceled(true);
		}
	}

	private static void onStartTracking(PlayerEvent.StartTracking event) {
		CollarSync.onStartTracking(event.getEntity(), event.getTarget());
	}

	private static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			VoidRescue.tick(event.getServer());
		}
	}

	private static void onServerStopped(ServerStoppedEvent event) {
		VoidRescue.clear();
	}
}
