package com.zacmods.immortalpetcollar.fabric;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

/** Puts the collar in the creative menu. Fabric API 26.x calls this CreativeModeTabEvents. */
final class CreativeTab {
	private CreativeTab() {
	}

	static void addToToolsTab(Item item) {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(item));
	}
}
