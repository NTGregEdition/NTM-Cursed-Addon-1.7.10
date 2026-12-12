package com.ntmcursed.contents.building.sign;

import com.hbm.util.i18n.I18nUtil;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlockSign extends ItemBlock {

	public ItemBlockSign(Block block) {
		super(block);
		this.setHasSubtypes(true);
		this.setMaxDamage(0);
	}

	@Override
	public int getMetadata(int damage) {
		return 0;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return super.getUnlocalizedName() + "_" + SignBlock.letterForMeta(stack.getItemDamage()).toLowerCase();
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		return I18nUtil.resolveKey("tile.letter_sign.name", SignBlock.letterForMeta(stack.getItemDamage()));
	}
}
