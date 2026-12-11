package com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container;

import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE;
import com.ntmcursed.dev.container_utility.LeafiaItemTransferable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class RegexFilterContainer extends LeafiaItemTransferable {
	private final RegexFilterTE entity;

	public RegexFilterContainer(InventoryPlayer invPlayer, final RegexFilterTE entity) {
		this.entity = entity;
		if (invPlayer.player != null && entity.getWorldObj() != null && !entity.getWorldObj().isRemote) {
			entity.generateSyncPacket().__sendToClient(invPlayer.player);
		}
		this.addSlotToContainer(new Slot(entity, 0, 8, 35) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return entity.isItemValidForSlot(0, stack);
			}
		});

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 103 + i * 18));
			}
		}

		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 161));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int clickIndex) {
		LeafiaItemTransfer transfer = new LeafiaItemTransfer(1)._selected(clickIndex);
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
			EntityPlayer player = (EntityPlayer) crafter;
			entity.listeners.add(player);
			entity.generateSyncPacket().__sendToClient(player);
		}
	}

	@Override
	public void onContainerClosed(EntityPlayer playerIn) {
		entity.listeners.remove(playerIn);
		entity.gui = null;
		super.onContainerClosed(playerIn);
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return entity.isUseableByPlayer(player);
	}
}
