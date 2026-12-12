package com.ntmcursed.init;

import codechicken.nei.api.API;
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.main.NEIConfig;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodCrafting;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodCraftingNEIHandler;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodDecayNEIHandler;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodRender;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.items.itembase.AddonItemHazardBase;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.hazards.ItemRads;
import com.ntmcursed.hazards.types.radiation.Neutrons;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.oredict.RecipeSorter;

import java.io.File;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.ItemType.BILLET;
import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.ItemType.DEPLETED;
import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.Purity.FUEL;
import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.Purity.ISOTOPE;
import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.Purity.RAW;
import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.Purity.SOURCE;
import static com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem.Purity.UNSTABLE;

/**
 * Registrar for Wave 2A content: Leafia nuclear fuel rods, depleted fuel wastes,
 * Nuclium-279 / Fissium RTG pellets, DNA catalyst items, Fuel Pool recipes,
 * rod radiation modifiers, client item renderers, and NEI integration.
 */
public final class Wave2ARegistrar {

	private static boolean preInitialized = false;
	private static boolean initialized = false;
	private static boolean postInitialized = false;

	public static Item dna_felid;
	public static Item dna_canid;
	public static Item dna_eevee;

	public static Item pellet_rtg_fissium;
	public static Item pellet_rtg_nc279;

	private Wave2ARegistrar() {
	}

	public static final class DepletedFuels {
		public static Item waste_u238;
		public static Item waste_mes;
		public static Item waste_hes;
		public static Item waste_sch;
		public static Item waste_sol;

		private DepletedFuels() {
		}
	}

	public static final class LeafiaRods {
		public static Item leafRod;
		public static Item leafRodU38;
		public static Item leafRodNU;
		public static Item leafRodMEU235;
		public static Item leafRodHEU233;
		public static Item leafRodHEU235;
		public static Item leafRodTHMEU;
		public static Item leafRodLEP239;
		public static Item leafRodMEP239;
		public static Item leafRodHEP239;
		public static Item leafRodHEP241;
		public static Item leafRodLEA242;
		public static Item leafRodMEA242;
		public static Item leafRodHEA241;
		public static Item leafRodHEA242;
		public static Item leafRodMEN237;
		public static Item leafRodHEN237;
		public static Item leafRodMOX;
		public static Item leafRodLES236;
		public static Item leafRodMES326;
		public static Item leafRodHES326;
		public static Item leafRodSa326;
		public static Item leafRodLEAus;
		public static Item leafRodHEAus;
		public static Item leafRodRa226Be;
		public static Item leafRodPo210Be;
		public static Item leafRodPu238Be;
		public static Item leafRodPu238;
		public static Item leafRodPo210;
		public static Item leafRodSa327;
		public static Item leafRodLithium;
		public static Item leafRodPu240;
		public static Item leafRodWasteUranium;
		public static Item leafRodWasteUraniumNatural;
		public static Item leafRodWasteUranium233;
		public static Item leafRodWasteUranium235;
		public static Item leafRodWasteUranium238;
		public static Item leafRodWastePlutonium;
		public static Item leafRodWasteThorium;
		public static Item leafRodWasteMOX;
		public static Item leafRodWasteSchrabidium;
		public static Item leafRodWasteMESa326;
		public static Item leafRodWasteHESa326;
		public static Item leafRodWasteSa326;
		public static Item leafRodWasteSa327;
		public static Item leafRodLead;
		public static Item leafRodBF;
		public static Item leafRodBFblazing;
		public static Item leafRodNPu;
		public static Item leafRodTh232;
		public static Item leafRodGold198;
		public static Item leafRodLead209;
		public static Item leafRodDebug;
		public static Item leafRodDyatlov;
		public static Item leafRodYharonite;
		public static Item leafRodDGOmega;
		public static Item leafRodKys;
		public static Item leafRodShitfuckium;
		public static Item leafRodCatsmile;
		public static Item leafRodConfusion;

