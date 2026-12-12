package com.ntmcursed.contents.debug.explosion_test;

import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IBomb;
import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.SmokeShockwaveParticle;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class DebugBoomBlock extends AddonBlockBase implements IBomb {
	public static final int radius = 13;
	public static final int maxDepth = 8;

	public DebugBoomBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return true;
	}

	@Override
	public BombReturnCode explode(World world, int x, int y, int z) {
		if (!world.isRemote) {
			createMeteorCrater(world, new BlockPos(x, y, z));
			createMeteorExplosionEffect(world, x + 0.5D, y + 0.5D, z + 0.5D);
		}
		return BombReturnCode.DETONATED;
	}

	public static void createMeteorCrater(World world, BlockPos pos) {
		int cx = pos.getX();
		int cz = pos.getZ();
		List<Pair<BlockPos, MetaBlock>> debris = new ArrayList<Pair<BlockPos, MetaBlock>>();
		for (int ox = -radius; ox <= radius; ox++) {
			for (int oz = -radius; oz <= radius; oz++) {
				double horizontalDistance = Math.sqrt(ox * ox + oz * oz);
				double ratio = horizontalDistance / radius;
				double depthRatio = Math.max(1.0D - ratio, 0.0D);
				int depth = (int) Math.ceil(maxDepth * depthRatio) - world.rand.nextInt(2);
				if (depth > 0) {
					int my = world.getHeightValue(cx + ox, cz + oz) - 1;
					for (int y = my; y > my - depth; y--) {
						if (y <= 0) {
							break;
						}
						int px = cx + ox;
						int pz = cz + oz;
						if (world.rand.nextInt(5) == 0 && horizontalDistance > 0.0D) {
							Block b = world.getBlock(px, y, pz);
							int meta = world.getBlockMetadata(px, y, pz);
							if (b.getRenderType() != -1 && !b.getMaterial().isLiquid()) {
								double ddx = px - pos.getX();
								double ddy = y - pos.getY();
								double ddz = pz - pos.getZ();
								double dist = Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz);
								double moveRatio = 1.0D - dist / radius * 0.5D;
								if (moveRatio > 0.0D) {
									double moveAmt = Math.pow(moveRatio, 2.0D) * radius * (0.95D * world.rand.nextDouble() * 0.5D) + radius / 2.0D;
									BlockPos newPos = new BlockPos(
											px + (int) Math.round(ox / horizontalDistance * moveAmt),
											y,
											pz + (int) Math.round(oz / horizontalDistance * moveAmt)
									);
									debris.add(new Pair<BlockPos, MetaBlock>(newPos, new MetaBlock(b, meta)));
								}
							}
						}
						if (y < pos.getY() - maxDepth + maxDepth * 0.3D) {
							world.setBlock(px, y, pz, Blocks.lava);
						} else {
							world.setBlockToAir(px, y, pz);
							if (y == my - depth + 1 && world.rand.nextInt(8) == 0) {
								world.setBlock(px, y, pz, Blocks.fire);
							}
						}
					}
					for (int y = my - depth; y > my - depth - 3; y--) {
						if (y <= 0) {
							break;
						}
						int px = cx + ox;
						int pz = cz + oz;
						if (LeafiaUtil.isSolidVisibleCube(world, px, y, pz)) {
							int shade = (int) (Math.pow(Math.max(1.0D - ratio * 1.1D, 0.0D), 0.65D) * 8.0D);
							if (shade >= 6) {
								if (world.rand.nextInt(50) == 0) {
									world.setBlock(px, y, pz, ModBlocks.ore_tektite_osmiridium);
								} else {
									world.setBlock(px, y, pz, ModBlocks.tektite);
								}
							} else {
								world.setBlock(px, y, pz, ModBlocks.sellafield_slaked, shade, 3);
							}
						}
					}
				}
			}
		}
		for (Pair<BlockPos, MetaBlock> pair : debris) {
			BlockPos target = pair.getKey();
			int ty = world.getHeightValue(target.getX(), target.getZ());
			MetaBlock mb = pair.getValue();
			world.setBlock(target.getX(), ty, target.getZ(), mb.block, mb.meta, 3);
		}
	}

	public static void createMeteorExplosionEffect(World world, double x, double y, double z) {
		SmokeShockwaveParticle particle = new SmokeShockwaveParticle();
		particle.emit(Vec3.createVectorHelper(x, y, z), Vec3.createVectorHelper(0.0D, 1.0D, 0.0D), world.provider.dimensionId, 500);
		ExplosionCreator.composeEffect(world, x, y, z, 10, 2.0F, 0.5F, 0.0F, 5, 16, 50, 0.5F, 3.0F, -2.0F, 0.0F);
		ExplosionCreator.composeEffect(world, x, y, z, 10, 2.0F, 0.5F, 0.0F, 12, 8, 50, 1.0F, 3.0F, -2.0F, 0.0F);
		ExplosionCreator.composeEffect(world, x, y, z, 10, 2.0F, 0.5F, 0.0F, 16, 4, 50, 1.2F, 3.0F, -2.0F, 0.0F);

		CursedNet.wrapper.sendToAllAround(
				new ShakecamPacket(new String[]{
						"type=smooth",
						"preset=RUPTURE",
						"blurDulling*2",
						"duration/2",
						"speed/2",
						"intensity*1.5",
						"range=250"
				}).setPos(new BlockPos(x, y, z)),
				new TargetPoint(world.provider.dimensionId, x, y, z, 300.0D)
		);
		CursedNet.wrapper.sendToAllAround(
				new ShakecamPacket(new String[]{
						"type=simple",
						"preset=RUPTURE",
						"blurDulling*4",
						"intensity*1.5",
						"range=250"
				}).setPos(new BlockPos(x, y, z)),
				new TargetPoint(world.provider.dimensionId, x, y, z, 300.0D)
		);
	}
}
