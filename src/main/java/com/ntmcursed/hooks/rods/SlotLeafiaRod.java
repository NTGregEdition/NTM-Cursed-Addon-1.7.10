package com.ntmcursed.hooks.rods;

import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * GUI slot accepting only {@link LeafiaRodItem} stacks.
 */
public class SlotLeafiaRod extends Slot {

	public SlotLeafiaRod(IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
		super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
	}

	@Override
	public boolean isItemValid(ItemStack stack) {
		return stack != null && stack.getItem() instanceof LeafiaRodItem;
	}
}