		private LeafiaRods() {
		}
	}

	public static void preInit() {
		preInit(null);
	}

	public static void preInit(FMLPreInitializationEvent event) {
		if (preInitialized) {
			return;
		}
		preInitialized = true;

		File configDir = event != null ? event.getModConfigurationDirectory() : Loader.instance().getConfigDir();

		registerDepletedFuels();
		registerMiscItems();
		registerLeafiaRods();
		loadFuelLivesConfig(configDir);
	}

	private static void registerDepletedFuels() {
		DepletedFuels.waste_u238 = Wave1ARegistrar.DepletedFuels.waste_u238;
		DepletedFuels.waste_mes = Wave1ARegistrar.DepletedFuels.waste_mes;
		DepletedFuels.waste_hes = Wave1ARegistrar.DepletedFuels.waste_hes;
		DepletedFuels.waste_sch = Wave1ARegistrar.DepletedFuels.waste_sch;
		DepletedFuels.waste_sol = Wave1ARegistrar.DepletedFuels.waste_sol;
	}

	private static void registerMiscItems() {
		dna_felid = Wave1ARegistrar.dna_felid;
		dna_canid = Wave1ARegistrar.dna_canid;
		dna_eevee = Wave1ARegistrar.dna_eevee;
		pellet_rtg_fissium = Wave1ARegistrar.pellet_rtg_fissium;
		pellet_rtg_nc279 = Wave1ARegistrar.pellet_rtg_nc279;
	}

