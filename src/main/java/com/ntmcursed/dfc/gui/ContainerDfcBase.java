package com.ntmcursed.dfc.gui;

import com.hbm.tileentity.TileEntityMachineBase;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Shared part of the DFC containers: the machine's own slots come first, the player inventory is added after them. */
public abstract class ContainerDfcBase extends Container {

	private final TileEntityMachineBase machine;

	protected ContainerDfcBase(TileEntityMachineBase machine) {
		this.machine = machine;
	}

	/** Adds the 27 inventory slots at the given corner and the hotbar 58 below it. */
	protected final void addPlayerInventory(InventoryPlayer inventory, int left, int top) {

		for(int row = 0; row < 3; row++) {
			for(int column = 0; column < 9; column++) {
				addSlotToContainer(new Slot(inventory, column + row * 9 + 9, left + column * 18, top + row * 18));
			}
		}

		for(int column = 0; column < 9; column++) {
			addSlotToContainer(new Slot(inventory, column, left + column * 18, top + 58));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return machine.isUseableByPlayer(player);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {

		ItemStack result = null;
		Slot slot = (Slot) inventorySlots.get(index);

		if(slot != null && slot.getHasStack()) {

			ItemStack stack = slot.getStack();
			result = stack.copy();
			int machineSlots = machine.getSizeInventory();

			if(index < machineSlots) {
				if(!mergeItemStack(stack, machineSlots, inventorySlots.size(), true)) return null;
			} else if(!mergeItemStack(stack, 0, machineSlots, false)) {
				return null;
			}

			if(stack.stackSize == 0) slot.putStack(null);
			else slot.onSlotChanged();
		}

		return result;
	}
}
