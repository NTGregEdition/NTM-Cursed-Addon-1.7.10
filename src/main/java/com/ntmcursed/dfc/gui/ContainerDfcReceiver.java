// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import com.hbm.tileentity.machine.TileEntityCoreReceiver;

import net.minecraft.entity.player.InventoryPlayer;

/** The absorber has no slots; its wider panel pushes the player inventory 14 right and 2 down. */
public class ContainerDfcReceiver extends ContainerDfcBase {

	public ContainerDfcReceiver(InventoryPlayer inventory, TileEntityCoreReceiver receiver) {
		super(receiver);
		addPlayerInventory(inventory, 22, 86);
	}
}
