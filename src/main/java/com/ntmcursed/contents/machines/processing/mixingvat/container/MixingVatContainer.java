package com.ntmcursed.contents.machines.processing.mixingvat.container;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.inventory.SlotTakeOnly;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatTE;
import com.ntmcursed.dev.container_utility.LeafiaItemTransferable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Container for {@link MixingVatTE} exposing battery, upgrade, fluid filter, and fuel mixing slots. */
public class MixingVatContainer extends LeafiaItemTransferable {

	private final MixingVatTE vat;

	public MixingVatContainer(InventoryPlayer invPlayer, MixingVatTE vat) {
		this.vat = vat;

		// Battery (index 0)
		this.addSlotToContainer(new Slot(vat, 0, 186, 55));

		// Upgrades (indices 1..2)
		this.addSlotToContainer(new Slot(vat, 1, 186, 86));
		this.addSlotToContainer(new Slot(vat, 2, 186, 104));

		if (vat.nuclearMode) {
			// Fluid IO (indices 3..4)
			this.addSlotToContainer(new Slot(vat, 13, 44, 17));
			this.addSlotToContainer(new SlotTakeOnly(vat, 14, 44, 53));
			// Fuel mixing grid (indices 5..10)
			for (int x = 0; x <= 2; x++) {
				for (int y = 0; y <= 1; y++) {
					this.addSlotToContainer(new Slot(vat, 15 + x + y * 3, 71 + x * 18, 17 + y * 18));
				}
			}
			// Fluid identifier filter (indices 11..12)
			this.addSlotToContainer(new Slot(vat, 21, 7, 17));
			this.addSlotToContainer(new SlotTakeOnly(vat, 22, 7, 53));
		}

		// Player inventory
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 121 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 179));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int clickIndex) {
		int machineSlotCount = vat.nuclearMode ? 13 : 3;
		LeafiaItemTransfer transfer = new LeafiaItemTransfer(machineSlotCount)._selected(clickIndex);

		transfer.__forSlots(0, machineSlotCount - 1)
				.__tryMoveToInventory(true);

		if (clickIndex >= machineSlotCount) {
			Slot clicked = (Slot) inventorySlots.get(clickIndex);
			ItemStack stack = clicked != null ? clicked.getStack() : null;
			if (stack != null) {
				transfer.__forInventory();
				if (stack.getItem() instanceof IBatteryItem || stack.getItem() == ModItems.battery_creative) {
					transfer.__tryMoveToSlot(0, 0, false);
				} else if (stack.getItem() instanceof ItemMachineUpgrade) {
					transfer.__tryMoveToSlot(1, 2, false);
				} else if (vat.nuclearMode) {
					if (stack.getItem() instanceof IItemFluidIdentifier) {
						transfer.__tryMoveToSlot(11, 11, false);
					} else if (vat.isFuelItem(stack)) {
						transfer.__tryMoveToSlot(5, 10, false);
					} else {
						transfer.__tryMoveToSlot(3, 3, false);
					}
				}
			}
		}

		return transfer.__getReturn();
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return vat.isUseableByPlayer(player);
	}
}
