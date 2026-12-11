package com.ntmcursed.hooks.building;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.contents.building.generic.lined_asphalt.AsphaltBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** Mixin hooks for {@link com.hbm.blocks.generic.BlockSpeedy} to support painting lines onto asphalt. */
public final class SpeedyAsphaltHooks {

	private SpeedyAsphaltHooks() { }

	public static boolean isPlainAsphalt(Block block) {
		return block == ModBlocks.asphalt;
	}

	public static boolean onAsphaltActivated(Block block, World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (block == ModBlocks.asphalt) {
			return AsphaltBlock.paintBlock(world, x, y, z, player, side, hitX, hitY, hitZ);
		}
		return false;
	}
}
