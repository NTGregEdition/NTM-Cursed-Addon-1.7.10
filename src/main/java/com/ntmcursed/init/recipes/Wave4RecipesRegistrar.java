package com.ntmcursed.init.recipes;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling.EnumGrenadeFilling;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.control.battery.AddonEnumBatteryPack;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.init.CursedOreDict;
import com.ntmcursed.init.Wave1ARegistrar;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;

import java.util.List;
import java.util.function.Function;

/**
 * Registers remaining Wave 4 crafting, assembler, chemical plant, and SolBlaster recipes
 * ported from upstream Leafia recipe registrars.
 * <p>
 * Wave 4 items and blocks created by parallel wave registrars are looked up dynamically via
 * Forge/MC registries so there are no compile-time dependencies on sibling Wave 4 classes.
 */
public final class Wave4RecipesRegistrar {

	private static boolean listenerRegistered = false;
	private static boolean solBlasterShieldRegistered = false;

	private Wave4RecipesRegistrar() {
	}

	/**
	 * Registers NTM machine recipe listeners (and applies immediately if recipe lists are already loaded).
	 * Safe to call in {@code init()} and/or {@code postInit()}.
	 */
	public static void init() {
		registerMachineRecipeListeners();
	}

	/**
	 * Registers crafting recipes, SolBlaster shield conversion, and ensures machine recipes are applied.
	 * Safe to call multiple times; all registrations are idempotent.
	 */
	public static void postInit() {
		registerMachineRecipeListeners();
		registerCraftingRecipes();
		registerSolBlasterConversions();
	}

	/**
	 * Convenience entry point combining {@link #init()} and {@link #postInit()}.
	 */
	public static void registerRecipes() {
		init();
		postInit();
	}

