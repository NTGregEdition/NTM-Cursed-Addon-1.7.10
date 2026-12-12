package com.ntmcursed.contents.minerals;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockOre;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

public class AddonOreBase extends BlockOre implements ITooltipProvider {
	public AddonOreBase(String s, int harvestLvl) {
		super();
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setCreativeTab(MainRegistry.controlTab);
		this.setTickRandomly(false);
		this.setHarvestLevel("pickaxe", harvestLvl);
	}

	public AddonOreBase() {
		super();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		float hardness = getExplosionResistance(null);
		if (hardness > 50.0F) {
			list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.blastres", hardness));
		}
	}

	@Override
	public void addStandardInfo(ItemStack stack, EntityPlayer player, List list, boolean ext) {}

	@Override
	public void addStandardInfo(ItemStack stack, String prefix, EntityPlayer player, List list, boolean ext) {}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.common;
	}
}
