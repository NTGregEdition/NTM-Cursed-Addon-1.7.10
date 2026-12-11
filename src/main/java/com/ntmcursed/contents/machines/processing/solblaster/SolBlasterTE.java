package com.ntmcursed.contents.machines.processing.solblaster;

import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.processing.solblaster.container.SolBlasterContainer;
import com.ntmcursed.contents.machines.processing.solblaster.container.SolBlasterGUI;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dev.machine.LCETileEntityMachineBase;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.VanillaExt;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SolBlasterTE extends LCETileEntityMachineBase implements LeafiaPacketReceiver, IGUIProvider {
	public int doorPos = 0;
	public int prevDoorPos = 0;
	public int nextDoorPos = 0;
	public final Set<BlockPos> activePoses = new HashSet<BlockPos>();
	public int cooldown = 0;
	public static final int doorDuration = 50;
	private AxisAlignedBB bb = null;
	public final LeafiaSet<EntityPlayer> listeners = new LeafiaSet<EntityPlayer>();

	public static final int[] zeroToNineteen = new int[20];
	static {
		for (int i = 0; i < 20; i++) {
			zeroToNineteen[i] = i;
		}
	}

	public SolBlasterTE() {
		super(20);
	}

	@Override
	public int getInventoryStackLimit() {
		return 1;
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		return zeroToNineteen;
	}

	@Override
	public void slotContentsChanged(int slot, ItemStack newStack) {
		super.slotContentsChanged(slot, newStack);
		if (worldObj != null && !worldObj.isRemote) {
			for (int x = -1; x <= 1; x++) {
				for (int z = -1; z <= 1; z++) {
					for (int y = 0; y <= 2; y++) {
						worldObj.func_147453_f(xCoord + x, yCoord + y, zCoord + z, getBlockType());
					}
				}
			}
			worldObj.func_147453_f(xCoord, yCoord + 3, zCoord, getBlockType());
			worldObj.func_147453_f(xCoord, yCoord + 4, zCoord, getBlockType());
		}
	}

	@Override
	public boolean isItemValidForSlot(int i, ItemStack stack) {
		if (stack == null) {
			return false;
		}
		if (i == 0) {
			return stack.getItem() == ModItems.solinium_core;
		}
		if (i >= 1 && i <= 4) {
			return stack.getItem() == ModItems.early_explosive_lenses || stack.getItem() == ModItems.explosive_lenses;
		}
		return super.isItemValidForSlot(i, stack);
	}

	@Override
	public boolean canInsertItem(int slot, ItemStack itemStack, int side) {
		if (slot >= 5) {
			return SolBlasterRecipes.isValidInput(itemStack);
		}
		return isItemValidForSlot(slot, itemStack);
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
		if (slot >= 5) {
			return !SolBlasterRecipes.isValidInput(itemStack);
		}
		return false;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		activePoses.clear();
		if (compound.hasKey("activePoses")) {
			NBTTagList list = compound.getTagList("activePoses", 11);
			for (int i = 0; i < list.tagCount(); i++) {
				int[] a = list.func_150306_c(i);
				if (a != null && a.length >= 3) {
					activePoses.add(new BlockPos(a[0], a[1], a[2]));
				}
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		NBTTagList active = new NBTTagList();
		for (BlockPos p : activePoses) {
			active.appendTag(new NBTTagIntArray(new int[]{p.getX(), p.getY(), p.getZ()}));
		}
		compound.setTag("activePoses", active);
		super.writeToNBT(compound);
	}

	public boolean checkForItem(Item item, int slot) {
		return slots[slot] != null && slots[slot].getItem() == item;
	}

	public boolean isArmed() {
		if (!checkForItem(ModItems.solinium_core, 0)) {
			return false;
		}
		for (int i = 1; i <= 4; i++) {
			if (!checkForItem(ModItems.early_explosive_lenses, i) && !checkForItem(ModItems.explosive_lenses, i)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (listeners.isEmpty()) {
				if (doorPos > 0) {
					if (doorPos == 20) {
						worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.REACTOR_DOOR_CLOSE, 0.75F, 1.0F);
					}
					doorPos = doorPos - 1;
					if (doorPos == 0) {
						CursedNet.wrapper.sendToAllAround(
							new ShakecamPacket(new String[]{
								"type=smooth",
								"intensity=0.15",
								"duration=0.5",
								"speed=8",
								"blurDulling=50",
								"bloomDulling=50",
								"range=12",
								"curve=0.5"
							}).setPos(new BlockPos(xCoord, yCoord, zCoord)),
							new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, 10.0D)
						);
					}
				}
			} else {
				if (doorPos == 0) {
					worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.REACTOR_DOOR_OPEN, 0.75F, 1.0F);
				}
				doorPos = Math.min(doorDuration, doorPos + 1);
			}
			LeafiaPacket._start(this)
				.__write(SolBlasterPackets.DOOR_SYNC.ordinal(), doorPos)
				.__sendToClients(256.0D);
			if (doorPos > 0) {
				cooldown = 15;
			} else {
				if (cooldown == 0) {
					if (!activePoses.isEmpty() && isArmed()) {
						for (int i = 0; i <= 4; i++) {
							setInventorySlotContents(i, null);
						}
						worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 3.5D, zCoord + 0.5D, "random.explode", 4.0F, 1.0F);
						worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 3.5D, zCoord + 0.5D, "ambient.weather.thunder", 20.0F, 1.0F);
						VanillaExt.LargeExplode(5, 4.0F).emit(
							Vec3.createVectorHelper(xCoord + 0.5D, yCoord + 3.0D, zCoord + 0.5D),
							Vec3.createVectorHelper(0.0D, 1.0D, 0.0D),
							worldObj.provider.dimensionId,
							512.0D
						);
						for (int i = 5; i < 20; i++) {
							setInventorySlotContents(i, SolBlasterRecipes.processItem(slots[i]));
						}
					}
				}
				cooldown = Math.max(0, cooldown - 1);
			}
		} else {
			prevDoorPos = doorPos;
			doorPos = nextDoorPos;
		}
	}

	public void updateRedstonePower(int bx, int by, int bz) {
		BlockPos bp = new BlockPos(bx, by, bz);
		if (worldObj.isBlockIndirectlyGettingPowered(bx, by, bz)) {
			activePoses.add(bp);
		} else {
			activePoses.remove(bp);
		}
	}

	@Override
	public String getName() {
		return "tile.sol_blaster.name";
	}

	@Override
	public String getPacketIdentifier() {
		return "SOL_BLAST";
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new SolBlasterContainer(player, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new SolBlasterGUI(player, this);
	}

	public enum SolBlasterPackets {
		DOOR_SYNC
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == SolBlasterPackets.DOOR_SYNC.ordinal() && value instanceof Integer) {
			nextDoorPos = (Integer) value;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
				xCoord - 3, yCoord, zCoord - 3,
				xCoord + 4, yCoord + 6, zCoord + 4
			);
		}
		return bb;
	}

	@Override
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}

	@Override
	public List<EntityPlayer> getListeners() {
		return listeners;
	}
}
