package com.ntmcursed.contents.machines.reactors.pwr.container;

import com.hbm.items.ModItems;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.container_utility.LeafiaItemTransferable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import java.util.Objects;
import java.util.Set;

public class PWRTerminalContainer extends LeafiaItemTransferable {

	static class ResourceSlot extends Slot {
		private final int slotIdx;

		public ResourceSlot(IInventory inventory, int index, int xPosition, int yPosition) {
			super(inventory, index, xPosition, yPosition);
			this.slotIdx = index;
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return this.inventory.isItemValidForSlot(slotIdx, stack);
		}
	}

	static class RemoteSlot extends Slot {
		public final BlockPos localPos;
		private final int slotIdx;

		public RemoteSlot(IInventory inventory, int index, BlockPos pos) {
			super(inventory, index, 0, 0);
			this.localPos = pos;
			this.slotIdx = index;
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return this.inventory.isItemValidForSlot(slotIdx, stack);
		}
	}

	final IPWRTerminalCore core;
	final Object remoteToken;
	final TileEntity entity;
	final Set<BlockPos> fuels;
	int resourceSlots = 0;

	public PWRTerminalContainer(InventoryPlayer playerInventory, TileEntity terminal, IPWRTerminalCore core) {
		this.core = core;
		this.remoteToken = core.getRemoteToken();
		this.entity = core.getCompanion();
		this.fuels = core.getFuelPositions();

		// Player inventory slots (36)
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(playerInventory, j + i * 9 + 9, 53 + j * 18, 36 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(playerInventory, i, 53 + i * 18, 94));
		}

		// PWR resource slots
		IInventory resourceInv = core.getResourceInventory();
		this.addSlotToContainer(new ResourceSlot(resourceInv, resourceSlots++, 5, 43));
		this.addSlotToContainer(new ResourceSlot(resourceInv, resourceSlots++, -22, 79));
		this.addSlotToContainer(new ResourceSlot(resourceInv, resourceSlots++, -22, 97));

		int slotsAdded = 0;
		for (BlockPos fuel : fuels) {
			IInventory elementInv = core.getElementInventory(fuel);
			if (elementInv != null && elementInv.getSizeInventory() > 0) {
				BlockPos localPos = core.terminalToLocal(terminal, fuel);
				this.addSlotToContainer(new RemoteSlot(elementInv, 0, localPos));
				slotsAdded++;
			}
		}

		World world = terminal.getWorldObj();
		EntityPlayer player = playerInventory.player;
		if (world != null && player != null && player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.wand_d) {
			player.addChatMessage(new ChatComponentText((world.isRemote ? "REMOTE: " : "SERVER: ") + "Elements " + fuels.size() + ", added slots " + slotsAdded));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		LeafiaItemTransfer transfer = new LeafiaItemTransfer(this.inventorySlots.size())._selected(index);
		if (this.inventorySlots.size() > 9 * 4 + resourceSlots) {
			transfer.__forSlots(0, 9 * 4 - 1)
					.__tryMoveToSlot(9 * 4 + resourceSlots, this.inventorySlots.size() - 1, false);
		}
		return transfer
				.__forSlots(9 * 4, this.inventorySlots.size() - 1)
				.__tryMoveToSlot(0, 9 * 4 - 1, true)
				.__getReturn();
	}

	@Override
	public boolean canInteractWith(EntityPlayer playerIn) {
		return Objects.equals(core.getRemoteToken(), remoteToken) && core.isCoreValidFor(entity);
	}
}
