package com.ntmcursed.contents.machines.reactors.zirnox;

import com.hbm.inventory.SlotTakeOnly;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.ntmcursed.dev.container_utility.LeafiaItemTransferable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ZirnoxContainer extends LeafiaItemTransferable {

	private final TileEntityReactorZirnox entity;

	public ZirnoxContainer(InventoryPlayer invPlayer, TileEntityReactorZirnox entity) {
		this.entity = entity;
		// Fuel slots
		for (int i = 0; i < 24; i++) {
			int xoffset = i % 7 * 2;
			int yoffset = i / 7 * 2;
			if (i % 7 >= 3) {
				xoffset -= 7;
				yoffset++;
			}
			this.addSlotToContainer(new Slot(entity, i, 67 + xoffset * 16, 20 + yoffset * 16));
		}
		// Coolant I/O
		this.addSlotToContainer(new Slot(entity, 24, 6, 81));
		this.addSlotToContainer(new SlotTakeOnly(entity, 25, 6, 99));
		// Feedwater I/O
		this.addSlotToContainer(new Slot(entity, 26, 193, 81));
		this.addSlotToContainer(new SlotTakeOnly(entity, 27, 193, 99));

		// Player slots
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 27 + j * 18, 161 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 27 + i * 18, 219));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int clickIndex) {
		LeafiaItemTransfer transfer = new LeafiaItemTransfer(28)._selected(clickIndex);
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
