package com.ntmcursed.dev.rad_correction;

import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class RadCorrection {
	public static boolean isUnderground(Entity entity) {
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.posY);
		int z = MathHelper.floor_double(entity.posZ);
		int height = entity.worldObj.getHeightValue(x, z);
		while (y >= 0 && y < 256 && entity.worldObj.getBlock(x, y, z).getMaterial() instanceof MaterialLiquid)
			y++;
		return y <= height - 8;
	}
}
