package com.ntmcursed.hooks.bombs;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.FalloutConfigJSON.FalloutEntry;
import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.entity.item.EntityFallingBlockNT;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.init.FalloutConfigInit;
import com.ntmcursed.savedata.FalloutSavedData;
import com.ntmcursed.savedata.FalloutSavedData.FalloutData;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public final class FalloutHooks {
	/** Optional supplier wired by later waves when digamma biome is ported. */
	public static Supplier<BiomeGenBase> digammaBiomeSupplier = null;

	private FalloutHooks() {
	}

	public static void onFalloutFinished(EntityFalloutRain entity, boolean digammaFallout, boolean endothermicFallout) {
		if (!entity.worldObj.isRemote && !digammaFallout && !endothermicFallout) {
			double radius = entity.getScale();
			FalloutSavedData saved = FalloutSavedData.forWorld(entity.worldObj);
			saved.syncTimer = 0;
			saved.falloutMap.add(new FalloutData(Vec3.createVectorHelper(entity.posX, 0.0D, entity.posZ), radius));
			saved.markDirty();
		}
	}

	public static BiomeGenBase getBiomeChange(double distPercent, int scale, BiomeGenBase original, boolean digammaFallout, boolean endothermicFallout) {
		if (digammaFallout) {
			return digammaBiomeSupplier != null ? digammaBiomeSupplier.get() : null;
		}
		if (endothermicFallout) {
			return null;
		}
		return EntityFalloutRain.getBiomeChange(distPercent, scale, original);
	}

	public static void stompEndothermic(World world, Random rand, int x, int z, double distPercent, int floodHeight) {
		int solidDepth = 0;
		List<FalloutEntry> entries = FalloutConfigInit.endoEntries;
		float stonebrickRes = Blocks.stonebrick.getExplosionResistance(null);

		for (int y = 255; y >= 0; y--) {
			if (solidDepth >= 3) return;
			Block block = world.getBlock(x, y, z);
			if (block.getMaterial() == Material.air || block == ModBlocks.fallout || block == CursedBlocks.fluid_lox) {
				continue;
			}
			int meta = world.getBlockMetadata(x, y, z);

			if (solidDepth == 0) {
				for (int i = y + 1; i < floodHeight && i < 256; i++) {
					if (!world.getBlock(x, i, z).getMaterial().isSolid()) {
						world.setBlock(x, i, z, CursedBlocks.fluid_lox, 0, 3);
					}
				}
			}

			boolean transformed = false;
			for (int i = 0, entriesSize = entries.size(); i < entriesSize; i++) {
				FalloutEntry entry = entries.get(i);
				if (entry.eval(world, x, y, z, block, meta, distPercent)) {
					if (entry.isSolid()) solidDepth++;
					transformed = true;
					break;
				}
			}

			handleOverhangCollapse(world, x, y, z, block, distPercent, solidDepth, transformed, stonebrickRes);

			if (!transformed && block.isNormalCube()) {
				solidDepth++;
			}
		}
	}

	public static void stompDigamma(World world, Random rand, int x, int z, double distPercent) {
		distPercent *= 5.0D;
		if (distPercent > 100.0D) return;

		int solidDepth = 0;
		List<FalloutEntry> entries = FalloutConfigInit.digammaEntries;
		float stonebrickRes = Blocks.stonebrick.getExplosionResistance(null);

		for (int y = 255; y >= 0; y--) {
			if (solidDepth >= 3) return;
			Block block = world.getBlock(x, y, z);
			if (block.getMaterial() == Material.air || block == ModBlocks.fallout || block == ModBlocks.fire_digamma) {
				continue;
			}
			int meta = world.getBlockMetadata(x, y, z);

			int upY = y + 1;
			if (distPercent < 65.0D && (rand.nextInt(3) == 0 || block.isFlammable(world, x, y, z, ForgeDirection.UP))) {
				if (upY < 256 && world.isAirBlock(x, upY, z) && rand.nextInt(5) == 0) {
					world.setBlock(x, upY, z, ModBlocks.fire_digamma, 0, 3);
				}
			}

			boolean transformed = false;
			for (int i = 0, entriesSize = entries.size(); i < entriesSize; i++) {
				FalloutEntry entry = entries.get(i);
				if (entry.eval(world, x, y, z, block, meta, distPercent)) {
					if (entry.isSolid()) solidDepth++;
					transformed = true;
					break;
				}
			}

			if (!transformed && block.isOpaqueCube() && block.renderAsNormalBlock()
					&& rand.nextInt(80) + 20 >= Math.pow(distPercent / 100.0D, 4.0D) * 100.0D) {
				if (y > 0) {
					world.setBlock(x, y, z, ModBlocks.ash_digamma, 0, 3);
					solidDepth++;
				}
				transformed = true;
			}

			handleOverhangCollapse(world, x, y, z, block, distPercent, solidDepth, transformed, stonebrickRes);

			if (!transformed && block.isNormalCube()) {
				solidDepth++;
			}
		}
	}

	private static void handleOverhangCollapse(World world, int x, int y, int z, Block block, double distPercent,
											   int solidDepth, boolean transformed, float stonebrickRes) {
		if (!transformed && distPercent < 65.0D && y > 0 && !(block instanceof BlockDummyable)) {
			float hardness = block.getBlockHardness(world, x, y, z);
			if (hardness >= 0.0F && hardness <= stonebrickRes && world.getBlock(x, y - 1, z) == Blocks.air) {
				for (int i = 0; i <= solidDepth; i++) {
					int yy = y + i;
					if (yy >= 256) break;
					Block bAt = world.getBlock(x, yy, z);
					if (bAt == Blocks.air || bAt.isAir(world, x, yy, z)) continue;
					float h = bAt.getBlockHardness(world, x, yy, z);
					if (h >= 0.0F && h <= stonebrickRes) {
						EntityFallingBlockNT falling = new EntityFallingBlockNT(
								world, x + 0.5D, yy + 0.5D, z + 0.5D, bAt, world.getBlockMetadata(x, yy, z)
						);
						falling.canDrop = false;
						world.spawnEntityInWorld(falling);
					}
				}
			}
		}
	}
}
