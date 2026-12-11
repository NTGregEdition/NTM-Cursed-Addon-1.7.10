package com.ntmcursed.dfc.block;

import java.util.List;
import java.util.Random;

import com.hbm.blocks.BlockBase;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** Welded osmiridium leaks digamma to everything nearby on random ticks, same falloff as NTM's radiate(). */
public class BlockOsmiridium extends BlockBase {

	private static final double RANGE = 32.0D;
	private static final float DIGAMMA = 40.0F;

	public BlockOsmiridium() {
		super(Material.iron);
		setTickRandomly(true);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if(world.isRemote) return;

		double cx = x + 0.5D;
		double cy = y + 0.5D;
		double cz = z + 0.5D;
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(cx - RANGE, cy - RANGE, cz - RANGE, cx + RANGE, cy + RANGE, cz + RANGE);

		for(EntityLivingBase entity : (List<EntityLivingBase>) world.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
			double dx = entity.posX - cx;
			double dy = entity.posY + entity.getEyeHeight() - cy;
			double dz = entity.posZ - cz;
			double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if(len > RANGE) continue;

			double dist = Math.max(len, RANGE * 0.05D);
			ContaminationUtil.contaminate(entity, HazardType.DIGAMMA, ContaminationType.DIGAMMA, (float) (DIGAMMA / (dist * dist * dist)));
		}
	}
}
