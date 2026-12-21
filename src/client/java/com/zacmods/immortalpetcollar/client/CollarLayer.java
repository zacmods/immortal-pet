package com.zacmods.immortalpetcollar.client;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.equine.BabyDonkeyModel;
import net.minecraft.client.model.animal.equine.BabyHorseModel;
import net.minecraft.client.model.animal.feline.BabyCatModel;
import net.minecraft.client.model.animal.llama.BabyLlamaModel;
import net.minecraft.client.model.animal.wolf.BabyWolfModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import com.zacmods.immortalpetcollar.PetCollar;

/**
 * Draws the collar on the pet. Dogs and cats already have a dyed collar in vanilla, so theirs only gets a gold
 * trim next to it, whatever its color. Other animals get a small red leather collar with the same gold trim.
 * The pictures are in textures/entity/collar.
 */
public class CollarLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
	/** Set on an animal's render state while it wears the collar (see LivingEntityRendererMixin). */
	public static final RenderStateDataKey<Boolean> COLLARED = RenderStateDataKey.create(() -> "zacs_immortal_pet_collar collared");

	/** Which picture fits which animal. Animals that aren't listed are protected, but show no collar. */
	private static final Map<EntityType<?>, String> TEXTURES = Map.of(
			EntityTypes.WOLF, "wolf",
			EntityTypes.CAT, "cat",
			EntityTypes.PARROT, "parrot",
			EntityTypes.HORSE, "horse",
			EntityTypes.SKELETON_HORSE, "horse",
			EntityTypes.ZOMBIE_HORSE, "horse",
			EntityTypes.DONKEY, "donkey",
			EntityTypes.MULE, "donkey",
			EntityTypes.LLAMA, "llama",
			EntityTypes.TRADER_LLAMA, "llama");

	private static final int NO_TINT = -1;
	/** Vanilla's collars are drawn at 1. */
	private static final int AFTER_VANILLA_COLLAR = 2;

	private final Identifier adult;
	private final Identifier baby;

	private CollarLayer(RenderLayerParent<S, M> renderer, String animal) {
		super(renderer);
		adult = PetCollar.id("textures/entity/collar/" + animal + ".png");
		baby = PetCollar.id("textures/entity/collar/" + animal + "_baby.png");
	}

	static void register() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			String animal = TEXTURES.get(type);

			if (animal != null) {
				add(helper, renderer, animal);
			}
		});
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void add(LivingEntityRenderLayerRegistrationCallback.RegistrationHelper helper, LivingEntityRenderer<?, ?, ?> renderer, String animal) {
		helper.register((RenderLayer) new CollarLayer((RenderLayerParent) renderer, animal));
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
		if (Boolean.TRUE.equals(state.getData(COLLARED))) {
			M model = getParentModel();
			coloredCutoutModelCopyLayerRender(model, isBabyModel(model) ? baby : adult, pose, collector, light, state, NO_TINT, AFTER_VANILLA_COLLAR);
		}
	}

	/** Goes by the shape being drawn, not the animal's age, so it also fits mods that give babies the adult shape. */
	private static boolean isBabyModel(EntityModel<?> model) {
		return model instanceof BabyWolfModel || model instanceof BabyCatModel || model instanceof BabyHorseModel
				|| model instanceof BabyDonkeyModel || model instanceof BabyLlamaModel;
	}
}
