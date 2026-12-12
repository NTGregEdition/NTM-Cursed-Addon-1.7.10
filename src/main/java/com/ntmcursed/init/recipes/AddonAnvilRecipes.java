package com.ntmcursed.init.recipes;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilConstructionRecipe;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilOutput;
import com.hbm.items.ModItems;
import com.hbm.util.CompatExternal;
import com.ntmcursed.init.Wave2ZirnoxRegistrar;
import net.minecraft.item.ItemStack;

import static com.hbm.inventory.recipes.anvil.AnvilRecipes.constructionRecipes;

/**
 * Port of LCA {@code AddonAnvilRecipes}.
 * <p>
 * Note: {@code hp_boiler} (Tier 3) is already registered in {@code Wave1BRegistrar};
 * {@code ModItems.neutron_reflector} replaces 1.12.2 {@code OreDictManager.getReflector()} in HBM 1.7.10.
 */
public final class AddonAnvilRecipes {

	private static boolean listenerRegistered = false;

	private AddonAnvilRecipes() { }

	public static void registerListener() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String recipeClass) {
					if ("AnvilRecipes".equals(recipeClass)) {
						registerSmithingRecipes();
						registerConstructionRecipes();
					}
				}
			});
		}
	}

	public static void registerSmithingRecipes() {
		// Upstream LCA AddonAnvilRecipes.registerSmithingRecipes() is empty in commit 11502446.
	}

	public static void registerConstructionRecipes() {
		constructionRecipes.add(new AnvilConstructionRecipe(
				new AStack[]{
						new ComparableStack(ModItems.rtg_unit, 5),
						new ComparableStack(ModItems.neutron_reflector, 8),
						new OreDictStack(OreDictManager.CU.ingot(), 16),
						new OreDictStack(OreDictManager.TCALLOY.ingot(), 6),
						new OreDictStack(OreDictManager.STEEL.plate(), 8)
				},
				new AnvilOutput(new ItemStack(Wave2ZirnoxRegistrar.heater_rt))
		).setTier(4));

		// Wave 1B: hp_boiler construction recipe (Tier 3) is already registered by Wave1BRegistrar.
		// Wave 3/4: Add PWR/LFTR/Bomb anvil recipes in Wave2RecipesRegistrar or Wave 3/4 registrars when those blocks exist.
	}
}
