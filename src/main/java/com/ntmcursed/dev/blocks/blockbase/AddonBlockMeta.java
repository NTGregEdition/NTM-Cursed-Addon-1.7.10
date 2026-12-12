package com.ntmcursed.dev.blocks.blockbase;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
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

import java.util.List;

public class AddonBlockMeta extends AddonBlockBase implements ICustomItemBlockProvider, IMetaPlacable {
	protected final int metaCount;
	protected final boolean showMetaInCreative;
	protected final String[] simpleTextures;

	@SideOnly(Side.CLIENT)
	protected IIcon[] icons;

	public AddonBlockMeta(Material m, String s) {
		this(m, s, (short) 1, true);
	}

	public AddonBlockMeta(Material m, SoundType sound, String s) {
		this(m, sound, s, (short) 1);
	}

	public AddonBlockMeta(Material m, SoundType sound, String s, short metaCount) {
		super(m, sound, s);
		this.metaCount = Math.max(1, metaCount);
		this.showMetaInCreative = true;
		this.simpleTextures = null;
	}

	public AddonBlockMeta(Material m, String s, short metaCount, boolean showMetaInCreative) {
		super(m, s);
		this.metaCount = Math.max(1, metaCount);
		this.showMetaInCreative = showMetaInCreative;
		this.simpleTextures = null;
	}

	public AddonBlockMeta(Material m, SoundType sound, String s, String... simpleModelTextures) {
		super(m, sound, s);
		this.simpleTextures = (simpleModelTextures != null && simpleModelTextures.length > 0) ? simpleModelTextures : null;
		this.metaCount = this.simpleTextures != null ? this.simpleTextures.length : 1;
		this.showMetaInCreative = true;
	}

	@Override
	public ItemBlock provideItem() {
		return new MetaPlacableItemBlock(this);
	}

	@Override
	public String getTranslationKey(int meta) {
		return this.getUnlocalizedName() + (metaCount > 1 ? "." + meta : "");
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
	}

	@Override
	@SuppressWarnings("unchecked")
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		int limit = showMetaInCreative ? metaCount : 1;
		for (int i = 0; i < limit; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if (simpleTextures != null) {
			icons = new IIcon[simpleTextures.length];
			for (int i = 0; i < simpleTextures.length; i++) {
				String tex = simpleTextures[i];
				icons[i] = reg.registerIcon(tex.contains(":") ? tex : CursedAddon.MODID + ":" + tex);
			}
			this.blockIcon = icons[0];
		} else {
			super.registerBlockIcons(reg);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (icons != null && icons.length > 0) {
			return icons[Math.floorMod(meta, icons.length)];
		}
		return super.getIcon(side, meta);
	}
}
