package com.ntmcursed.contents.machines.reactors.lftr.components;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementTE;
import com.ntmcursed.contents.machines.reactors.lftr.components.plug.MSRPlugTE;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/** Base tile entity for modular LFTR / MSR reactor components with Forge fluid mixture & heat tracking. */
public abstract class MSRTEBase extends TileEntity implements LeafiaPacketReceiver, IControllable {
	public FluidTank tank = new FluidTank(1000);

	public static double getBaseTemperature(FluidType fluidType) {
		return fluidType != null ? fluidType.temperature : 20.0D;
	}

	/** Marks chunk modified for saving without triggering block updates. */
	public void markChanged() {
		if (worldObj != null) {
			worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
		}
	}

	public static NBTTagCompound nbtProtocol(NBTTagCompound tag) {
		if (tag == null) {
			tag = new NBTTagCompound();
		}
		if (!tag.hasKey("itemMixture")) {
			tag.setTag("itemMixture", new NBTTagList());
		}
		if (!tag.hasKey("heat")) {
			tag.setDouble("heat", 0.0D);
		}
		return tag;
	}

	public static Map<String, Double> readMixture(NBTTagCompound tag) {
		Map<String, Double> mixture = new LeafiaMap<String, Double>();
		if (tag == null) {
			return mixture;
		}
		NBTTagList list = tag.getTagList("itemMixture", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound compound = list.getCompoundTagAt(i);
			mixture.put(compound.getString("type"), compound.getDouble("amount"));
		}
		return mixture;
	}

	public double getMixture(NBTTagCompound tag, String element) {
		if (tag == null) {
			return 0.0D;
		}
		NBTTagList list = tag.getTagList("itemMixture", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound compound = list.getCompoundTagAt(i);
			if (compound.getString("type").equals(element)) {
				return compound.getDouble("amount");
			}
		}
		return 0.0D;
	}

	/** Automatically sets {@code itemMixture} tag on {@code nbt}. */
	public static NBTTagCompound writeMixture(Map<String, Double> mixture, NBTTagCompound nbt) {
		nbt.setTag("itemMixture", writeMixture(mixture));
		return nbt;
	}

	/** Serializes mixture entries into an {@link NBTTagList} for {@code itemMixture}. */
	public static NBTTagList writeMixture(Map<String, Double> mixture) {
		NBTTagList list = new NBTTagList();
		for (Entry<String, Double> entry : mixture.entrySet()) {
			NBTTagCompound compound = new NBTTagCompound();
			compound.setString("type", entry.getKey());
			compound.setDouble("amount", entry.getValue());
			list.appendTag(compound);
		}
		return list;
	}

	public static FluidStack transferStats(FluidStack stack0, FluidStack stack1, double div) {
		if (stack0 == null) {
			return stack1;
		}
		if (stack1 == null) {
			return stack1;
		}
		NBTTagCompound compound = nbtProtocol(stack0.tag);
		NBTTagCompound target = nbtProtocol(stack1.tag);
		Map<String, Double> mixture0 = readMixture(compound);
		Map<String, Double> mixture1 = readMixture(target);

		Map<String, Double> mixture2 = new LeafiaMap<String, Double>();
		int sum = stack0.amount + stack1.amount;
		if (sum > 0) {
			if (stack0.amount > 0) {
				for (Entry<String, Double> entry : mixture0.entrySet()) {
					double amount = entry.getValue() * stack0.amount / sum;
					mixture2.put(entry.getKey(), amount);
				}
			}
			if (stack1.amount > 0) {
				for (Entry<String, Double> entry : mixture1.entrySet()) {
					Double prev = mixture2.get(entry.getKey());
					double amount = (prev != null ? prev : 0.0D) + entry.getValue() * stack1.amount / sum;
					mixture2.put(entry.getKey(), amount);
				}
			}
		}
		compound.setTag("itemMixture", writeMixture(mixture2));
		target.setTag("itemMixture", writeMixture(mixture2));
		double heatTransfer = compound.getDouble("heat") - target.getDouble("heat");
		heatTransfer /= div * 2.0D;
		compound.setDouble("heat", compound.getDouble("heat") - heatTransfer);
		target.setDouble("heat", target.getDouble("heat") + heatTransfer);
		stack0.tag = compound;
		stack1.tag = target;
		return stack1;
	}