	private static void registerMachineRecipeListeners() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("AssemblyMachineRecipes".equals(className)) {
						applyAssemblerRecipes();
					} else if ("ChemicalPlantRecipes".equals(className)) {
						applyChemPlantRecipes();
					}
				}
			});
		}

		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
		if (ChemicalPlantRecipes.INSTANCE != null && !ChemicalPlantRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyChemPlantRecipes();
		}
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes ass = AssemblyMachineRecipes.INSTANCE;
		if (ass == null) {
			return;
		}

		if (!ass.recipeNameMap.containsKey("ass.leafia.advisor")) {
			Item advisor = findItem("advisor", "item_advisor");
			if (advisor != null) {
				ass.register(new GenericRecipe("ass.leafia.advisor").setup(20, 50)
						.outputItems(new ItemStack(advisor))
						.inputItems(
								new OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2),
								new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal()),
								new ComparableStack(Blocks.stone_button)
						));
			} else {
				MainRegistry.logger.warn("[ntmcursed] Skipping assembler recipe ass.leafia.advisor (item 'advisor' not registered)");
			}
		}

		if (!ass.recipeNameMap.containsKey("ass.leafia.customnukemissile")) {
			Item missileCustomNuke = findItem("missile_customnuke", "customnuke_missile");
			if (missileCustomNuke != null) {
				ass.register(new GenericRecipe("ass.leafia.customnukemissile").setup(100, 100)
						.outputItems(new ItemStack(missileCustomNuke))
						.inputItems(
								new ComparableStack(ModItems.missile_assembly),
								new ComparableStack(ModItems.circuit, 8, EnumCircuitType.CONTROLLER_ADVANCED.ordinal()),
								new OreDictStack(OreDictManager.KEY_GRAY, 4)
						));
			} else {
				MainRegistry.logger.warn("[ntmcursed] Skipping assembler recipe ass.leafia.customnukemissile (item 'missile_customnuke' not registered)");
			}
		}
	}

	private static void applyChemPlantRecipes() {
		ChemicalPlantRecipes chem = ChemicalPlantRecipes.INSTANCE;
		if (chem == null || chem.recipeNameMap.containsKey("chem.leafia.battery_electro")) {
			return;
		}

		if (AddonEnumBatteryPack.BATTERY_ELECTRO == null) {
			AddonEnumBatteryPack.init();
		}
		if (AddonEnumBatteryPack.BATTERY_ELECTRO == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping chem.leafia.battery_electro (BATTERY_ELECTRO enum entry missing)");
			return;
		}

		Item nuggetU238m2 = findItem("nugget_u238m2");
		ComparableStack u238m2Input = nuggetU238m2 != null
				? new ComparableStack(nuggetU238m2, 16)
				: new ComparableStack(ModItems.ingot_u238m2, 2);

		// 1.7.10 HBM lacks ModItems.powder_osmiridium; CursedItems.powder_osmiridium is registered under OSMIRIDIUM.dust().
		chem.register(new GenericRecipe("chem.leafia.battery_electro").setup(100, 1_000_000)
				.inputItems(
						new ComparableStack(ModItems.ingot_electronium, 64),
						CursedItems.powder_osmiridium != null
								? new ComparableStack(CursedItems.powder_osmiridium, 48)
								: new OreDictStack(OreDictManager.OSMIRIDIUM.dust(), 48),
						u238m2Input
				)
				.inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 16_000))
				.outputItems(new ItemStack(ModItems.battery_pack, 1, AddonEnumBatteryPack.BATTERY_ELECTRO.ordinal()))
				.outputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_HOT, 16_000)));
	}

	private static void registerCraftingRecipes() {
		Item fuzzyIdentifier = findItem("fuzzy_identifier");
		if (fuzzyIdentifier != null && !hasCraftingRecipeFor(fuzzyIdentifier, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(fuzzyIdentifier, 1),
					"=  ", "@CS", "@MP",
					'@', OreDictManager.GOLD.wireFine(),
					'P', OreDictManager.ANY_PLASTIC.ingot(),
					'=', new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal()),
					'M', ModItems.motor_desh,
					'C', ModItems.coil_gold,
					'S', ModItems.screwdriver_desh
			);
		} else if (fuzzyIdentifier == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping fuzzy_identifier crafting recipe (item not registered)");
		}

		Item radglasses = findItem("radglasses", "goggle_rad");
		if (radglasses != null && !hasCraftingRecipeFor(radglasses, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(radglasses, 1),
					"I I", "GPG", " C ",
					'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.ADVANCED.ordinal()),
					'I', OreDictManager.ANY_RUBBER.ingot(),
					'G', Blocks.glass_pane,
					'P', OreDictManager.ANY_PLASTIC.ingot()
			);
		} else if (radglasses == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping radglasses crafting recipe (item not registered)");
		}

		Item steelShield = findItem("steel_shield", "shield_steel");
		if (steelShield != null && !hasCraftingRecipeFor(steelShield, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(steelShield, 1),
					"IAI", "III", " I ",
					'I', OreDictManager.STEEL.ingot(),
					'A', OreDictManager.IRON.ingot()
			);
		} else if (steelShield == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping steel_shield crafting recipe (item not registered)");
		}

		Item titaniumShield = findItem("titanium_shield", "shield_titanium");
		if (titaniumShield != null && !hasCraftingRecipeFor(titaniumShield, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(titaniumShield, 1),
					"IAI", "III", " I ",
					'I', OreDictManager.TI.ingot(),
					'A', OreDictManager.IRON.ingot()
			);
		} else if (titaniumShield == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping titanium_shield crafting recipe (item not registered)");
		}

		Item elecShield = findItem("elec_shield", "shield_elec");
		if (elecShield != null && !hasCraftingRecipeFor(elecShield, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(elecShield, 1),
					"IAI", "IAI", "IAI",
					'I', OreDictManager.POLYMER.ingot(),
					'A', "paneGlassColorless"
			);
		} else if (elecShield == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping elec_shield crafting recipe (item not registered)");
		}

		Item pu238Shield = findItem("pu238_shield", "shield_pu238");
		if (pu238Shield != null && !hasCraftingRecipeFor(pu238Shield, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(pu238Shield, 1),
					"IXI", "PIP", " P ",
					'I', ModItems.plate_polymer,
					'P', OreDictManager.POLYMER.ingot(),
					'X', OreDictManager.PU238.ingot()
			);
		} else if (pu238Shield == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping pu238_shield crafting recipe (item not registered)");
		}

		Item fissiteShield = findItem("fissite_shield", "shield_fissite");
		if (fissiteShield != null && !hasCraftingRecipeFor(fissiteShield, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(fissiteShield, 1),
					"IAI", "III", " I ",
					'I', OreDictManager.ANY_HARDPLASTIC.ingot(),
					'A', CursedOreDict.FSALLOY.ingot()
			);
		} else if (fissiteShield == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping fissite_shield crafting recipe (item not registered)");
		}

		// Ported from AddonShieldCraftingRecipe.checkForRifle (1.7.10 has no banner dyeing)
		Item amRifle = findItem("gun_leafia_amrifle", "am_rifle", "gun_am_rifle", "cazahna");
		Item filledCell = Wave1ARegistrar.am_rifle_cell_mysticite_filled != null
				? Wave1ARegistrar.am_rifle_cell_mysticite_filled
				: findItem("cells_mysticite_filled", "am_rifle_cell_mysticite_filled");
		if (amRifle != null && filledCell != null && !hasCraftingRecipeFor(amRifle, 0)) {
			CraftingManager.addRecipeAuto(
					new ItemStack(amRifle, 1),
					"SC ", "BLF", "MG ",
					'S', OreDictManager.SRN.crystal(),
					'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.BISMOID.ordinal()),
					'B', OreDictManager.ANY_BISMOIDBRONZE.lightBarrel(),
					'L', CursedOreDict.ANY_ULTRAALLOY.lightReceiver(),
					'F', new ItemStack(filledCell, 1),
					'M', OreDictManager.BIGMT.mechanism(),
					'G', OreDictManager.ANY_HARDPLASTIC.grip()
			);
		} else if (amRifle == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping gun_leafia_amrifle crafting recipe (item not registered)");
		}

		try {
			int nullMeta = EnumGrenadeFilling.valueOf("NULL").ordinal();
			if (!hasCraftingRecipeFor(ModItems.grenade_filling, nullMeta)) {
				CraftingManager.addRecipeAuto(
						new ItemStack(ModItems.grenade_filling, 4, nullMeta),
						"A", "G", "A",
						'A', ModItems.undefined,
						'G', OreDictManager.BIGMT.ingot()
				);
			}
		} catch (IllegalArgumentException e) {
			MainRegistry.logger.warn("[ntmcursed] Skipping grenade_filling.null recipe (EnumGrenadeFilling.NULL missing)");
		}

		try {
			int solMeta = EnumGrenadeFilling.valueOf("SOL").ordinal();
			if (!hasCraftingRecipeFor(ModItems.grenade_filling, solMeta)) {
				CraftingManager.addRecipeAuto(
						new ItemStack(ModItems.grenade_filling, 1, solMeta),
						"CUB", "USU", "BUT",
						'B', OreDictManager.CMB.ingot(),
						'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.CONTROLLER.ordinal()),
						'T', ModItems.solinium_igniter,
						'U', ModItems.solinium_propellant,
						'S', ModItems.solinium_core
				);
			}
		} catch (IllegalArgumentException e) {
			MainRegistry.logger.warn("[ntmcursed] Skipping grenade_filling.sol recipe (EnumGrenadeFilling.SOL missing)");
		}
	}

	private static void registerSolBlasterConversions() {
		if (solBlasterShieldRegistered) {
			return;
		}
		final Item fissiteShield = findItem("fissite_shield", "shield_fissite");
		final Item mysticiteShield = findItem("mysticite_shield", "shield_mysticite");
		if (fissiteShield == null || mysticiteShield == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping SolBlaster fissite_shield -> mysticite_shield conversion (shield items missing)");
			return;
		}
		solBlasterShieldRegistered = true;
		// Add at index 0 so it evaluates before the generic radioactive -> sellafield_slaked evaluator.
		SolBlasterRecipes.fallbackEvaluators.add(0, new Function<ItemStack, ItemStack>() {
			@Override
			public ItemStack apply(ItemStack stack) {
				if (stack != null && stack.getItem() == fissiteShield) {
					return new ItemStack(mysticiteShield);
				}
				return stack;
			}
		});
	}

	@SuppressWarnings("unchecked")
	private static boolean hasCraftingRecipeFor(Item target, int meta) {
		if (target == null) {
			return false;
		}
		List<IRecipe> recipes = net.minecraft.item.crafting.CraftingManager.getInstance().getRecipeList();
		for (IRecipe recipe : recipes) {
			if (recipe != null) {
				ItemStack output = recipe.getRecipeOutput();
				if (output != null && output.getItem() == target && output.getItemDamage() == meta) {
					return true;
				}
			}
		}
		return false;
	}

	private static Block findBlock(String... names) {
		for (String name : names) {
			if (name == null || name.isEmpty()) {
				continue;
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
			if (block != null && block != Blocks.air) {
				return block;
			}
		}
		return null;
	}

	private static Item findItem(String... names) {
		for (String name : names) {
			if (name == null || name.isEmpty()) {
				continue;
			}
			Item item = GameRegistry.findItem(CursedAddon.MODID, name);
			if (item != null) {
				return item;
			}
			if (!name.startsWith("item.")) {
				item = GameRegistry.findItem(CursedAddon.MODID, "item." + name);
				if (item != null) {
					return item;
				}
			}
			Object obj = Item.itemRegistry.getObject(CursedAddon.MODID + ":" + name);
			if (obj instanceof Item) {
				return (Item) obj;
			}
			if (!name.startsWith("item.")) {
				obj = Item.itemRegistry.getObject(CursedAddon.MODID + ":item." + name);
				if (obj instanceof Item) {
					return (Item) obj;
				}
			}
			Block block = findBlock(name);
			if (block != null) {
				Item itemBlock = Item.getItemFromBlock(block);
				if (itemBlock != null) {
					return itemBlock;
				}
			}
		}
		return null;
	}
}
