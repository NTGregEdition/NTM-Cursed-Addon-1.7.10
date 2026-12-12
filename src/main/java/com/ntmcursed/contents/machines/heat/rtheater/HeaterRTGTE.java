package com.ntmcursed.contents.machines.heat.rtheater;

import api.hbm.tile.IHeatSource;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.RTGUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.heat.rtheater.container.HeaterRTGContainer;
import com.ntmcursed.contents.machines.heat.rtheater.container.HeaterRTGUI;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class HeaterRTGTE extends TileEntityMachineBase implements IHeatSource, IGUIProvider, IControllable {

	private static final int[] ACCESSIBLE_SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};

	public int heatGen;
	public int heatEnergy;
	public static final int maxHeatEnergy = 750_000;

	public HeaterRTGTE() {
		super(16);
	}

	@Override
	public void updateEntity() {
		if (worldObj != null && !worldObj.isRemote) {
			this.heatEnergy *= 0.999;

			this.tryPullHeat();

			this.heatGen = RTGUtil.updateRTGs(this.slots, new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14}) * 10;

			ItemStack stack = this.slots[15];
			if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
				LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
				NBTTagCompound nbt = stack.getTagCompound();
				double fuelHeat = 20.0;
				if (nbt != null) {
					fuelHeat = nbt.getDouble("heat");
					if (nbt.getBoolean("nuke")) {
						for (int i = 0; i < this.slots.length; i++) {
							this.slots[i] = null;
						}
						worldObj.setBlockToAir(xCoord, yCoord, zCoord);
						rod.nuke(worldObj, xCoord, yCoord, zCoord);
						return;
					}
					if (nbt.getInteger("spillage") > 20 * 5) {
						ItemStack prevStack = null;
						for (int i = 0; i < this.slots.length; i++) {
							prevStack = LeafiaRodItem.comparePriority(this.slots[i], prevStack);
							this.slots[i] = null;
						}
						worldObj.setBlockToAir(xCoord, yCoord, zCoord);
						if (prevStack != null && prevStack.getItem() instanceof LeafiaRodItem) {
							LeafiaRodItem detonate = (LeafiaRodItem) prevStack.getItem();
							detonate.resetDetonate();
							detonate.detonateRadius = 2;
							detonate.detonate(worldObj, xCoord, yCoord, zCoord);
						}
						return;
					}
				}
				heatGen += (int) Math.floor(Math.pow(fuelHeat / 250.0, 0.54) * 15.0) * 10 * 15;
				rod.HeatFunction(stack, true, rod.getFlux(stack) * 2.0, 0, 0, 0);
				rod.decay(stack, this.slots, 15);
			}

			this.heatEnergy += heatGen;
			if (heatEnergy > maxHeatEnergy) {
				this.heatEnergy = maxHeatEnergy;
			}

			networkPackNT(25);
		}
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		return ACCESSIBLE_SLOTS;
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (stack == null) {
			return false;
		}
		if (slot == 15) {
			return stack.getItem() instanceof LeafiaRodItem;
		}
		return slot >= 0 && slot < 15 && stack.getItem() instanceof ItemRTGPellet;
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		if (stack == null) {
			return false;
		}
		if (slot == 15 && stack.getItem() instanceof LeafiaRodItem) {
			return ((LeafiaRodItem) stack.getItem()).life == 0;
		}
		return !(stack.getItem() instanceof ItemRTGPellet);
	}

	@Override
	public String getName() {
		return "container.heaterRadioThermal";
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		buf.writeInt(this.heatGen);
		buf.writeInt(this.heatEnergy);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		this.heatGen = buf.readInt();
		this.heatEnergy = buf.readInt();
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		this.heatEnergy = nbt.getInteger("heatEnergy");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("heatEnergy", heatEnergy);
	}

	protected void tryPullHeat() {
		TileEntity con = worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
		if (con instanceof IHeatSource) {
			IHeatSource source = (IHeatSource) con;
			this.heatEnergy += (int) (source.getHeatStored() * 0.85D);
			source.useUpHeat(source.getHeatStored());
		}
	}

	@Override
	public int getHeatStored() {
		return this.heatEnergy;
	}

	@Override
	public void useUpHeat(int heat) {
		this.heatEnergy = Math.max(0, this.heatEnergy - heat);
	}

	private AxisAlignedBB bb = null;

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 2, yCoord + 2, zCoord + 2);
		}
		return bb;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new HeaterRTGContainer(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new HeaterRTGUI(player.inventory, this);
	}

	public boolean hasHeatGen() {
		return heatGen > 0;
	}

	public boolean hasHeat() {
		return heatEnergy > 0;
	}

	public int getHeatGenScaled(int i) {
		if (heatGen <= 0) {
			return 0;
		}
		return (int) (Math.log(heatGen) * i / Math.log(90000));
	}

	public int getHeatScaled(int i) {
		return (int) (((long) heatEnergy * i) / maxHeatEnergy);
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("heat", new DataValueFloat(heatEnergy));
		map.put("maxHeat", new DataValueFloat(maxHeatEnergy));
		return map;
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
	}

	@Override
	public void invalidate() {
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.invalidate();
	}
}
