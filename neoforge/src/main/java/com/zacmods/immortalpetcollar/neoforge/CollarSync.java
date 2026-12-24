package com.zacmods.immortalpetcollar.neoforge;

import net.minecraft.world.entity.Entity;

import net.neoforged.bus.api.IEventBus;

/**
 * Tells players' games which pets wear the collar. NeoForge does this itself for this version (the attachment
 * is synced), so there's nothing to do. Versions whose NeoForge can't sync attachments use layers/manual-sync.
 */
public final class CollarSync {
	private CollarSync() {
	}

	static void register(IEventBus modBus) {
	}

	/** Called after the collar goes on or comes off. */
	public static void changed(Entity pet, boolean collared) {
	}
}
