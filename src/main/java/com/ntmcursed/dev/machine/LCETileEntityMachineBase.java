package com.ntmcursed.dev.machine;

import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.item.ItemStack;

public abstract class LCETileEntityMachineBase extends TileEntityMachineBase {
	public LCETileEntityMachineBase(int scount) {
		super(scount);
	}

	public void slotContentsChanged(int slot, ItemStack newStack) {}

	@Override
	public void setInventorySlotContents(int i, ItemStack itemStack) {
		super.setInventorySlotContents(i, itemStack);
		slotContentsChanged(i, slots[i]);
	}

	@Override
	public ItemStack decrStackSize(int i, int amount) {
		ItemStack res = super.decrStackSize(i, amount);
		slotContentsChanged(i, slots[i]);
		return res;
	}

	public boolean isItemValidForSlotHopper(int i, ItemStack stack) {
		return isItemValidForSlot(i, stack);
	}

	public boolean canInsertItemHopper(int slot, ItemStack itemStack, int side) {
		return isItemValidForSlotHopper(slot, itemStack) && canInsertItem(slot, itemStack, side);
	}

	public boolean canExtractItemHopper(int slot, ItemStack itemStack, int side) {
		return canExtractItem(slot, itemStack, side);
	}
}
