package com.ntmcursed.hooks.bombs;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.GenericFiniteFluid;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.ntmcursed.contents.minerals.corium.ICoriumOre;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.init.Wave2BombsRegistrar;
import com.ntmcursed.unsorted.explosion_vnt.BlockAllocatorSteamExplosion;
import com.ntmcursed.unsorted.explosion_vnt.BlockMutatorCollapse;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public final class CoriumHooks {
	private static final ThreadLocal<Boolean> MIXING_GUARD = new ThreadLocal<Boolean>();

	private CoriumHooks() {
	}

	public static void onUpdateTick(GenericFiniteFluid self, World world, int x, int y, int z, Random rand) {
		boolean isBalefire = self == CursedBlocks.fluid_balecorium;
		ChunkRadiationManager.proxy.incrementRad(world, x, y, z, isBalefire ? 500.0F : 50.0F);
		if (!world.isRemote) {
			if (rand.nextInt(10) == 0) {
				if (rand.nextInt(3) <= (isBalefire ? 1 : 0)) {
					if (rand.nextInt(3) == 0) {
						if (isBalefire && Wave1ARegistrar.ore_corium_zetalite != null) {
							world.setBlock(x, y, z, Wave1ARegistrar.ore_corium_zetalite);
						} else if (!isBalefire && Wave1ARegistrar.ore_corium_chernobylite != null) {
							world.setBlock(x, y, z, Wave1ARegistrar.ore_corium_chernobylite);
						} else {
							world.setBlock(x, y, z, ModBlocks.block_corium);
						}
					} else {
						world.setBlock(x, y, z, ModBlocks.block_corium);
					}
				} else {
					world.setBlock(x, y, z, ModBlocks.block_corium_cobble);
				}
			}

			if (world.getGameRules().getGameRuleBooleanValue("doFireTick")) {
				Block fireBlock = isBalefire ? ModBlocks.balefire : Blocks.fire;
				int i = rand.nextInt(3);

				if (i > 0) {
					int bx = x;
					int by = y;
					int bz = z;
					for (int j = 0; j < i; ++j) {
						bx += rand.nextInt(3) - 1;
						by += 1;
						bz += rand.nextInt(3) - 1;
						if (by >= 0 && by < world.getHeight() && !world.blockExists(bx, by, bz)) {
							return;
						}
						Block b = world.getBlock(bx, by, bz);
						if (b.isAir(world, bx, by, bz)) {
							if (isSurroundingBlockFlammable(world, bx, by, bz)) {
								world.setBlock(bx, by, bz, fireBlock);
								return;
							}
						} else if (b.getMaterial().blocksMovement()) {
							return;
						} else if (isBalefire) {
							tryTransmuteRock(world, bx, by, bz, rand, true);
						}
					}
				} else {
					for (int k = 0; k < 3; ++k) {
						int bx = x + rand.nextInt(3) - 1;
						int by = y;
						int bz = z + rand.nextInt(3) - 1;
						if (by >= 0 && by < 256 && !world.blockExists(bx, by, bz)) {
							return;
						}
						if (world.isAirBlock(bx, by + 1, bz) && getCanBlockBurn(world, bx, by, bz)) {
							world.setBlock(bx, by + 1, bz, fireBlock);
						} else if (isBalefire) {
							tryTransmuteRock(world, bx, by, bz, rand, false);
						}
					}
				}
			}
		}
	}

	private static void tryTransmuteRock(World world, int x, int y, int z, Random rand, boolean excludeCorium) {
		Block block = world.getBlock(x, y, z);
		if (block == Blocks.cobblestone
				|| block == Blocks.stone
				|| block == Wave2BombsRegistrar.baleonitite
				|| block == Blocks.monster_egg
				|| block.getMaterial() == Material.rock) {
			if (excludeCorium && (block == ModBlocks.block_corium || block == ModBlocks.block_corium_cobble || block instanceof ICoriumOre)) {
				return;
			}
			int roll = rand.nextInt(3);
			int meta = (roll == 0) ? 2 : (roll == 1 ? 1 : 0);
			world.setBlock(x, y, z, Wave2BombsRegistrar.baleonitite, meta, 3);
		}
	}

	private static boolean isSurroundingBlockFlammable(World world, int x, int y, int z) {
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (getCanBlockBurn(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)) {
				return true;
			}
		}
		return false;
	}

	private static boolean getCanBlockBurn(World world, int x, int y, int z) {
		return y >= 0 && y < 256 && world.blockExists(x, y, z) && world.getBlock(x, y, z).getMaterial().getCanBurn();
	}

	public static void checkForMixing(World world, int x, int y, int z) {
		if (Boolean.TRUE.equals(MIXING_GUARD.get()) || world.isRemote) return;
		MIXING_GUARD.set(Boolean.TRUE);
		try {
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				int nx = x + dir.offsetX;
				int ny = y + dir.offsetY;
				int nz = z + dir.offsetZ;
				if (ny >= 0 && ny < 256 && world.blockExists(nx, ny, nz) && world.getBlock(nx, ny, nz).getMaterial() == Material.water) {
					int count = 0;
					for (int xo = -10; xo <= 10; xo++) {
						for (int yo = -10; yo <= 10; yo++) {
							for (int zo = -10; zo <= 10; zo++) {
								int cy = y + yo;
								if (cy >= 0 && cy < 256 && world.getBlock(x + xo, cy, z + zo).getMaterial() == Material.water) {
									count++;
								}
							}
						}
					}
					world.setBlockToAir(x, y, z);
					world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.explode", 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
					world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.fizz", 9.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
					ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5D, y + 0.5D, z + 0.5D, count / 40.0F + 12.0F);
					vnt.setBlockAllocator(new BlockAllocatorSteamExplosion(32));
					vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorCollapse()));
					vnt.setEntityProcessor(new EntityProcessorCrossSmooth(0.5D, 50.0F).setupPiercing(5.0F, 0.2F));
					vnt.setPlayerProcessor(new PlayerProcessorStandard());
					vnt.setSFX(new ExplosionEffectStandard());
					vnt.explode();
					break;
				}
			}
		} finally {
			MIXING_GUARD.remove();
		}
	}
}
