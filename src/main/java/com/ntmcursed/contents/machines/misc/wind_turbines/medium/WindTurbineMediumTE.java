package com.ntmcursed.contents.machines.misc.wind_turbines.medium;

import com.hbm.tileentity.TilePort;
import com.ntmcursed.contents.machines.misc.wind_turbines.WindTurbineTEBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.passive.Wind;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class WindTurbineMediumTE extends WindTurbineTEBase {
	private AxisAlignedBB aabb;
	private TilePort.PortDef[] cachedPorts;

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		if (aabb == null) {
			aabb = AxisAlignedBB.getBoundingBox(
				xCoord - 1, yCoord - 1, zCoord - 1,
				xCoord + 2, yCoord + 8, zCoord + 2
			);
		}
		return aabb;
	}

	protected TilePort.PortDef[] getPorts() {
		if (cachedPorts == null) {
			cachedPorts = new TilePort.PortDef[]{
				TilePort.PortDef.make(xCoord, yCoord, zCoord, ForgeDirection.DOWN)
			};
		}
		return cachedPorts;
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) {
			addBladeAngle((float) Math.pow(generated * 20.0D / 5000.0D, 0.5D) / 20.0F * 360.0F * 2.0F);
		} else {
			generated = 0L;
			updateObstructed(5.0D, 500);
			if (!obstructed) {
				Double dimMultObj = Wind.dimensionWindMultiplier.get(worldObj.provider.dimensionId);
				double dimMult = dimMultObj != null ? dimMultObj : 0.0D;
				generated = (long) (Math.min(Wind.power * dimMult * 0.5D / 40.0D, 1.0D) * 5000.0D / 20.0D);
			}
			double multiplier = Math.pow(lube.getFill() / (double) lube.getMaxFill(), 0.25D) * 0.95D + 0.05D;
			generated = (long) (generated * multiplier * 3.0D);
			consumeLube();
			setupPowerPorts(getPorts());
			providePower();
			LeafiaPacket._start(this)
				.__write(29, lube.getFill())
				.__write(30, generated)
				.__write(31, obstructed)
				.__sendToAffectedClients();
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "WINDTURB_MEDIUM";
	}

	@Override
	public int lubeConsumptionPeriod() {
		return 60;
	}
}
