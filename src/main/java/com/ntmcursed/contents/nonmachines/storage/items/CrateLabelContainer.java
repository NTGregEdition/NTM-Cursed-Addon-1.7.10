package com.ntmcursed.contents.nonmachines.storage.items;

import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class CrateLabelContainer extends Container {

	private final TileEntityCrateBase te;

	public CrateLabelContainer(InventoryPlayer invPlayer, TileEntityCrateBase te) {
		this.te = te;
		IInventory iconInv = ((IMixinTileEntityCrate) te).leafia$getIconHandler();
		this.addSlotToContainer(new SlotPhantomIcon(iconInv, 0, 62, 35));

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
	public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
		if (slotId == 0) {
			IMixinTileEntityCrate mixin = (IMixinTileEntityCrate) te;
			ItemStack held = player.inventory.getItemStack();
			if (held != null) {
				mixin.leafia$setIcon(held.getItem(), held.getItemDamage());
			} else {
				mixin.leafia$setIcon(null, -1);
			}
			te.markDirty();
			if (te.getWorldObj() != null && !te.getWorldObj().isRemote) {
				mixin.generateSyncPacket().__sendToAffectedClients();
			}
			return null;
		}
		return super.slotClick(slotId, clickedButton, mode, player);
	}

	@Override
	public boolean canInteractWith(EntityPlayer playerIn) {
		return te != null && !te.isInvalid() && te.canAccess(playerIn);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
		return null;
	}

	private static final class SlotPhantomIcon extends Slot {
		private SlotPhantomIcon(IInventory inv, int index, int x, int y) {
			super(inv, index, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}

		@Override
		public boolean canTakeStack(EntityPlayer player) {
			return false;
		}
	}
}
