package com.ntmcursed.meteor;

import com.hbm.items.block.ItemBlockBase;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

/** Item form of the meteor beacon: a flat sprite ({@code diverter_icon}) instead of the block's model texture. */
public class ItemBlockDiverter extends ItemBlockBase {

	public ItemBlockDiverter(Block block) {
		super(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int meta) {
		IIcon icon = field_150939_a instanceof DiverterBlock ? ((DiverterBlock) field_150939_a).getItemIcon() : null;
		return icon != null ? icon : super.getIconFromDamage(meta);
	}
}
