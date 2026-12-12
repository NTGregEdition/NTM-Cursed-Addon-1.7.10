package com.ntmcursed.hooks.pwr;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.init.Wave2PwrCoreRegistrar.PWR;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * Runtime hooks invoked by PWR worldgen/loot/radiation mixins and shared PWR block helpers.
 */
public final class PWRHooks {

	@FunctionalInterface
	public interface SurfaceGenHook {
		void onGenerateSurface(World world, Random rand, int blockX, int blockZ);
	}

	private static final List<SurfaceGenHook> SURFACE_GEN_HOOKS = new CopyOnWriteArrayList<SurfaceGenHook>();
	private static volatile Predicate<BiomeGenBase> structureSuppressPredicate;

	private PWRHooks() {
	}

	public static void registerSurfaceGenHook(SurfaceGenHook hook) {
		if (hook != null && !SURFACE_GEN_HOOKS.contains(hook)) {
			SURFACE_GEN_HOOKS.add(hook);
		}
	}

	public static void setStructureSuppressPredicate(Predicate<BiomeGenBase> predicate) {
		structureSuppressPredicate = predicate;
	}

	public static void onGenerateSurface(World world, Random rand, int blockX, int blockZ) {
		if (world == null || rand == null) {
			return;
		}
		for (SurfaceGenHook hook : SURFACE_GEN_HOOKS) {
			hook.onGenerateSurface(world, rand, blockX, blockZ);
		}
	}

	public static boolean shouldSuppressStructures(World world, int chunkX, int chunkZ) {
		Predicate<BiomeGenBase> predicate = structureSuppressPredicate;
		if (predicate == null || world == null) {
			return false;
		}
		int centerX = (chunkX << 4) + 8;
		int centerZ = (chunkZ << 4) + 8;
		BiomeGenBase biome = world.getBiomeGenForCoords(centerX, centerZ);
		return biome != null && predicate.test(biome);
	}

	public static Block replaceBunkerBlock(Block block) {
		if (CursedConfig.disableAddonPWR || block == null) {
			return block;
		}
		if (block == ModBlocks.pwr_fuel) {
			return PWR.element_old;
		}
		if (block == ModBlocks.pwr_control) {
			return PWR.control;
		}
		if (block == ModBlocks.pwr_channel) {
			return PWR.channel;
		}
		return block;
	}

	public static void rewriteChestContent(WeightedRandomChestContent content) {
		if (CursedConfig.disableAddonPWR || content == null || content.theItemId == null || PWR.element == null) {
			return;
		}
		if (Block.getBlockFromItem(content.theItemId.getItem()) == ModBlocks.pwr_fuel) {
			int count = Math.max(1, content.theItemId.stackSize);
			content.theItemId = new ItemStack(PWR.element, count, 0);
		}
	}

	public static void onRadResistantAdded(World world, int x, int y, int z) {
		if (ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
	}

	public static void onRadResistantBreak(World world, int x, int y, int z) {
		if (ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void addRadShieldTooltip(Block block, List tooltip) {
		if (tooltip == null) {
			return;
		}
		tooltip.add(EnumChatFormatting.DARK_GREEN + "[" + I18nUtil.resolveKey("trait.radshield") + "]");
		float resistance = block.getExplosionResistance(null);
		if (resistance > 50.0F) {
			tooltip.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.blastres", resistance));
		}
	}
}
