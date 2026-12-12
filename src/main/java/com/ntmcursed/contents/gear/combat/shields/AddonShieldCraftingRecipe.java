package com.ntmcursed.contents.gear.combat.shields;

import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.ntmcursed.init.CursedOreDict;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.init.Wave4CombatRegistrar;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/**
 * Custom 3x3 crafting recipe handler for the Anti-Mass Rifle ("Cazahna").
 */
public class AddonShieldCraftingRecipe implements IRecipe {
	@Override
	public boolean matches(InventoryCrafting inv, World worldIn) {
		return checkForRifle(inv);
	}

	private static boolean checkForItem(ItemStack stack, AStack as) {
		if (stack == null) {
			return false;
		}
		return as.matchesRecipe(stack, true);
	}

	public boolean checkForRifle(InventoryCrafting inv) {
		return checkForItem(inv.getStackInRowAndColumn(0, 0), new OreDictStack(OreDictManager.SRN.crystal()))
				&& checkForItem(inv.getStackInRowAndColumn(1, 0), new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BISMOID.ordinal()))
				&& checkForItem(inv.getStackInRowAndColumn(0, 1), new OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.lightBarrel()))
				&& checkForItem(inv.getStackInRowAndColumn(1, 1), new OreDictStack(CursedOreDict.ANY_ULTRAALLOY.lightReceiver()))
				&& checkForItem(inv.getStackInRowAndColumn(2, 1), new ComparableStack(Wave1ARegistrar.am_rifle_cell_mysticite_filled))
				&& checkForItem(inv.getStackInRowAndColumn(0, 2), new OreDictStack(OreDictManager.BIGMT.mechanism()))
				&& checkForItem(inv.getStackInRowAndColumn(1, 2), new OreDictStack(OreDictManager.ANY_HARDPLASTIC.grip()));
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		if (checkForRifle(inv)) {
			return new ItemStack(Wave4CombatRegistrar.am_rifle);
		}
		return null;
	}

	@Override
	public int getRecipeSize() {
		return 9;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return null;
	}
}
