package com.ntmcursed.misc;

import com.ntmcursed.init.Wave2BombsRegistrar.LegacyBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import java.util.HashMap;
import java.util.Map;

/**
 * 1.7.10 backport of upstream {@code LeafiaBlockReplacer} mapping legacy waste &amp; oily coal
 * registry names onto addon {@link LegacyBlocks} and vanilla equivalents.
 */
public class LeafiaBlockReplacer {

	public static final class BlockMeta {
		public final Block block;
		public final int meta;

		public BlockMeta(Block block, int meta) {
			this.block = block;
			this.meta = meta;
		}
	}

	public interface SpecialReplacer {
		BlockMeta replace(String registryName, Block oldBlock, int meta);
	}

	public static final Map<String, Block> replacementMap = new HashMap<String, Block>();
	public static final Map<String, SpecialReplacer> specialReplacer = new HashMap<String, SpecialReplacer>();

	public static void addReplacementMap() {
		replacementMap.remove("hbm:waste_ice");
		replacementMap.remove("hbm:waste_snow");
		replacementMap.remove("hbm:waste_snow_block");
		replacementMap.remove("hbm:waste_dirt");
		replacementMap.remove("hbm:waste_gravel");
		replacementMap.remove("hbm:waste_sand");
		replacementMap.remove("hbm:waste_sandstone");
		replacementMap.remove("hbm:waste_sand_red");
		replacementMap.remove("hbm:waste_red_sandstone");
		replacementMap.remove("hbm:waste_terracotta");

		SpecialReplacer wasteReplacer = new SpecialReplacer() {
			@Override
			public BlockMeta replace(String reg, Block oldBlock, int meta) {
				Block newBlock = null;
				Block vanillaBlock = null;
				int vanillaMeta = 0;

				if ("hbm:waste_dirt".equals(reg)) {
					newBlock = LegacyBlocks.waste_dirt;
					vanillaBlock = Blocks.dirt;
				} else if ("hbm:waste_gravel".equals(reg)) {
					newBlock = LegacyBlocks.waste_gravel;
					vanillaBlock = Blocks.gravel;
				} else if ("hbm:waste_sand".equals(reg)) {
					newBlock = LegacyBlocks.waste_sand;
					vanillaBlock = Blocks.sand;
				} else if ("hbm:waste_sandstone".equals(reg)) {
					newBlock = LegacyBlocks.waste_sandstone;
					vanillaBlock = Blocks.sandstone;
				} else if ("hbm:waste_sand_red".equals(reg)) {
					newBlock = LegacyBlocks.waste_sand_red;
					vanillaBlock = Blocks.sand;
					vanillaMeta = 1;
				} else if ("hbm:waste_red_sandstone".equals(reg)) {
					newBlock = LegacyBlocks.waste_red_sandstone;
					vanillaBlock = Blocks.stained_hardened_clay;
					vanillaMeta = 1;
				} else if ("hbm:waste_terracotta".equals(reg)) {
					newBlock = LegacyBlocks.waste_terracotta;
					vanillaBlock = Blocks.hardened_clay;
				}

				if (newBlock == null) {
					return new BlockMeta(oldBlock, meta);
				}
				if (meta < 2) {
					return new BlockMeta(vanillaBlock, vanillaMeta);
				}
				return new BlockMeta(newBlock, meta);
			}
		};

		putIfNonNull("hbm:waste_ice", LegacyBlocks.waste_ice);
		putIfNonNull("hbm:waste_snow", LegacyBlocks.waste_snow);
		putIfNonNull("hbm:waste_snow_block", LegacyBlocks.waste_snow_block);
		specialReplacer.put("hbm:waste_dirt", wasteReplacer);
		specialReplacer.put("hbm:waste_gravel", wasteReplacer);
		specialReplacer.put("hbm:waste_sand", wasteReplacer);
		specialReplacer.put("hbm:waste_sandstone", wasteReplacer);
		specialReplacer.put("hbm:waste_sand_red", wasteReplacer);
		specialReplacer.put("hbm:waste_red_sandstone", wasteReplacer);
		specialReplacer.put("hbm:waste_terracotta", wasteReplacer);
		putIfNonNull("hbm:ore_coal_oil", LegacyBlocks.ore_coal_oil);
		putIfNonNull("hbm:ore_coal_oil_burning", LegacyBlocks.ore_coal_oil_burning);
	}

	private static void putIfNonNull(String key, Block block) {
		if (block != null) {
			replacementMap.put(key, block);
		}
	}

	public static BlockMeta replaceBlock(String registryName, Block currentBlock, int meta) {
		if (specialReplacer.containsKey(registryName)) {
			return specialReplacer.get(registryName).replace(registryName, currentBlock, meta);
		}
		Block replacement = replacementMap.get(registryName);
		if (replacement == null) {
			return new BlockMeta(currentBlock, meta);
		}
		return new BlockMeta(replacement, meta);
	}
}