	public void sendFluids() {
		if (tank.getFluid() == null || tank.getFluidAmount() <= 0) {
			return;
		}
		Tracker._startProfile(this, "sendFluids");
		int demand = 0;
		Map<MSRTEBase, Integer> list = new LeafiaMap<MSRTEBase, Integer>();
		List<MSRTEBase> transferStatTargets = new ArrayList<MSRTEBase>();
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			int tx = xCoord + facing.offsetX;
			int ty = yCoord + facing.offsetY;
			int tz = zCoord + facing.offsetZ;
			TileEntity raw = worldObj.getTileEntity(tx, ty, tz);
			if (raw instanceof MSRTEBase) {
				MSRTEBase te = (MSRTEBase) raw;
				if (te instanceof MSRPlugTE && !((MSRPlugTE) te).molten) {
					continue;
				}
				FluidStack targetFluid = te.tank.getFluid();
				if (targetFluid != null && !targetFluid.getFluid().equals(tank.getFluid().getFluid())) {
					continue;
				}
				if (te.tank.getFluidAmount() < tank.getFluidAmount()) {
					int a = te.tank.getCapacity() - te.tank.getFluidAmount();
					int b = (tank.getFluidAmount() - te.tank.getFluidAmount()) / 2;
					int addDemand = Math.min(a, b);
					Tracker._tracePosition(this, new BlockPos(te.xCoord, te.yCoord, te.zCoord), "+" + addDemand + "mB", a, b);
					demand += addDemand;
					list.put(te, addDemand);
				}
				transferStatTargets.add(te);
			}
		}
		for (MSRTEBase target : transferStatTargets) {
			transferStats(tank.getFluid(), target.tank.getFluid(), transferStatTargets.size());
		}
		if (demand > 0 && tank.getFluidAmount() > 0 && !list.isEmpty()) {
			double canSend = Math.min(demand, tank.getFluidAmount());
			double multiplier = canSend / demand;
			for (Entry<MSRTEBase, Integer> entry : list.entrySet()) {
				int amt = (int) (entry.getValue() * multiplier / list.size());
				if (amt > 0 && tank.getFluid() != null) {
					MSRTEBase te = entry.getKey();
					FluidStack fillTemplate = te.tank.getFluid() == null ? tank.getFluid() : te.tank.getFluid();
					FluidStack toFill = fillTemplate.copy();
					toFill.amount = amt;
					int filled = te.tank.fill(toFill, true);
					if (filled > 0) {
						tank.drain(filled, true);
					}
				}
			}
		}
		Tracker._endProfile(this);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("tank")) {
			tank.readFromNBT(compound.getCompoundTag("tank"));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		super.writeToNBT(compound);
	}

	@SideOnly(Side.CLIENT)
	public static void appendPrintHook(List<String> list, World world, BlockPos pos) {
		TileEntity entity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (entity instanceof MSRTEBase) {
			MSRTEBase msr = (MSRTEBase) entity;
			list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("tile.msr.status"));
			if (entity instanceof MSRElementTE) {
				MSRElementTE element = (MSRElementTE) entity;
				list.add("  " + I18nUtil.resolveKey("tile.msr_element.restriction", (int) (element.restriction * 100)));
			}
			list.add("  " + I18nUtil.resolveKey("tile.msr.fill", msr.tank.getFluidAmount() + "/" + msr.tank.getCapacity() + "mB"));
			if (msr.tank.getFluid() != null) {
				LeafiaClientUtil.addFluidInfo(msr.tank.getFluid(), list, "  ");
			}
		}
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (tank.getFluid() != null) {
				FluidStack stack = tank.getFluid();
				NBTTagCompound nbt = nbtProtocol(stack.tag);
				nbt.setDouble("heat", Math.max(0.0D, nbt.getDouble("heat") * 0.99D));
				stack.tag = nbt;
				if (nbt.getDouble("heat") >= 6000.0D - getBaseTemperature(CursedFluidCompat.fromFF(stack.getFluid()))) {
					if (worldObj.rand.nextInt(350) == 0) {
						Block cur = worldObj.getBlock(xCoord, yCoord, zCoord);
						int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
						worldObj.playAuxSFX(2001, xCoord, yCoord, zCoord, Block.getIdFromBlock(cur) + (meta << 12));
						worldObj.setBlock(xCoord, yCoord, zCoord, ModBlocks.sellafield, 5, 3);
						return;
					}
				}
			}
			sendFluids();
			generateTankPacket().__sendToAffectedClients();
		}
	}

	protected LeafiaPacket generateTankPacket() {
		LeafiaPacket packet = LeafiaPacket._start(this);
		packet.__write((byte) 31, tank.writeToNBT(new NBTTagCompound()));
		return packet;
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31 && value instanceof NBTTagCompound) {
			tank.readFromNBT((NBTTagCompound) value);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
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
	public void invalidate() {
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.invalidate();
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("amount", new DataValueFloat(tank.getFluidAmount()));
		map.put("capacity", new DataValueFloat(tank.getCapacity()));
		float heat = 20.0F;
		if (tank.getFluid() != null) {
			FluidStack stack = tank.getFluid();
			heat = (float) getBaseTemperature(CursedFluidCompat.fromFF(stack.getFluid()));
			if (stack.tag != null) {
				heat += (float) stack.tag.getDouble("heat");
			}
		}
		map.put("temperature", new DataValueFloat(heat));
		return map;
	}
}
