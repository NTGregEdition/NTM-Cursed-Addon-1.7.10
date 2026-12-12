package com.ntmcursed.contents.building.storage.rack;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrateBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class RackTE extends TileEntity implements IGUIProvider, LeafiaPacketReceiver {

	public final TileEntityCrateBase[] tes = new TileEntityCrateBase[4];
	public final Block[] crates = new Block[4];
	public final int[] metas = new int[4];

	@Override
	public boolean canUpdate() {
		return false;
	}

	public static boolean isSupportedCrateBlock(Block block) {
		return block == ModBlocks.crate_iron
				|| block == ModBlocks.crate_steel
				|| block == ModBlocks.crate_tungsten
				|| block == ModBlocks.crate_desh;
	}

	public boolean storeCrate(ItemStack item, int index, boolean sendUpdate) {
		if (index < 0 || index >= 4 || item == null || !(item.getItem() instanceof ItemBlock)) {
			return false;
		}
		Block block = ((ItemBlock) item.getItem()).field_150939_a;
		if (block == null || block.getRenderType() != 0) {
			return false;
		}
		int meta = item.getItemDamage();
		crates[index] = block;
		metas[index] = meta;
		tes[index] = null;

		if (isSupportedCrateBlock(block) && block instanceof ITileEntityProvider) {
			TileEntity te = ((ITileEntityProvider) block).createNewTileEntity(worldObj, meta);
			if (te instanceof TileEntityCrateBase) {
				TileEntityCrateBase crate = (TileEntityCrateBase) te;
				((IMixinTileEntityCrateBase) crate).leafia$setOnRack();
				crate.xCoord = this.xCoord;
				crate.yCoord = this.yCoord;
				crate.zCoord = this.zCoord;
				if (this.worldObj != null) {
					crate.setWorldObj(this.worldObj);
				}

				if (item.hasTagCompound()) {
					NBTTagCompound tag = item.getTagCompound();
					if (tag.hasKey("items")) {
						crate.readFromNBT(tag);
						crate.xCoord = this.xCoord;
						crate.yCoord = this.yCoord;
						crate.zCoord = this.zCoord;
					} else {
						for (int s = 0; s < crate.getSizeInventory(); s++) {
							if (tag.hasKey("slot" + s)) {
								crate.setInventorySlotContents(s, ItemStack.loadItemStackFromNBT(tag.getCompoundTag("slot" + s)));
							}
						}
						if (tag.hasKey("lock")) {
							crate.setPins(tag.getInteger("lock"));
							crate.setMod(tag.getDouble("lockMod"));
							crate.lock();
						}
						crate.hasSpiders = tag.getBoolean("spiders");
						// Restore optional crate labels stored on item NBT
						crate.readFromNBT(tag);
						crate.xCoord = this.xCoord;
						crate.yCoord = this.yCoord;
						crate.zCoord = this.zCoord;
					}
				}
				if (item.hasDisplayName()) {
					crate.setCustomName(item.getDisplayName());
				}
				if (this.worldObj != null) {
					crate.validate();
				}
				tes[index] = crate;
			}
		}

		markDirty();
		if (worldObj != null && !worldObj.isRemote && sendUpdate) {
			LeafiaPacket._start(this).__write(index, generateSyncCrateSignal(index)).__sendToAffectedClients();
		}
		return true;
	}

	public ItemStack removeCrate(int index, boolean sendUpdate) {
		if (index < 0 || index >= 4) return null;
		Block block = crates[index];
		TileEntityCrateBase crate = tes[index];
		int meta = metas[index];
		crates[index] = null;
		tes[index] = null;
		metas[index] = 0;
		markDirty();
		if (worldObj != null && !worldObj.isRemote && sendUpdate) {
			LeafiaPacket._start(this).__write(index, null).__sendToAffectedClients();
		}
		if (block == null) return null;

		ItemStack stack = new ItemStack(block, 1, meta);
		if (crate != null) {
			crate.invalidate();
			NBTTagCompound nbt = new NBTTagCompound();
			boolean hasData = false;
			for (int s = 0; s < crate.getSizeInventory(); s++) {
				ItemStack slotStack = crate.getStackInSlot(s);
				if (slotStack != null) {
					NBTTagCompound itemTag = new NBTTagCompound();
					slotStack.writeToNBT(itemTag);
					nbt.setTag("slot" + s, itemTag);
					hasData = true;
				}
			}
			if (crate.isLocked()) {
				nbt.setInteger("lock", crate.getPins());
				nbt.setDouble("lockMod", crate.getMod());
				hasData = true;
			}
			if (crate.hasSpiders) {
				nbt.setBoolean("spiders", true);
				hasData = true;
			}
			// Preserve crate labels if present
			NBTTagCompound full = new NBTTagCompound();
			crate.writeToNBT(full);
			for (String key : new String[] {
					"leafia_label_upper", "leafia_label_middle", "leafia_label_lower",
					"leafia_label_0", "leafia_label_1", "leafia_label_2", "leafia_label_3",
					"leafia_icon_item"
			}) {
				if (full.hasKey(key)) {
					nbt.setString(key, full.getString(key));
					hasData = true;
				}
			}
			if (full.hasKey("leafia_icon_meta")) {
				nbt.setInteger("leafia_icon_meta", full.getInteger("leafia_icon_meta"));
			}
			if (hasData) {
				stack.setTagCompound(nbt);
			}
			if (crate.hasCustomInventoryName()) {
				stack.setStackDisplayName(crate.getInventoryName());
			}
		}
		return stack;
	}

	public NBTTagCompound generateSyncCrateSignal(int index) {
		if (crates[index] != null) {
			NBTTagCompound tag = new NBTTagCompound();
			String name = Block.blockRegistry.getNameForObject(crates[index]);
			if (name != null) {
				tag.setString("rsc", name);
				tag.setInteger("meta", metas[index]);
				return tag;
			}
		}
		return null;
	}

	@Override
	public void validate() {
		super.validate();
		for (int i = 0; i < 4; i++) {
			if (tes[i] != null) {
				tes[i].setWorldObj(this.worldObj);
				tes[i].xCoord = this.xCoord;
				tes[i].yCoord = this.yCoord;
				tes[i].zCoord = this.zCoord;
				tes[i].validate();
			}
		}
	}

	@Override
	public void invalidate() {
		for (TileEntityCrateBase crate : tes) {
			if (crate != null) {
				crate.invalidate();
			}
		}
		super.invalidate();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 2, yCoord + 3, zCoord + 2);
	}

	@Override
	public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id >= 0 && id < 4 && tes[id] != null) {
			return tes[id].provideContainer(0, player, world, x, y, z);
		}
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id >= 0 && id < 4 && tes[id] != null) {
			return tes[id].provideGUI(0, player, world, x, y, z);
		}
		return null;
	}

	@Override
	public double affectionRange() {
		return 512.0D;
	}

	@Override
	public String getPacketIdentifier() {
		return "SLC_RACK";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key >= 0 && key < 4) {
			if (value instanceof NBTTagCompound) {
				NBTTagCompound tag = (NBTTagCompound) value;
				Block b = Block.getBlockFromName(tag.getString("rsc"));
				if (b != null) {
					storeCrate(new ItemStack(b, 1, tag.getInteger("meta")), key, false);
				}
			} else if (value == null) {
				removeCrate(key, false);
			}
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket packet = LeafiaPacket._start(this);
		for (int i = 0; i < 4; i++) {
			packet.__write(i, generateSyncCrateSignal(i));
		}
		packet.__sendToClient(plr);
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		for (int i = 0; i < 4; i++) {
			if (crates[i] != null) {
				NBTTagCompound tag = new NBTTagCompound();
				String name = Block.blockRegistry.getNameForObject(crates[i]);
				if (name != null) {
					tag.setString("rsc", name);
					tag.setInteger("meta", metas[i]);
					if (tes[i] != null) {
						NBTTagCompound teTag = new NBTTagCompound();
						tes[i].writeToNBT(teTag);
						tag.setTag("crateNBT", teTag);
					}
					compound.setTag("crate" + i, tag);
				}
			}
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		for (int i = 0; i < 4; i++) {
			crates[i] = null;
			tes[i] = null;
			metas[i] = 0;
			if (compound.hasKey("crate" + i)) {
				NBTTagCompound tag = compound.getCompoundTag("crate" + i);
				Block block = Block.getBlockFromName(tag.getString("rsc"));
				if (block != null) {
					storeCrate(new ItemStack(block, 1, tag.getInteger("meta")), i, false);
					if (tes[i] != null && tag.hasKey("crateNBT")) {
						tes[i].readFromNBT(tag.getCompoundTag("crateNBT"));
						tes[i].xCoord = this.xCoord;
						tes[i].yCoord = this.yCoord;
						tes[i].zCoord = this.zCoord;
					}
				}
			}
		}
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound sync = new NBTTagCompound();
		for (int i = 0; i < 4; i++) {
			NBTTagCompound c = generateSyncCrateSignal(i);
			if (c != null) sync.setTag("crate" + i, c);
		}
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, sync);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
		NBTTagCompound sync = pkt.func_148857_g();
		for (int i = 0; i < 4; i++) {
			if (sync.hasKey("crate" + i)) {
				NBTTagCompound tag = sync.getCompoundTag("crate" + i);
				Block block = Block.getBlockFromName(tag.getString("rsc"));
				if (block != null) {
					storeCrate(new ItemStack(block, 1, tag.getInteger("meta")), i, false);
				}
			} else {
				crates[i] = null;
				tes[i] = null;
				metas[i] = 0;
			}
		}
	}
}