	private static void registerLeafiaRods() {
		LeafiaRods.leafRod = reg(new LeafiaRodItem.EmptyLeafiaRod().setCreativeTab(MainRegistry.controlTab), "leafia_rod");

		LeafiaRods.leafRodU38 = new LeafiaRodItem("U-238", 4000000, 0)
				.setAppearance(ModItems.billet_u238, BILLET, ISOTOPE)
				.setDecayProduct("depleteduranium238")
				.addRad(ItemRads.uranium238)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodNU = new LeafiaRodItem("NU", 4000000, 2865)
				.setAppearance(ModItems.billet_uranium, BILLET, RAW)
				.setReactivity(0.4)
				.setDecayProduct("depletednaturaluranium")
				.addRad(ItemRads.uranium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodMEU235 = new LeafiaRodItem("MEU-235", 4000000, 2865)
				.setAppearance(ModItems.billet_uranium_fuel, BILLET, FUEL)
				.setDecayProduct("depleteduranium")
				.addRad(ItemRads.uraniumFuel)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEU233 = new LeafiaRodItem("HEU-233", 1000000, 2865)
				.setAppearance(ModItems.billet_u233, BILLET, ISOTOPE)
				.setReactivity(2)
				.setDecayProduct("depleteduranium233")
				.addRad(ItemRads.uranium233)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEU235 = new LeafiaRodItem("HEU-235", 3000000, 2865)
				.setAppearance(ModItems.billet_u235, BILLET, ISOTOPE)
				.setReactivity(1.75)
				.setDecayProduct("depleteduranium235")
				.addRad(ItemRads.uranium235)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodTHMEU = new LeafiaRodItem("ThMEU", 3500000, 3350)
				.setAppearance(ModItems.billet_thorium_fuel, BILLET, FUEL)
				.setDecayProduct("depletedthorium")
				.addRad(ItemRads.thoriumFuel)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLEP239 = new LeafiaRodItem("LEPu-239", 5000000, 2744)
				.setAppearance(ModItems.billet_plutonium_fuel, BILLET, FUEL)
				.setReactivity(1.0 / 1.5)
				.setDecayProduct("depletedplutonium")
				.addRad(ItemRads.plutoniumFuel)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodMEP239 = new LeafiaRodItem("MEPu-239", 5000000, 2744)
				.setAppearance(ModItems.billet_pu_mix, BILLET, ISOTOPE)
				.setDecayProduct("depletedplutonium")
				.addRad(ItemRads.plutoniumRG)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEP239 = new LeafiaRodItem("HEPu-239", 5000000, 2744)
				.setAppearance(ModItems.billet_pu239, BILLET, ISOTOPE)
				.setReactivity(1.25)
				.setDecayProduct("pu240")
				.addRad(ItemRads.plutonium239)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEP241 = new LeafiaRodItem("HEPu-241", 18000000, 2744)
				.setAppearance(ModItems.billet_pu241, BILLET, ISOTOPE)
				.setReactivity(1.45)
				.setDecayProduct("depletedplutonium")
				.addRad(ItemRads.plutonium241)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLEA242 = new LeafiaRodItem("LEAm-242", 18000000, 3986)
				.setAppearance(ModItems.billet_americium_fuel, BILLET, FUEL)
				.addRad(ItemRads.americiumFuel)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodMEA242 = new LeafiaRodItem("MEAm-242", 18000000, 3986)
				.setAppearance(ModItems.billet_am_mix, BILLET, ISOTOPE)
				.addRad(ItemRads.americiumRG)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEA241 = new LeafiaRodItem("HEAm-241", 18000000, 3986)
				.setAppearance(ModItems.billet_am241, BILLET, ISOTOPE)
				.preferFast()
				.addRad(ItemRads.americium241)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEA242 = new LeafiaRodItem("HEAm-242", 18000000, 3986)
				.setAppearance(ModItems.billet_am242, BILLET, ISOTOPE)
				.addRad(ItemRads.americium242)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodMEN237 = new LeafiaRodItem("MENp-237", 5200000, 2800)
				.setAppearance(ModItems.billet_neptunium_fuel, BILLET, FUEL)
				.preferAny()
				.addRad(ItemRads.neptuniumFuel)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEN237 = new LeafiaRodItem("HENp-237", 3200000, 2800)
				.setAppearance(ModItems.billet_neptunium, BILLET, RAW)
				.preferFast()
				.addRad(ItemRads.neptunium237)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodMOX = new LeafiaRodItem("MOX", 6000000, 2815)
				.setAppearance(ModItems.billet_mox_fuel, BILLET, FUEL)
				.addRad(ItemRads.moxie)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLES236 = new LeafiaRodItem("LESa-326", 3500000, 2500)
				.setAppearance(ModItems.billet_les, BILLET, FUEL)
				.setDecayProduct("depletedschrabidium")
				.setEmission(0.75)
				.setModerated()
				.addRad(ItemRads.schrabidiumLow)
				.addBlinding()
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodMES326 = new LeafiaRodItem("MESa-326", 3000000, 2750)
				.setAppearance(ModItems.billet_schrabidium_fuel, BILLET, FUEL)
				.setDecayProduct("depletedmesa326")
				.addRad(ItemRads.schrabidiumMedium)
				.addBlinding()
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHES326 = new LeafiaRodItem("HESa-326", 2500000, 3000)
				.setAppearance(ModItems.billet_hes, BILLET, FUEL)
				.setDecayProduct("depletedhesa326")
				.setEmission(1.25)
				.addRad(ItemRads.schrabidiumHigh)
				.addBlinding()
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodSa326 = new LeafiaRodItem("Sa-326", 2000000, 3250)
				.setAppearance(ModItems.billet_schrabidium, BILLET, FUEL)
				.setDecayProduct("depletedsa326")
				.setEmission(2.25)
				.addRad(ItemRads.schrabidium326)
				.addBlinding()
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLEAus = new LeafiaRodItem("LEAus", 5500000, 7029)
				.setDecayProduct("heaus")
				.setEmission(0.3)
				.setAppearance(ModItems.billet_australium_lesser, BILLET, ISOTOPE)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodHEAus = new LeafiaRodItem("HEAus", 5500000, 5211)
				.setEmission(1.2)
				.setAppearance(ModItems.billet_australium_greater, BILLET, ISOTOPE)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodRa226Be = new LeafiaRodItem("Ra-226Be", 400000, 700)
				.setAppearance(ModItems.billet_ra226be, BILLET, SOURCE)
				.setModerated()
				.addRad(ItemRads.radium226be)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodPo210Be = new LeafiaRodItem("Po-210Be", 2000000, 1287)
				.setAppearance(ModItems.billet_po210be, BILLET, SOURCE)
				.setModerated()
				.addRad(ItemRads.polonium210be)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodPu238Be = new LeafiaRodItem("Pu-238Be", 2000000, 2744)
				.setAppearance(ModItems.billet_pu238be, BILLET, SOURCE)
				.setModerated()
				.addRad(ItemRads.plutonium238be)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodPu238 = new LeafiaRodItem("Pu-238", 3500000, 2744)
				.setAppearance(ModItems.billet_pu238, BILLET, ISOTOPE)
				.addRad(ItemRads.plutonium238)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodPo210 = new LeafiaRodItem("Po-210", 3000000, 1287)
				.setAppearance(ModItems.billet_polonium, BILLET, ISOTOPE)
				.addRad(ItemRads.polonium210)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodSa327 = new LeafiaRodItem("Sa-327", 8000000, 2250)
				.setAppearance(ModItems.billet_solinium, BILLET, RAW)
				.setDecayProduct("depletedsa327")
				.setEmission(65)
				.setReactivity(1.0 / 45.0)
				.addRad(ItemRads.solinium327)
				.addBlinding()
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLithium = new LeafiaRodItem("Lithium", 3000, 0)
				.setAppearance(ModItems.lithium, BILLET, RAW)
				.addAlkaline(1)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodPu240 = new LeafiaRodItem("Pu-240", 65000000, 2744)
				.setAppearance(ModItems.billet_pu240, BILLET, ISOTOPE)
				.addRad(ItemRads.plutonium240)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteUranium = new LeafiaRodItem("Depleted Uranium", 0, 0)
				.setAppearance(ModItems.waste_uranium, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteUranium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteUraniumNatural = new LeafiaRodItem("Depleted Natural Uranium", 0, 0)
				.setAppearance(ModItems.waste_natural_uranium, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteUranium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteUranium233 = new LeafiaRodItem("Depleted Uranium-233", 0, 0)
				.setAppearance(ModItems.waste_u233, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteUranium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteUranium235 = new LeafiaRodItem("Depleted Uranium-235", 0, 0)
				.setAppearance(ModItems.waste_u235, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteUranium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteUranium238 = new LeafiaRodItem("Depleted Uranium-238", 0, 0)
				.overrideLabel("Bred Uranium-238")
				.setAppearance(DepletedFuels.waste_u238, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteUranium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWastePlutonium = new LeafiaRodItem("Depleted Plutonium", 0, 0)
				.setAppearance(ModItems.waste_plutonium, 1, DEPLETED, RAW)
				.addRad(ItemRads.wastePlutonium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteThorium = new LeafiaRodItem("Depleted Thorium", 0, 0)
				.setAppearance(ModItems.waste_thorium, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteThorium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteMOX = new LeafiaRodItem("Depleted MOX", 0, 0)
				.setAppearance(ModItems.waste_mox, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteMOX)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteSchrabidium = new LeafiaRodItem("Depleted Schrabidium", 0, 0)
				.setAppearance(ModItems.waste_schrabidium, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteSchrabidium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteMESa326 = new LeafiaRodItem("Depleted MESa-326", 0, 0)
				.setAppearance(DepletedFuels.waste_mes, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteSchrabidium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteHESa326 = new LeafiaRodItem("Depleted HESa-326", 0, 0)
				.setAppearance(DepletedFuels.waste_hes, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteSchrabidium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteSa326 = new LeafiaRodItem("Depleted Sa-326", 0, 0)
				.setAppearance(DepletedFuels.waste_sch, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteSchrabidium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodWasteSa327 = new LeafiaRodItem("Depleted Sa-327", 0, 0)
				.setAppearance(DepletedFuels.waste_sol, 1, DEPLETED, RAW)
				.addRad(ItemRads.wasteSchrabidium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLead = new LeafiaRodItem("Lead", 99999999, 0)
				.setAppearance(ModItems.ingot_lead, BILLET, RAW)
				.setDecayProduct("pb209")
				.addToxic(2)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodBF = new LeafiaRodItem("Balefire", 200, 8652)
				.setSpecialRodModel()
				.setBaseItem(ModItems.egg_balefire)
				.setDecayProduct("blazingbalefire")
				.setEmission(8)
				.setReactivity(1.0 / 6.0)
				.setCorium(CursedBlocks.fluid_balecorium)
				.addRad(ItemRads.balefire)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodBFblazing = new LeafiaRodItem("Blazing Balefire", 65000, 8652)
				.setSpecialRodModel()
				.setDecayProduct("balefire")
				.setEmission(12)
				.setReactivity(1.0 / 9.0)
				.setCorium(CursedBlocks.fluid_balecorium)
				.addRad(ItemRads.balefire.multiply(2))
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodNPu = new LeafiaRodItem("NPu", 2600000, 2744)
				.setAppearance(ModItems.billet_plutonium, BILLET, RAW)
				.addRad(ItemRads.plutonium)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodTh232 = new LeafiaRodItem("Th-232", 90000, 0)
				.setDecayProduct("thmeu")
				.setAppearance(ModItems.billet_th232, BILLET, RAW)
				.addRad(ItemRads.thorium232)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodGold198 = new LeafiaRodItem("Au-198", 900000, 3850)
				.setAppearance(ModItems.billet_au198, BILLET, ISOTOPE)
				.addRad(ItemRads.gold198)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodLead209 = new LeafiaRodItem("Pb-209", 600000, 4300)
				.setAppearance(ModItems.billet_pb209, BILLET, ISOTOPE)
				.addRad(ItemRads.lead209)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodDebug = new LeafiaRodItem("Debug", 0, 0)
				.setAppearance(ModItems.wand_d, BILLET, UNSTABLE)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodDyatlov = new LeafiaRodItem("Potential Instant Blowout Applicator", 95000000, 650000000)
				.setAppearance(ModItems.meltdown_tool, BILLET, UNSTABLE)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodYharonite = new LeafiaRodItem("Yh-XXX", 6666666, 3200)
				.setAppearance(ModItems.billet_yharonite, BILLET, FUEL)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodDGOmega = new LeafiaRodItem("DG-OMEGA", Double.MAX_VALUE, 1916169)
				.setSpecialRodModel()
				.setBaseItem(ModItems.particle_digamma)
				.setReactivity(2)
				.addDigamma(0.333)
				.setCreativeTab(MainRegistry.controlTab);

		LeafiaRods.leafRodKys = new LeafiaRodItem("Kys-3000", Double.MAX_VALUE, 22) {
			@Override
			@SideOnly(Side.CLIENT)
			@SuppressWarnings({"rawtypes", "unchecked"})
			public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
				list.add(EnumChatFormatting.ITALIC + "Inspired by Quasar!");
				list.add(EnumChatFormatting.ITALIC + "Corrstud will pay their life for this very rod.");
				super.addInformation(stack, player, list, ext);
			}
		}
				.setAppearance(CursedItems.billet_kys, BILLET, UNSTABLE)
				.setEmission(114)
				.setReactivity(514)
				.setCreativeTab(null);

		LeafiaRods.leafRodShitfuckium = new LeafiaRodItem("Shitfuckium", Double.MAX_VALUE, 3200)
				.setAppearance(ModItems.rbmk_pellet_drx, BILLET, RAW);

		LeafiaRods.leafRodCatsmile = new LeafiaRodItem("Catsmilium", Double.MAX_VALUE, Double.MAX_VALUE) {
			@Override
			@SideOnly(Side.CLIENT)
			@SuppressWarnings({"rawtypes", "unchecked"})
			public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
				list.add(EnumChatFormatting.ITALIC + "Image by nootles");
				list.add(EnumChatFormatting.ITALIC + "Generates power with pure happiness");
				list.add(EnumChatFormatting.ITALIC + "Never melts down");
				super.addInformation(stack, player, list, ext);
			}
		}
				.setSpecialRodModel()
				.setCreativeTab(null);

		LeafiaRods.leafRodConfusion = new LeafiaRodItem("Confusium", Double.MAX_VALUE, 1300) {
			@Override
			@SideOnly(Side.CLIENT)
			@SuppressWarnings({"rawtypes", "unchecked"})
			public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
				list.add(EnumChatFormatting.ITALIC + "??????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????????");
				super.addInformation(stack, player, list, ext);
			}
		}
				.setSpecialRodModel()
				.setCreativeTab(null);

		for (LeafiaRodItem rod : LeafiaRodItem.fromResourceMap.values()) {
			GameRegistry.registerItem(rod, rod.resourceId);
		}
		LeafiaRodItem.confirmDecayProducts();
	}

	private static void loadFuelLivesConfig(File configDir) {
		if (configDir == null) {
			return;
		}
		Configuration config = new Configuration(new File(configDir, "ntmcursed_generic_fuels.cfg"));
		config.load();
		boolean applyOverrides = config.getBoolean(
				"enableFuelOverrides",
				"general",
				false,
				"IMPORTANT: The configs will not apply by default! Set to true to apply rod life/emission/reactivity overrides.");

		for (Map.Entry<String, LeafiaRodItem> entry : LeafiaRodItem.fromResourceMap.entrySet()) {
			String s = entry.getKey().substring("leafia_rod_".length());
			LeafiaRodItem item = entry.getValue();
			if (!(item.life > 0.0D)) {
				continue;
			}
			double life = config.get(s, "life", item.life).getDouble(item.life);
			double emission = config.get(s, "emission", item.emission).getDouble(item.emission);
			double reactivity = config.get(s, "reactivity", item.reactivity).getDouble(item.reactivity);
			if (applyOverrides) {
				item.life = life;
				item.emission = emission;
				item.reactivity = reactivity;
			}
		}

		if (config.hasChanged()) {
			config.save();
		}
	}

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;

		registerCraftingRecipes();
	}

	private static void registerCraftingRecipes() {
		CraftingManager.addRecipeAuto(
				new ItemStack(LeafiaRods.leafRod, 4),
				"O", "I", "O",
				'O', OreDictManager.ZR.billet(),
				'I', OreDictManager.ZR.nugget());

		for (LeafiaRodItem rod : LeafiaRodItem.fromResourceMap.values()) {
			if (rod.baseItem != null) {
				CraftingManager.addShapelessAuto(
						new ItemStack(rod, 1),
						LeafiaRods.leafRod,
						new ItemStack(rod.baseItem, 1, rod.baseMeta));
			}
		}

		RecipeSorter.register(
				"ntmcursed:leafia_rod_uncrafting",
				LeafiaRodCrafting.class,
				RecipeSorter.Category.SHAPELESS,
				"after:minecraft:shapeless");
		GameRegistry.addRecipe(new LeafiaRodCrafting());

		CraftingManager.addShapelessAuto(
				new ItemStack(LeafiaRods.leafRodCatsmile),
				new ItemStack(LeafiaRods.leafRod),
				new ItemStack(dna_felid),
				new ItemStack(ModItems.heart_piece));
		CraftingManager.addShapelessAuto(
				new ItemStack(LeafiaRods.leafRodConfusion),
				new ItemStack(LeafiaRods.leafRod),
				new ItemStack(dna_canid));
	}

	/**
	 * Must run in {@code postInit} after {@link CursedItems#registerHazards()}.
	 */
	public static void postInit() {
		if (postInitialized) {
			return;
		}
		postInitialized = true;

		applyRodHazardModifiers();
	}

	@SuppressWarnings("unchecked")
	private static void applyRodHazardModifiers() {
		Field entriesField;
		Field modsField;
		try {
			entriesField = HazardData.class.getDeclaredField("entries");
			entriesField.setAccessible(true);
			modsField = HazardEntry.class.getDeclaredField("mods");
			modsField.setAccessible(true);
		} catch (NoSuchFieldException e) {
			throw new LeafiaDevFlaw(e);
		}

		for (LeafiaRodItem rod : LeafiaRodItem.fromResourceMap.values()) {
			HazardData data = HazardSystem.itemMap.get(rod);
			if (data == null) {
				data = new HazardData();
				HazardSystem.register(rod, data);
			}

			List<HazardEntry> entries;
			try {
				entries = (List<HazardEntry>) entriesField.get(data);
			} catch (IllegalAccessException e) {
				throw new LeafiaDevFlaw(e);
			}

			if (!CursedConfig.enableRadClassification) {
				Iterator<HazardEntry> it = entries.iterator();
				while (it.hasNext()) {
					if (it.next().getType() == HazardRegistry.RADIATION) {
						it.remove();
					}
				}
				float total = 0.0F;
				if (rod.radContainer != null) {
					double n = Math.max(0.0D, rod.radContainer.neutrons);
					total = (float) Math.max(0.0D,
							rod.radContainer.alpha
									+ rod.radContainer.beta
									+ rod.radContainer.x
									+ rod.radContainer.gamma
									+ n
									+ rod.radContainer.activation);
				}
				data.addEntry(new HazardEntry(HazardRegistry.RADIATION, total)
						.addMod(LeafiaRodItem.GENERIC_ROD_RAD_MODIFIER));
			} else {
				HazardEntry target = null;
				for (HazardEntry entry : entries) {
					if (entry.getType() == Neutrons.INSTANCE) {
						target = entry;
						break;
					}
				}
				if (target == null) {
					for (HazardEntry entry : entries) {
						if (entry.getType() == HazardRegistry.RADIATION) {
							target = entry;
							break;
						}
					}
				}
				if (target == null) {
					target = new HazardEntry(HazardRegistry.RADIATION, 0.0F);
					data.addEntry(target);
				}
				try {
					List<HazardModifier> mods = (List<HazardModifier>) modsField.get(target);
					if (mods == null || !mods.contains(LeafiaRodItem.GENERIC_ROD_RAD_MODIFIER)) {
						target.addMod(LeafiaRodItem.GENERIC_ROD_RAD_MODIFIER);
					}
				} catch (IllegalAccessException e) {
					throw new LeafiaDevFlaw(e);
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		LeafiaRodRender renderer = new LeafiaRodRender();
		for (LeafiaRodItem rod : LeafiaRodItem.fromResourceMap.values()) {
			MinecraftForgeClient.registerItemRenderer(rod, renderer);
		}
	}

	@SideOnly(Side.CLIENT)
	public static void registerNEI() {
		NEIConfig.registerHandler(new LeafiaRodCraftingNEIHandler());
		NEIConfig.registerHandler(new LeafiaRodDecayNEIHandler());

		API.hideItem(new ItemStack(LeafiaRods.leafRodKys));
		API.hideItem(new ItemStack(LeafiaRods.leafRodCatsmile));
		API.hideItem(new ItemStack(LeafiaRods.leafRodConfusion));
		API.hideItem(new ItemStack(LeafiaRods.leafRodShitfuckium));
		API.hideItem(new ItemStack(dna_felid));
		API.hideItem(new ItemStack(dna_canid));
		API.hideItem(new ItemStack(dna_eevee));
	}

	private static <T extends Item> T reg(T item, String name) {
		GameRegistry.registerItem(item, name);
		return item;
	}
}
