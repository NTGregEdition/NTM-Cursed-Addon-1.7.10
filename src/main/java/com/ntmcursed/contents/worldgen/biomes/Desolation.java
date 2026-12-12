package com.ntmcursed.contents.worldgen.biomes;

import com.ntmcursed.contents.worldgen.AddonBiome;
import com.ntmcursed.contents.worldgen.AddonBiomes;
import com.ntmcursed.init.Wave2BombsRegistrar.LegacyBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import javax.annotation.Nullable;

/**
 * Desolation biome (outer Sellacity transition wasteland hills).
 */
public class Desolation extends AddonBiome {

	@SuppressWarnings("unchecked")
	public Desolation(String resource) {
		super(193, resource, "Desolation");
		this.setHeight(new Height(0.126F, 0.8004F));
		this.setTemperatureRainfall(1.5F, 0.7F);
		this.waterColorMultiplier = 0x2f2c17;

		this.spawnableCreatureList.clear();
		this.spawnableMonsterList.clear();
		this.spawnableMonsterList.add(new SpawnListEntry(EntityZombie.class, 65, 2, 4));
		this.spawnableMonsterList.add(new SpawnListEntry(EntitySkeleton.class, 100, 4, 4));
		this.spawnableCaveCreatureList.clear();
		this.spawnableWaterCreatureList.clear();

		this.theBiomeDecorator.treesPerChunk = -999;

		this.topBlock = LegacyBlocks.scorched_earth;
		this.field_150604_aj = 2;
		this.fillerBlock = LegacyBlocks.waste_dirt;
		this.field_76754_C = 2;

		this.postInit = new Runnable() {
			@Override
			public void run() {
				BiomeDictionary.registerBiomeType(Desolation.this, Type.DEAD, Type.DRY, Type.WASTELAND);
			}
		};
	}

	@Nullable
	@Override
	public GenLayer[] overrideGenLayers(long seed, GenLayer[] layers, int shaperIndex, int decoratorIndex, int shaperScale) {
		return AddonBiomes.barrens.overrideGenLayers(seed, layers, shaperIndex, decoratorIndex, shaperScale);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSkyColorByTemp(float currentTemperature) {
		return 0x5c5b66;
	}

	@Override
	public int getFogColor() {
		return 0x5c5b66;
	}

	@Override
	public float getFogStart(float original) {
		return original * 0.8F;
	}

	@Override
	public float getFogEnd(float original) {
		return original * 0.9F;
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
