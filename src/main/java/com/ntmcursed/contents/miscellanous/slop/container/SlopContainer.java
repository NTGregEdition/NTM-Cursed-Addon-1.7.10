package com.ntmcursed.contents.miscellanous.slop.container;

import com.ntmcursed.contents.miscellanous.slop.SlopTE;
import com.ntmcursed.dev.container_utility.LeafiaItemTransferable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlopContainer extends LeafiaItemTransferable {
	private final SlopTE entity;

	public SlopContainer(InventoryPlayer invPlayer, SlopTE entity) {
		this.entity = entity;
		this.addSlotToContainer(new Slot(entity, 0, 8, 35 - 18));
		this.addSlotToContainer(new Slot(entity, 1, 80, 53));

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
	public ItemStack transferStackInSlot(EntityPlayer player, int clickIndex) {
		LeafiaItemTransfer transfer = new LeafiaItemTransfer(2)._selected(clickIndex);
		return transfer.__forSlots(0, 9999)
			.__tryMoveToInventory(true)
			.__forInventory()
			.__tryMoveToSlot(0, transfer.__maxIndex, false)
			.__getReturn();
	}

	@Override
	public void addCraftingToCrafters(ICrafting crafter) {
		super.addCraftingToCrafters(crafter);
		if (crafter instanceof EntityPlayer && entity.getWorldObj() != null && !entity.getWorldObj().isRemote) {
			entity.listeners.add((EntityPlayer) crafter);
		}
	}

	@Override
	public void onContainerClosed(EntityPlayer playerIn) {
		entity.listeners.remove(playerIn);
		super.onContainerClosed(playerIn);
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return entity.isUseableByPlayer(player);
	}
}
