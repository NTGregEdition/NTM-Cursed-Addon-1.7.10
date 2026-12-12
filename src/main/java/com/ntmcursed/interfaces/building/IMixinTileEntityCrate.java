package com.ntmcursed.interfaces.building;

import com.hbm.util.Tuple.Pair;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;

public interface IMixinTileEntityCrate extends LeafiaPacketReceiver {
	IInventory leafia$getIconHandler();

	String[] leafia$verticalLabels();

	String leafia$upperLabel();

	String leafia$middleLabel();

	String leafia$lowerLabel();

	Pair<Item, Integer> leafia$icon();

	void leafia$setIcon(Item item, int meta);

	void leafia$setUpperLabel(String label);

	void leafia$setMiddleLabel(String label);

	void leafia$setLowerLabel(String label);

	LeafiaPacket generateSyncPacket();

	@Override
	default String getPacketIdentifier() {
		return "CRATE";
	}

	@Override
	default double affectionRange() {
		return 64.0D;
	}
}
