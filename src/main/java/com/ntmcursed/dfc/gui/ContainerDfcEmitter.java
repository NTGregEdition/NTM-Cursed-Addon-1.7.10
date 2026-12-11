// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import com.hbm.tileentity.machine.TileEntityCoreEmitter;

import net.minecraft.entity.player.InventoryPlayer;

/** Booster container: no slots of its own, and the inventory sits where the 1.12 panel draws it. */
public class ContainerDfcEmitter extends ContainerDfcBase {

	public ContainerDfcEmitter(InventoryPlayer inventory, TileEntityCoreEmitter emitter) {
		super(emitter);
		addPlayerInventory(inventory, 8, 88);
	}
}
