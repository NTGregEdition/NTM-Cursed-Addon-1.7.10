package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.port;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRAssignableEntity;

public class PWRPortTE extends PWRAssignableEntity implements IFluidStandardTransceiverMK2 {
	@Override
	public FluidTank[] getReceivingTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new FluidTank[]{
				core.tanks[0],
				core.tanks[3]
			};
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getSendingTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new FluidTank[]{
				core.tanks[1],
				core.tanks[4]
			};
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getAllTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return core.tanks;
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public void validate() {
		super.validate();
		this.isLoaded = true;
	}

	@Override
	public void onChunkUnload() {
		this.isLoaded = false;
		super.onChunkUnload();
	}

	@Override
	public boolean isLoaded() {
		return this.isLoaded && !this.isInvalid();
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (worldObj != null && !worldObj.isRemote) {
			updateFluidConnections(getCoreByCorePos());
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "PWR_PORT";
	}
}
