package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.FalloutConfigJSON;
import com.hbm.config.FalloutConfigJSON.FalloutEntry;
import com.hbm.util.Tuple.Triplet;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class FalloutConfigInit {
	public static final List<FalloutEntry> entries = FalloutConfigJSON.entries;
	public static final List<FalloutEntry> digammaEntries = new ArrayList<>();
	public static final List<FalloutEntry> endoEntries = new ArrayList<>();
	private static boolean initialized = false;

	private static final Field MATCHES_MATERIAL;
	private static final Field PRIMARY_BLOCKS;

	static {
		try {
			MATCHES_MATERIAL = FalloutEntry.class.getDeclaredField("matchesMaterial");
			MATCHES_MATERIAL.setAccessible(true);
			PRIMARY_BLOCKS = FalloutEntry.class.getDeclaredField("primaryBlocks");
			PRIMARY_BLOCKS.setAccessible(true);
		} catch (NoSuchFieldException e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	@SuppressWarnings("unchecked")
	private static FalloutEntry entry(Block outBlock, int outMeta) {
		return new FalloutEntry().prim(new Triplet<Block, Integer, Integer>(outBlock, outMeta, 1));
	}

	@SuppressWarnings("unchecked")
	private static FalloutEntry entry(Block outBlock) {
		return entry(outBlock, 0);
	}

	public static void onInit() {
		if (initialized) return;
		initialized = true;

		digammaEntries.clear();
		endoEntries.clear();

		for (int i = 1; i <= 6; i++) {
			int meta = 6 - i;
			digammaEntries.add(entry(Wave2BombsRegistrar.digammitite, meta)
				.max(i * 7.5D)
				.mO(true)
				.sol(true)
				.mMa(Material.iron));
			digammaEntries.add(entry(Wave2BombsRegistrar.digammitite, meta)
				.max(i * 7.5D)
				.mO(true)
				.sol(true)
				.mMa(Material.rock));
		}

		endoEntries.add(entry(ModBlocks.frozen_grass)
			.max(6 * 7.5D)
			.mO(true)
			.sol(true)
			.mB(Blocks.grass));
		endoEntries.add(entry(ModBlocks.frozen_dirt)
			.max(6 * 7.5D)
			.mO(true)
			.sol(true)
			.mMa(Material.ground));
		endoEntries.add(entry(ModBlocks.frozen_log)
			.max(6 * 7.5D)
			.mO(true)
			.sol(true)
			.mB(Blocks.log));
		endoEntries.add(entry(ModBlocks.frozen_log)
			.max(6 * 7.5D)
			.mO(true)
			.sol(true)
			.mB(Blocks.log2));
		endoEntries.add(entry(ModBlocks.frozen_planks)
			.max(6 * 7.5D)
			.mO(true)
			.sol(true)
			.mB(Blocks.planks));

		removeByMatchingMaterial(Material.grass);
		removeByMatchingMaterial(Material.ground);
		removeByMatchingMaterial(Material.sand);
		removeByPrimary(ModBlocks.waste_trinitite);
		removeByPrimary(ModBlocks.waste_trinitite_red);

		entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_ice)
			.max(3 * 15.0D + 25.0D)
			.mO(true)
			.sol(true)
			.mMa(Material.ice));

		for (int i = 1; i <= 5; i++) {
			int m = 7 - i; // 6..2
			double mul = 1.0D / 5.0D * 3.0D;
			double offset = 50.0D;
			double maxDist = i * 15.0D * mul + offset;

			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_snow, m)
				.max(maxDist).mO(true).sol(true).mB(Blocks.snow_layer));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_gravel, m)
				.max(maxDist).mO(true).sol(true).mB(Blocks.gravel));
			entries.add(entry(ModBlocks.waste_trinitite_red, m)
				.c(0.05D).max(maxDist).mO(true).sol(true).mB(Blocks.sand).mM(1));
			entries.add(entry(ModBlocks.waste_trinitite, m)
				.c(0.05D).max(maxDist).mO(true).sol(true).mB(Blocks.sand).mM(0));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_sand_red, m)
				.max(maxDist).mO(true).sol(true).mB(Blocks.sand).mM(1));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_sand, m)
				.max(maxDist).mO(true).sol(true).mB(Blocks.sand).mM(0));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_sandstone, m)
				.max(maxDist).mO(true).sol(true).mB(Blocks.sandstone));
			entries.add(0, entry(Wave2BombsRegistrar.LegacyBlocks.waste_terracotta, m)
				.max(maxDist).mO(true).sol(true).mB(Blocks.hardened_clay));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_ice, m)
				.max(maxDist).mO(true).sol(true).mMa(Material.packedIce));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.waste_dirt, m)
				.max(maxDist).mO(true).sol(true).mMa(Material.ground));
			entries.add(entry(Wave2BombsRegistrar.LegacyBlocks.scorched_earth, m)
				.max(maxDist).mO(true).sol(true).mMa(Material.grass));
		}
	}

	static void removeByMatchingMaterial(Material material) {
		for (int i = 0; i < entries.size(); ) {
			FalloutEntry entry = entries.get(i);
			try {
				if (material.equals(MATCHES_MATERIAL.get(entry))) {
					entries.remove(i);
					continue;
				}
			} catch (IllegalAccessException e) {
				throw new LeafiaDevFlaw(e);
			}
			i++;
		}
	}

	@SuppressWarnings("unchecked")
	static void removeByPrimary(Block block) {
		for (int i = 0; i < entries.size(); ) {
			FalloutEntry entry = entries.get(i);
			try {
				Triplet<Block, Integer, Integer>[] primaryBlocks = (Triplet<Block, Integer, Integer>[]) PRIMARY_BLOCKS.get(entry);
				boolean doRemove = false;
				if (primaryBlocks != null) {
					for (Triplet<Block, Integer, Integer> tuple : primaryBlocks) {
						if (tuple != null && block.equals(tuple.getX())) {
							doRemove = true;
							break;
						}
					}
				}
				if (doRemove) {
					entries.remove(i);
					continue;
				}
			} catch (IllegalAccessException e) {
				throw new LeafiaDevFlaw(e);
			}
			i++;
		}
	}
}
