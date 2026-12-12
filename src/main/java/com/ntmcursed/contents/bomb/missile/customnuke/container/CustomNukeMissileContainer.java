package com.ntmcursed.contents.bomb.missile.customnuke.container;

import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem.CustomNukeMissileInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Container for configuring a {@link CustomNukeMissileItem} payload.
 */
public class CustomNukeMissileContainer extends Container {
	private final CustomNukeMissileInventory nukeBoy;

	public CustomNukeMissileContainer(InventoryPlayer invPlayer, CustomNukeMissileInventory tedf) {
		this.nukeBoy = tedf;

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlotToContainer(new Slot(tedf, col + row * 9, 8 + col * 18, 18 + row * 18));
			}
		}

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
	public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
		if (mode == 2 && clickedButton == player.inventory.currentItem) {
			return null;
		}
		int heldSlot = 27 + 27 + player.inventory.currentItem;
		if (slotId == heldSlot) {
			return null;
		}
		return super.slotClick(slotId, clickedButton, mode, player);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack original = null;
		Slot slot = (Slot) this.inventorySlots.get(index);
		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			if (stack == nukeBoy.box) {
				return null;
			}
			original = stack.copy();
			if (index <= 26) {
				if (!this.mergeItemStack(stack, 27, this.inventorySlots.size(), true)) {
					return null;
				}
			} else if (!this.mergeItemStack(stack, 0, 27, false)) {
				return null;
			}
			if (stack.stackSize <= 0) {
				slot.putStack(null);
			} else {
				slot.onSlotChanged();
			}
		}
		return original;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		ItemStack held = player != null ? player.getHeldItem() : null;
		return held != null && held.getItem() instanceof CustomNukeMissileItem;
	}

	@Override
	public void onContainerClosed(EntityPlayer player) {
		super.onContainerClosed(player);
		nukeBoy.closeInventory();
	}
}
