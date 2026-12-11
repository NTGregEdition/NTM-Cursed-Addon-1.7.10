// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import com.hbm.tileentity.machine.TileEntityCoreStabilizer;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

/** Stabilizer container: the lens sits in the holder drawn on the panel, the inventory is four pixels lower than NTM's. */
public class ContainerDfcStabilizer extends ContainerDfcBase {

	public ContainerDfcStabilizer(InventoryPlayer inventory, TileEntityCoreStabilizer stabilizer) {
		super(stabilizer);
		addSlotToContainer(new Slot(stabilizer, 0, 47, 26));
		addPlayerInventory(inventory, 8, 88);
	}
}
