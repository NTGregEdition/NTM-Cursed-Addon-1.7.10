package com.ntmcursed.interfaces.rods;

import net.minecraft.item.ItemStack;

/**
 * Mixin bridge exposing private {@code TileEntityWasteDrum.slots}.
 */
public interface IWasteDrumAccess {
	ItemStack[] ntmcursed$getSlots();
}
