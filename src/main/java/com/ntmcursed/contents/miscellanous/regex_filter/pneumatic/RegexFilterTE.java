package com.ntmcursed.contents.miscellanous.regex_filter.pneumatic;

import com.hbm.tileentity.IGUIProvider;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container.IRegexFilterGUI;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container.RegexFilterContainer;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container.RegexFilterGUI;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dev.machine.LCETileEntityMachineBase;
import com.ntmcursed.llib.group.LeafiaSet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public class RegexFilterTE extends LCETileEntityMachineBase implements LeafiaPacketReceiver, IGUIProvider {
	public static class RegexFilter {
		public String regex = "";
		public FilterType type = FilterType.RESOURCE_ID;
		public boolean blacklist = false;

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof RegexFilter) {
				RegexFilter filter = (RegexFilter) obj;
				return filter.regex.equals(regex) && filter.type == type;
			}
			return super.equals(obj);
		}

		@Override
		public int hashCode() {
			int h = regex != null ? regex.hashCode() : 0;
			return 31 * h + (type != null ? type.ordinal() : 0);
		}
	}

	public enum FilterType {
		RESOURCE_ID,
		ORE_DICT,
		CREATIVE_TAB
	}

	public final LeafiaSet<RegexFilter> filters = new LeafiaSet<RegexFilter>();
	public IRegexFilterGUI gui;
	public final List<EntityPlayer> listeners = new ArrayList<EntityPlayer>();

	public RegexFilterTE() {
		super(1);
	}

	@Override
	public String getName() {
		return "tile.regex_filter.name";
	}

	public boolean isItemValid(ItemStack stack) {
		if (stack == null || stack.getItem() == null) {
			return false;
		}
		boolean valid = false;
		for (RegexFilter filter : filters) {
			switch (filter.type) {
				case ORE_DICT:
					for (int oreID : OreDictionary.getOreIDs(stack)) {
						String dict = OreDictionary.getOreName(oreID);
						if (LeafiaUtil.matchesRegex(dict, filter.regex)) {
							if (filter.blacklist) {
								return false;
							}
							valid = true;
						}
					}
					break;
				case RESOURCE_ID:
					String regName = Item.itemRegistry.getNameForObject(stack.getItem());
					if (regName != null && LeafiaUtil.matchesRegex(regName, filter.regex)) {
						if (filter.blacklist) {
							return false;
						}
						valid = true;
					}
					break;
				case CREATIVE_TAB:
					CreativeTabs tab = stack.getItem().getCreativeTab();
					if (tab != null && LeafiaUtil.matchesRegex(tab.getTabLabel(), filter.regex)) {
						if (filter.blacklist) {
							return false;
						}
						valid = true;
					}
					break;
			}
		}
		return valid;
	}

	public ForgeDirection getFacing() {
		int meta = getBlockMetadata() & 7;
		if (meta >= 0 && meta < 6) {
			return ForgeDirection.getOrientation(meta);
		}
		return ForgeDirection.DOWN;
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		return new int[]{0};
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return slot == 0 && stack != null && isItemValid(stack);
	}

	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side) {
		return slot == 0 && side == getFacing().getOpposite().ordinal() && isItemValidForSlot(slot, stack);
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		return slot == 0 && side == getFacing().ordinal();
	}

	private boolean tryPushToAdjacent(IInventory target, int intoSide) {
		ItemStack stack = slots[0];
		if (stack == null || stack.stackSize <= 0) {
			return false;
		}
		ISidedInventory sided = target instanceof ISidedInventory ? (ISidedInventory) target : null;
		int[] accessible;
		if (sided != null) {
			accessible = sided.getAccessibleSlotsFromSide(intoSide);
			if (accessible == null || accessible.length == 0) {
				return false;
			}
		} else {
			int size = target.getSizeInventory();
			accessible = new int[size];
			for (int i = 0; i < size; i++) {
				accessible[i] = i;
			}
		}

		boolean movedAny = false;
		int maxLimit = target.getInventoryStackLimit();

		// First pass: merge into existing matching stacks; second pass: place into empty slots
		for (int pass = 0; pass < 2 && stack.stackSize > 0; pass++) {
			for (int slotIdx : accessible) {
				if (stack.stackSize <= 0) break;
				if (!target.isItemValidForSlot(slotIdx, stack)) continue;
				if (sided != null && !sided.canInsertItem(slotIdx, stack, intoSide)) continue;

				ItemStack existing = target.getStackInSlot(slotIdx);
				if (pass == 0) {
					if (existing == null || !existing.isStackable() || !stack.isStackable()) continue;
					if (existing.getItem() != stack.getItem()
						|| existing.getItemDamage() != stack.getItemDamage()
						|| !ItemStack.areItemStackTagsEqual(existing, stack)) {
						continue;
					}
					int limit = Math.min(existing.getMaxStackSize(), maxLimit);
					int room = limit - existing.stackSize;
					if (room > 0) {
						int move = Math.min(room, stack.stackSize);
						existing.stackSize += move;
						stack.stackSize -= move;
						movedAny = true;
					}
				} else {
					if (existing != null) continue;
					int limit = Math.min(stack.getMaxStackSize(), maxLimit);
					if (limit > 0) {
						int move = Math.min(limit, stack.stackSize);
						ItemStack placed = stack.copy();
						placed.stackSize = move;
						target.setInventorySlotContents(slotIdx, placed);
						stack.stackSize -= move;
						movedAny = true;
					}
				}
			}
		}

		if (stack.stackSize <= 0) {
			slots[0] = null;
		}
		if (movedAny) {
			target.markDirty();
		}
		return movedAny;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (slots[0] != null && slots[0].stackSize > 0 && worldObj.getBlock(xCoord, yCoord, zCoord) instanceof RegexFilterBlock) {
				ForgeDirection facing = getFacing();
				TileEntity te = worldObj.getTileEntity(xCoord + facing.offsetX, yCoord + facing.offsetY, zCoord + facing.offsetZ);
				if (te instanceof IInventory) {
					if (tryPushToAdjacent((IInventory) te, facing.getOpposite().ordinal())) {
						markDirty();
					}
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	void updateGUIs() {
		if (gui != null) {
			gui.onSyncFilters();
		}
	}

	void loadFilterFromNBT(NBTTagList list) {
		filters.clear();
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			String type = tag.getString("type");
			try {
				FilterType filter = FilterType.valueOf(type);
				RegexFilter instance = new RegexFilter();
				instance.type = filter;
				instance.regex = tag.getString("value");
				instance.blacklist = tag.getBoolean("blacklist");
				filters.add(instance);
			} catch (IllegalArgumentException ignored) {
			}
		}
	}

	NBTTagList saveFilterToNBT() {
		NBTTagList list = new NBTTagList();
		for (RegexFilter filter : filters) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setString("type", filter.type.name());
			tag.setString("value", filter.regex);
			tag.setBoolean("blacklist", filter.blacklist);
			list.appendTag(tag);
		}
		return list;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("filter")) {
			NBTTagList list = compound.getTagList("filter", 10);
			loadFilterFromNBT(list);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setTag("filter", saveFilterToNBT());
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		this.writeToNBT(tag);
		return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
		this.readFromNBT(pkt.func_148857_g());
		if (worldObj != null && worldObj.isRemote) {
			updateGUIs();
		}
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new RegexFilterContainer(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new RegexFilterGUI(player.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "PNEUMO_REGEX";
	}

	@Override
	public double affectionRange() {
		return 0.0D;
	}

	public LeafiaPacket generateSyncPacket() {
		NBTTagCompound compound = new NBTTagCompound();
		compound.setTag("a", saveFilterToNBT());
		return LeafiaPacket._start(this).__write(0, compound);
	}

	@Override
	public List<EntityPlayer> getListeners() {
		return listeners;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 && value instanceof NBTTagCompound) {
			NBTTagCompound tag = (NBTTagCompound) value;
			if (tag.hasKey("a")) {
				loadFilterFromNBT(tag.getTagList("a", 10));
				updateGUIs();
			}
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0 && value instanceof NBTTagCompound) {
			NBTTagCompound tag = (NBTTagCompound) value;
			if (tag.hasKey("a")) {
				loadFilterFromNBT(tag.getTagList("a", 10));
				markDirty();
				if (worldObj != null) {
					worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
				}
				generateSyncPacket().__sendToListeners();
			}
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}
}
