package com.ntmcursed.contents.minerals.legacy;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockPowder;
import com.ntmcursed.dev.blocks.blockbase.meta.IMetaPlacable;
import com.ntmcursed.dev.blocks.blockbase.meta.MetaPlacableItemBlock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;

import java.util.List;

public class LegacyWasteSnow extends AddonBlockPowder implements ICustomItemBlockProvider, IMetaPlacable {

	public static final int LEVELS = 7;

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public LegacyWasteSnow(Material mat, SoundType soundType, String name) {
		super(mat, soundType, name);
		this.setBlockTextureName(CursedAddon.MODID + ":contamination/snow/waste_snow_0");
	}

	@Override
	public ItemBlock provideItem() {
		return new MetaPlacableItemBlock(this);
	}

	@Override
	public String getTranslationKey(int meta) {
		return this.getUnlocalizedName() + "." + MathHelper.clamp_int(meta, 0, LEVELS - 1);
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
	}

	@Override
	@SuppressWarnings("unchecked")
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < LEVELS; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[LEVELS];
		for (int i = 0; i < LEVELS; i++) {
			icons[i] = reg.registerIcon(CursedAddon.MODID + ":contamination/snow/waste_snow_" + i);
		}
		this.blockIcon = icons[0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (icons != null) {
			return icons[MathHelper.clamp_int(meta, 0, icons.length - 1)];
		}
		return this.blockIcon;
	}
}
