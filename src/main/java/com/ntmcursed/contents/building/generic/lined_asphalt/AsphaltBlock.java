package com.ntmcursed.contents.building.generic.lined_asphalt;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.init.Wave1ERegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

public class AsphaltBlock extends AddonBlockBase {

	public AsphaltBlock(Material m, String s) {
		super(m, s);
	}

	private static boolean isWhiteDye(ItemStack stack) {
		if (stack == null) return false;
		if (stack.getItem() == Items.dye && stack.getItemDamage() == 15) return true;
		int whiteId = OreDictionary.getOreID("dyeWhite");
		for (int id : OreDictionary.getOreIDs(stack)) {
			if (id == whiteId) return true;
		}
		return false;
	}

	public static boolean paintBlock(World world, int x, int y, int z, EntityPlayer player, int facing, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (!isWhiteDye(stack)) return false;

		if (world.isRemote) return true;

		float hx = hitX - 0.5F;
		float hz = hitZ - 0.5F;

		String current = "";
		Block existing = world.getBlock(x, y, z);
		if (existing instanceof LinedAsphaltBlock) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof LinedAsphaltTE) {
				current = ((LinedAsphaltTE) te).pattern;
			}
		}

		LinedAsphaltBlock.AsphaltLine line = new LinedAsphaltBlock.AsphaltLine(current);
		boolean xAxis = Math.abs(hx) > Math.abs(hz);
		// 1.7.10 has no offhand: sneak-click draws center axis lines (x/z), normal click draws edge lines (n/s/w/e)
		if (player.isSneaking()) {
			if (xAxis) {
				line.x = true;
			} else {
				line.z = true;
			}
		} else {
			if (xAxis) {
				if (hx > 0) line.e = true;
				else line.w = true;
			} else {
				if (hz < 0) line.n = true;
				else line.s = true;
			}
		}

		String nextPattern = LinedAsphaltBlock.canonicalPattern(line.toString());
		if (nextPattern.isEmpty()) {
			if (existing != ModBlocks.asphalt) {
				world.setBlock(x, y, z, ModBlocks.asphalt, 0, 3);
			}
			return true;
		}

		if (Wave1ERegistrar.asphalt_lined == null) return false;

		if (existing != Wave1ERegistrar.asphalt_lined) {
			world.setBlock(x, y, z, Wave1ERegistrar.asphalt_lined, 0, 3);
		}
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof LinedAsphaltTE) {
			LinedAsphaltTE asphaltTE = (LinedAsphaltTE) te;
			asphaltTE.setPattern(nextPattern);
		}
		return true;
	}
}
