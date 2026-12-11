package com.ntmcursed.contents.minerals;

import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

public class AddonOreBaked extends AddonOreBase {
	protected final String[] sideTextures;

	@SideOnly(Side.CLIENT)
	protected IIcon[] sideIcons;

	public AddonOreBaked(String s, int harvestLvl, String texture) {
		super(s, harvestLvl);
		this.setBlockTextureName(CursedAddon.MODID + ":" + texture);
		this.sideTextures = null;
	}

	public AddonOreBaked(String s, int harvestLvl, String[] sideTextures) {
		super(s, harvestLvl);
		if (sideTextures != null && sideTextures.length > 0) {
			this.setBlockTextureName(CursedAddon.MODID + ":" + sideTextures[0]);
			this.sideTextures = sideTextures.clone();
		} else {
			this.sideTextures = null;
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if (sideTextures != null) {
			sideIcons = new IIcon[sideTextures.length];
			for (int i = 0; i < sideTextures.length; i++) {
				sideIcons[i] = reg.registerIcon(CursedAddon.MODID + ":" + sideTextures[i]);
			}
			this.blockIcon = sideIcons[0];
		} else {
			super.registerBlockIcons(reg);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (sideIcons != null && sideIcons.length > 0) {
			return side < sideIcons.length ? sideIcons[side] : sideIcons[0];
		}
		return super.getIcon(side, meta);
	}
}
