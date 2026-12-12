package com.ntmcursed.contents.worldgen.biomes;

import com.hbm.entity.mob.EntityRADBeast;
import com.ntmcursed.contents.worldgen.AddonBiome;
import com.ntmcursed.contents.worldgen.AddonBiomes;
import com.ntmcursed.contents.worldgen.biomes.effects.HasAcidicRain;
import com.ntmcursed.init.Wave2BombsRegistrar.LegacyBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerZoom;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Barrens biome (inner Sellacity region) with acidic rain and custom Perlin/GenLayer terrain injection.
 */
public class Barrens extends AddonBiome implements HasAcidicRain {

	@SuppressWarnings("unchecked")
	public Barrens(String resource) {
		super(192, resource, "Barrens");
		this.setHeight(new Height(0.126F, 0.004F));
		this.setTemperatureRainfall(1.5F, 0.7F);
		this.waterColorMultiplier = 0x2f2c17;

		this.spawnableCreatureList.clear();
		this.spawnableMonsterList.clear();
		this.spawnableMonsterList.add(new SpawnListEntry(EntityZombie.class, 65, 2, 4));
		// EntityGlowingOne does not exist in 1.7.10 HBM; EntityRADBeast is the closest glowing wasteland mob
		this.spawnableMonsterList.add(new SpawnListEntry(EntityRADBeast.class, 35, 3, 6));
		this.spawnableMonsterList.add(new SpawnListEntry(EntitySkeleton.class, 100, 4, 4));
		this.spawnableCaveCreatureList.clear();
		this.spawnableWaterCreatureList.clear();

		this.theBiomeDecorator.treesPerChunk = -999;

		this.topBlock = LegacyBlocks.scorched_earth;
		this.field_150604_aj = 4;
		this.fillerBlock = LegacyBlocks.waste_dirt;
		this.field_76754_C = 4;

		this.postInit = new Runnable() {
			@Override
			public void run() {
				BiomeDictionary.registerBiomeType(Barrens.this, Type.DEAD, Type.DRY, Type.WASTELAND);
			}
		};
	}

	@Nullable
	@Override
	public GenLayer[] overrideGenLayers(long seed, final GenLayer[] layers, final int shaperIndex, final int decoratorIndex, int shaperScale) {
		final NoiseGeneratorPerlin pawlin = new NoiseGeneratorPerlin(new Random(seed), 2);
		final NoiseGeneratorPerlin fract = new NoiseGeneratorPerlin(new Random(seed), 4);
		final int innerExponent = 4;
		final int exponent = 7;
		final int exponentP = 1;
		final int radius = 1 << (exponent - 1);
		final double sc0 = 0.001D * (1L << exponentP);
		final double div0 = 10.0D;
		final double div1 = 5.0D;

		GenLayer coreLayer = new GenLayer(seed) {
			@Override
			public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
				int rd = 1;
				int ds = 3;
				int ax = areaX - rd;
				int ay = areaY - rd;
				int aw = areaWidth + rd * 2;
				int ah = areaHeight + rd * 2;
				int[] map = IntCache.getIntCache(aw * ah);
				for (int x = 0; x < aw; x++) {
					for (int y = 0; y < ah; y++) {
						this.initChunkSeed(((long) ax + x) / ds, ((long) ay + y) / ds);
						double nz = sampleNoise(pawlin, fract, sc0, div0, div1,
								(((long) ax + x) << exponent) + (1 << exponent) / 2,
								(((long) ay + y) << exponent) + (1 << exponent) / 2);
						map[x + y * aw] = (this.nextInt(1) == 0
								&& this.nextInt(ds) == Math.floorMod((long) ax + x, ds)
								&& this.nextInt(ds) == Math.floorMod((long) ay + y, ds)
								&& nz > 0.0D) ? 1 : 0;
					}
				}
				int[] inbound = IntCache.getIntCache(areaWidth * areaHeight);
				for (int x = 0; x < areaWidth; x++) {
					for (int y = 0; y < areaHeight; y++) {
						int mx = x + rd;
						int my = (y + rd) * aw;
						boolean nope = true;
						if (map[mx + my] > 0) {
							nope = false;
							for (int ox = -rd; ox <= rd && !nope; ox++) {
								for (int oy = -rd; oy <= rd && !nope; oy++) {
									if (ox == 0 && oy == 0) continue;
									if (map[mx + my + ox + oy * aw] > 0) nope = true;
								}
							}
						}
						inbound[x + y * areaWidth] = nope ? 0 : 1;
					}
				}
				return inbound;
			}
		};

