package com.zacmods.immortalpetcollar.fabric;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

/** Puts the collar in the creative menu. Fabric API for 1.21.x calls this ItemGroupEvents (renamed in 26.1). */
final class CreativeTab {
	private CreativeTab() {
	}

	static void addToToolsTab(Item item) {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(item));
	}
}
