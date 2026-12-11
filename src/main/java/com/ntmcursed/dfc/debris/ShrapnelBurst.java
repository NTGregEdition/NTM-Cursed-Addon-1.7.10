// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.debris;

import java.util.Random;

import com.ntmcursed.dfc.Frame;
import com.ntmcursed.dfc.debris.AbsorberShrapnelEntity.DebrisType;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** The pieces an absorber throws out of its front when it bursts. */
public final class ShrapnelBurst {

	private ShrapnelBurst() { }

	public static void spawn(World world, double x, double y, double z, ForgeDirection front) {

		for(int i = 0; i < 3; i++) spawn(world, DebrisType.BEAM, x, y, z, front);
		for(int i = 0; i < 2; i++) spawn(world, DebrisType.CORNER, x, y, z, front);
		spawn(world, DebrisType.CABLE, x, y, z, front);
		spawn(world, DebrisType.CORE, x, y, z, front);
		spawn(world, DebrisType.FRONT, x, y, z, front);
	}

	private static void spawn(World world, DebrisType type, double x, double y, double z, ForgeDirection front) {

		Random rand = world.rand;
		Frame mat = new Frame(x, y, z, front.offsetX, front.offsetY, front.offsetZ);
		AbsorberShrapnelEntity entity = new AbsorberShrapnelEntity(world, x, y, z, type);
		double forward = 0.35D;
		double spread = 0.15D;

		switch(type) {
		case CABLE:
			mat.rotateX(90.0D).rotateY(rand.nextInt(4) * 90);
			spread = 0.2D;
			break;
		case CORE:
			entity.motionX = rand.nextGaussian() * 0.05D;
			entity.motionY = rand.nextGaussian() * 0.05D;
			entity.motionZ = rand.nextGaussian() * 0.05D;
			world.spawnEntityInWorld(entity);
			return;
		case CORNER:
			mat.rotateX(rand.nextInt(4) * 90 - 45).rotateY(rand.nextInt(2) * 90 - 45);
			break;
		case FRONT:
			spread = 0.2D;
			break;
		case BEAM:
			int pick = rand.nextInt(12);
			if(pick < 8) mat.rotateY(Math.floorDiv(pick, 2) * 90).rotateX(Math.floorMod(pick, 2) * 90 - 45);
			else mat.rotateY((pick - 8) * 90 - 45);
			break;
		}

		double speed = (rand.nextDouble() + 1.0D) / 2.0D * forward;
		double upJitter = rand.nextGaussian() * spread;
		double rightJitter = rand.nextGaussian() * spread;

		entity.setPosition(x + mat.front[0] / 3.0D, y + mat.front[1] / 3.0D, z + mat.front[2] / 3.0D);
		entity.motionX = mat.front[0] * speed + mat.up[0] * upJitter + mat.right[0] * rightJitter;
		entity.motionY = mat.front[1] * speed + mat.up[1] * upJitter + mat.right[1] * rightJitter;
		entity.motionZ = mat.front[2] * speed + mat.up[2] * upJitter + mat.right[2] * rightJitter;
		world.spawnEntityInWorld(entity);
	}
}
