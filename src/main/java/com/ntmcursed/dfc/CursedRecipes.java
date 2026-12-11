package com.ntmcursed.dfc;

import static com.hbm.inventory.OreDictManager.ANY_HARDPLASTIC;
import static com.hbm.inventory.OreDictManager.BAKELITE;
import static com.hbm.inventory.OreDictManager.BIGMT;
import static com.hbm.inventory.OreDictManager.DESH;
import static com.hbm.inventory.OreDictManager.DNT;
import static com.hbm.inventory.OreDictManager.EUPH;
import static com.hbm.inventory.OreDictManager.OSMIRIDIUM;
import static com.hbm.inventory.OreDictManager.P_RED;
import static com.hbm.inventory.OreDictManager.SBD;
import static com.hbm.inventory.OreDictManager.STEEL;
import static com.hbm.inventory.OreDictManager.TI;
import static com.hbm.inventory.OreDictManager.XE135;

import java.util.Arrays;
import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.inventory.recipes.CompressorRecipes.CompressorRecipe;
import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.item.CursedItems;

import com.hbm.inventory.OreDictManager;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Crafting-table recipes, plus the plasma forge, assembler and centrifuge ones that must wait for NTM's own recipe load. */
public final class CursedRecipes {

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
	}

	/** Runs after NTM's postInit, which wipes and reloads every machine recipe list. */
	@SuppressWarnings("unchecked")
	public static void registerLate() {

		// Cryogel can no longer be mixed, it comes from the cryointer step instead
		MixerRecipes.recipes.remove(Fluids.CRYOGEL);

		// the lens now starts from a blank focus lens, which is what makes the booster the first step up
		if(!CursedConfig.disableAddonDFC) {
			((List<IRecipe>) CraftingManager.getInstance().getRecipeList()).removeIf(r -> r.getRecipeOutput() != null && r.getRecipeOutput().getItem() == ModItems.ams_lens);
			GameRegistry.addShapedRecipe(new ItemStack(ModItems.ams_lens), "PFP", "GEG", "PFP",
					'P', ModItems.rune_dagaz, 'G', CursedItems.ams_focus_blank, 'E', ModItems.upgrade_overdrive_3, 'F', new ItemStack(ModItems.plate_welded, 1, Mats.MAT_TUNGSTEN.id));
		}

		// the addon swaps NTM's PWR heat exchanger for its own block, so the 1.7.10 one is the equivalent
		AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.supercooler").setup(100, 100L)
				.outputItems(new ItemStack(CursedItems.supercooler))
				.inputItems(new ComparableStack(ModItems.coil_copper_torus, 3), new OreDictStack(STEEL.ingot(), 3), new OreDictStack(TI.plate(), 6),
						new ComparableStack(ModItems.plate_polymer, 12), new OreDictStack(BIGMT.ingot(), 2),
						new ComparableStack(ModBlocks.pwr_heatex, 32), new ComparableStack(ModBlocks.watz_cooler, 16)));
		AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.panel").setup(100, 100L)
				.outputItems(new ItemStack(CursedBlocks.control_panel_custom, 1))
				.inputItems(new ComparableStack(ModItems.circuit, 1, EnumCircuitType.ANALOG),
						new OreDictStack(STEEL.plate(), 6),
						new ComparableStack(ModItems.wire_fine, 24, Mats.MAT_COPPER.id)));

		PlasmaForgeRecipes forge = PlasmaForgeRecipes.INSTANCE;
		if(!CursedConfig.disableAddonDFC) {
			forge.register((PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.leafia.dfcreinabsorber").setInputEnergy(50_000_000).setup(1_200, 10_000_000)
					.outputItems(new ItemStack(CursedBlocks.dfc_reinforced))
					.inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 4_000))
					.inputItems(new ComparableStack(ModItems.plate_welded, 16, CursedItems.MAT_XANAXIUM.id), new OreDictStack(SBD.wireDense(), 4),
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
		forge.register((PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.leafia.weldxanaxium").setInputEnergy(500_000).setup(6_000, 20_000_000L)
				.outputItems(new ItemStack(ModItems.plate_welded, 1, CursedItems.MAT_XANAXIUM.id))
				.inputItems(new ComparableStack(ModItems.plate_cast, 2, CursedItems.MAT_XANAXIUM.id))
				.inputFluids(new FluidStack(Fluids.REFORMGAS, 16_000)));

		CentrifugeRecipes.recipes.put(new ComparableStack(CursedBlocks.block_xanaxium), new ItemStack[] {
				new ItemStack(CursedItems.powder_xanaxium, 2), new ItemStack(CursedItems.powder_xanaxium, 2),
				new ItemStack(CursedItems.powder_osmiridium, 25), new ItemStack(CursedItems.powder_osmiridium, 25) });

		// the original's slop and electronium packs need fluids/items that 1.7.10 lacks, so only these four are craftable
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

		CompressorRecipes.recipes.put(new Pair<FluidType, Integer>(CursedFluids.cryointer, 0),
				new CompressorRecipe(1_000, new FluidStack(CursedFluids.cryointer, 1_000, 1), 50));
		CompressorRecipes.recipes.put(new Pair<FluidType, Integer>(CursedFluids.cryointer, 1),
				new CompressorRecipe(1_000, new FluidStack(Fluids.CRYOGEL, 1_000, 0), 50));

		DfcRecipes.register();
	}
}
