package com.zacmods.immortalpetcollar.client;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import com.zacmods.immortalpetcollar.Mc;
import com.zacmods.immortalpetcollar.PetCollar;

/**
 * Draws the collar on the pet. Dogs and cats already have a dyed collar in vanilla, so theirs only gets a gold
 * trim next to it, whatever its color. Other animals get a small red leather collar with the same gold trim.
 * The pictures are in textures/entity/collar.
 *
 * This copy is for Minecraft 1.21.2 to 1.21.8, where babies are drawn as a shrunken adult, so they wear the
 * adult picture. (26.x gives babies their own shapes; that version is in shared/src.)
 */
public class CollarLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
	/** Which picture fits which animal. Animals that aren't listed are protected, but show no collar. */
	public static final Map<EntityType<?>, String> TEXTURES = Map.of(
			Mc.WOLF, "wolf",
			Mc.CAT, "cat",
			Mc.PARROT, "parrot",
			Mc.HORSE, "horse",
			Mc.SKELETON_HORSE, "horse",
			Mc.ZOMBIE_HORSE, "horse",
			Mc.DONKEY, "donkey",
			Mc.MULE, "donkey",
			Mc.LLAMA, "llama",
			Mc.TRADER_LLAMA, "llama");

	private static final int NO_TINT = -1;

	private final Identifier texture;

	private CollarLayer(RenderLayerParent<S, M> renderer, String animal) {
		super(renderer);
		texture = PetCollar.id("textures/entity/collar/" + animal + ".png");
	}

	/**
	 * The collar layer for an animal's renderer, or null if it isn't one of the animals listed above. The renderer
	 * is an Object because its type parameters differ between Minecraft versions; the loaders just pass it on.
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static @Nullable RenderLayer<?, ?> create(EntityType<?> type, Object renderer) {
		String animal = TEXTURES.get(type);
		return animal != null && renderer instanceof LivingEntityRenderer living ? new CollarLayer(living, animal) : null;
	}

	/** Adds the collar to an animal's renderer, if it's one of the animals listed above. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void addTo(EntityType<?> type, Object renderer) {
		RenderLayer layer = create(type, renderer);

		if (layer != null) {
			((LivingEntityRenderer) renderer).addLayer(layer);
		}
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void render(PoseStack pose, MultiBufferSource buffers, int light, S state, float yRot, float xRot) {
		if (((CollaredRenderState) state).zacs_immortal_pet_collar$isCollared()) {
			// Layers are drawn in the order they were added, so this goes on top of vanilla's collar.
			coloredCutoutModelCopyLayerRender((EntityModel) getParentModel(), texture, pose, buffers, light, state, NO_TINT);
		}
	}
}
