package com.ntmcursed.contents.machines.processing.mixingvat.proxy;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.tileentity.TileEntityProxyBase;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatTE;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.math.FiaMatrix;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Port proxy tile entity forwarding power and directional fluid I/O to {@link MixingVatTE}. */
public class MixingVatProxy extends TileEntityProxyBase implements IEnergyReceiverMK2, IFluidHandler {

	private FiaMatrix getMatrix() {
		if (worldObj == null || !(getBlockType() instanceof AddonBlockDummyable)) {
			return null;
		}
		AddonBlockDummyable dummyable = (AddonBlockDummyable) getBlockType();
		int[] core = dummyable.findCore(worldObj, xCoord, yCoord, zCoord);
		if (core == null) {
			return null;
		}
		FiaMatrix mat = dummyable.getRotationMat(worldObj, new com.hbm.util.fauxpointtwelve.BlockPos(core[0], core[1], core[2]));
		if (mat == null) {
			return null;
		}
		return mat.add(Vec3.createVectorHelper(core[0] + 0.5D, core[1] + 0.5D, core[2] + 0.5D));
	}

	private FiaMatrix getRelativePos(FiaMatrix mat) {
		return mat.toObjectSpace(new FiaMatrix(Vec3.createVectorHelper(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D)));
	}

	private FiaMatrix getDirection() {
		FiaMatrix mat = getMatrix();
		if (mat == null) {
			return null;
		}
		FiaMatrix relative = getRelativePos(mat);
		if (relative.getZ() > -1.0D) {
			return mat.rotateY(180.0D);
		} else if (relative.getX() > 0.5D) {
			return mat.rotateY(-90.0D);
		} else {
			return mat.rotateY(90.0D);
		}
	}

	public ForgeDirection getFacing() {
		FiaMatrix mat = getDirection();
		if (mat == null) {
			return null;
		}
		return MixingVatTE.fromVector(mat.frontVector);
	}

	private boolean isBackPort() {
		FiaMatrix mat = getMatrix();
		if (mat == null) {
			return false;
		}
		return getRelativePos(mat).getZ() > -1.0D;
	}

	private boolean isFrontPort() {
		FiaMatrix mat = getMatrix();
		if (mat == null) {
			return false;
		}
		return getRelativePos(mat).getZ() < -1.0D;
	}

	private boolean canConnectPort(ForgeDirection from) {
		if (from == ForgeDirection.UNKNOWN) {
			return false;
		}
		ForgeDirection portDir = getFacing();
		return portDir != null && from == portDir;
	}

	private MixingVatTE te() {
		TileEntity te = getTE();
		if (te instanceof MixingVatTE) {
			return (MixingVatTE) te;
		}
		return null;
	}

	@Override
	public boolean canConnect(ForgeDirection dir) {
		return canConnectPort(dir);
	}

	@Override
	public void setPower(long power) {
		MixingVatTE te = te();
		if (te != null) {
			te.setPower(power);
		}
	}

	@Override
	public long getPower() {
		MixingVatTE te = te();
		if (te != null) {
			return te.getPower();
		}
		return 0L;
	}

	@Override
	public long getMaxPower() {
		MixingVatTE te = te();
		if (te != null) {
			return te.getMaxPower();
		}
		return 0L;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		if (from != ForgeDirection.UNKNOWN && !canConnectPort(from)) {
			return new FluidTankInfo[0];
		}
		MixingVatTE te = te();
		if (te != null) {
			return te.getTankInfo(from);
		}
		return new FluidTankInfo[0];
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (!canConnectPort(from) || !isBackPort()) {
			return false;
		}
		MixingVatTE te = te();
		return te != null && te.canFill(from, fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		if (!canConnectPort(from) || !isFrontPort()) {
			return false;
		}
		MixingVatTE te = te();
		return te != null && te.canDrainOut(fluid);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (from != ForgeDirection.UNKNOWN && !canConnectPort(from)) {
			return 0;
		}
		if (!isBackPort()) {
			return 0;
		}
		MixingVatTE te = te();
		if (te == null) {
			return 0;
		}
		return te.fillFluidInput(resource, doFill);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (from != ForgeDirection.UNKNOWN && !canConnectPort(from)) {
			return null;
		}
		if (!isFrontPort()) {
			return null;
		}
		MixingVatTE te = te();
		if (te == null) {
			return null;
		}
		return te.drainOut(resource, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		if (from != ForgeDirection.UNKNOWN && !canConnectPort(from)) {
			return null;
		}
		if (!isFrontPort()) {
			return null;
		}
		MixingVatTE te = te();
		if (te == null) {
			return null;
		}
		return te.drainOut(maxDrain, doDrain);
	}
}
