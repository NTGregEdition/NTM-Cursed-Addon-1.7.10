package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilConstructionRecipe;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilOutput;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.MainRegistry;
import com.hbm.main.NEIConfig;
import com.hbm.util.CompatExternal;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.control.upgrades.AddonUpgradeItem;
import com.ntmcursed.contents.machines.heat.hpboiler.HPBoilerBlock;
import com.ntmcursed.contents.machines.heat.hpboiler.HPBoilerRender;
import com.ntmcursed.contents.machines.heat.hpboiler.HPBoilerTE;
import com.ntmcursed.contents.machines.misc.wind_turbines.medium.WindTurbineMediumBlock;
import com.ntmcursed.contents.machines.misc.wind_turbines.medium.WindTurbineMediumRender;
import com.ntmcursed.contents.machines.misc.wind_turbines.medium.WindTurbineMediumTE;
import com.ntmcursed.contents.machines.processing.solblaster.SolBlasterBlock;
import com.ntmcursed.contents.machines.processing.solblaster.SolBlasterRender;
import com.ntmcursed.contents.machines.processing.solblaster.SolBlasterTE;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterNEIHandler;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterBlock;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterRender;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE;
import com.ntmcursed.contents.miscellanous.slop.SlopBlock;
import com.ntmcursed.contents.miscellanous.slop.SlopGlass;
import com.ntmcursed.contents.miscellanous.slop.SlopTE;
import com.ntmcursed.hooks.wave1b.Wave1BClientBridge;
import com.ntmcursed.hooks.wave1b.Wave1BClientHooks;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

public final class Wave1BRegistrar {
	public static final Block hp_boiler = new HPBoilerBlock(Material.iron, "hp_boiler");
	public static final Block sol_blaster = new SolBlasterBlock(Material.iron, "sol_blaster");
	public static final Block wind_turbine_medium = new WindTurbineMediumBlock(Material.iron, "wind_turbine_medium");
	public static final Block slop_reactor = new SlopBlock(Material.iron, "slop_reactor");
	public static final Block slop_reactor_casing = new Block(Material.iron) {}
		.setBlockName("slop_reactor_casing")
		.setBlockTextureName(CursedAddon.MODID + ":slop_reactor_casing")
		.setCreativeTab(MainRegistry.machineTab)
		.setHardness(5.0F)
		.setResistance(10.0F);
	public static final Block slop_reactor_glass = new SlopGlass(Material.iron, 0, "slop_reactor_glass");
	public static final Block regex_filter = new RegexFilterBlock(Material.iron, "regex_filter");

	public static final Item upgrade_control = new AddonUpgradeItem("upgrade_control")
		.setMaxStackSize(1)
		.setCreativeTab(MainRegistry.controlTab);

	private static boolean listenerRegistered = false;

	private Wave1BRegistrar() {
	}

	public static void preInit() {
		GameRegistry.registerBlock(hp_boiler, ItemBlockBase.class, hp_boiler.getUnlocalizedName());
		GameRegistry.registerBlock(sol_blaster, ItemBlockBase.class, sol_blaster.getUnlocalizedName());
		GameRegistry.registerBlock(wind_turbine_medium, ItemBlockBase.class, wind_turbine_medium.getUnlocalizedName());
		GameRegistry.registerBlock(slop_reactor, ItemBlockBase.class, slop_reactor.getUnlocalizedName());
		GameRegistry.registerBlock(slop_reactor_casing, slop_reactor_casing.getUnlocalizedName());
		GameRegistry.registerBlock(slop_reactor_glass, slop_reactor_glass.getUnlocalizedName());
		GameRegistry.registerBlock(regex_filter, regex_filter.getUnlocalizedName());

		GameRegistry.registerItem(upgrade_control, upgrade_control.getUnlocalizedName());

		GameRegistry.registerTileEntity(HPBoilerTE.class, "leafia_hp_boiler");
		GameRegistry.registerTileEntity(SolBlasterTE.class, "leafia_sol_blaster");
		GameRegistry.registerTileEntity(WindTurbineMediumTE.class, "leafia_wind_turbine_medium");
		GameRegistry.registerTileEntity(SlopTE.class, "leafia_slop_reactor");
		GameRegistry.registerTileEntity(RegexFilterTE.class, "leafia_regex_filter");
	}

