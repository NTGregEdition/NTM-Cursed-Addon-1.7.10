package com.ntmcursed.contents.worldgen;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Base class for Wave 4C custom biomes in Minecraft 1.7.10.
 * Handles dynamic non-colliding biome ID allocation (>= 190), custom fog/sky accessors,
 * and propagates {@code field_76754_C} filler metadata into chunk metadata arrays.
 */
public abstract class AddonBiome extends BiomeGenBase {
	public final String registryName;
	public Runnable postInit = new Runnable() {
		@Override
		public void run() { }
	};

	public static int allocateBiomeId(int preferredId) {
		BiomeGenBase[] array = BiomeGenBase.getBiomeGenArray();
		if (preferredId >= 190 && preferredId < array.length && array[preferredId] == null) {
			return preferredId;
		}
		for (int id = 190; id < array.length; id++) {
			if (array[id] == null) {
				return id;
			}
		}
		for (int id = 128; id < 190; id++) {
			if (array[id] == null) {
				return id;
			}
		}
		throw new IllegalStateException("No free 1.7.10 BiomeGenBase ID available in [0..255]!");
	}

	@Nullable
	public GenLayer[] overrideGenLayers(long seed, GenLayer[] layers, int shaperIndex, int decoratorIndex, int shaperScale) {
		return null;
	}

	public AddonBiome(int preferredId, String resource, String displayName) {
		super(allocateBiomeId(preferredId));
		this.registryName = resource;
		this.setBiomeName(displayName);
		AddonBiomes.ALL_BIOMES.add(this);
	}

	/**
	 * Returns fog color in Inverse-ARGB format [0xAA_RRGGBB] (00 = opaque, FF = transparent).
	 */
	public int getFogColor() {
		return 0xFF000000;
	}

	public float getFogDensity(float original) {
		return original;
	}

	public float getFogStart(float original) {
		return original;
	}

	public float getFogEnd(float original) {
		return original;
	}

	public int getBiomeGrassColorRaw() {
		return 0xFFFFFF;
	}

	public int getBiomeFoliageColorRaw() {
		return 0xFFFFFF;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBiomeGrassColor(int x, int y, int z) {
		return getBiomeGrassColorRaw();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBiomeFoliageColor(int x, int y, int z) {
		return getBiomeFoliageColorRaw();
	}

	@Override
	public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] metas, int x, int z, double noiseVal) {
		this.genAddonTerrain(world, rand, blocks, metas, x, z, noiseVal);
	}

	/**
	 * Mirrors vanilla 1.7.10 {@code genBiomeTerrain} while also preserving {@code field_76754_C} filler block metadata.
	 */
	protected final void genAddonTerrain(World world, Random rand, Block[] blocks, byte[] metas, int x, int z, double noiseVal) {
		Block top = this.topBlock;
		byte topMeta = (byte) (this.field_150604_aj & 255);
		Block filler = this.fillerBlock;
		byte fillerMeta = (byte) (this.field_76754_C & 255);
		int depth = -1;
		int soilDepth = (int) (noiseVal / 3.0D + 3.0D + rand.nextDouble() * 0.25D);
		int localZ = x & 15;
		int localX = z & 15;
		int colHeight = blocks.length / 256;

		for (int y = 255; y >= 0; --y) {
			int idx = (localX * 16 + localZ) * colHeight + y;

			if (y <= rand.nextInt(5)) {
				blocks[idx] = Blocks.bedrock;
				metas[idx] = 0;
			} else {
				Block current = blocks[idx];
				if (current != null && current.getMaterial() != Material.air) {
					if (current == Blocks.stone) {
						if (depth == -1) {
							if (soilDepth <= 0) {
								top = null;
								topMeta = 0;
								filler = Blocks.stone;
								fillerMeta = 0;
							} else if (y >= 59 && y <= 64) {
								top = this.topBlock;
								topMeta = (byte) (this.field_150604_aj & 255);
								filler = this.fillerBlock;
								fillerMeta = (byte) (this.field_76754_C & 255);
							}

							if (y < 63 && (top == null || top.getMaterial() == Material.air)) {
								if (this.getFloatTemperature(x, y, z) < 0.15F) {
									top = Blocks.ice;
									topMeta = 0;
								} else {
									top = Blocks.water;
									topMeta = 0;
								}
							}

							depth = soilDepth;

							if (y >= 62) {
								blocks[idx] = top;
								metas[idx] = topMeta;
							} else if (y < 56 - soilDepth) {
								top = null;
								filler = Blocks.stone;
								fillerMeta = 0;
								blocks[idx] = Blocks.gravel;
								metas[idx] = 0;
							} else {
								blocks[idx] = filler;
								metas[idx] = fillerMeta;
							}
						} else if (depth > 0) {
							--depth;
							blocks[idx] = filler;
							metas[idx] = fillerMeta;

							if (depth == 0 && filler == Blocks.sand) {
								depth = rand.nextInt(4) + Math.max(0, y - 63);
								filler = Blocks.sandstone;
								fillerMeta = 0;
							}
						}
					}
				} else {
					depth = -1;
				}
			}
		}
	}
}
