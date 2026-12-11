package com.ntmcursed.contents.minerals.legacy;

import com.hbm.blocks.generic.WasteEarth;
import com.hbm.hazard.HazardSystem;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import com.ntmcursed.dev.blocks.blockbase.meta.IMetaPlacable;
import com.ntmcursed.dev.blocks.blockbase.meta.MetaPlacableItemBlock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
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

public class LegacyWasteEarth extends WasteEarth implements ICustomItemBlockProvider, IMetaPlacable {

	public static final int LEVELS = 7;

	private final boolean scorched;
	@SideOnly(Side.CLIENT)
	private IIcon[] dirtIcons;
	@SideOnly(Side.CLIENT)
	private IIcon[] topIcons;
	@SideOnly(Side.CLIENT)
	private IIcon[] sideIcons;

	public LegacyWasteEarth(Material mat, SoundType type, boolean tick, String name, boolean scorched) {
		super(mat, tick);
		this.scorched = scorched;
		this.setBlockName(name);
		this.setStepSound(type);
		this.setCreativeTab(MainRegistry.blockTab);
		this.setBlockTextureName(CursedAddon.MODID + ":" + (scorched
			? "contamination/grass_scorched/waste_grass_side_2"
			: "contamination/dirt/waste_dirt_0"));
	}

	@Override
	public ItemBlock provideItem() {
		return new MetaPlacableItemBlock(this);
	}

	@Override
	public String getTranslationKey(int meta) {
		if (!scorched) {
			return this.getUnlocalizedName() + "." + MathHelper.clamp_int(meta, 0, LEVELS - 1);
		}
		return this.getUnlocalizedName();
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
	}

	@Override
	@SuppressWarnings("unchecked")
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		if (scorched) {
			for (int i = 2; i < LEVELS; i++) {
				list.add(new ItemStack(item, 1, i));
			}
		} else {
			for (int i = 0; i < LEVELS; i++) {
				list.add(new ItemStack(item, 1, i));
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		dirtIcons = new IIcon[LEVELS];
		for (int i = 0; i < LEVELS; i++) {
			dirtIcons[i] = reg.registerIcon(CursedAddon.MODID + ":contamination/dirt/waste_dirt_" + i);
		}
		if (scorched) {
			topIcons = new IIcon[LEVELS];
			sideIcons = new IIcon[LEVELS];
			for (int i = 0; i < LEVELS; i++) {
				String dir = (i < 2) ? "contamination/grass/" : "contamination/grass_scorched/";
				topIcons[i] = reg.registerIcon(CursedAddon.MODID + ":" + dir + "waste_grass_top_" + i);
				sideIcons[i] = reg.registerIcon(CursedAddon.MODID + ":" + dir + "waste_grass_side_" + i);
			}
			this.blockIcon = sideIcons[2];
		} else {
			this.blockIcon = dirtIcons[0];
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int idx = MathHelper.clamp_int(meta, 0, LEVELS - 1);
		if (!scorched) {
			return dirtIcons != null ? dirtIcons[idx] : this.blockIcon;
		}
		if (side == 0) {
			return dirtIcons != null ? dirtIcons[idx] : this.blockIcon;
		}
		if (side == 1) {
			return topIcons != null ? topIcons[idx] : this.blockIcon;
		}
		return sideIcons != null ? sideIcons[idx] : this.blockIcon;
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		super.onEntityWalking(world, x, y, z, entity);
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			HazardSystem.applyHazards(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)), (EntityLivingBase) entity);
		}
	}
}
