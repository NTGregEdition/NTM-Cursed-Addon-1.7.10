package com.ntmcursed.contents.machines.heat.hpboiler.container;

import com.hbm.inventory.SlotTakeOnly;
import com.ntmcursed.contents.machines.heat.hpboiler.HPBoilerTE;
import com.ntmcursed.dev.container_utility.LeafiaItemTransferable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class HPBoilerContainer extends LeafiaItemTransferable {
	private final HPBoilerTE entity;

	public HPBoilerContainer(InventoryPlayer invPlayer, HPBoilerTE entity) {
		this.entity = entity;
		this.addSlotToContainer(new Slot(entity, 0, 26, 17));
		this.addSlotToContainer(new SlotTakeOnly(entity, 1, 26, 53));
		this.addSlotToContainer(new Slot(entity, 2, 134, 17));
		this.addSlotToContainer(new SlotTakeOnly(entity, 3, 134, 53));
		this.addSlotToContainer(new Slot(entity, 4, 71, 53));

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
		LeafiaItemTransfer transfer = new LeafiaItemTransfer(5)._selected(clickIndex);
		return transfer.__forSlots(0, 9999)
			.__tryMoveToInventory(true)
			.__forInventory()
			.__tryMoveToSlot(0, transfer.__maxIndex, false)
			.__getReturn();
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return entity.isUseableByPlayer(player);
	}
}