		final GenLayer zoomInner = GenLayerZoom.magnify(seed - 3350L, coreLayer, innerExponent);
		GenLayer sepaLayer = new GenLayer(seed) {
			@Override
			public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
				int rd = 1;
				int ax = areaX - rd;
				int ay = areaY - rd;
				int aw = areaWidth + rd * 2;
				int ah = areaHeight + rd * 2;
				int[] map = zoomInner.getInts(ax, ay, aw, ah);
				int[] inbound = IntCache.getIntCache(areaWidth * areaHeight);
				for (int x = 0; x < areaWidth; x++) {
					for (int y = 0; y < areaHeight; y++) {
						int mx = x + rd;
						int my = (y + rd) * aw;
						if (map[mx + my] > 0) {
							inbound[x + y * areaWidth] = (map[mx - 1 + my] > 0 && map[mx + 1 + my] > 0 && map[mx + my - aw] > 0 && map[mx + my + aw] > 0) ? 2 : 1;
						} else {
							inbound[x + y * areaWidth] = 0;
						}
					}
				}
				return inbound;
			}
		};

		final GenLayer zoom = GenLayerZoom.magnify(seed - 3350L + innerExponent, sepaLayer, exponent - innerExponent);
		GenLayer pawLayer = new GenLayer(-1L) {
			@Override
			public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
				int cw = areaWidth + radius * 2;
				int[] core = zoom.getInts(areaX - radius, areaY - radius, areaWidth + radius * 2, areaHeight + radius * 2);
				int[] map = IntCache.getIntCache(areaWidth * areaHeight);
				for (int x = 0; x < areaWidth; x++) {
					for (int y = 0; y < areaHeight; y++) {
						this.initChunkSeed((long) areaX + x, (long) areaY + y);
						int cx = x + radius;
						int cy = (y + radius) * cw;
						int n = 0;
						int mx = 0;
						for (int ox = -radius; ox <= radius; ox++) {
							for (int oy = -radius; oy <= radius; oy++) {
								mx++;
								if (core[cx + cy + ox + oy * cw] > 0) n++;
							}
						}
						double nz = sampleNoise(pawlin, fract, sc0, div0, div1, (long) areaX + x, (long) areaY + y);
						map[x + y * areaWidth] = (n / (mx / 20.0D) - Math.pow(-nz + 1.5D, 2.0D) / 4.0D > 0.0D)
								? (core[cx + cy] > 0 ? core[cx + cy] : 3)
								: 0;
					}
				}
				return map;
			}
		};

		final GenLayer zoom2 = GenLayerZoom.magnify(2250L, pawLayer, exponentP);
		final GenLayer zoom3 = GenLayerZoom.magnify(1952L, zoom2, Integer.numberOfTrailingZeros(shaperScale));

		final GenLayer decoratorBase = layers[decoratorIndex];
		final GenLayer shaperBase = layers[shaperIndex];

		layers[1] = new GenLayer(-1L) {
			@Override
			public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
				int[] biomes = decoratorBase.getInts(areaX, areaY, areaWidth, areaHeight);
				int[] map = zoom3.getInts(areaX, areaY, areaWidth, areaHeight);
				applyMappedBiomes(biomes, map, areaWidth, areaHeight);
				return biomes;
			}
		};

		layers[0] = new GenLayer(-1L) {
			@Override
			public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
				int[] biomes = shaperBase.getInts(areaX, areaY, areaWidth, areaHeight);
				int[] map = zoom2.getInts(areaX, areaY, areaWidth, areaHeight);
				applyMappedBiomes(biomes, map, areaWidth, areaHeight);
				return biomes;
			}
		};

		return layers;
	}

	private static double sampleNoise(NoiseGeneratorPerlin pawlin, NoiseGeneratorPerlin fract, double sc0, double div0, double div1, long x, long y) {
		double nz0 = Math.max(pawlin.func_151601_a(x / div0 * sc0, y / div0 * sc0) * 2.0D - 0.5D, 0.0D);
		double nz1 = fract.func_151601_a(x / div1 * 5.53D * sc0, y / div1 * 5.53D * sc0) * 0.1D * nz0;
		return nz0 + nz1;
	}

	private static void applyMappedBiomes(int[] biomes, int[] map, int areaWidth, int areaHeight) {
		for (int x = 0; x < areaWidth; x++) {
			for (int y = 0; y < areaHeight; y++) {
				int idx = x + y * areaWidth;
				int code = map[idx];
				if (code == 1) {
					biomes[idx] = AddonBiomes.barrens.biomeID;
				} else if (code == 2) {
					biomes[idx] = AddonBiomes.ruins.biomeID;
				} else if (code == 3) {
					biomes[idx] = AddonBiomes.desolation.biomeID;
				}
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSkyColorByTemp(float currentTemperature) {
		return 0xc05a39;
	}

	@Override
	public int getFogColor() {
		return 0xc05a39;
	}

	@Override
	public float getFogStart(float original) {
		return original * 0.2F;
	}

	@Override
	public float getFogEnd(float original) {
		return original * 0.6F;
	}

	@Override
	public int getBiomeGrassColorRaw() {
		return 0x3b3c34;
	}

	@Override
	public int getBiomeFoliageColorRaw() {
		return 0x56362a;
	}
}
