package com.ntmcursed.hooks.building;

import api.hbm.block.IToolable.ToolType;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.nonmachines.storage.items.CrateLabelContainer;
import com.ntmcursed.contents.nonmachines.storage.items.CrateLabelGUI;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/** Static hooks for crate labelling mixins, isolating client-only GUI classes cleanly from dedicated servers. */
public final class CrateLabelHooks {

	public static final int GUI_ID_BASE = 1121;

	private CrateLabelHooks() { }

	public static boolean isLabelableCrate(Block block) {
		return block == ModBlocks.crate_iron
				|| block == ModBlocks.crate_steel
				|| block == ModBlocks.crate_tungsten
				|| block == ModBlocks.crate_desh;
	}

	/** Maps 1.7.10 ForgeDirection side (2..5) to 1.12 horizontal index (0=SOUTH, 1=WEST, 2=NORTH, 3=EAST). */
	public static int sideToHorizontalIndex(int side) {
		switch (side) {
			case 3: return 0; // SOUTH
			case 4: return 1; // WEST
			case 2: return 2; // NORTH
			case 5: return 3; // EAST
			default: return -1;
		}
	}

	public static ForgeDirection horizontalIndexToDirection(int index) {
		switch (Math.floorMod(index, 4)) {
			case 0: return ForgeDirection.SOUTH;
			case 1: return ForgeDirection.WEST;
			case 2: return ForgeDirection.NORTH;
			case 3: return ForgeDirection.EAST;
			default: return ForgeDirection.NORTH;
		}
	}

	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public static void addCrateTooltip(Block block, ItemStack stack, List list) {
		if (block == ModBlocks.crate_tungsten) {
			list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("tile.crate_tungsten.desc"));
		}
		if (isLabelableCrate(block)) {
			list.add(I18nUtil.resolveKey("desc.ntmcursed.crate_labelling"));
		}
	}

	public static boolean onCrateScrew(Block block, World world, EntityPlayer player, int x, int y, int z, int side, ToolType tool) {
		int hIdx = sideToHorizontalIndex(side);
		if (hIdx >= 0 && tool == ToolType.SCREWDRIVER && isLabelableCrate(block)) {
			if (!world.isRemote) {
				FMLNetworkHandler.openGui(player, CursedAddon.instance, GUI_ID_BASE + hIdx, world, x, y, z);
			}
			return true;
		}
		return false;
	}

	public static Container provideContainer(int id, EntityPlayer player, TileEntityCrateBase crate) {
		return new CrateLabelContainer(player.inventory, crate);
	}

	@SideOnly(Side.CLIENT)
	public static Object provideGUI(int id, EntityPlayer player, World world, int x, int y, int z, TileEntityCrateBase crate) {
		return new CrateLabelGUI(
				player.inventory,
				crate,
				world.getBlock(x, y, z),
				world.getBlockMetadata(x, y, z),
				id - GUI_ID_BASE
		);
	}
}
