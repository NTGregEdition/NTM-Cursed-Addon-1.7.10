package com.ntmcursed.contents.machines.misc.modular_turbine.flywheel;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public abstract class MTFlywheelBase extends ModularTurbineBlockBase {
	public MTFlywheelBase(String s) {
		super(s);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) return new MTFlywheelTE();
		if (meta >= extra) return new TileEntityProxyCombo(false, false, true);
		return null;
	}

	@Override
	public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity entityIn) {
		int[] corePos = findCore(worldIn, x, y, z);
		if (corePos != null) {
			ForgeDirection facing = ModularTurbineBlockBase.getAssemblyFacingFromMeta(worldIn.getBlockMetadata(corePos[0], corePos[1], corePos[2]));
			Vec3 shaft = Vec3.createVectorHelper(corePos[0] + 0.5D, corePos[1] + shaftHeight() + 0.5D, corePos[2] + 0.5D);
			Vec3 myPos = Vec3.createVectorHelper(x + 0.5D, y + 0.5D, z + 0.5D);
			if (facing.offsetX != 0) {
				myPos = Vec3.createVectorHelper(shaft.xCoord, myPos.yCoord, myPos.zCoord);
			} else if (facing.offsetZ != 0) {
				myPos = Vec3.createVectorHelper(myPos.xCoord, myPos.yCoord, shaft.zCoord);
			}
			if (shaft.distanceTo(myPos) <= size() / 2.0D - 0.333D) {
				super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, entityIn);
			}
		}
	}
}
