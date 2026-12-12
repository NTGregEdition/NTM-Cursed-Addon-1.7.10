package com.ntmcursed.contents.minerals.legacy;

import com.hbm.hazard.HazardSystem;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockMeta;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class LegacyBlockHazardMeta extends AddonBlockMeta {

	public enum Form {
		ALL,
		BOTTOM_TOP
	}

	private final String locPrefix;
	private final String texPrefixName;
	private final Form form;

	@SideOnly(Side.CLIENT)
	private IIcon[] topIcons;
	@SideOnly(Side.CLIENT)
	private IIcon[] sideIcons;
	@SideOnly(Side.CLIENT)
	private IIcon[] bottomIcons;

	public LegacyBlockHazardMeta(Material mat, SoundType type, String registryName, String locPrefix, Form form, short metaCount) {
		this(mat, type, registryName, locPrefix, registryName, form, metaCount);
	}

	public LegacyBlockHazardMeta(Material mat, SoundType type, String registryName, String locPrefix, String texPrefixName, Form form, short metaCount) {
		super(mat, type, registryName, metaCount);
		if (metaCount < 1 || metaCount > 15) {
			throw new IllegalArgumentException(String.format("metaCount must be between 1 and 15 (inclusive), in %s", registryName));
		}
		this.locPrefix = locPrefix;
		this.texPrefixName = texPrefixName;
		this.form = form;
		this.setBlockTextureName(CursedAddon.MODID + ":" + locPrefix + texPrefixName + "_0");
	}

	@Override
	public String getTranslationKey(int meta) {
		int clamped = MathHelper.clamp_int(meta, 0, metaCount - 1);
		return this.getUnlocalizedName() + (metaCount > 1 ? "." + clamped : "");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if (form == Form.ALL) {
			icons = new IIcon[metaCount];
			for (int i = 0; i < metaCount; i++) {
				icons[i] = reg.registerIcon(CursedAddon.MODID + ":" + locPrefix + texPrefixName + "_" + i);
			}
			this.blockIcon = icons[0];
		} else {
			topIcons = new IIcon[metaCount];
			sideIcons = new IIcon[metaCount];
			bottomIcons = new IIcon[metaCount];
			for (int i = 0; i < metaCount; i++) {
				topIcons[i] = reg.registerIcon(CursedAddon.MODID + ":" + locPrefix + texPrefixName + "_top_" + i);
				sideIcons[i] = reg.registerIcon(CursedAddon.MODID + ":" + locPrefix + texPrefixName + "_side_" + i);
				bottomIcons[i] = reg.registerIcon(CursedAddon.MODID + ":" + locPrefix + texPrefixName + "_bottom_" + i);
			}
			this.blockIcon = sideIcons[0];
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int idx = MathHelper.clamp_int(meta, 0, metaCount - 1);
		if (form == Form.ALL) {
			return icons != null ? icons[idx] : this.blockIcon;
		}
		if (side == 0) {
			return bottomIcons != null ? bottomIcons[idx] : this.blockIcon;
		}
		if (side == 1) {
			return topIcons != null ? topIcons[idx] : this.blockIcon;
		}
		return sideIcons != null ? sideIcons[idx] : this.blockIcon;
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			HazardSystem.applyHazards(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)), (EntityLivingBase) entity);
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			HazardSystem.applyHazards(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)), (EntityLivingBase) entity);
		}
	}
}
