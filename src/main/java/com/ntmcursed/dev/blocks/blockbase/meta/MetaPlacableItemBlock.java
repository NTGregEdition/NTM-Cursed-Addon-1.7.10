package com.ntmcursed.dev.blocks.blockbase.meta;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class MetaPlacableItemBlock extends ItemBlock {
	private final IMetaPlacable imeta;

	public MetaPlacableItemBlock(Block block) {
		super(block);
		this.imeta = (IMetaPlacable) block;
		setHasSubtypes(true);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return imeta.getTranslationKey(stack.getItemDamage());
	}

	@Override
	public int getMetadata(int damage) {
		return damage;
	}
}
