package com.zacmods.immortalpetcollar.neoforge;

import com.mojang.serialization.Codec;

import net.neoforged.neoforge.attachment.AttachmentType;

/**
 * The collar's data attachment: present on every pet that wears the collar and saved with the pet. This copy is
 * for NeoForge versions that can't sync attachments themselves, so CollarSync (in this layer) sends it instead.
 */
final class Attachments {
	private Attachments() {
	}

	static AttachmentType<Boolean> collared() {
		return AttachmentType.builder(() -> Boolean.TRUE).serialize(Codec.BOOL).build();
	}
}
