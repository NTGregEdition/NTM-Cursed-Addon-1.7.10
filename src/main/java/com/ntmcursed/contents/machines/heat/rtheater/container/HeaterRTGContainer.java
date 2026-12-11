package com.ntmcursed.contents.machines.heat.rtheater.container;

import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.heat.rtheater.HeaterRTGTE;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class HeaterRTGContainer extends Container {

	private final HeaterRTGTE heater;

	public HeaterRTGContainer(InventoryPlayer invPlayer, HeaterRTGTE tedf) {
		this.heater = tedf;

		this.addSlotToContainer(new Slot(tedf, 0, 26, 22));
		this.addSlotToContainer(new Slot(tedf, 1, 44, 22));
		this.addSlotToContainer(new Slot(tedf, 2, 62, 22));
		this.addSlotToContainer(new Slot(tedf, 3, 80, 22));
		this.addSlotToContainer(new Slot(tedf, 4, 98, 22));
		this.addSlotToContainer(new Slot(tedf, 5, 26, 40));
		this.addSlotToContainer(new Slot(tedf, 6, 44, 40));
		this.addSlotToContainer(new Slot(tedf, 7, 62, 40));
		this.addSlotToContainer(new Slot(tedf, 8, 80, 40));
		this.addSlotToContainer(new Slot(tedf, 9, 98, 40));
		this.addSlotToContainer(new Slot(tedf, 10, 26, 58));
		this.addSlotToContainer(new Slot(tedf, 11, 44, 58));
		this.addSlotToContainer(new Slot(tedf, 12, 62, 58));
		this.addSlotToContainer(new Slot(tedf, 13, 80, 58));
		this.addSlotToContainer(new Slot(tedf, 14, 98, 58));
		this.addSlotToContainer(new Slot(tedf, 15, 4, 40));

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 94 + i * 18));
			}
		}

		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 152));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack result = null;
		Slot slot = (Slot) this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack stack = slot.getStack();
			result = stack.copy();

			if (index < 16) {
				if (!this.mergeItemStack(stack, 16, this.inventorySlots.size(), true)) {
					return null;
				}
			} else if (stack.getItem() instanceof LeafiaRodItem) {
				if (!this.mergeItemStack(stack, 15, 16, false)) {
					return null;
				}
			} else if (!this.mergeItemStack(stack, 0, 15, false)) {
				return null;
			}

			if (stack.stackSize <= 0) {
				slot.putStack(null);
			} else {
				slot.onSlotChanged();
			}
		}

		return result;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return heater.isUseableByPlayer(player);
	}
}
