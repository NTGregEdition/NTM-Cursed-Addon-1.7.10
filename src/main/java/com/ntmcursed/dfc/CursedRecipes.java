package com.ntmcursed.dfc;

import static com.hbm.inventory.OreDictManager.AC227;
import static com.hbm.inventory.OreDictManager.ANY_HARDPLASTIC;
import static com.hbm.inventory.OreDictManager.AS;
import static com.hbm.inventory.OreDictManager.AU198;
import static com.hbm.inventory.OreDictManager.BAKELITE;
import static com.hbm.inventory.OreDictManager.BE;
import static com.hbm.inventory.OreDictManager.BIGMT;
import static com.hbm.inventory.OreDictManager.CO60;
import static com.hbm.inventory.OreDictManager.CS137;
import static com.hbm.inventory.OreDictManager.DESH;
import static com.hbm.inventory.OreDictManager.DNT;
import static com.hbm.inventory.OreDictManager.EUPH;
import static com.hbm.inventory.OreDictManager.F;
import static com.hbm.inventory.OreDictManager.I131;
import static com.hbm.inventory.OreDictManager.LI;
import static com.hbm.inventory.OreDictManager.OSMIRIDIUM;
import static com.hbm.inventory.OreDictManager.PB209;
import static com.hbm.inventory.OreDictManager.P_RED;
import static com.hbm.inventory.OreDictManager.SBD;
import static com.hbm.inventory.OreDictManager.SR90;
import static com.hbm.inventory.OreDictManager.STEEL;
import static com.hbm.inventory.OreDictManager.TI;
import static com.hbm.inventory.OreDictManager.XE135;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.crafting.MineralRecipes;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.inventory.recipes.ArcWelderRecipes.ArcWelderRecipe;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.inventory.recipes.CompressorRecipes.CompressorRecipe;
import com.hbm.inventory.recipes.CrucibleRecipe;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.CursedPseudoFluidType;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes.ElectrolysisRecipe;
import com.hbm.inventory.recipes.GasCentrifugeRecipes;
import com.hbm.inventory.recipes.GasCentrifugeRecipes.PseudoFluidType;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes.PyroOvenRecipe;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.inventory.recipes.SILEXRecipes.SILEXRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.items.machine.ItemStamp.StampType;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.init.CursedMats;
import com.ntmcursed.init.CursedOreDict;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Crafting-table, smelting, machine, SILEX, and gas-centrifuge recipes for addon blocks, materials, and fluids. */
public final class CursedRecipes {

	private static boolean listenerRegistered = false;

	private CursedRecipes() { }

