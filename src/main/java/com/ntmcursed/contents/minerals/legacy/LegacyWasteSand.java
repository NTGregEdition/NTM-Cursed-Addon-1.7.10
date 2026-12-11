package com.ntmcursed.contents.minerals.legacy;

import com.hbm.hazard.HazardSystem;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import com.ntmcursed.dev.blocks.blockbase.meta.IMetaPlacable;
import com.ntmcursed.dev.blocks.blockbase.meta.MetaPlacableItemBlock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class LegacyWasteSand extends BlockFalling implements ICustomItemBlockProvider, IMetaPlacable {

	public static final int LEVELS = 7;

	private final String texturePrefix;
	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public LegacyWasteSand(Material material, SoundType type, String registryName, String texturePrefix) {
		super(material);
		this.texturePrefix = texturePrefix;
		this.setBlockName(registryName);
		this.setBlockTextureName(CursedAddon.MODID + ":" + texturePrefix + "0");
		this.setStepSound(type);
		this.setCreativeTab(MainRegistry.blockTab);
		this.setHarvestLevel("shovel", 0);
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
			icons[i] = reg.registerIcon(CursedAddon.MODID + ":" + texturePrefix + i);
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

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			HazardSystem.applyHazards(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)), (EntityLivingBase) entity);
		}
	}
}
