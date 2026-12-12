package com.ntmcursed.contents.worldgen.biomes;

import com.hbm.entity.mob.EntityRADBeast;
import com.ntmcursed.contents.worldgen.AddonBiome;
import com.ntmcursed.contents.worldgen.AddonBiomes;
import com.ntmcursed.contents.worldgen.biomes.effects.HasAcidicRain;
import com.ntmcursed.init.Wave2BombsRegistrar.LegacyBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Ruins biome (core Sellacity urban zone) with flattened smoothed terrain and road network generation.
 */
public class Ruins extends AddonBiome implements HasAcidicRain {

	@SuppressWarnings("unchecked")
	public Ruins(String resource) {
		super(194, resource, "Ruins");
		this.setHeight(new Height(0.1F, 0.0F));
		this.setTemperatureRainfall(1.52F, 0.85F);
		this.waterColorMultiplier = 0x2f2c17;

		this.spawnableCreatureList.clear();
		this.spawnableMonsterList.clear();
		this.spawnableMonsterList.add(new SpawnListEntry(EntityZombie.class, 65, 3, 6));
		this.spawnableMonsterList.add(new SpawnListEntry(EntityRADBeast.class, 35, 3, 6));
		// EntityZombie handles villager variants in 1.7.10
		this.spawnableMonsterList.add(new SpawnListEntry(EntityZombie.class, 88, 8, 14));
		this.spawnableMonsterList.add(new SpawnListEntry(EntitySkeleton.class, 100, 1, 2));
		this.spawnableCaveCreatureList.clear();
		this.spawnableWaterCreatureList.clear();

		this.theBiomeDecorator.treesPerChunk = -999;

		this.topBlock = LegacyBlocks.scorched_earth;
		this.field_150604_aj = 5;
		this.fillerBlock = LegacyBlocks.waste_dirt;
		this.field_76754_C = 5;

		this.postInit = new Runnable() {
			@Override
			public void run() {
				BiomeDictionary.registerBiomeType(Ruins.this, Type.DEAD, Type.DRY, Type.WASTELAND);
			}
		};
	}

	@Nullable
	@Override
	public GenLayer[] overrideGenLayers(long seed, GenLayer[] layers, int shaperIndex, int decoratorIndex, int shaperScale) {
		return AddonBiomes.barrens.overrideGenLayers(seed, layers, shaperIndex, decoratorIndex, shaperScale);
	}

	public final void generateBiomeTerrainRuins(World worldIn, Random rand, Block[] blocks, byte[] metas, int x, int z, double noiseVal) {
		int seaLevel = 63;
		Block top = this.topBlock;
		byte topMeta = (byte) (this.field_150604_aj & 255);
		Block filler = this.fillerBlock;
		byte fillerMeta = (byte) (this.field_76754_C & 255);
		int j = -1;
		int k = (int) (noiseVal / 3.0D + 3.0D + rand.nextDouble() * 0.25D);
		int cz = x & 15;
		int cx = z & 15;
		int colHeight = blocks.length / 256;
		int colOffset = (cx * 16 + cz) * colHeight;
		int targetHeight = 62;

		int smoothingRadius = 5;
		double ratio = 1.0D;
		WorldChunkManager chunkManager = worldIn.getWorldChunkManager();
		if (chunkManager != null) {
			int wx = (x & ~15) + cx;
			int wz = (z & ~15) + cz;
			BiomeGenBase[] nearby = chunkManager.getBiomeGenAt(null, wx - smoothingRadius, wz - smoothingRadius, smoothingRadius * 2 + 1, smoothingRadius * 2 + 1, false);
			if (nearby != null) {
				for (int i = 0; i < nearby.length; i++) {
					if (nearby[i] != AddonBiomes.ruins) {
						ratio = Math.max(0.0D, ratio - 1.0D / (smoothingRadius * smoothingRadius));
						if (ratio <= 0.0D) break;
					}
				}
			}
		}

		int height = 75;
		for (int y = 75; y >= 56; y--) {
			Block b = blocks[colOffset + y];
			if (b != null && b.getMaterial() != Material.air) {
				height = y;
				break;
			}
		}

		height = targetHeight + (int) ((height - targetHeight) * (1.0D - ratio * 0.75D));

		for (int y = 255; y >= 0; --y) {
			int idx = colOffset + y;
			if (y <= rand.nextInt(5)) {
				blocks[idx] = Blocks.bedrock;
				metas[idx] = 0;
			} else {
				if (y >= 56) {
					if (y > height) {
						blocks[idx] = Blocks.air;
						metas[idx] = 0;
					} else {
						blocks[idx] = Blocks.stone;
						metas[idx] = 0;
					}
				}
				Block cur = blocks[idx];

				if (cur == null || cur.getMaterial() == Material.air) {
					j = -1;
				} else if (cur == Blocks.stone) {
					if (j == -1) {
						if (k <= 0) {
							top = null;
							topMeta = 0;
							filler = Blocks.stone;
							fillerMeta = 0;
						} else if (y >= seaLevel - 4 && y <= seaLevel + 1) {
							top = this.topBlock;
							topMeta = (byte) (this.field_150604_aj & 255);
							filler = this.fillerBlock;
							fillerMeta = (byte) (this.field_76754_C & 255);
						}

						if (y < seaLevel && (top == null || top.getMaterial() == Material.air)) {
							if (this.getFloatTemperature(x, y, z) < 0.15F) {
								top = Blocks.ice;
							} else {
								top = Blocks.water;
							}
							topMeta = 0;
						}

						j = k;

						if (y >= seaLevel - 1) {
							blocks[idx] = top;
							metas[idx] = topMeta;
						} else if (y < seaLevel - 7 - k) {
							top = null;
							topMeta = 0;
							filler = Blocks.stone;
							fillerMeta = 0;
							blocks[idx] = Blocks.gravel;
							metas[idx] = 0;
						} else {
							blocks[idx] = filler;
							metas[idx] = fillerMeta;
						}
					} else if (j > 0) {
						--j;
						blocks[idx] = filler;
						metas[idx] = fillerMeta;

						if (j == 0 && filler == Blocks.sand && k > 1) {
							j = rand.nextInt(4) + Math.max(0, y - 63);
							filler = Blocks.sandstone;
							fillerMeta = 0;
						}
					}
				}
			}
		}
	}

	@Override
	public void genTerrainBlocks(World worldIn, Random rand, Block[] blocks, byte[] metas, int x, int z, double noiseVal) {
		this.generateBiomeTerrainRuins(worldIn, rand, blocks, metas, x, z, noiseVal);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSkyColorByTemp(float currentTemperature) {
		return 0x242318;
	}

	@Override
	public int getFogColor() {
		return 0x242318;
	}

	@Override
	public float getFogDensity(float original) {
		return Math.max(original, 0.75F);
	}

	@Override
	public int getBiomeGrassColorRaw() {
		return 0x0a0909;
	}

	@Override
	public int getBiomeFoliageColorRaw() {
		return 0x0a0909;
	}
}
