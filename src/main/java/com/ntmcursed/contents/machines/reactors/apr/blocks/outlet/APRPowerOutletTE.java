package com.ntmcursed.contents.machines.reactors.apr.blocks.outlet;

import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class APRPowerOutletTE extends TileEntityLoadedBase implements IEnergyProviderMK2 {
	public long power = 0L;

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public void setPower(long l) {
		power = l;
	}

	@Override
	public long getMaxPower() {
		return power;
	}

	@Override
	public boolean canConnect(ForgeDirection dir) {
		return dir == ForgeDirection.DOWN;
	}

	@Override
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		TileEntity te = worldObj.getTileEntity(xCoord, yCoord + 5, zCoord);
		if (te instanceof APRCoreTE) {
			power = ((APRCoreTE) te).getPowerOutput();
		} else {
			power = 0L;
		}
		if (powerPorts == null) {
			setupPowerPorts(new TilePort.PortDef[] {
				TilePort.PortDef.make(xCoord, yCoord, zCoord, ForgeDirection.DOWN)
			});
		}
		updateAllPorts();
		providePower();
	}
}
