package com.ntmcursed.contents.machines.research.amsp.analyzer;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.machine.MachineTooltip;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/** Multiblock Anti-Mass Spectrometer Analyzer (WIP). */
public class AMSPAnalyzerBlock extends AddonBlockDummyable implements ITooltipProvider {

	public AMSPAnalyzerBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName("iron_block");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addWIP(tooltip);
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 0, 3, 3, 3, 2, 2 };
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		int cx = x + dir.offsetX * o;
		int cz = z + dir.offsetZ * o;
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { 0, 3, 2, 2, 3, -3 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { 0, 3, 2, 2, -3, 3 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { -4, 4, 2, 2, 2, 2 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { -5, 6, 1, 1, 1, 1 }, this, dir);
	}

	@Override
	protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
		int cx = x + dir.offsetX * o;
		int cz = z + dir.offsetZ * o;
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { 0, 3, 2, 2, 3, -3 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { 0, 3, 2, 2, -3, 3 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { -4, 4, 2, 2, 2, 2 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { -5, 6, 1, 1, 1, 1 }, x, y, z, dir)) {
			return false;
		}
		return super.checkRequirement(world, x, y, z, dir, o);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new AMSPAnalyzerTE();
		}
		return null;
	}
}
