// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

/** Core container: the three core slots stacked in the middle of the taller panel. */
public class ContainerDfcCore extends ContainerDfcBase {

	private static final int CORE_SLOT = 1;
	private static final int[] SLOTS = {80, 7, 80, 39, 80, 71};

	public ContainerDfcCore(InventoryPlayer inventory, TileEntityCore core) {

		super(core);

		for(int i = 0; i < SLOTS.length; i += 2) {
			int index = i / 2;
			addSlotToContainer(new Slot(core, index, SLOTS[i], SLOTS[i + 1]) {

				// Pulling the core out of a burning DFC used to freeze its simulation
				@Override
				public boolean canTakeStack(EntityPlayer player) {
					return index != CORE_SLOT || ((IDfcCore) core).dfcState().temperature < DfcCoreState.IGNITION_TEMPERATURE;
				}
			});
		}

		addPlayerInventory(inventory, 8, 122);
	}
}
