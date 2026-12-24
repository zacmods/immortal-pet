package com.zacmods.immortalpetcollar.forge;

import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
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

/** Starts the mod on Forge. The game code itself is in ../shared, the same as the NeoForge version. */
@Mod(PetCollar.MOD_ID)
public final class PetCollarForge {
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PetCollar.MOD_ID);

	public static final RegistryObject<Item> COLLAR = ITEMS.register("pet_collar",
			() -> PetCollar.newCollar(ResourceKey.create(Registries.ITEM, PetCollar.id("pet_collar"))));

	public PetCollarForge(FMLJavaModLoadingContext context) {
		ITEMS.register(context.getModBusGroup());
		CollarSync.register();

		BuildCreativeModeTabContentsEvent.BUS.addListener(PetCollarForge::addToCreativeTab);
		// Runs before other right-click features, so taking the collar off isn't mistaken for a pet command.
		PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(Priority.HIGH, (Predicate<PlayerInteractEvent.EntityInteractSpecific>) PetCollarForge::onInteract);
		EntityJoinLevelEvent.BUS.addListener((Consumer<EntityJoinLevelEvent>) PetCollarForge::onEntityJoin);
		LivingAttackEvent.BUS.addListener((Predicate<LivingAttackEvent>) PetCollarForge::onAttack);
		PlayerEvent.StartTracking.BUS.addListener(event -> CollarSync.onStartTracking(event.getEntity(), event.getTarget()));
		TickEvent.ServerTickEvent.Post.BUS.addListener(event -> VoidRescue.tick(event.server()));
		ServerStoppedEvent.BUS.addListener(event -> VoidRescue.clear());

		if (FMLEnvironment.dist.isClient()) {
			PetCollarForgeClient.init();
		}
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(COLLAR);
		}
	}

	/** Returning true stops the click there, with the result set here. */
	private static boolean onInteract(PlayerInteractEvent.EntityInteractSpecific event) {
		InteractionResult result = CollarUse.onUseEntity(event.getEntity(), event.getEntity().level(), event.getHand(), event.getTarget());

		if (result == InteractionResult.PASS) {
			return false;
		}

		event.setCancellationResult(result);
		return true;
	}

	private static void onEntityJoin(EntityJoinLevelEvent event) {
		if (!event.getLevel().isClientSide()) {
			WeakPetGoal.addTo(event.getEntity());
		}
	}

	/** Returning true cancels the damage. */
	private static boolean onAttack(LivingAttackEvent event) {
		return !VoidRescue.allowDamage(event.getEntity(), event.getSource(), event.getAmount());
	}
}
