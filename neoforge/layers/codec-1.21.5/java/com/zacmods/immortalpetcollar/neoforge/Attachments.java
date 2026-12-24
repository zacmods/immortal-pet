package com.zacmods.immortalpetcollar.neoforge;

import com.mojang.serialization.Codec;

import net.minecraft.network.codec.ByteBufCodecs;

import net.neoforged.neoforge.attachment.AttachmentType;

/**
 * The collar's data attachment: present on every pet that wears the collar, saved with the pet and sent to
 * players' games. This copy is for NeoForge on Minecraft 1.21.5 and older, which saves it with a plain Codec.
 */
final class Attachments {
	private Attachments() {
	}

	static AttachmentType<Boolean> collared() {
		return AttachmentType.builder(() -> Boolean.TRUE).serialize(Codec.BOOL).sync(ByteBufCodecs.BOOL).build();
	}
}
