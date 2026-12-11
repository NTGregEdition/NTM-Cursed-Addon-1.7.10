// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import com.hbm.inventory.SlotCraftingOutput;
import com.hbm.tileentity.machine.TileEntityCoreInjector;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

/** Injector container: fuel in and empty container out on each side, laid out for Leafia's panel. */
public class ContainerDfcInjector extends ContainerDfcBase {

	public ContainerDfcInjector(InventoryPlayer inventory, TileEntityCoreInjector injector) {
		super(injector);
		addSlotToContainer(new Slot(injector, 0, 15, 16));
		addSlotToContainer(new SlotCraftingOutput(inventory.player, injector, 1, 15, 52));
		addSlotToContainer(new Slot(injector, 2, 146, 17));
		addSlotToContainer(new SlotCraftingOutput(inventory.player, injector, 3, 146, 53));
		addPlayerInventory(inventory, 8, 84);
	}
}
