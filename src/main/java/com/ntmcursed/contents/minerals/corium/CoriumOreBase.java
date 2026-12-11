package com.ntmcursed.contents.minerals.corium;

import com.hbm.handler.radiation.ChunkRadiationManager;
import com.ntmcursed.contents.minerals.AddonOreBaked;
import net.minecraft.world.World;

import java.util.Random;

public class CoriumOreBase extends AddonOreBaked implements ICoriumOre {
	public static int rads = 450;

	public CoriumOreBase(String s, int harvestLvl, String texture) {
		super(s, harvestLvl, "resources/ores/corium/" + texture);
		this.setTickRandomly(true);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (!world.isRemote) {
			float current = ChunkRadiationManager.proxy.getRadiation(world, x, y, z);
			if (current < rads) {
				float add = Math.min(rads / 10.0F, rads - current);
				ChunkRadiationManager.proxy.incrementRad(world, x, y, z, add);
			}
			world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
		}
	}

	@Override
	public int tickRate(World world) {
		return 60 + world.rand.nextInt(500);
	}
}
