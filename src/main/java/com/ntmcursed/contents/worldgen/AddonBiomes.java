package com.ntmcursed.contents.worldgen;

import com.ntmcursed.contents.worldgen.biomes.Barrens;
import com.ntmcursed.contents.worldgen.biomes.Desolation;
import com.ntmcursed.contents.worldgen.biomes.Ruins;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater;

import java.util.ArrayList;
import java.util.List;

/**
 * Registry holder for Wave 4C custom biomes.
 * Initialized during FML init after HBM biomes claim their IDs so dynamic biome ID allocation never collides.
 */
public class AddonBiomes {
	public static final List<AddonBiome> ALL_BIOMES = new ArrayList<AddonBiome>();

	public static AddonBiome barrens;
	public static AddonBiome desolation;
	public static AddonBiome ruins;
	public static AddonBiome digamma;

	private static boolean inited = false;

	public static void init() {
		if (inited) return;
		inited = true;

		ALL_BIOMES.clear();
		barrens = new Barrens("barrens");
		desolation = new Desolation("outer_barrens");
		ruins = new Ruins("iturnedmcto7dtd");
		digamma = new DigammaCrater("digamma_crater");

		for (AddonBiome biome : ALL_BIOMES) {
			biome.postInit.run();
		}
	}
}
