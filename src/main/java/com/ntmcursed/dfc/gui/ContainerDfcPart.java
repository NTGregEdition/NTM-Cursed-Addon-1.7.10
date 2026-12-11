package com.ntmcursed.dfc.gui;

import com.ntmcursed.dfc.tile.TileDfcBase;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

/** Container of the DFC parts added by this addon: the slots the tile lays out, then the player inventory. */
public class ContainerDfcPart extends ContainerDfcBase {

	public ContainerDfcPart(InventoryPlayer inventory, TileDfcBase tile) {

		super(tile);

		int[] layout = tile.slotLayout();
		for(int i = 0; i + 1 < layout.length; i += 2) {
			addSlotToContainer(new Slot(tile, i / 2, layout[i], layout[i + 1]));
		}

		addPlayerInventory(inventory, 8, tile.inventoryTop());
	}
}
