package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.util.CompatExternal;
import com.ntmcursed.contents.machines.reactors.apr.APRClientHooks;
import com.ntmcursed.contents.machines.reactors.apr.IAPRClientBridge;
import com.ntmcursed.contents.machines.reactors.apr.blocks.APRComponentBlock;
import com.ntmcursed.contents.machines.reactors.apr.blocks.APRComponentBlock.APRComponentType;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreBlock;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreRender;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import com.ntmcursed.contents.machines.reactors.apr.blocks.outlet.APRPowerOutletBlock;
import com.ntmcursed.contents.machines.reactors.apr.blocks.outlet.APRPowerOutletTE;
import com.ntmcursed.contents.machines.reactors.apr.blocks.port.APRFluidIOBlock;
import com.ntmcursed.contents.machines.reactors.apr.blocks.port.APRFluidIOTE;
import com.ntmcursed.database.ReactorTiers;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;

/** Registrar for Wave 3C Absorption Particle Reactor (APR) blocks, tile entities, renderers, and assembler recipes. */
public final class Wave3AprRegistrar {
	public static Block apr_core;
	public static Block apr_component;
	public static Block apr_port;
	public static Block apr_outlet;

	public static IAPRClientBridge clientBridge;

	private static boolean listenerRegistered = false;

	private Wave3AprRegistrar() {
	}

	public static void preInit() {
		apr_core = new APRCoreBlock(Material.iron, "apr_core")
			.setHardness(5.0F)
			.setResistance(20.0F);
		apr_component = new APRComponentBlock("apr_component")
			.setHardness(5.0F)
			.setResistance(20.0F);
		apr_port = new APRFluidIOBlock(Material.iron, "apr_port")
			.setHardness(5.0F)
			.setResistance(20.0F);
		apr_outlet = new APRPowerOutletBlock(Material.iron, "apr_outlet")
			.setHardness(5.0F)
			.setResistance(20.0F);

		GameRegistry.registerBlock(apr_core, ItemBlockBase.class, "apr_core");
		GameRegistry.registerBlock(apr_component, ItemBlockBase.class, "apr_component");
		GameRegistry.registerBlock(apr_port, ItemBlockBase.class, "apr_port");
		GameRegistry.registerBlock(apr_outlet, ItemBlockBase.class, "apr_outlet");

		GameRegistry.registerTileEntity(APRCoreTE.class, "apr_core_te");
		GameRegistry.registerTileEntity(APRFluidIOTE.class, "apr_port_te");
		GameRegistry.registerTileEntity(APRPowerOutletTE.class, "apr_outlet_te");
	}

	public static void init() {
		ReactorTiers.addToTier("apr", apr_core, apr_port, apr_component, apr_outlet);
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

	public static void postInit() {
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		clientBridge = new APRClientHooks();
		ClientRegistry.bindTileEntitySpecialRenderer(APRCoreTE.class, new APRCoreRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(apr_core), new APRCoreRender.APRCoreItemRender());
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes instance = AssemblyMachineRecipes.INSTANCE;
		if (instance == null || apr_core == null) {
			return;
		}
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_core").setup(200, 100L)
				.outputItems(new ItemStack(apr_core))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 4),
					new ComparableStack(ModItems.circuit, 12, EnumCircuitType.BASIC.ordinal()),
					new OreDictStack(OreDictManager.KEY_ANYPANE, 2),
					new OreDictStack(OreDictManager.W.bolt(), 6),
					new ComparableStack(ModItems.motor, 12),
					new OreDictStack(OreDictManager.STEEL.plate(), 6),
					new OreDictStack(OreDictManager.WC.ingot(), 1),
					new OreDictStack("dyeGray", 2)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.support").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 8, APRComponentType.SUPPORT.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.W.bolt(), 6),
					new OreDictStack(CursedOreDict.ANY_ULTRAALLOY.plate(), 2)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.hull").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 8, APRComponentType.HULL.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.CU.pipe(), 2),
					new OreDictStack("dyeGray", 1)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.plating").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 4, APRComponentType.PLATING.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.TI.ingot(), 1)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.plating_dark").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 4, APRComponentType.PLATING_DARK.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.WC.ingot(), 1)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.coil").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 4, APRComponentType.COIL.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.GOLD.wireDense(), 4),
					new OreDictStack(OreDictManager.WC.ingot(), 1)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.blades").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 8, APRComponentType.BLADES.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.W.bolt(), 6),
					new OreDictStack(CursedOreDict.ANY_ULTRAALLOY.plate(), 1),
					new OreDictStack(Fluids.LUBRICANT.getDict(1000), 1)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_component.mechanical").setup(100, 100L)
				.outputItems(new ItemStack(apr_component, 4, APRComponentType.MECHANICAL.ordinal()))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.STEEL.pipe(), 4)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_port").setup(100, 100L)
				.outputItems(new ItemStack(apr_port, 8))
				.inputItems(
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.W.bolt(), 6),
					new OreDictStack(CursedOreDict.ANY_ULTRAALLOY.plate(), 2),
					new OreDictStack(OreDictManager.CU.pipe(), 2)
				)
		);
		registerSafe(
			instance,
			new GenericRecipe("ass.leafia.apr_outlet").setup(100, 100L)
				.outputItems(new ItemStack(apr_outlet, 1))
				.inputItems(
					new OreDictStack(OreDictManager.MINGRADE.wireDense(), 2),
					new OreDictStack(OreDictManager.ANY_RESISTANTALLOY.plateWelded(), 1),
					new OreDictStack(OreDictManager.WC.ingot(), 1)
				)
		);
	}

	private static void registerSafe(AssemblyMachineRecipes instance, GenericRecipe recipe) {
		if (instance.recipeNameMap == null || !instance.recipeNameMap.containsKey(recipe.getInternalName())) {
			instance.register(recipe);
		}
	}
}
