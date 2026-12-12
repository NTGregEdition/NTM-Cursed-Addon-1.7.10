package com.ntmcursed.contents.machines.reactors.apr.blocks.port;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE.APRChamber;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class APRFluidIOTE extends TileEntityLoadedBase implements IFluidStandardReceiverMK2, IFluidStandardSenderMK2 {
	public BlockPos targetPos = null;
	public APRCoreTE target = null;

	private int[] lastInFluidIds = new int[0];
	private int[] lastOutFluidIds = new int[0];

	public int getChamberIndex() {
		if (target == null || target.chambers.isEmpty()) {
			return 0;
		}
		double dx = xCoord - target.xCoord;
		double dy = yCoord - target.yCoord;
		double dz = zCoord - target.zCoord;
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		int closestIndex = 0;
		double closestDistance = Double.MAX_VALUE;
		for (int i = 0; i < target.chambers.size(); i++) {
			double dist = Math.abs(distance - target.chambers.get(i));
			if (dist < closestDistance) {
				closestDistance = dist;
				closestIndex = i;
			}
		}
		return closestIndex;
	}

	public boolean validateTarget() {
		if (targetPos == null || worldObj == null) {
			target = null;
			return false;
		}
		TileEntity te = worldObj.getTileEntity(targetPos.getX(), targetPos.getY(), targetPos.getZ());
		if (te instanceof APRCoreTE && !te.isInvalid()) {
			target = (APRCoreTE) te;
			return true;
		}
		target = null;
		return false;
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		if (validateTarget()) {
			APRChamber chamber = target.getChamberSafely(getChamberIndex());
			if (chamber == null) {
				return FluidTank.EMPTY_ARRAY;
			}
			return new FluidTank[] { chamber.input, target.oxygen };
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getSendingTanks() {
		if (validateTarget()) {
			APRChamber chamber = target.getChamberSafely(getChamberIndex());
			if (chamber == null) {
				return FluidTank.EMPTY_ARRAY;
			}
			return new FluidTank[] { chamber.output };
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getAllTanks() {
		if (validateTarget()) {
			return target.getAllTanks();
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		if (nbt.hasKey("targetX")) {
			targetPos = new BlockPos(nbt.getInteger("targetX"), nbt.getInteger("targetY"), nbt.getInteger("targetZ"));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		if (targetPos != null) {
			nbt.setInteger("targetX", targetPos.getX());
			nbt.setInteger("targetY", targetPos.getY());
			nbt.setInteger("targetZ", targetPos.getZ());
		}
	}

	@Override
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		if (targetPos != null) {
			validateTarget();
		}
		if (target == null || target.isInvalid()) {
			clearFluidPorts();
			return;
		}
		APRChamber chamber = target.getChamberSafely(getChamberIndex());
		if (chamber == null) {
			clearFluidPorts();
			return;
		}
		updateFluidPorts(getReceivingTanks(), getSendingTanks());
	}

	private void clearFluidPorts() {
		if (fluidInPorts != null || fluidOutPorts != null) {
			destroyAllPorts();
			fluidInPorts = null;
			fluidOutPorts = null;
			lastInFluidIds = new int[0];
			lastOutFluidIds = new int[0];
		}
	}

	private void updateFluidPorts(FluidTank[] recvTanks, FluidTank[] sendTanks) {
		boolean rebuild = (fluidInPorts == null ? 0 : fluidInPorts.length) != recvTanks.length
			|| (fluidOutPorts == null ? 0 : fluidOutPorts.length) != sendTanks.length
			|| lastInFluidIds.length != recvTanks.length
			|| lastOutFluidIds.length != sendTanks.length;
		if (!rebuild) {
			for (int i = 0; i < recvTanks.length; i++) {
				if (lastInFluidIds[i] != recvTanks[i].getTankType().getID()) {
					rebuild = true;
					break;
				}
			}
		}
		if (!rebuild) {
			for (int i = 0; i < sendTanks.length; i++) {
				if (lastOutFluidIds[i] != sendTanks[i].getTankType().getID()) {
					rebuild = true;
					break;
				}
			}
		}
		if (rebuild) {
			destroyAllPorts();
			fluidInPorts = null;
			fluidOutPorts = null;
			setupFluidPorts(TilePortShapes.around(xCoord, yCoord, zCoord));
			lastInFluidIds = new int[recvTanks.length];
			for (int i = 0; i < recvTanks.length; i++) {
				lastInFluidIds[i] = recvTanks[i].getTankType().getID();
			}
			lastOutFluidIds = new int[sendTanks.length];
			for (int i = 0; i < sendTanks.length; i++) {
				lastOutFluidIds[i] = sendTanks[i].getTankType().getID();
			}
		}
		updatePortFIFO();
	}
}
