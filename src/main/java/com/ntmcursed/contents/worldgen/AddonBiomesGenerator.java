package com.ntmcursed.contents.worldgen;

import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.worldgen.biomes.Barrens;
import com.ntmcursed.contents.worldgen.biomes.Ruins;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Populate;
import net.minecraftforge.event.terraingen.WorldTypeEvent.InitBiomeGens;

/**
 * Hooks Forge's terrain generation bus to splice Wave 4C GenLayers into non-flat worlds
 * and suppress vanilla lake/lava pond population inside Barrens and Ruins biomes.
 */
public class AddonBiomesGenerator {

	@SubscribeEvent
	public void initLayers(InitBiomeGens evt) {
		if (!CursedConfig.enableSellacity) return;
		if (evt.worldType == WorldType.FLAT) return;
		GenLayer[] layers = evt.originalBiomeGens;
		if (layers == null || layers.length < 2) return;
		for (AddonBiome biome : AddonBiomes.ALL_BIOMES) {
			GenLayer[] copy = new GenLayer[layers.length];
			System.arraycopy(layers, 0, copy, 0, layers.length);
			GenLayer[] newLayer = biome.overrideGenLayers(evt.seed, copy, 0, 1, 4);
			if (newLayer != null) {
				layers = newLayer;
			}
		}
		evt.newBiomeGens = layers;
	}

	@SubscribeEvent
	public void onPopulateChunk(Populate evt) {
		if (evt.world == null) return;
		if (evt.world.getWorldInfo().getTerrainType() == WorldType.FLAT) return;
		BiomeGenBase biome = evt.world.getBiomeGenForCoords(evt.chunkX * 16 + 16, evt.chunkZ * 16 + 16);
		if (evt.type == Populate.EventType.LAKE || evt.type == Populate.EventType.LAVA) {
			if (biome instanceof Barrens || biome instanceof Ruins) {
				evt.setResult(Result.DENY);
			}
		}
	}

	@SubscribeEvent
	public void onInitMapGen(InitMapGenEvent evt) {
	}
}
