package com.ntmcursed.contents.machines.elevators;

import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;

public class EvBufferTE extends TileEntity {
	public ElevatorEntity elevator;
	private AxisAlignedBB scanAABB;
	private AxisAlignedBB renderAABB;

	@Override
	public void updateEntity() {
		if (worldObj != null && worldObj.isRemote) {
			if (scanAABB == null) {
				scanAABB = AxisAlignedBB.getBoundingBox(
						xCoord, yCoord, zCoord,
						xCoord + 1.0D, yCoord + 50.0D, zCoord + 1.0D
				);
			}
			List<?> list = worldObj.getEntitiesWithinAABBExcludingEntity(null, scanAABB);
			for (int i = 0; i < list.size(); i++) {
				Entity entity = (Entity) list.get(i);
				if (entity instanceof ElevatorEntity) {
					elevator = (ElevatorEntity) entity;
					break;
				}
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (renderAABB == null) {
			renderAABB = AxisAlignedBB.getBoundingBox(
					xCoord - 0.5D, yCoord, zCoord - 0.5D,
					xCoord + 1.5D, yCoord + 6.0D, zCoord + 1.5D
			);
		}
		return renderAABB;
	}
}
