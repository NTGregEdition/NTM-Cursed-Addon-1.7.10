package com.ntmcursed.init.recipes;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.inventory.recipes.SolderingRecipes.SolderingRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.util.CompatExternal;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

import static com.hbm.inventory.OreDictManager.DIAMOND;
import static com.hbm.inventory.OreDictManager.PB;
import static com.hbm.inventory.OreDictManager.REDSTONE;

public final class AddonSolderingRecipes {
	private static boolean listenerRegistered = false;

	private AddonSolderingRecipes() {
	}

	public static void register() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("SolderingRecipes".equals(className)) {
						applySolderingRecipes();
					}
				}
			});
		}

		if (SolderingRecipes.recipes != null && !SolderingRecipes.recipes.isEmpty()) {
			applySolderingRecipes();
		}
	}

	private static void applySolderingRecipes() {
		List<SolderingRecipe> recipes = SolderingRecipes.recipes;
		if (recipes == null) return;

		if (Wave3ElevatorRegistrar.ev_chip_s6 != null && !containsOutput(recipes, Wave3ElevatorRegistrar.ev_chip_s6)) {
			recipes.add(new SolderingRecipe(
					new ItemStack(Wave3ElevatorRegistrar.ev_chip_s6),
					60,
					250,
					new AStack[]{
							new ComparableStack(ModItems.circuit, 2, EnumCircuitType.CHIP),
							new ComparableStack(ModItems.circuit, 1, EnumCircuitType.CAPACITOR),
							new OreDictStack(REDSTONE.dust())
					},
					new AStack[]{new ComparableStack(ModItems.circuit, 4, EnumCircuitType.PCB)},
					new AStack[]{new OreDictStack(PB.wireFine(), 4)}
			));
		}

		if (Wave3ElevatorRegistrar.ev_chip_skylift != null && !containsOutput(recipes, Wave3ElevatorRegistrar.ev_chip_skylift)) {
			recipes.add(new SolderingRecipe(
					new ItemStack(Wave3ElevatorRegistrar.ev_chip_skylift),
					60,
					250,
					new AStack[]{
							new ComparableStack(ModItems.circuit, 2, EnumCircuitType.CHIP),
							new ComparableStack(ModItems.circuit, 1, EnumCircuitType.CAPACITOR),
							new OreDictStack(DIAMOND.dust())
					},
					new AStack[]{new ComparableStack(ModItems.circuit, 4, EnumCircuitType.PCB)},
					new AStack[]{new OreDictStack(PB.wireFine(), 4)}
			));
		}
	}

	private static boolean containsOutput(List<SolderingRecipe> recipes, Item item) {
		for (int i = 0; i < recipes.size(); i++) {
			SolderingRecipe r = recipes.get(i);
			if (r != null && r.output != null && r.output.getItem() == item) {
				return true;
			}
		}
		return false;
	}
}
