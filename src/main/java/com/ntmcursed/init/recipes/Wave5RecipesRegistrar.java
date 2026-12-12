package com.ntmcursed.init.recipes;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.init.Wave3LftrRegistrar;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Registers remaining Wave 5 machine recipes uncovered during the full 26-file parity audit
 * against upstream Leafia recipe registrars (LFTR/MSR and Salt Separator assembler recipes,
 * plus updating the Wave 1 {@code supercooler} PWR heat-exchanger input when addon PWR is active).
 */
public final class Wave5RecipesRegistrar {

	private static boolean listenerRegistered = false;

	private Wave5RecipesRegistrar() {
	}

	/**
	 * Registers NTM machine recipe listeners (and applies immediately if recipe lists are already populated).
	 * Safe to call in {@code init()} and/or {@code postInit()}.
	 */
	public static void init() {
		registerMachineRecipeListeners();
	}

	/**
	 * Ensures Wave 5 machine recipes are applied after HBM's {@code SerializableRecipe.initialize()}.
	 * Safe to call multiple times; all registrations are idempotent.
	 */
	public static void postInit() {
		registerMachineRecipeListeners();
	}

	private static void registerMachineRecipeListeners() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("AssemblyMachineRecipes".equals(className)) {
						applyAssemblerRecipes();
					}
				}
			});
		}

		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes ass = AssemblyMachineRecipes.INSTANCE;
		if (ass == null) {
			return;
		}

		updateSupercoolerPwrExchangerInput(ass);

		registerBlockAssembler(
				ass,
				"ass.leafia.msr_control",
				100,
				100L,
				Wave3LftrRegistrar.control,
				"msr_control",
				new ComparableStack(ModItems.motor, 4),
				new OreDictStack(OreDictManager.STEEL.plate(), 6),
				new OreDictStack(OreDictManager.PB.plateCast(), 2)
		);

		registerBlockAssembler(
				ass,
				"ass.leafia.msr_extension",
				100,
				100L,
				Wave3LftrRegistrar.extension,
				"msr_control_extension",
				new OreDictStack(OreDictManager.B.ingot(), 2),
				new OreDictStack(OreDictManager.STEEL.plate(), 4)
		);

		registerBlockAssembler(
				ass,
				"ass.leafia.msr_injector",
				100,
				100L,
				Wave3LftrRegistrar.plug,
				"msr_plug",
				new OreDictStack(OreDictManager.PB.plateCast(), 4),
				new OreDictStack(OreDictManager.STEEL.pipe(), 4),
				new OreDictStack(OreDictManager.STEEL.shell()),
				new ComparableStack(ModItems.circuit, 1, EnumCircuitType.ADVANCED)
		);

		registerBlockAssembler(
				ass,
				"ass.leafia.msr_ejector",
				100,
				100L,
				Wave3LftrRegistrar.ejector,
				"msr_ejector",
				new OreDictStack(OreDictManager.PB.plateCast(), 4),
				new OreDictStack(OreDictManager.STEEL.pipe(), 4),
				new OreDictStack(OreDictManager.STEEL.shell()),
				new ComparableStack(ModItems.motor, 4)
		);

		registerBlockAssembler(
				ass,
				"ass.leafia.msr_arbitrary",
				100,
				100L,
				Wave3LftrRegistrar.arbitrary,
				"msr_arbitrary",
				new OreDictStack(OreDictManager.ZR.ingot(), 2),
				new OreDictStack(OreDictManager.CU.plateCast(), 2),
				new OreDictStack(OreDictManager.STEEL.pipe(), 4),
				new OreDictStack(OreDictManager.STEEL.bolt(), 16)
		);

		registerBlockAssembler(
				ass,
				"ass.leafia.msr_reactor",
				100,
				100L,
				Wave3LftrRegistrar.element,
				"msr_element",
				new OreDictStack(OreDictManager.ZR.plateWelded(), 1),
				new OreDictStack(OreDictManager.CU.plateCast(), 2),
				new OreDictStack(OreDictManager.STEEL.pipe(), 4),
				new OreDictStack(OreDictManager.STEEL.bolt(), 16)
		);

		registerBlockAssembler(
				ass,
				"ass.leafia.saltfuel_separator",
				200,
				100L,
				Wave3LftrRegistrar.salt_separator,
				"salt_separator",
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 8),
				new OreDictStack(OreDictManager.STEEL.pipe(), 8),
				new OreDictStack(OreDictManager.STEEL.shell(), 2),
				new OreDictStack(OreDictManager.PB.plateCast(), 4),
				new ComparableStack(ModItems.tank_steel, 6),
				new ComparableStack(ModItems.motor, 8),
				new ComparableStack(ModItems.circuit, 4, EnumCircuitType.ADVANCED)
		);
	}

	/**
	 * Wave 1 CursedRecipes temporarily used {@code ModBlocks.pwr_heatex} before Wave 2 replaced
	 * {@code ass.pwrheatex} output with {@code lwr_exchanger} and hid HBM's {@code pwr_heatex}.
	 */
	private static void updateSupercoolerPwrExchangerInput(AssemblyMachineRecipes ass) {
		if (CursedConfig.disableAddonPWR || ass.recipeNameMap == null) {
			return;
		}
		GenericRecipe supercooler = ass.recipeNameMap.get("ass.leafia.supercooler");
		if (supercooler == null || supercooler.inputItem == null) {
			return;
		}
		Block exchanger = Wave2PwrCoreRegistrar.PWR.exchanger != null
				? Wave2PwrCoreRegistrar.PWR.exchanger
				: findBlock("lwr_exchanger");
		if (exchanger == null || Item.getItemFromBlock(exchanger) == null) {
			return;
		}
		Item oldPwrHeatexItem = Item.getItemFromBlock(ModBlocks.pwr_heatex);
		if (oldPwrHeatexItem == null) {
			return;
		}
		for (int i = 0; i < supercooler.inputItem.length; i++) {
			AStack input = supercooler.inputItem[i];
			if (input instanceof ComparableStack && ((ComparableStack) input).item == oldPwrHeatexItem) {
				supercooler.inputItem[i] = new ComparableStack(exchanger, input.stacksize);
			}
		}
	}

	private static void registerBlockAssembler(
			AssemblyMachineRecipes ass,
			String recipeId,
			int duration,
			long power,
			Block directBlock,
			String registryName,
			AStack... inputs
	) {
		if (ass.recipeNameMap != null && ass.recipeNameMap.containsKey(recipeId)) {
			return;
		}
		Block block = directBlock != null ? directBlock : findBlock(registryName);
		if (block == null || Item.getItemFromBlock(block) == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping assembler recipe {} (block '{}' not registered)", recipeId, registryName);
			return;
		}
		ass.register(
				new GenericRecipe(recipeId)
						.setup(duration, power)
						.outputItems(new ItemStack(block))
						.inputItems(inputs)
		);
	}

	private static Block findBlock(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		Block block = GameRegistry.findBlock(CursedAddon.MODID, name);
		if (block != null) {
			return block;
		}
		if (!name.startsWith("tile.")) {
			block = GameRegistry.findBlock(CursedAddon.MODID, "tile." + name);
			if (block != null) {
				return block;
			}
		}
		block = Block.getBlockFromName(CursedAddon.MODID + ":" + name);
		return block != null && block != Blocks.air ? block : null;
	}
}
