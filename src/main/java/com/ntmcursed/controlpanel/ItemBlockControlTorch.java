package com.ntmcursed.controlpanel;

import com.hbm.items.block.ItemBlockBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

/** Item form of the control panel torch: draws {@code radio_torch_icon} instead of the 3D UV atlas. */
public class ItemBlockControlTorch extends ItemBlockBase {

	public ItemBlockControlTorch(Block block) {
		super(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int meta) {
		IIcon icon = field_150939_a instanceof ControlTorchBlock ? ((ControlTorchBlock) field_150939_a).getItemIcon() : null;
		return icon != null ? icon : super.getIconFromDamage(meta);
	}
}
