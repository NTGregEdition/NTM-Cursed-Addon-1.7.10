package com.ntmcursed.controlpanel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ContainerControlEdit extends Container {

	public TileEntityControlPanel control;
	public SlotDisableable input;
	public List<SlotDisableable> invSlots = new ArrayList<SlotDisableable>();

	public ContainerControlEdit(InventoryPlayer invPlayer, TileEntityControlPanel te) {
		this.control = te;
		this.input = (SlotDisableable) this.addSlotToContainer(new SlotDisableable(te, 0, 8, 13));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.invSlots.add((SlotDisableable) this.addSlotToContainer(new SlotDisableable(invPlayer, j + i * 9 + 9, 73 + j * 18, 162 + i * 18)));
			}
		}

		for (int i = 0; i < 9; i++) {
			this.invSlots.add((SlotDisableable) this.addSlotToContainer(new SlotDisableable(invPlayer, i, 73 + i * 18, 220)));
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer playerIn) {
		return control != null && control.isUseableByPlayer(playerIn);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
		ItemStack copy = null;
		Slot slot = (Slot) this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			copy = stack.copy();

			if (index == 0) {
				if (!this.mergeItemStack(stack, 1, this.inventorySlots.size(), true)) {
					return null;
				}
			} else if (!this.mergeItemStack(stack, 0, 1, false)) {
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
	public void onContainerClosed(EntityPlayer playerIn) {
		if (control != null) {
			for (int i = 0; i < control.getSizeInventory(); i++) {
				ItemStack stack = control.getStackInSlotOnClosing(i);
				if (stack != null) {
					if (!playerIn.inventory.addItemStackToInventory(stack)) {
						playerIn.dropPlayerItemWithRandomChoice(stack, false);
					}
				}
			}
		}
		super.onContainerClosed(playerIn);
	}

	public void setSlotsEnabled(boolean enabled) {
		if (input != null) {
			input.setEnabled(enabled);
		}
		for (SlotDisableable slot : invSlots) {
			slot.setEnabled(enabled);
		}
	}

	public static class SlotDisableable extends Slot {
		private final int origX;
		private final int origY;
		public boolean isEnabled = false;

		public SlotDisableable(IInventory inventoryIn, int index, int xPosition, int yPosition) {
			super(inventoryIn, index, xPosition, yPosition);
			this.origX = xPosition;
			this.origY = yPosition;
			setEnabled(false);
		}

		public void setEnabled(boolean enabled) {
			this.isEnabled = enabled;
			this.xDisplayPosition = enabled ? origX : -10000;
			this.yDisplayPosition = enabled ? origY : -10000;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public boolean func_111238_b() {
			return isEnabled;
		}
	}
}