	// valueOf also forces the enum class to initialize, which is when the mixin appends the addon packs
	private static ItemStack pack(String name) {
		return new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.valueOf(name).ordinal());
	}

	public static void register() {

		if(!CursedConfig.disableAddonDFC) {
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(CursedItems.ams_focus_blank), "PTP", "GSG", "PJP",
					'P', ModItems.plate_dineutronium, 'T', ModItems.rune_thurisaz, 'G', ModBlocks.reinforced_glass, 'S', OreDictManager.AL.shell(), 'J', ModItems.rune_jera));
			GameRegistry.addShapedRecipe(new ItemStack(CursedItems.ams_focus_booster), "PFP", "GEG", "PFP",
					'P', ModItems.rune_hagalaz, 'G', ModItems.ams_lens, 'E', ModItems.upgrade_screm, 'F', ModItems.plate_desh);
			GameRegistry.addShapedRecipe(new ItemStack(CursedItems.ams_focus_limiter), "PFP", "GEG", "PFP",
					'P', ModItems.rune_isa, 'G', CursedItems.ams_focus_blank, 'E', ModItems.upgrade_power_3, 'F', ModItems.inf_water_mk2);
			GameRegistry.addShapedRecipe(new ItemStack(CursedItems.ams_focus_omega), "PFP", "REG", "PFP",
					'P', ModBlocks.dfc_stabilizer, 'R', CursedItems.ams_focus_limiter, 'G', CursedItems.ams_focus_booster, 'E', ModItems.laser_crystal_digamma, 'F', ModBlocks.block_euphemium_cluster);
			GameRegistry.addShapedRecipe(new ItemStack(CursedItems.ams_focus_safe), "PFP", "GEG", "PFP",
					'P', ModItems.rune_isa, 'G', CursedItems.ams_focus_limiter, 'E', ModItems.upgrade_effect_3, 'F', CursedItems.supercooler);
		}

		GameRegistry.addShapedRecipe(new ItemStack(CursedItems.fix_survival), " O ", "OTO", " O ",
				'O', ModItems.ingot_osmiridium, 'T', ModItems.crystal_trixite);

		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModBlocks.dfc_receiver),
				CursedItems.dfcsh_beam, CursedItems.dfcsh_cable, CursedItems.dfcsh_corner, CursedItems.dfcsh_core, OreDictManager.STEEL.heavyBarrel(),
				CursedItems.dfcsh_front, CursedItems.dfcsh_corner, CursedItems.dfcsh_beam, CursedItems.dfcsh_beam));

		ItemStack weldedPlate = new ItemStack(ModItems.plate_welded, 1, Mats.MAT_OSMIRIDIUM.id);
		Object[] plates = new Object[9];
		Arrays.fill(plates, weldedPlate);
		GameRegistry.addShapelessRecipe(new ItemStack(CursedBlocks.block_welded_osmiridium), plates);
		GameRegistry.addShapelessRecipe(new ItemStack(ModItems.plate_welded, 9, Mats.MAT_OSMIRIDIUM.id), new ItemStack(CursedBlocks.block_welded_osmiridium));

		GameRegistry.addShapelessRecipe(new ItemStack(CursedBlocks.diverter_unlit), new ItemStack(ModItems.protection_charm), new ItemStack(Blocks.torch));

		if(!CursedConfig.disableAddonDFC) {
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(CursedBlocks.spk_cable, 16), " W ", "RRR", " W ",
					'W', ModItems.plate_dineutronium, 'R', OreDictManager.MAGTUNG.wireFine()));
		}

		// Smelting added before NTM PostLoad so ArcFurnaceRecipes.registerFurnaceSmeltables picks them up automatically
		GameRegistry.addSmelting(CursedItems.powder_nc279, new ItemStack(CursedItems.ingot_nc279), 5.0F);
		GameRegistry.addSmelting(CursedItems.powder_taintium, new ItemStack(CursedItems.ingot_taintium), 5.0F);
		GameRegistry.addSmelting(CursedItems.powder_chydalium, new ItemStack(CursedItems.ingot_chydalium), 5.0F);

		MineralRecipes.add1To9Pair(ModItems.ingot_schraranium, CursedItems.nugget_schraranium);
		MineralRecipes.addBilletToIngot(CursedItems.billet_nc279, CursedItems.ingot_nc279);
		MineralRecipes.addBilletToIngot(CursedItems.billet_fissium, CursedItems.ingot_fissium);
		MineralRecipes.addBilletToIngot(CursedItems.billet_chydalium, CursedItems.ingot_chydalium);

		Object[] tinyDigammitite = new Object[9];
		Arrays.fill(tinyDigammitite, new ItemStack(CursedItems.powder_digammitite_tiny));
		GameRegistry.addShapelessRecipe(new ItemStack(CursedItems.powder_digammitite), tinyDigammitite);
	}

	/**
	 * Registers a listener into NTM's {@code SerializableRecipe.initialize()} lifecycle so addon machine recipes
	 * are populated after NTM's defaults and preserved across {@code /ntmreload}.
	 */
	public static void registerMachineRecipeListener() {
		if(listenerRegistered) return;
		listenerRegistered = true;
		CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
			@Override
			public void onRecipeLoad(String recipeClass) {
				if("MixerRecipes".equals(recipeClass)) {
					// Cryogel can no longer be mixed, it comes from the cryointer step instead
					MixerRecipes.recipes.remove(Fluids.CRYOGEL);
				} else if("AssemblyMachineRecipes".equals(recipeClass)) {
					registerAssemblyRecipes();
				} else if("PlasmaForgeRecipes".equals(recipeClass)) {
					registerPlasmaForgeRecipes();
				} else if("ArcWelderRecipes".equals(recipeClass)) {
					registerArcWelderRecipes();
				} else if("CrucibleRecipes".equals(recipeClass)) {
					registerCrucibleRecipes();
				} else if("PressRecipes".equals(recipeClass)) {
					registerPressRecipes();
				} else if("CentrifugeRecipes".equals(recipeClass)) {
					registerCentrifugeRecipes();
				} else if("ChemicalPlantRecipes".equals(recipeClass)) {
					registerChemPlantRecipes();
				} else if("CompressorRecipes".equals(recipeClass)) {
					registerCompressorRecipes();
				} else if("PyroOvenRecipes".equals(recipeClass)) {
					registerPyroOvenRecipes();
				} else if("ElectrolyserFluidRecipes".equals(recipeClass)) {
					registerElectrolyzerRecipes();
				}
			}
		});
	}

	private static void registerAssemblyRecipes() {
		AssemblyMachineRecipes ass = AssemblyMachineRecipes.INSTANCE;
		// the addon swaps NTM's PWR heat exchanger for its own block, so the 1.7.10 one is the equivalent
		ass.register(new GenericRecipe("ass.leafia.supercooler").setup(100, 100L)
				.outputItems(new ItemStack(CursedItems.supercooler))
				.inputItems(new ComparableStack(ModItems.coil_copper_torus, 3), new OreDictStack(STEEL.ingot(), 3), new OreDictStack(TI.plate(), 6),
						new ComparableStack(ModItems.plate_polymer, 12), new OreDictStack(BIGMT.ingot(), 2),
						new ComparableStack(ModBlocks.pwr_heatex, 32), new ComparableStack(ModBlocks.watz_cooler, 16)));
		ass.register(new GenericRecipe("ass.leafia.panel").setup(100, 100L)
				.outputItems(new ItemStack(CursedBlocks.control_panel_custom, 1))
				.inputItems(new ComparableStack(ModItems.circuit, 1, EnumCircuitType.ANALOG),
						new OreDictStack(STEEL.plate(), 6),
						new ComparableStack(ModItems.wire_fine, 24, Mats.MAT_COPPER.id)));
		ass.register(new GenericRecipe("ass.leafia.radspice").setup(100, 500L)
				.setIcon(ModItems.fluid_icon, CursedFluids.RADSPICE_SLOP.getID())
				.inputItems(new OreDictStack(CO60.dust()), new OreDictStack(SR90.dust()), new OreDictStack(I131.dust()),
						new OreDictStack(CS137.dust()), new OreDictStack(XE135.dust()), new OreDictStack(AU198.dust()),
						new OreDictStack(PB209.dust()), new OreDictStack(AC227.dust()))
				.inputFluids(new FluidStack(Fluids.SLOP, 1_000))
				.outputItems(new ItemStack(Blocks.dirt))
				.outputFluids(new FluidStack(CursedFluids.RADSPICE_SLOP, 1_000)));
	}

	private static void registerPlasmaForgeRecipes() {
		if(CursedConfig.disableAddonDFC) return;
		PlasmaForgeRecipes forge = PlasmaForgeRecipes.INSTANCE;
		forge.register((PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.leafia.dfcreinabsorber").setInputEnergy(50_000_000).setup(1_200, 10_000_000)
				.outputItems(new ItemStack(CursedBlocks.dfc_reinforced))
				.inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4_000))
				.inputItems(new ComparableStack(ModItems.plate_welded, 16, CursedMats.MAT_XANAXIUM.id), new OreDictStack(SBD.wireDense(), 4),
						new ComparableStack(ModItems.circuit, 4, EnumCircuitType.CONTROLLER_QUANTUM), new ComparableStack(ModBlocks.dfc_receiver),
						new ComparableStack(CursedItems.supercooler)));
		forge.register((PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.leafia.dfcexchanger").setInputEnergy(50_000_000).setup(1_200, 10_000_000)
				.outputItems(new ItemStack(CursedBlocks.dfc_exchanger))
				.inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4_000))
				.inputItems(new OreDictStack(OSMIRIDIUM.plateWelded(), 16), new OreDictStack(BIGMT.plateCast(), 16), new ComparableStack(ModItems.motor_bismuth),
						new ComparableStack(ModBlocks.heater_heatex), new OreDictStack(STEEL.pipe(), 24)));
		// the laser satellite head of the original does not exist in 1.7.10, a digamma laser crystal stands in
		forge.register((PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.leafia.dfcpulser").setInputEnergy(50_000_000).setup(1_200, 10_000_000)
				.outputItems(new ItemStack(CursedBlocks.dfc_pulser))
				.inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4_000))
				.inputItems(new OreDictStack(OSMIRIDIUM.plateCast(), 16), new ComparableStack(ModItems.circuit, 4, EnumCircuitType.CONTROLLER_QUANTUM),
						new ComparableStack(ModItems.battery_pack, 1, EnumBatteryPack.CAPACITOR_SPARK), new ComparableStack(ModItems.laser_crystal_digamma)));
	}

	private static void registerArcWelderRecipes() {
		ArcWelderRecipes.recipes.add(new ArcWelderRecipe(
				new ItemStack(ModItems.plate_welded, 1, CursedMats.MAT_XANAXIUM.id),
				6_000, 20_000_000L, new FluidStack(Fluids.REFORMGAS, 16_000),
				new OreDictStack(CursedOreDict.XN.plateCast(), 2)));
		ArcWelderRecipes.recipes.add(new ArcWelderRecipe(
				new ItemStack(ModItems.plate_welded, 1, CursedMats.MAT_TNALLOY.id),
				400, 1_000_000L, new FluidStack(Fluids.OXYGEN, 500),
				new OreDictStack(CursedOreDict.TNALLOY.plateCast(), 2)));
	}

	private static void registerCrucibleRecipes() {
		int q = MaterialShapes.QUANTUM.q(1);
		int n = MaterialShapes.NUGGET.q(1);
		int i = MaterialShapes.INGOT.q(1);
		CrucibleRecipes.INSTANCE.register(new CrucibleRecipe("crucible.leafia.tnalloy")
				.setup(9, new ItemStack(CursedItems.ingot_tnalloy))
				.inputs(new MaterialStack(Mats.MAT_STEEL, i * 6 - q), new MaterialStack(CursedMats.MAT_TAINTIUM, q))
				.outputs(new MaterialStack(CursedMats.MAT_TNALLOY, i * 6)));
		CrucibleRecipes.INSTANCE.register(new CrucibleRecipe("crucible.leafia.fsalloy")
				.setup(9, new ItemStack(CursedItems.ingot_fissite))
				.inputs(new MaterialStack(CursedMats.MAT_FISSIUM, n * 8), new MaterialStack(CursedMats.MAT_MANA, n))
				.outputs(new MaterialStack(CursedMats.MAT_FISSITE, i)));
	}

	private static void registerPressRecipes() {
		PressRecipes.makeRecipe(StampType.PLATE, new OreDictStack(CursedOreDict.FSALLOY.ingot()), CursedItems.plate_fissite);
	}

	private static void registerCentrifugeRecipes() {
		CentrifugeRecipes.recipes.put(new ComparableStack(CursedBlocks.block_xanaxium), new ItemStack[] {
				new ItemStack(CursedItems.powder_xanaxium, 2), new ItemStack(CursedItems.powder_xanaxium, 2),
				new ItemStack(CursedItems.powder_osmiridium, 25), new ItemStack(CursedItems.powder_osmiridium, 25) });
	}

	private static void registerChemPlantRecipes() {
		// BATTERY_ELECTRO still skipped because 1.7.10 lacks nugget_u238m2
		ChemicalPlantRecipes chem = ChemicalPlantRecipes.INSTANCE;
		chem.register(new GenericRecipe("chem.leafia.battery_desh").setup(100, 15_000)
				.inputItems(new OreDictStack(DESH.ingot(), 24), new OreDictStack(BAKELITE.dust(), 12), new OreDictStack(P_RED.dust(), 12))
				.inputFluids(new FluidStack(Fluids.COALGAS, 1_500))
				.outputItems(pack("BATTERY_DESH")));
		chem.register(new GenericRecipe("chem.leafia.battery_saturnite").setup(100, 35_000)
				.inputItems(new OreDictStack(BIGMT.ingot(), 32), new OreDictStack(ANY_HARDPLASTIC.ingot(), 16))
				.inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 2_000))
				.outputItems(pack("BATTERY_SATURNITE"))
				.outputFluids(new FluidStack(Fluids.PERFLUOROMETHYL, 2_000)));
		chem.register(new GenericRecipe("chem.leafia.battery_euphemium").setup(100, 50_000)
				.inputItems(new OreDictStack(EUPH.ingot(), 24), new OreDictStack(XE135.dust(), 16), new OreDictStack(SBD.dust(), 16))
				.inputFluids(new FluidStack(Fluids.HELIUM4, 8_000))
				.outputItems(pack("BATTERY_EUPHEMIUM")));
		chem.register(new GenericRecipe("chem.leafia.battery_slop").setup(100, 300_000)
				.inputItems(new ComparableStack(ModItems.powder_chlorophyte, 24), new ComparableStack(ModItems.powder_balefire, 24), new OreDictStack(AS.nugget(), 8))
				.inputFluids(new FluidStack(CursedFluids.RADSPICE_SLOP, 32_000))
				.outputItems(pack("BATTERY_SLOP")));
		chem.register(new GenericRecipe("chem.leafia.battery_spk").setup(100, 500_000)
				.inputItems(new OreDictStack(DNT.ingot(), 48), new ComparableStack(ModItems.powder_spark_mix, 32), new ComparableStack(ModItems.coil_magnetized_tungsten, 12))
				.inputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 8_000), new FluidStack(Fluids.STELLAR_FLUX, 4_000))
				.outputItems(pack("BATTERY_SPK"))
				.outputFluids(new FluidStack(Fluids.PERFLUOROMETHYL_HOT, 8_000)));

		// cryogel is now made in two steps: coolant is chilled to the interstage fluid, which is then compressed
		chem.register(new GenericRecipe("chem.leafia.cryointer").setup(90, 500)
				.inputItems(new ComparableStack(ModItems.pellet_charged, 1))
				.inputFluids(new FluidStack(Fluids.COOLANT, 2_000), new FluidStack(Fluids.PERFLUOROMETHYL_COLD, 1_800))
				.outputFluids(new FluidStack(CursedFluids.cryointer, 2_000), new FluidStack(Fluids.PERFLUOROMETHYL, 1_800)));

		chem.register(new GenericRecipe("chem.leafia.flibe").setupNamed(60, 400)
				.setIcon(ModItems.fluid_icon, CursedFluids.FLUORIDE.getID())
				.inputItems(new OreDictStack(BE.ingot(), 1), new OreDictStack(LI.ingot(), 1), new OreDictStack(F.dust(), 2))
				.inputFluids(new FluidStack(Fluids.SULFURIC_ACID, 2_000))
				.outputItems(new ItemStack(ModItems.ingot_calcium, 2), new ItemStack(ModItems.sulfur, 2))
				.outputFluids(new FluidStack(CursedFluids.FLUORIDE, 2_700), new FluidStack(Fluids.WATER, 2_000), new FluidStack(Fluids.OXYGEN, 2_000)));
	}

	private static void registerCompressorRecipes() {
		CompressorRecipes.recipes.put(new Pair<FluidType, Integer>(CursedFluids.cryointer, 0),
				new CompressorRecipe(1_000, new FluidStack(CursedFluids.cryointer, 1_000, 1), 50));
		CompressorRecipes.recipes.put(new Pair<FluidType, Integer>(CursedFluids.cryointer, 1),
				new CompressorRecipe(1_000, new FluidStack(Fluids.CRYOGEL, 1_000, 0), 50));
	}

	private static void registerPyroOvenRecipes() {
		PyroOvenRecipes.recipes.add(new PyroOvenRecipe(50)
				.in(new OreDictStack(F.dust()))
				.in(new FluidStack(Fluids.SULFURIC_ACID, 1_000))
				.out(new FluidStack(CursedFluids.HF, 1_000)));
	}

	private static void registerElectrolyzerRecipes() {
		ElectrolyserFluidRecipes.recipes.put(CursedFluids.HF,
				new ElectrolysisRecipe(4_000, new FluidStack(Fluids.HYDROGEN, 2_000), new FluidStack(CursedFluids.FLUORINE, 2_000)));
	}

	/** Runs in postInit after NTM's PostLoad for non-{@code SerializableRecipe} registries (SILEX, Gas Centrifuge, CraftingManager). */
	@SuppressWarnings("unchecked")
	public static void registerLate() {

		// the lens now starts from a blank focus lens, which is what makes the booster the first step up
		if(!CursedConfig.disableAddonDFC) {
			((List<IRecipe>) CraftingManager.getInstance().getRecipeList()).removeIf(r -> r.getRecipeOutput() != null && r.getRecipeOutput().getItem() == ModItems.ams_lens);
			GameRegistry.addShapedRecipe(new ItemStack(ModItems.ams_lens), "PFP", "GEG", "PFP",
					'P', ModItems.rune_dagaz, 'G', CursedItems.ams_focus_blank, 'E', ModItems.upgrade_overdrive_3, 'F', new ItemStack(ModItems.plate_welded, 1, Mats.MAT_TUNGSTEN.id));
		}

		registerSILEXRecipes();
		registerGasCentrifugeRecipes();
		DfcRecipes.register();
	}

	@SuppressWarnings("unchecked")
	private static void registerSILEXRecipes() {
		try {
			Field recipesField = SILEXRecipes.class.getDeclaredField("recipes");
			recipesField.setAccessible(true);
			Map<Object, SILEXRecipe> recipes = (Map<Object, SILEXRecipe>) recipesField.get(null);

			recipes.put(new ComparableStack(ModBlocks.mush_block, 1), new SILEXRecipe(100, 640, EnumWavelengths.DRX)
					.addOut(new ItemStack(ModItems.biomass_compressed), 110)
					.addOut(new ItemStack(ModBlocks.mush), 80)
					.addOut(new ItemStack(ModItems.powder_poison), 9)
					.addOut(new ItemStack(ModItems.egg_balefire_shard), 1));
			recipes.put(new ComparableStack(ModBlocks.ancient_scrap, 1), new SILEXRecipe(1_000, 640, EnumWavelengths.DRX)
					.addOut(new ItemStack(ModBlocks.block_electrical_scrap), 580)
					.addOut(new ItemStack(ModItems.undefined), 20)
					.addOut(new ItemStack(ModItems.chlorine_pinwheel), 200)
					.addOut(new ItemStack(ModItems.ingot_electronium), 1));
			recipes.put(new ComparableStack(ModItems.egg_balefire, 1), new SILEXRecipe(1_000, 1_000, EnumWavelengths.DRX)
					.addOut(new ItemStack(CursedItems.powder_nc279), 5)
					.addOut(new ItemStack(CursedItems.powder_taintium), 5)
					.addOut(new ItemStack(ModItems.powder_balefire), 90));
		} catch (Exception e) {
			MainRegistry.logger.error("[ntmcursed] Failed to register SILEX recipes", e);
		}
	}

	@SuppressWarnings("unchecked")
	private static void registerGasCentrifugeRecipes() {
		try {
			PseudoFluidType heu233f6 = new CursedPseudoFluidType("HEU233F6", 300, 0, PseudoFluidType.NONE, true,
					new ItemStack(ModItems.nugget_u233, 3), new ItemStack(ModItems.fluorite, 1));
			PseudoFluidType meu233f6 = new CursedPseudoFluidType("MEU233F6", 200, 100, heu233f6, false,
					new ItemStack(ModItems.nugget_u233, 1));
			PseudoFluidType leu233f6 = new CursedPseudoFluidType("LEU233F6", 300, 200, meu233f6, false,
					new ItemStack(ModItems.nugget_u233, 1), new ItemStack(ModItems.fluorite, 1));
			PseudoFluidType u233f6 = new CursedPseudoFluidType("U233F6", 400, 300, leu233f6, false,
					new ItemStack(ModItems.nugget_u233, 1));

			PseudoFluidType heu235f6 = new CursedPseudoFluidType("HEU235F6", 300, 0, PseudoFluidType.NONE, true,
					new ItemStack(ModItems.nugget_u235, 3), new ItemStack(ModItems.fluorite, 1));
			PseudoFluidType meu235f6 = new CursedPseudoFluidType("MEU235F6", 200, 100, heu235f6, false,
					new ItemStack(ModItems.nugget_u235, 1));
			PseudoFluidType leu235f6 = new CursedPseudoFluidType("LEU235F6", 300, 200, meu235f6, false,
					new ItemStack(ModItems.nugget_u235, 1), new ItemStack(ModItems.fluorite, 1));
			PseudoFluidType u235f6 = new CursedPseudoFluidType("U235F6", 400, 300, leu235f6, false,
					new ItemStack(ModItems.nugget_u235, 1));

			GasCentrifugeRecipes.fluidConversions.put(CursedFluids.UF6_233, u233f6);
			GasCentrifugeRecipes.fluidConversions.put(CursedFluids.UF6_235, u235f6);

			Field gasCentField = GasCentrifugeRecipes.class.getDeclaredField("gasCent");
			gasCentField.setAccessible(true);
			Map<FluidStack, Object[]> gasCent = (Map<FluidStack, Object[]>) gasCentField.get(null);
			gasCent.put(new FluidStack(1_200, CursedFluids.UF6_233), new Object[] {
					new ItemStack[] { new ItemStack(ModItems.nugget_u233, 12), new ItemStack(ModItems.fluorite, 4) }, true, 4 });
			gasCent.put(new FluidStack(1_200, CursedFluids.UF6_235), new Object[] {
					new ItemStack[] { new ItemStack(ModItems.nugget_u235, 12), new ItemStack(ModItems.fluorite, 4) }, true, 4 });
		} catch (Exception e) {
			MainRegistry.logger.error("[ntmcursed] Failed to register Gas Centrifuge recipes", e);
		}
	}
}
