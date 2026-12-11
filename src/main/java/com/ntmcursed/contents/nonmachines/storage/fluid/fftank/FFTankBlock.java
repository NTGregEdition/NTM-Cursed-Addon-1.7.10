package com.ntmcursed.contents.nonmachines.storage.fluid.fftank;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.machine.MachineTooltip;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.List;

/**
 * Multi-block Forge Fluid storage tank (WIP shell matching upstream).
 */
public class FFTankBlock extends AddonBlockDummyable implements ITooltipProvider {

	public FFTankBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setCreativeTab(MainRegistry.machineTab);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/lftr/pipe_silver");
	}

	@Override
	public int[] getDimensions() {
		return new int[]{2, 0, 1, 1, 1, 1};
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new FFTankTE(225000);
		} else if (meta >= 6) {
			return new TileEntityProxyCombo(true, false, true);
		}
		return null;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		MachineTooltip.addWIP(tooltip);
	}
}
