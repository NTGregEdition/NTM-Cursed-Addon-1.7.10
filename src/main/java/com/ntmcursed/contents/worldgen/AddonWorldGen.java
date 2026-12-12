package com.ntmcursed.contents.worldgen;

import com.hbm.main.MainRegistry;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.contents.worldgen.NTMStructBuffer.StructData;
import com.ntmcursed.contents.worldgen.NTMStructBuffer.StructLoader;
import com.ntmcursed.contents.worldgen.lib.SellacityRoadChunk;
import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Generates Sellacity asphalt road networks inside the {@link Ruins} biome.
 */
public class AddonWorldGen implements IWorldGenerator {
	private final Random rand = new Random();
	public static int roadWidth = 7;
	private final Map<Pair<Integer, Integer>, SellacityRoadChunk> chunks = new HashMap<Pair<Integer, Integer>, SellacityRoadChunk>();

	private void setRandomSeed(World world, int chunkX, int chunkZ) {
		rand.setSeed(world.getSeed() + world.provider.dimensionId);
		final long i = rand.nextLong() / 2L * 2L + 1L;
		final long j = rand.nextLong() / 2L * 2L + 1L;
		rand.setSeed((long) chunkX * i + (long) chunkZ * j ^ world.getSeed());
	}

	private static int pmod(int x, int y) {
		return (y + (x % y)) % y;
	}

	public SellacityRoadChunk getNoiseMap(World world, int nx, int ny) {
		int mx = Math.floorDiv(nx, SellacityRoadChunk.size);
		int my = Math.floorDiv(ny, SellacityRoadChunk.size);
		Pair<Integer, Integer> chunkPos = new Pair<Integer, Integer>(mx, my);
		setRandomSeed(world, mx, my);
		SellacityRoadChunk existing = chunks.get(chunkPos);
		if (existing == null) {
			existing = new SellacityRoadChunk(rand);
			chunks.put(chunkPos, existing);
		}
		return existing;
	}

	public int getNoiseValue(World world, int nx, int ny) {
		int nox = Math.floorMod(nx, SellacityRoadChunk.size);
		int noy = Math.floorMod(ny, SellacityRoadChunk.size);
		SellacityRoadChunk chunk = getNoiseMap(world, nx, ny);
		return chunk.data[chunk.index(nox, noy)];
	}

	public void genByRoadCoords(int rx, int rz, int cx, int cz, World world) {
		int cellX = Math.floorDiv(rx, roadWidth);
		int cellZ = Math.floorDiv(rz, roadWidth);
		if (getNoiseValue(world, cellX, cellZ) == 1) {
			boolean n = getNoiseValue(world, cellX, cellZ - 1) == 1;
			boolean s = getNoiseValue(world, cellX, cellZ + 1) == 1;
			boolean w = getNoiseValue(world, cellX - 1, cellZ) == 1;
			boolean e = getNoiseValue(world, cellX + 1, cellZ) == 1;
			StructData road;
			ForgeDirection face = ForgeDirection.NORTH;
			if (n && s && w && e) {
				road = StructLoader.structs.get("roads/road_cross");
			} else if (s && w && e) {
				road = StructLoader.structs.get("roads/road_t");
			} else if (n && w && e) {
				road = StructLoader.structs.get("roads/road_t");
				face = ForgeDirection.SOUTH;
			} else if (n && w && s) {
				road = StructLoader.structs.get("roads/road_t");
				face = ForgeDirection.EAST;
			} else if (n && e && s) {
				road = StructLoader.structs.get("roads/road_t");
				face = ForgeDirection.WEST;
			} else if (s && e) {
				road = StructLoader.structs.get("roads/road_curve");
			} else if (n && w) {
				road = StructLoader.structs.get("roads/road_curve");
				face = ForgeDirection.SOUTH;
			} else if (w && s) {
				road = StructLoader.structs.get("roads/road_curve");
				face = ForgeDirection.EAST;
			} else if (n && e) {
				road = StructLoader.structs.get("roads/road_curve");
				face = ForgeDirection.WEST;
			} else {
				road = StructLoader.structs.get("roads/road_straight");
				if (w || e) {
					face = ForgeDirection.EAST;
				}
			}

			if (road != null && road.buf != null) {
				int centerX = rx + roadWidth / 2;
				int centerZ = rz + roadWidth / 2;
				int centerY = world.getHeightValue(centerX, centerZ);
				NTMStructBuffer.fromMetadata(road).rotateToFace(face).build(world, centerX, centerY, centerZ);
			}
		}
	}

	@Override
	public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		if (world == null || world.provider.dimensionId != 0) return;
		if (world.getWorldInfo().getTerrainType() == WorldType.FLAT) return;
		if (AddonBiomes.ruins == null) return;
		try {
			int minX = chunkX * 16;
			int minZ = chunkZ * 16;
			if (world.getBiomeGenForCoords(minX + 8, minZ + 8) == AddonBiomes.ruins) {
				int lx = (16 + pmod(minX, roadWidth) - roadWidth) / roadWidth;
				int lz = (16 + pmod(minZ, roadWidth) - roadWidth) / roadWidth;
				int sx = minX - pmod(minX, roadWidth);
				int sz = minZ - pmod(minZ, roadWidth);
				for (int xo = 0; xo <= lx; xo++) {
					for (int zo = 0; zo <= lz; zo++) {
						genByRoadCoords(sx + xo * roadWidth, sz + zo * roadWidth, chunkX, chunkZ, world);
					}
				}
			}
		} catch (Throwable t) {
			MainRegistry.logger.error("LCA Worldgen Error", t);
		}
	}
}
