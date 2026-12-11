package com.ntmcursed.contents.machines.misc.modular_turbine.power_port;

import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;

public class MTPowerPortTE extends TileEntityLoadedBase implements IEnergyProviderMK2 {
	private ForgeDirection lastDir = ForgeDirection.UNKNOWN;
	private ChunkCoordinates lastCoord;
	private MTCoreTE lastCore;

	@Override
	public boolean canUpdate() {
		return true;
	}

	public ForgeDirection getDirection() {
		if (worldObj == null) {
			return ForgeDirection.DOWN;
		}
		Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
		if (block instanceof MTPowerPortBlock) {
			int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
			if (meta == 6 || meta == 0) {
				return ForgeDirection.DOWN;
			}
			if (meta >= 1 && meta <= 5) {
				return ForgeDirection.getOrientation(meta);
			}
		}
		return ForgeDirection.DOWN;
	}

	@Override
	public boolean canConnect(ForgeDirection dir) {
		return dir == getDirection();
	}

	public MTCoreTE getCore() {
		if (worldObj == null) {
			return null;
		}
		ForgeDirection back = getDirection().getOpposite();
		int px = xCoord + back.offsetX;
		int py = yCoord + back.offsetY;
		int pz = zCoord + back.offsetZ;
		Block block = worldObj.getBlock(px, py, pz);
		if (block instanceof ModularTurbineBlockBase) {
			ModularTurbineBlockBase base = (ModularTurbineBlockBase) block;
			int[] coreCoords = base.findCore(worldObj, px, py, pz);
			if (coreCoords != null) {
				TileEntity te = worldObj.getTileEntity(coreCoords[0], coreCoords[1], coreCoords[2]);
				if (te instanceof ModularTurbineComponentTE) {
					return ((ModularTurbineComponentTE) te).core;
				} else if (te instanceof MTCoreTE) {
					return (MTCoreTE) te;
				}
			}
		}
		return null;
	}

	@Override
	public long getPower() {
		if (lastCore != null && !lastCore.isInvalid()) {
			return lastCore.powerOutput;
		}
		return 0;
	}

	@Override
	public void setPower(long power) {
		if (lastCore != null && !lastCore.isInvalid()) {
			lastCore.powerOutput = power;
		}
	}

	@Override
	public long getMaxPower() {
		if (lastCore != null && !lastCore.isInvalid()) {
			return lastCore.powerOutput;
		}
		return 0;
	}

	@Override
	public void updateEntity() {
		if (worldObj != null && !worldObj.isRemote) {
			lastCore = getCore();
			ForgeDirection dir = getDirection();
			boolean posChanged = lastCoord == null || lastCoord.posX != xCoord || lastCoord.posY != yCoord || lastCoord.posZ != zCoord;
			if (dir != lastDir || posChanged || powerPorts == null) {
				destroyAllPorts();
				powerPorts = null;
				lastDir = dir;
				lastCoord = new ChunkCoordinates(xCoord, yCoord, zCoord);
			}
			setupPowerPorts(new TilePort.PortDef[]{
				TilePort.PortDef.make(xCoord, yCoord, zCoord, dir)
			});
			providePower();
		}
	}
}
