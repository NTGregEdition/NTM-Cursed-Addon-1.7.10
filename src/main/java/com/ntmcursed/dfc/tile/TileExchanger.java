// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.tile;

import java.util.HashMap;
import java.util.Map;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingStep;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Boils fluid with the core's heat: each conversion step lowers the core temperature. Compression chains several boiling steps. */
public class TileExchanger extends TileDfcBase implements IFluidStandardTransceiverMK2, IControllable {

	private static final double MB_PER_CELSIUS = 1000.0D;

	public final FluidTank input = new FluidTank(Fluids.COOLANT, 2560000);
	public final FluidTank output = new FluidTank(Fluids.COOLANT_HOT, 2560000);
	public int compression = 1;
	public int amountToHeat = 1;
	public int tickDelay = 1;

	private int inAmt = 1;
	private int outAmt = 1;
	private int timer;

	public TileExchanger() {
		super(1);
	}

	@Override
	public String getName() {
		return "tile.dfc_exchanger.name";
	}

	/** Result of following a fluid through up to a number of boiling steps. */
	private static final class Boil {

		int steps;
		FluidType type;
		long in;
		long out;

		Boil(FluidType start) {
			this.type = start;
		}
	}

	private static Boil boil(FluidType start, int compression) {

		Boil result = new Boil(start);

		for(int i = 0; i < compression; i++) {

			FT_Heatable trait = result.type.getTrait(FT_Heatable.class);
			if(trait == null) break;

			HeatingStep step = trait.getFirstStep();
			if(step == null || step.typeProduced == null) break;

			long required = step.amountReq;
			long produced = step.amountProduced;
			if(required <= 0L || produced <= 0L) break;

			if(result.steps == 0) {
				result.in = required;
				result.out = produced;
			} else {
				long common = lcm(result.in, produced);
				long scaleExisting = common / result.in;
				long batches = common / produced;
				result.in = batches * required;
				result.out = result.out * scaleExisting;
			}

			result.type = step.typeProduced;
			result.steps++;
		}

		return result;
	}

	private static long lcm(long a, long b) {
		return a / gcd(a, b) * b;
	}

	private static long gcd(long a, long b) {
		while(b != 0L) {
			long rest = a % b;
			a = b;
			b = rest;
		}
		return a;
	}

	/** @return false when the fluid cannot be boiled at all and the tanks were left alone */
	public boolean setInput(FluidType type, int steps) {

		Boil boil = boil(type, steps);
		if(boil.steps == 0) return false;

		if(input.getTankType() != type) input.setFill(0);
		// The addon compares the old output type with the new input type here, so the output tank is emptied on virtually every call, world load included
		if(output.getTankType() != type) output.setFill(0);
		input.setTankType(type);
		output.setTankType(boil.type);
		compression = boil.steps;
		inAmt = (int) Math.min(boil.in, Integer.MAX_VALUE);
		outAmt = (int) Math.min(boil.out, Integer.MAX_VALUE);
		return true;
	}

	@Override
	public int[] slotLayout() {
		return new int[] {62, 67};
	}

	@Override
	public int inventoryTop() {
		return 102;
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return stack != null && stack.getItem() instanceof IItemFluidIdentifier;
	}

	@Override
	public void updateEntity() {

		if(worldObj.isRemote) {
			tickClient();
			return;
		}

		ControlEventSystem.get(worldObj).addControllable(this);
		setupAllPorts(getPorts());
		updatePortFIFO();

		if(slots[0] != null && slots[0].getItem() instanceof IItemFluidIdentifier) {
			FluidType type = ((IItemFluidIdentifier) slots[0].getItem()).getType(worldObj, xCoord, yCoord, zCoord, slots[0]);
			if(type != input.getTankType()) setInput(type, compression);
		}

		aim.beamActive = false;
		TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);
		if(core != null) aim.beamActive = true;

		// The delay counts every tick, with or without a core
		if(++timer >= tickDelay) {
			timer = 0;
			if(core != null) heat(((IDfcCore) core).dfcState());
		}

		markDirty();
		networkPackNT(250);
	}

	private void heat(DfcCoreState state) {

		FluidType in = input.getTankType();
		FluidType out = output.getTankType();
		int heatAmt = out.temperature - in.temperature;
		if(in == Fluids.NONE || heatAmt <= 0 || inAmt <= 0) return;

		double difference = state.temperature - out.temperature;
		if(difference <= 0.0D) return;

		int drain = Math.min((int) (difference / heatAmt * MB_PER_CELSIUS), amountToHeat);
		drain = drain / inAmt * inAmt;
		if(drain <= 0 || input.getFill() < drain) return;

		int produced = drain / inAmt * outAmt;
		if(output.getFill() + produced > output.getMaxFill()) return;

		input.setFill(input.getFill() - drain);
		output.setFill(output.getFill() + produced);
		state.temperature = Math.max(state.temperature - drain * (double) heatAmt / MB_PER_CELSIUS / 20.0D, 0.0D);
	}

	@Override
	public void receiveControl(EntityPlayer player, NBTTagCompound data) {
		if(data.hasKey("amount")) amountToHeat = Math.max(data.getInteger("amount"), 1);
		if(data.hasKey("delay")) tickDelay = Math.max(data.getInteger("delay"), 1);
		if(data.hasKey("compression")) setInput(input.getTankType(), data.getInteger("compression"));
		markDirty();
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		return new FluidTank[] {input};
	}

	@Override
	public FluidTank[] getSendingTanks() {
		return new FluidTank[] {output};
	}

	@Override
	public FluidTank[] getAllTanks() {
		return new FluidTank[] {input, output};
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		input.readFromNBT(nbt, "tankI");
		output.readFromNBT(nbt, "tankO");
		amountToHeat = Math.max(nbt.getInteger("amount"), 1);
		tickDelay = Math.max(nbt.getInteger("delay"), 1);
		compression = Math.max(nbt.getByte("compression"), 1);
		setInput(input.getTankType(), compression);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		input.writeToNBT(nbt, "tankI");
		output.writeToNBT(nbt, "tankO");
		nbt.setInteger("amount", amountToHeat);
		nbt.setInteger("delay", tickDelay);
		nbt.setByte("compression", (byte) compression);
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		input.serialize(buf);
		output.serialize(buf);
		buf.writeInt(compression);
		buf.writeInt(amountToHeat);
		buf.writeInt(tickDelay);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		input.deserialize(buf);
		output.deserialize(buf);
		compression = buf.readInt();
		amountToHeat = buf.readInt();
		tickDelay = buf.readInt();
	}

	@Override
	public void invalidate() {
		if(worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		if(worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.onChunkUnload();
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("input", new DataValueFloat(input.getFill()));
		map.put("output", new DataValueFloat(output.getFill()));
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
}
