package com.zacmods.immortalpetcollar.neoforge;

import com.mojang.serialization.Codec;

import net.minecraft.network.codec.ByteBufCodecs;

import net.neoforged.neoforge.attachment.AttachmentType;

/**
 * The collar's data attachment: present on every pet that wears the collar, saved with the pet and sent to
 * players' games. NeoForge for Minecraft 1.21.5 and older saves it with a plain Codec (layers/codec-1.21.5).
 */
final class Attachments {
	private Attachments() {
	}

	static AttachmentType<Boolean> collared() {
		return AttachmentType.builder(() -> Boolean.TRUE).serialize(Codec.BOOL.fieldOf("collared")).sync(ByteBufCodecs.BOOL).build();
	}
}
