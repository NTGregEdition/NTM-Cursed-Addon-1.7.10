package com.ntmcursed.contents.machines.reactors.rbmk.columns.realersim;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.rbmk.RBMKRodReaSim;
import com.hbm.tileentity.TileEntityProxyCombo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.List;

public class RBMKRealerSimBlock extends RBMKRodReaSim implements ITooltipProvider {

	public RBMKRealerSimBlock(boolean moderated, String name, String tex) {
		super(moderated);
		this.setBlockName(name);
		this.setBlockTextureName("ntmcursed:rbmk/" + tex);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister) {
		String base = this.getTextureName();
		this.blockIcon = iconRegister.registerIcon(base + "_side");
		this.textureTop = iconRegister.registerIcon(base + "_top");
		if (!this.hasOwnLid()) {
			this.coverTextureTop = iconRegister.registerIcon(base + "_cover_top");
			this.coverTextureSide = iconRegister.registerIcon(base + "_cover_side");
			this.glassTextureTop = iconRegister.registerIcon(base + "_glass_top");
			this.glassTextureSide = iconRegister.registerIcon(base + "_glass_side");
		}
		String hbmInnerPrefix = this.moderated ? "hbm:rbmk/rbmk_element_reasim_mod" : "hbm:rbmk/rbmk_element_reasim";
		this.inner = iconRegister.registerIcon(hbmInnerPrefix + "_inner");
		this.fuel = iconRegister.registerIcon(hbmInnerPrefix + "_fuel");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta >= offset) {
			return new RBMKRealerSimTE();
		}
		if (hasExtra(meta)) {
			return new TileEntityProxyCombo().inventory();
		}
		return null;
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		this.addStandardInfo(stack, player, list, ext);
	}
}
