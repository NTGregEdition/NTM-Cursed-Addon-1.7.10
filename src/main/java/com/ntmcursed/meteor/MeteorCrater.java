package com.ntmcursed.meteor;

import java.util.ArrayList;
import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.particle.helper.ExplosionCreator;
import com.ntmcursed.dfc.explosion.DfcExplosion;
import com.ntmcursed.net.FxSender;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/** Crater and impact effects of a meteor, ported from Leafia's DebugBoomBlock.createMeteorCrater / createMeteorExplosionEffect. */
public final class MeteorCrater {

	public static final int RADIUS = 13;
	public static final int MAX_DEPTH = 8;

	private MeteorCrater() { }

	private static final class Debris {
		final int x;
		final int z;
		final Block block;
		final int meta;

		Debris(int x, int z, Block block, int meta) {
			this.x = x;
			this.z = z;
			this.block = block;
			this.meta = meta;
		}
	}

	public static void createCrater(World world, int cx, int cy, int cz) {

		List<Debris> debris = new ArrayList<Debris>();

		for(int ox = -RADIUS; ox <= RADIUS; ox++) {
			for(int oz = -RADIUS; oz <= RADIUS; oz++) {

				double horizontalDistance = Math.sqrt(ox * ox + oz * oz);
				double ratio = horizontalDistance / RADIUS;
				double depthRatio = Math.max(1 - ratio, 0);
				int depth = (int) Math.ceil(MAX_DEPTH * depthRatio) - world.rand.nextInt(2);

				if(depth <= 0) continue;

				int x = cx + ox;
				int z = cz + oz;
				int my = world.getHeightValue(x, z) - 1;

				for(int y = my; y > my - depth; y--) {

					if(y <= 0) break;

					if(world.rand.nextInt(5) == 0) {
						Block block = world.getBlock(x, y, z);
						if(block.getRenderType() != -1 && !block.getMaterial().isLiquid() && horizontalDistance > 0) {
							double dx = x - cx;
							double dy = y - cy;
							double dz = z - cz;
							double moveRatio = 1 - Math.sqrt(dx * dx + dy * dy + dz * dz) / RADIUS * 0.5;
							if(moveRatio > 0) {
								double moveAmt = Math.pow(moveRatio, 2) * RADIUS * (0.95 * world.rand.nextDouble() * 0.5) + RADIUS / 2D;
								int nx = (int) Math.floor(x + ox / horizontalDistance * moveAmt);
								int nz = (int) Math.floor(z + oz / horizontalDistance * moveAmt);
								debris.add(new Debris(nx, nz, block, world.getBlockMetadata(x, y, z)));
							}
						}
					}

					if(y < cy - MAX_DEPTH + MAX_DEPTH * 0.3) {
						world.setBlock(x, y, z, Blocks.lava);
					} else {
						world.setBlockToAir(x, y, z);
						if(y == my - depth + 1 && world.rand.nextInt(8) == 0) world.setBlock(x, y, z, Blocks.fire);
					}
				}

				for(int y = my - depth; y > my - depth - 3; y--) {

					if(y <= 0) break;

					if(DfcExplosion.isSolidCube(world.getBlock(x, y, z))) {
						int shade = (int) (Math.pow(Math.max(1 - ratio * 1.1, 0), 0.65) * 8);
						if(shade >= 6) {
							world.setBlock(x, y, z, world.rand.nextInt(50) == 0 ? ModBlocks.ore_tektite_osmiridium : ModBlocks.tektite);
						} else {
							world.setBlock(x, y, z, ModBlocks.sellafield_slaked, shade, 3);
						}
					}
				}
			}
		}

		for(Debris d : debris) {
			world.setBlock(d.x, world.getHeightValue(d.x, d.z), d.z, d.block, d.meta, 3);
		}
	}

	public static void createEffect(World world, double x, double y, double z) {

		FxSender.smokeShockwave(world, x, y, z, 3.0D, 5.0F, 200.0D, 12, 500.0D);

		ExplosionCreator.composeEffect(world, x, y, z, 10, 2F, 0.5F, 0F, 5, 16, 50, 0.5F, 3F, -2F, 0);
		ExplosionCreator.composeEffect(world, x, y, z, 10, 2F, 0.5F, 0F, 12, 8, 50, 1F, 3F, -2F, 0);
		ExplosionCreator.composeEffect(world, x, y, z, 10, 2F, 0.5F, 0F, 16, 4, 50, 1.2F, 3F, -2F, 0);

		FxSender.shake(world, x, y, z, 300.0D, "type=smooth", "preset=RUPTURE", "blurDulling*2", "duration/2", "speed/2", "intensity*1.5", "range=250");
		FxSender.shake(world, x, y, z, 300.0D, "type=simple", "preset=RUPTURE", "blurDulling*4", "intensity*1.5", "range=250");
	}
}
