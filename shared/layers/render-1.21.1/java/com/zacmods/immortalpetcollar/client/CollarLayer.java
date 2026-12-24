package com.zacmods.immortalpetcollar.client;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import com.zacmods.immortalpetcollar.Mc;
import com.zacmods.immortalpetcollar.PetCollar;

/**
 * Draws the collar on the pet. Dogs and cats already have a dyed collar in vanilla, so theirs only gets a gold
 * trim next to it, whatever its color. Other animals get a small red leather collar with the same gold trim.
 * The pictures are in textures/entity/collar.
 *
 * This copy is for Minecraft 1.21 and 1.21.1, which draw straight from the animal (there are no render states
 * yet) and draw babies as a shrunken adult, so they wear the adult picture.
 */
public class CollarLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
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

	private CollarLayer(RenderLayerParent<T, M> renderer, String animal) {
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
	public void render(PoseStack pose, MultiBufferSource buffers, int light, T animal, float limbSwing, float limbSwingAmount,
			float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		if (PetCollar.isCollared(animal) && !animal.isInvisible()) {
			// The parent model is already posed for this frame. Layers are drawn in the order they were added,
			// so this goes on top of vanilla's collar.
			renderColoredCutoutModel(getParentModel(), texture, pose, buffers, light, animal, NO_TINT);
		}
	}
}
