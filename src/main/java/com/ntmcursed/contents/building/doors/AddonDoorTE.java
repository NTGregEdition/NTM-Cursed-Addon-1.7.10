package com.ntmcursed.contents.building.doors;

import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.network.NetworkRegistry;

public class AddonDoorTE extends TileEntityDoorGeneric {

	public String shakeIntensityOpen() {
		if (doorType instanceof AddonDoorDecl) {
			return ((AddonDoorDecl) doorType).shakeIntensityOpen();
		}
		return null;
	}

	public String shakeIntensityClose() {
		if (doorType instanceof AddonDoorDecl) {
			return ((AddonDoorDecl) doorType).shakeIntensityClose();
		}
		return null;
	}

	public String shakeRange() {
		if (doorType instanceof AddonDoorDecl) {
			return ((AddonDoorDecl) doorType).shakeRange();
		}
		return "12";
	}

	@Override
	public void updateEntity() {
		byte prevState = this.state;
		super.updateEntity();
		if (!worldObj.isRemote && this.state != prevState) {
			double radius = 16.0D;
			try {
				radius = Math.max(16.0D, Double.parseDouble(shakeRange()));
			} catch (NumberFormatException ignored) { }

			if (this.state == STATE_OPEN && shakeIntensityOpen() != null) {
				CursedNet.wrapper.sendToAllAround(
						new ShakecamPacket(new String[] {
								"type=smooth",
								"intensity=0.15",
								"duration=" + shakeIntensityOpen(),
								"speed=2",
								"blurDulling=50",
								"bloomDulling=50",
								"range=" + shakeRange(),
								"curve=0.5"
						}).setPos(new BlockPos(xCoord, yCoord, zCoord)),
						new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, radius)
				);
			}
			if (this.state == STATE_CLOSED && shakeIntensityClose() != null) {
				CursedNet.wrapper.sendToAllAround(
						new ShakecamPacket(new String[] {
								"type=smooth",
								"intensity=" + shakeIntensityClose(),
								"duration=0.75",
								"speed=8",
								"blurDulling=50",
								"bloomDulling=50",
								"range=" + shakeRange(),
								"curve=0.5"
						}).setPos(new BlockPos(xCoord, yCoord, zCoord)),
						new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, radius)
				);
			}
		}
	}
}
