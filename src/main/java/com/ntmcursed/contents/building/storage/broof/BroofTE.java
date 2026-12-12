package com.ntmcursed.contents.building.storage.broof;

import com.hbm.tileentity.IGUIProvider;
import com.ntmcursed.contents.building.storage.broof.container.BroofContainer;
import com.ntmcursed.contents.building.storage.broof.container.BroofGUI;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class BroofTE extends TileEntity implements ISidedInventory, IGUIProvider {

	private final ItemStack[] slots = new ItemStack[54];
	private int[] accessibleSlots;

	@Override
	public boolean canUpdate() {
		return false;
	}

	@Override
	public int getSizeInventory() {
		return slots.length;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return (slot >= 0 && slot < slots.length) ? slots[slot] : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int count) {
		if (slot < 0 || slot >= slots.length || slots[slot] == null) return null;
		ItemStack result;
		if (slots[slot].stackSize <= count) {
			result = slots[slot];
			slots[slot] = null;
		} else {
			result = slots[slot].splitStack(count);
			if (slots[slot].stackSize == 0) {
				slots[slot] = null;
			}
		}
		markDirty();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		if (slot >= 0 && slot < slots.length && slots[slot] != null) {
			ItemStack stack = slots[slot];
			slots[slot] = null;
			return stack;
		}
		return null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot >= 0 && slot < slots.length) {
			slots[slot] = stack;
			if (stack != null && stack.stackSize > getInventoryStackLimit()) {
				stack.stackSize = getInventoryStackLimit();
			}
			markDirty();
		}
	}

	@Override
	public String getInventoryName() {
		return "container.broof";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return 64;
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return worldObj != null && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
				&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
	}

	@Override public void openInventory() { }
	@Override public void closeInventory() { }
	@Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return true; }

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		if (accessibleSlots == null) {
			accessibleSlots = new int[54];
			for (int i = 0; i < 54; i++) accessibleSlots[i] = i;
		}
		return accessibleSlots;
	}

	@Override public boolean canInsertItem(int slot, ItemStack stack, int side) { return true; }
	@Override public boolean canExtractItem(int slot, ItemStack stack, int side) { return true; }

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		for (int i = 0; i < slots.length; i++) slots[i] = null;
		if (compound.hasKey("items")) {
			NBTTagList list = compound.getTagList("items", 10);
			for (int i = 0; i < list.tagCount(); i++) {
				NBTTagCompound tag = list.getCompoundTagAt(i);
				int slot = tag.getByte("slot") & 0xFF;
				if (slot < slots.length) {
					slots[slot] = ItemStack.loadItemStackFromNBT(tag);
				}
			}
		} else if (compound.hasKey("inventory")) {
			NBTTagCompound inv = compound.getCompoundTag("inventory");
			NBTTagList list = inv.getTagList("Items", 10);
			for (int i = 0; i < list.tagCount(); i++) {
				NBTTagCompound tag = list.getCompoundTagAt(i);
				int slot = tag.getInteger("Slot");
				if (slot >= 0 && slot < slots.length) {
					slots[slot] = ItemStack.loadItemStackFromNBT(tag);
				}
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < slots.length; i++) {
			if (slots[i] != null) {
				NBTTagCompound tag = new NBTTagCompound();
				tag.setByte("slot", (byte) i);
				slots[i].writeToNBT(tag);
				list.appendTag(tag);
			}
		}
		compound.setTag("items", list);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 2, yCoord + 2, zCoord + 2);
	}

	@Override
	public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
		return new BroofContainer(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
		return new BroofGUI(player.inventory, this);
	}
}
