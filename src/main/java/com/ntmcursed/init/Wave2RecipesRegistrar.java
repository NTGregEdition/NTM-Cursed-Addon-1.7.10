package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.item.CursedItems;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;

import java.util.Iterator;
import java.util.List;

/**
 * Registers remaining Wave 2 assembler, shredder, crafting, and override recipes.
 * Looks up Wave 2 blocks/items dynamically via registry names to avoid compile ordering
 * dependencies on sibling Wave 2 registrars.
 */
public final class Wave2RecipesRegistrar {

	private static boolean listenerRegistered = false;
	private static boolean hbmOverridesApplied = false;
	private static boolean pwrCraftingApplied = false;
	private static boolean catalystChecked = false;

	private Wave2RecipesRegistrar() {
	}

	/**
	 * Entry point for Wave 2 machine & crafting recipes.
	 * Safe to call in {@code init()} and/or {@code postInit()}.
	 */
	public static void registerRecipes() {
		registerMachineRecipeListeners();
		registerCraftingRecipes();
	}

	private static void registerMachineRecipeListeners() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("AssemblyMachineRecipes".equals(className)) {
						applyAssemblerRecipes();
					} else if ("ShredderRecipes".equals(className)) {
						applyShredderRecipes();
					}
				}
			});
		}

		// If invoked after HBM PostLoad already initialized SerializableRecipe, apply immediately too.
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
		if (ShredderRecipes.shredderRecipes != null && !ShredderRecipes.shredderRecipes.isEmpty()) {
			applyShredderRecipes();
		}
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes instance = AssemblyMachineRecipes.INSTANCE;

		if (!CursedConfig.disableAddonPWR) {
			registerBlockAssembler(
				instance,
				"ass.leafia.legacy_pwrcontrol",
				100,
				100L,
				new String[] { "reactor_control" },
				new OreDictStack(OreDictManager.STEEL.ingot(), 4),
				new OreDictStack(OreDictManager.PB.ingot(), 6),
				new OreDictStack(OreDictManager.W.bolt(), 6),
				new ComparableStack(ModItems.motor)
			);

			registerBlockAssembler(
				instance,
				"ass.leafia.legacy_pwrfuel",
				150,
				100L,
				new String[] { "reactor_element" },
				new OreDictStack(OreDictManager.STEEL.ingot(), 2),
				new ComparableStack(ModItems.neutron_reflector, 4),
				new OreDictStack(OreDictManager.PB.plate(), 2),
				new OreDictStack(OreDictManager.ZR.ingot(), 2)
			);

			registerBlockAssembler(
				instance,
				"ass.leafia.legacy_pwrconductor",
				130,
				100L,
				new String[] { "reactor_conductor", "lwr_conductor" },
				new OreDictStack(OreDictManager.STEEL.ingot(), 4),
				new OreDictStack(OreDictManager.CU.plate(), 12),
				new OreDictStack(OreDictManager.W.wireFine(), 4)
			);

			registerBlockAssembler(
				instance,
				"ass.leafia.legacy_pwrhatch",
				130,
				150L,
				new String[] { "reactor_hatch" },
				new ComparableStack(ModBlocks.brick_concrete, 1),
				new OreDictStack(OreDictManager.STEEL.plate(), 6),
				new ComparableStack(ModItems.circuit, 4, EnumCircuitType.BASIC)
			);

			replaceAssemblerBlockOutput(instance, "ass.pwrcontrol", "lwr_control");
			replaceAssemblerBlockOutput(instance, "ass.pwrfuel", "lwr_element");
			replaceAssemblerBlockOutput(instance, "ass.pwrchannel", "lwr_channel");
			replaceAssemblerBlockOutput(instance, "ass.pwrheatex", "lwr_exchanger");
			replaceAssemblerBlockOutput(instance, "ass.pwrreflector", "lwr_reflector");
			replaceAssemblerBlockOutput(instance, "ass.pwrreflectoralt", "lwr_reflector");
			replaceAssemblerBlockOutput(instance, "ass.pwrcasing", "lwr_casing");
			replaceAssemblerBlockOutput(instance, "ass.pwrcontroller", "lwr_terminal");
			replaceAssemblerBlockOutput(instance, "ass.pwrport", "lwr_port");

			removeAssemblerRecipe(instance, "ass.pwrneutronsource");
			removeAssemblerRecipe(instance, "ass.pwrheatsink");
		}

		registerBlockAssembler(
			instance,
			"ass.leafia.msr_heatex",
			200,
			100L,
			new String[] { "coolant_heatex" },
			new OreDictStack(OreDictManager.STEEL.plate(), 16),
			new OreDictStack(OreDictManager.CU.plate(), 24),
			new OreDictStack(OreDictManager.PB.plateCast(), 4),
			new OreDictStack(OreDictManager.STEEL.pipe(), 4),
			new ComparableStack(ModItems.motor, 4),
			new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BASIC)
		);

		registerBlockAssembler(
			instance,
			"ass.leafia.cp",
			130,
			100L,
			new String[] { "reactor_conductor", "lwr_conductor" },
			new OreDictStack(OreDictManager.STEEL.plate(), 4),
			new ComparableStack(ModItems.circuit, 2, EnumCircuitType.BASIC),
			new OreDictStack(OreDictManager.MINGRADE.wireFine(), 2)
		);

		if (Loader.isModLoaded("OpenComputers")) {
			registerBlockAssembler(
				instance,
				"ass.leafia.pwrcomputer",
				200,
				500L,
				new String[] { "lwr_signal", "lwr_computer" },
				new OreDictStack(OreDictManager.PB.plateCast(), 4),
				new OreDictStack(OreDictManager.REDSTONE.dust(), 12),
				new ComparableStack(ModItems.circuit, 8, EnumCircuitType.BASIC),
				new ComparableStack(ModItems.circuit, 2, EnumCircuitType.CAPACITOR)
			);
		}

		registerBlockAssembler(
			instance,
			"ass.leafia.nuke_chud",
			1200,
			1000L,
			new String[] { "nuke_chud" },
			new ComparableStack(ModItems.circuit, 6, EnumCircuitType.CONTROLLER),
			new ComparableStack(ModBlocks.yellow_barrel, 32),
			new ComparableStack(Blocks.dirt, 64),
			new ComparableStack(ModItems.rag_piss, 64),
			new ComparableStack(ModItems.rag_piss, 64),
			new ComparableStack(ModItems.rag_piss, 64),
			new ComparableStack(ModItems.rag_piss, 64)
		);
	}

	private static void registerBlockAssembler(
		AssemblyMachineRecipes instance,
		String recipeId,
		int duration,
		long power,
		String[] outputBlockNames,
		AStack... inputs
	) {
		if (instance.recipeNameMap.containsKey(recipeId)) {
			return;
		}
		Block outputBlock = findBlock(outputBlockNames);
		if (outputBlock == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping assembler recipe {} because output block {} was not found", recipeId, joinNames(outputBlockNames));
			return;
		}
		instance.register(
			new GenericRecipe(recipeId)
				.setup(duration, power)
				.outputItems(new ItemStack(outputBlock))
				.inputItems(inputs)
		);
	}

	private static void replaceAssemblerBlockOutput(AssemblyMachineRecipes instance, String recipeId, String... blockNames) {
		GenericRecipe recipe = instance.recipeNameMap.get(recipeId);
		if (recipe == null) {
			return;
		}
		Block replacement = findBlock(blockNames);
		if (replacement == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping output replacement for {} because block {} was not found", recipeId, joinNames(blockNames));
			return;
		}
		int count = 1;
		if (recipe.outputItem != null && recipe.outputItem.length > 0 && recipe.outputItem[0] != null) {
			ItemStack existing = recipe.outputItem[0].getSingle();
			if (existing != null && existing.stackSize > 0) {
				count = existing.stackSize;
			}
		}
		ItemStack newOutput = new ItemStack(replacement, count);
		recipe.outputItems(new ItemStack[] { newOutput });
		recipe.setIcon(newOutput);
	}

	private static void removeAssemblerRecipe(AssemblyMachineRecipes instance, String recipeId) {
		GenericRecipe recipe = instance.recipeNameMap.remove(recipeId);
		if (recipe != null) {
			instance.recipeOrderedList.remove(recipe);
			GenericRecipes.nameToRecipeGlobal.remove(recipeId);
		}
	}

	private static void applyShredderRecipes() {
		Block digammitite = findBlock("digammitite");
		if (digammitite == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping digammitite shredder recipes because block digammitite was not found");
			return;
		}
		Item tinyPowder = CursedItems.powder_digammitite_tiny != null
			? CursedItems.powder_digammitite_tiny
			: findItem("powder_digammitite_tiny");
		if (tinyPowder == null) {
			MainRegistry.logger.warn("[ntmcursed] Skipping digammitite shredder recipes because powder_digammitite_tiny was not found");
			return;
		}
		for (int meta = 0; meta < 6; meta++) {
			ShredderRecipes.shredderRecipes.put(
				new ComparableStack(digammitite, 1, meta),
				new ItemStack(tinyPowder, 1 + meta * 3)
			);
		}
	}

	private static void registerCraftingRecipes() {
		if (!hbmOverridesApplied) {
			hbmOverridesApplied = true;

			removeRecipesForItem(ModItems.detonator_laser);
			CraftingManager.addShapelessAuto(
				new ItemStack(ModItems.detonator_laser, 1),
				ModItems.rangefinder,
				OreDictManager.ANY_RUBBER.ingot(),
				OreDictManager.GOLD.wireFine(),
				new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal()),
				new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal())
			);

			removeRecipesForItem(ModItems.detonator_multi);
			CraftingManager.addShapelessAuto(
				new ItemStack(ModItems.detonator_multi, 1),
				ModItems.detonator,
				new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal()),
				new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal())
			);

			removeRecipesForItem(ModItems.powder_ice);

			removeRecipesForItem(ModItems.five_htp);
			if (CursedItems.powder_digammitite != null) {
				CraftingManager.addShapelessAuto(
					new ItemStack(ModItems.five_htp, 1),
					OreDictManager.COAL.dust(),
					OreDictManager.EUPH.dust(),
					ModItems.canteen_vodka,
					new ItemStack(CursedItems.powder_digammitite)
				);
			}

			removeRecipesForItem(ModItems.xanax);
			if (CursedItems.powder_digammitite_tiny != null) {
				CraftingManager.addShapelessAuto(
					new ItemStack(ModItems.xanax, 1),
					OreDictManager.COAL.dust(),
					OreDictManager.KNO.dust(),
					OreDictManager.BR.dust(),
					new ItemStack(CursedItems.powder_digammitite_tiny)
				);
			}
		}

		if (!catalystChecked) {
			catalystChecked = true;
			if (!CursedConfig.disableAddonDFC && !hasCraftingRecipeFor(ModItems.ams_catalyst_blank)) {
				CraftingManager.addRecipeAuto(
					new ItemStack(ModItems.ams_catalyst_blank, 1),
					"TET",
					"ETE",
					"TET",
					'T', OreDictManager.TS.dust(),
					'E', OreDictManager.EUPH.ingot()
				);
			}
		}

		if (!pwrCraftingApplied) {
			if (CursedConfig.disableAddonPWR) {
				pwrCraftingApplied = true;
			} else {
				boolean anyRegistered = false;
				boolean allPresent = true;

				Block elementOld = findBlock("reactor_element");
				Block elementOldBlank = findBlock("reactor_element_blank");
				if (elementOld != null && elementOldBlank != null) {
					CraftingManager.addShapelessAuto(new ItemStack(elementOldBlank), new ItemStack(elementOld));
					CraftingManager.addShapelessAuto(new ItemStack(elementOld), new ItemStack(elementOldBlank));
					anyRegistered = true;
				} else {
					allPresent = false;
				}

				Block hatch = findBlock("reactor_hatch");
				Block hatchAlt = findBlock("reactor_hatch_alt");
				if (hatch != null && hatchAlt != null) {
					CraftingManager.addShapelessAuto(new ItemStack(hatchAlt), new ItemStack(hatch));
					CraftingManager.addShapelessAuto(new ItemStack(hatch), new ItemStack(hatchAlt));
					anyRegistered = true;
				} else {
					allPresent = false;
				}

				Block port = findBlock("lwr_port");
				Block occsIn = findBlock("lwr_occs_in");
				Block occsOut = findBlock("lwr_occs_out");
				if (port != null && occsIn != null && occsOut != null) {
					CraftingManager.addShapelessAuto(new ItemStack(occsIn), new ItemStack(port));
					CraftingManager.addShapelessAuto(new ItemStack(occsOut), new ItemStack(occsIn));
					CraftingManager.addShapelessAuto(new ItemStack(port), new ItemStack(occsOut));
					anyRegistered = true;
				} else {
					allPresent = false;
				}

				if (allPresent) {
					pwrCraftingApplied = true;
				} else if (!anyRegistered) {
					MainRegistry.logger.warn("[ntmcursed] PWR crafting conversions skipped (PWR blocks not registered yet)");
				}
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static void removeRecipesForItem(Item target) {
		if (target == null) {
			return;
		}
		List<IRecipe> recipes = net.minecraft.item.crafting.CraftingManager.getInstance().getRecipeList();
		Iterator<IRecipe> it = recipes.iterator();
		while (it.hasNext()) {
			IRecipe recipe = it.next();
			if (recipe != null) {
				ItemStack output = recipe.getRecipeOutput();
				if (output != null && output.getItem() == target) {
					it.remove();
				}
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static boolean hasCraftingRecipeFor(Item target) {
		if (target == null) {
			return false;
		}
		List<IRecipe> recipes = net.minecraft.item.crafting.CraftingManager.getInstance().getRecipeList();
		for (IRecipe recipe : recipes) {
			if (recipe != null) {
				ItemStack output = recipe.getRecipeOutput();
				if (output != null && output.getItem() == target) {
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

	private static Block resolveDebrisBlock(String rawKey) {
		if (rawKey == null || rawKey.isEmpty()) {
			return null;
		}
		Block direct = Block.getBlockFromName(rawKey);
		if (direct != null && direct != Blocks.air) {
			return direct;
		}
		int colon = rawKey.indexOf(':');
		if (colon > 0 && colon + 1 < rawKey.length()) {
			String domain = rawKey.substring(0, colon);
			String path = rawKey.substring(colon + 1);
			Block found = GameRegistry.findBlock(domain, path);
			if (found != null) {
				return found;
			}
			if (!path.startsWith("tile.")) {
				found = GameRegistry.findBlock(domain, "tile." + path);
				if (found != null) {
					return found;
				}
			} else {
				found = GameRegistry.findBlock(domain, path.substring(5));
				if (found != null) {
					return found;
				}
			}
		} else {
			Block addon = findBlock(rawKey);
			if (addon != null) {
				return addon;
			}
		}
		return null;
	}

	private static String joinNames(String[] names) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < names.length; i++) {
			if (i > 0) {
				sb.append('/');
			}
			sb.append(names[i]);
		}
		return sb.toString();
	}

}
