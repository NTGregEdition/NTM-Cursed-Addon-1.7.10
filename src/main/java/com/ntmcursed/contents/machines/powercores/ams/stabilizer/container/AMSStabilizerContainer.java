package com.ntmcursed.contents.machines.powercores.ams.stabilizer.container;

import com.ntmcursed.contents.machines.powercores.ams.stabilizer.AMSStabilizerTE;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Server/client inventory container for {@link AMSStabilizerTE}. */
public class AMSStabilizerContainer extends Container {

	private final AMSStabilizerTE amsLimiter;

	private int heat;
	private int warning;
	private int mode;

	public AMSStabilizerContainer(InventoryPlayer invPlayer, AMSStabilizerTE tedf) {
		amsLimiter = tedf;

		// Fluid In / Out
		this.addSlotToContainer(new Slot(tedf, 0, 44, 17));
		this.addSlotToContainer(new Slot(tedf, 1, 44, 53));
		// Focus
		this.addSlotToContainer(new Slot(tedf, 2, 80, 53));
		// Battery
		this.addSlotToContainer(new Slot(tedf, 3, 116, 53));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}

		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack copy = null;
		Slot slot = (Slot) this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			copy = stack.copy();

			if (index <= 3) {
				if (!this.mergeItemStack(stack, 4, this.inventorySlots.size(), true)) {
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
		return amsLimiter.isUseableByPlayer(player);
	}

	@Override
	public void addCraftingToCrafters(ICrafting crafter) {
		super.addCraftingToCrafters(crafter);
		crafter.sendProgressBarUpdate(this, 0, this.amsLimiter.heat);
		crafter.sendProgressBarUpdate(this, 2, this.amsLimiter.warning);
		crafter.sendProgressBarUpdate(this, 3, this.amsLimiter.mode);
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();

		for (int i = 0; i < this.crafters.size(); i++) {
			ICrafting crafter = (ICrafting) this.crafters.get(i);

			if (this.heat != this.amsLimiter.heat) {
				crafter.sendProgressBarUpdate(this, 0, this.amsLimiter.heat);
			}
			if (this.warning != this.amsLimiter.warning) {
				crafter.sendProgressBarUpdate(this, 2, this.amsLimiter.warning);
			}
			if (this.mode != this.amsLimiter.mode) {
				crafter.sendProgressBarUpdate(this, 3, this.amsLimiter.mode);
			}
		}

		this.heat = this.amsLimiter.heat;
		this.warning = this.amsLimiter.warning;
		this.mode = this.amsLimiter.mode;
	}

	@Override
	public void updateProgressBar(int i, int j) {
		if (i == 0) {
			amsLimiter.heat = j;
		}
		if (i == 2) {
			amsLimiter.warning = j;
		}
		if (i == 3) {
			amsLimiter.mode = j;
		}
	}
}
