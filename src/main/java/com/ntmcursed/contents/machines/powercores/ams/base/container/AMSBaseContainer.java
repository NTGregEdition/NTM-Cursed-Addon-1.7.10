package com.ntmcursed.contents.machines.powercores.ams.base.container;

import com.ntmcursed.contents.machines.powercores.ams.base.AMSBaseTE;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Server/client inventory container for {@link AMSBaseTE}. */
public class AMSBaseContainer extends Container {

	private final AMSBaseTE amsBase;

	private int heat;
	private int warning;
	private int mode;

	public AMSBaseContainer(InventoryPlayer invPlayer, AMSBaseTE tedf) {
		amsBase = tedf;

		// Cool 1 In/Out
		this.addSlotToContainer(new Slot(tedf, 0, 8, 18));
		this.addSlotToContainer(new Slot(tedf, 1, 8, 54));
		// Cool 2 In/Out
		this.addSlotToContainer(new Slot(tedf, 2, 152, 18));
		this.addSlotToContainer(new Slot(tedf, 3, 152, 54));
		// Fuel 1 In/Out
		this.addSlotToContainer(new Slot(tedf, 4, 8, 72));
		this.addSlotToContainer(new Slot(tedf, 5, 8, 108));
		// Fuel 2 In/Out
		this.addSlotToContainer(new Slot(tedf, 6, 152, 72));
		this.addSlotToContainer(new Slot(tedf, 7, 152, 108));
		// Moderator / Catalysts
		this.addSlotToContainer(new Slot(tedf, 8, 80, 45));
		this.addSlotToContainer(new Slot(tedf, 9, 62, 63));
		this.addSlotToContainer(new Slot(tedf, 10, 98, 63));
		this.addSlotToContainer(new Slot(tedf, 11, 80, 81));
		// Core
		this.addSlotToContainer(new Slot(tedf, 12, 80, 63));
		// Sat Chips
		this.addSlotToContainer(new Slot(tedf, 13, 62, 108));
		this.addSlotToContainer(new Slot(tedf, 14, 62 + 18, 108));
		this.addSlotToContainer(new Slot(tedf, 15, 62 + 36, 108));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18 + 56));
			}
		}

		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142 + 56));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack copy = null;
		Slot slot = (Slot) this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			copy = stack.copy();

			if (index <= 15) {
				if (!this.mergeItemStack(stack, 16, this.inventorySlots.size(), true)) {
					return null;
				}
			} else {
				return null;
			}

			if (stack.stackSize <= 0) {
				slot.putStack(null);
			} else {
				slot.onSlotChanged();
			}
		}

		return copy;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return amsBase.isUseableByPlayer(player);
	}

	@Override
	public void addCraftingToCrafters(ICrafting crafter) {
		super.addCraftingToCrafters(crafter);
		crafter.sendProgressBarUpdate(this, 0, this.amsBase.heat);
		crafter.sendProgressBarUpdate(this, 2, this.amsBase.warning);
		crafter.sendProgressBarUpdate(this, 4, this.amsBase.mode);
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();

		for (int i = 0; i < this.crafters.size(); i++) {
			ICrafting crafter = (ICrafting) this.crafters.get(i);

			if (this.heat != this.amsBase.heat) {
				crafter.sendProgressBarUpdate(this, 0, this.amsBase.heat);
			}
			if (this.warning != this.amsBase.warning) {
				crafter.sendProgressBarUpdate(this, 2, this.amsBase.warning);
			}
			if (this.mode != this.amsBase.mode) {
				crafter.sendProgressBarUpdate(this, 4, this.amsBase.mode);
			}
		}

		this.heat = this.amsBase.heat;
		this.warning = this.amsBase.warning;
		this.mode = this.amsBase.mode;
	}

	@Override
	public void updateProgressBar(int i, int j) {
		if (i == 0) {
			amsBase.heat = j;
		}
		if (i == 1) {
			amsBase.efficiency = j;
		}
		if (i == 2) {
			amsBase.warning = j;
		}
		if (i == 3) {
			amsBase.field = j;
		}
		if (i == 4) {
			amsBase.mode = j;
		}
	}
}