	public static void init() {
		registerCraftingRecipes();
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String recipeClass) {
					if ("AssemblyMachineRecipes".equals(recipeClass)) {
						registerAssemblyRecipes();
					} else if ("AnvilRecipes".equals(recipeClass)) {
						registerAnvilRecipes();
					}
				}
			});
		}
	}

	public static void postInit() {
		SolBlasterRecipes.register();
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		Wave1BClientBridge.INSTANCE = new Wave1BClientHooks();

		RegexFilterBlock.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(new RegexFilterRender());

		ClientRegistry.bindTileEntitySpecialRenderer(HPBoilerTE.class, new HPBoilerRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(hp_boiler), new HPBoilerRender.HPBoilerItemRender());

		ClientRegistry.bindTileEntitySpecialRenderer(SolBlasterTE.class, new SolBlasterRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(sol_blaster), new SolBlasterRender.SolBlasterItemRender());

		ClientRegistry.bindTileEntitySpecialRenderer(WindTurbineMediumTE.class, new WindTurbineMediumRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(wind_turbine_medium), new WindTurbineMediumRender.WindTurbineMediumItemRender());
	}

	@SideOnly(Side.CLIENT)
	@Optional.Method(modid = "NotEnoughItems")
	public static void registerNEI() {
		NEIConfig.registerHandler(new SolBlasterNEIHandler());
	}

	private static void registerCraftingRecipes() {
		GameRegistry.addRecipe(new ShapelessOreRecipe(
			new ItemStack(slop_reactor),
			new ItemStack(slop_reactor_casing),
			new ItemStack(ModItems.circuit, 1, EnumCircuitType.ANALOG.ordinal())
		));
		GameRegistry.addRecipe(new ShapedOreRecipe(
			new ItemStack(slop_reactor_casing),
			"#I#", "ICI", "#I#",
			'#', new ItemStack(ModBlocks.deco_steel),
			'I', OreDictManager.STEEL.ingot(),
			'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.ANALOG.ordinal())
		));
		GameRegistry.addRecipe(new ShapedOreRecipe(
			new ItemStack(slop_reactor_glass),
			"IGI", "GCG", "IGI",
			'G', new ItemStack(ModBlocks.reinforced_glass),
			'I', OreDictManager.STEEL.ingot(),
			'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.ANALOG.ordinal())
		));
		GameRegistry.addRecipe(new ShapelessOreRecipe(
			new ItemStack(regex_filter),
			new ItemStack(ModBlocks.pneumatic_tube),
			new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal())
		));
		GameRegistry.addRecipe(new ShapedOreRecipe(
			new ItemStack(upgrade_control, 1),
			"CIC", "ITI", "CIC",
			'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.CAPACITOR.ordinal()),
			'I', new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal()),
			'T', ModItems.upgrade_template
		));
	}

	private static void registerAssemblyRecipes() {
		AssemblyMachineRecipes ass = AssemblyMachineRecipes.INSTANCE;
		ass.register(new GenericRecipe("ass.leafia.windtb.medium").setup(200, 100L)
			.outputItems(new ItemStack(wind_turbine_medium))
			.inputItems(
				new ComparableStack(ModBlocks.steel_beam, 5),
				new OreDictStack(OreDictManager.DURA.pipe(), 4),
				new ComparableStack(ModItems.motor),
				new ComparableStack(ModItems.coil_gold_torus)
			));
		ass.register(new GenericRecipe("ass.leafia.solblaster").setup(200, 100L)
			.outputItems(new ItemStack(sol_blaster))
			.inputItems(
				new OreDictStack(OreDictManager.STEEL.plateCast(), 3),
				new ComparableStack(ModItems.neutron_reflector, 2),
				new OreDictStack(OreDictManager.MINGRADE.wireFine(), 8),
				new ComparableStack(ModBlocks.brick_concrete, 6),
				new OreDictStack(OreDictManager.PB.plateCast(), 2)
			));
	}

	private static void registerAnvilRecipes() {
		AnvilRecipes.constructionRecipes.add(new AnvilConstructionRecipe(
			new AStack[]{
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 6),
				new OreDictStack(OreDictManager.CU.ingot(), 8),
				new OreDictStack(OreDictManager.IRON.plateWelded(), 3),
				new OreDictStack(OreDictManager.BI.nugget())
			},
			new AnvilOutput(new ItemStack(hp_boiler))
		).setTier(3));
	}
}
