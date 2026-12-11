package com.ntmcursed.dfc;

import com.hbm.items.ModItems;
import com.ntmcursed.dfc.item.ItemDfcLens;

import net.minecraft.item.ItemStack;

/** How a stabilizer lens changes the field it projects, the power it draws and the energy the core makes. */
public final class LensStats {

	/** NTM's own AMS lens behaves as an unmodified lens. */
	public static final LensStats STANDARD = new LensStats(1.0F, 1.0F, 1.0F, 0x0C222C, 0x7F7F7F);

	public final float fieldMod;
	public final float drainMod;
	public final float energyMod;
	public final int outerColor;
	public final int innerColor;

	public LensStats(float fieldMod, float drainMod, float energyMod, int outerColor, int innerColor) {
		this.fieldMod = fieldMod;
		this.drainMod = drainMod;
		this.energyMod = energyMod;
		this.outerColor = outerColor;
		this.innerColor = innerColor;
	}

	/** @return the stats of the lens in the stack, or null when the stack is empty or not a stabilizer lens */
	public static LensStats of(ItemStack stack) {

		if(stack == null) return null;

		if(stack.getItem() instanceof ItemDfcLens) return ((ItemDfcLens) stack.getItem()).stats;
		if(stack.getItem() == ModItems.ams_lens) return STANDARD;
		return null;
	}
}
