package com.ntmcursed.contents.machines.reactors.lftr.components.ejector;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** LFTR Fuel Ejector tile entity providing fuel to FF pipes/pumps in its facing direction. */
public class MSREjectorTE extends MSRTEBase implements IFluidHandler, IFFProvider {
	public ForgeDirection getDirection() {
		if (worldObj == null) {
			return ForgeDirection.NORTH;
		}
		int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
		if (meta >= 0 && meta < 6) {
			return ForgeDirection.getOrientation(meta);
		}
		return ForgeDirection.NORTH;
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (!worldObj.isRemote && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this) {
			ForgeDirection dir = getDirection();
			tryProvide(tank, worldObj, new BlockPos(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ), dir);
		}
	}

	private boolean isValidPort(ForgeDirection from) {
		return from == ForgeDirection.UNKNOWN || from == getDirection();
	}

	@Override
	public net.minecraftforge.fluids.FluidTank getSendingTank(FluidStack stack) {
		return tank;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return isValidPort(from);
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return isValidPort(from) ? new FluidTankInfo[]{ tank.getInfo() } : new FluidTankInfo[0];
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (!isValidPort(from) || resource == null || resource.getFluid() == null || tank.getFluid() == null) {
			return null;
		}
		if (!tank.getFluid().getFluid().equals(resource.getFluid())) {
			return null;
		}
		return tank.drain(resource.amount, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		if (!isValidPort(from)) {
			return null;
		}
		return tank.drain(maxDrain, doDrain);
	}

	@Override
	public String getPacketIdentifier() {
		return "LFTR_EJECTOR";
	}
}
