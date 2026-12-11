package com.hbm.inventory.recipes;

import com.hbm.inventory.recipes.GasCentrifugeRecipes.PseudoFluidType;
import net.minecraft.item.ItemStack;

/**
 * Exposes {@link PseudoFluidType}'s package-private constructor so addon enrichment chains can be added.
 */
public class CursedPseudoFluidType extends PseudoFluidType {

	public CursedPseudoFluidType(String name, int fluidConsumed, int fluidProduced, PseudoFluidType outputFluid, boolean isHighSpeed, ItemStack... output) {
		super(name, fluidConsumed, fluidProduced, outputFluid, isHighSpeed, output);
	}
}
