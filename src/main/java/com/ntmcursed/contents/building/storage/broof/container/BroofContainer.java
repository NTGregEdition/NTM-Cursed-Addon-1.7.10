package com.ntmcursed.contents.building.storage.broof.container;

import com.hbm.inventory.container.ContainerBase;
import com.ntmcursed.contents.building.storage.broof.BroofTE;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class BroofContainer extends ContainerBase {

	private final BroofTE broof;

	public BroofContainer(InventoryPlayer invPlayer, BroofTE te) {
		super(invPlayer, te);
		this.broof = te;

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(te, j + i * 9, 8 + j * 18, 18 + i * 18));
			}
		}

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18 + (18 * 3) + 2));
			}
		}

		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142 + (18 * 3) + 2));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return broof != null && broof.isUseableByPlayer(player);
	}
}
