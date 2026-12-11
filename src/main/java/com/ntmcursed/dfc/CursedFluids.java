package com.ntmcursed.dfc;

import java.util.HashMap;
import java.util.Map;

import com.hbm.handler.pollution.PollutionHandler.PollutionType;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.fluid.trait.FT_Coolable.CoolingType;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingType;
import com.hbm.inventory.fluid.trait.FT_Poison;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FT_VentRadiation;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.render.util.EnumSymbol;
import com.hbm.util.CompatExternal;
import com.hbm.util.CompatFluidRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.block.OsmiridiumFluid;
import com.ntmcursed.fluids.BaleCoriumFluid;
import com.ntmcursed.fluids.ConcreteFluid;
import com.ntmcursed.fluids.FluorideFluid;
import com.ntmcursed.fluids.LOXFluid;
import com.ntmcursed.fluids.traits.FT_APRCoolable;
import com.ntmcursed.fluids.traits.FT_APRCoolant;
import com.ntmcursed.fluids.traits.FT_DFCFuel;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.fluids.traits.FT_Magnetic;

import api.hbm.fluidmk2.IFluidRegisterListener;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class CursedFluids {

	/** Fixed ids so saved tanks survive NTM adding fluids; far above anything NTM hands out itself. */
	private static final int PYROGEL_ID = 7100;
	private static final int CRYOINTER_ID = 7101;
	private static final int FLUORIDE_ID = 7102;
	private static final int UF6_233_ID = 7103;
	private static final int UF6_235_ID = 7104;
	private static final int HOT_WATER_ID = 7105;
	private static final int HOT_AIR_ID = 7106;
	private static final int RADSPICE_SLOP_ID = 7107;
	private static final int COOLANT_MAL_ID = 7108;
	private static final int DEATHSTEAM_ID = 7109;
	private static final int HF_ID = 7110;
	private static final int N2O_ID = 7111;
	private static final int FLUORINE_ID = 7112;
	private static final int OXYGEN_GAS_ID = 7113;

	public static final FT_Magnetic MAGNETIC = new FT_Magnetic();
	private static final Map<Fluid, FluidType> ffToNtm = new HashMap<Fluid, FluidType>();

	public static FluidType pyrogel;
	public static FluidType cryointer;
	public static FluidType FLUORIDE;
	public static FluidType UF6_233;
	public static FluidType UF6_235;
	public static FluidType HOT_WATER;
	public static FluidType HOT_AIR;
	public static FluidType RADSPICE_SLOP;
	public static FluidType COOLANT_MAL;
	public static FluidType DEATHSTEAM;
	public static FluidType HF;
	public static FluidType N2O;
	public static FluidType FLUORINE;
	public static FluidType OXYGEN_GAS;

	public static Fluid osmiridium;
	public static Fluid fluoride;
	public static Fluid balecorium;
	public static Fluid concrete;
	public static Fluid lox;

	private CursedFluids() { }

	private static void registerTrait(String name, Class<? extends FluidTrait> clazz) {
		FluidTrait.traitNameMap.put(name, clazz);
		if (!FluidTrait.traitList.contains(clazz)) {
			FluidTrait.traitList.add(clazz);
		}
	}

	private static ResourceLocation guiTex(String name) {
		return new ResourceLocation(CursedAddon.MODID, "textures/gui/fluids/" + name + ".png");
	}

	private static void copyTraits(FluidType from, FluidType to, boolean skipHeatCool) {
		for (FluidTrait trait : from.traits.values()) {
			if (skipHeatCool && (trait instanceof FT_Heatable || trait instanceof FT_Coolable))
				continue;
			to.addTraits(trait);
		}
	}

	public static FluidType fromFF(Fluid fluid) {
		if (fluid == null) return Fluids.NONE;
		FluidType mapped = ffToNtm.get(fluid);
		return mapped != null ? mapped : Fluids.NONE;
	}

	public static void register() {

		// Registered by hand because NTM only knows its own traits when it writes and reads the trait config
		registerTrait("desc", FT_Description.class);
		registerTrait("dfceff", FT_DFCFuel.class);
		registerTrait("lftrcoolant", FT_LFTRCoolant.class);
		registerTrait("magnetic", FT_Magnetic.class);
		registerTrait("aprcoolant", FT_APRCoolant.class);
		registerTrait("aprcoolable", FT_APRCoolable.class);

		osmiridium = new OsmiridiumFluid();
		FluidRegistry.registerFluid(osmiridium);

		fluoride = new FluorideFluid("fluoride").setDensity(1000).setTemperature(500 + 273);
		FluidRegistry.registerFluid(fluoride);
		fluoride = FluidRegistry.getFluid("fluoride");

		balecorium = new BaleCoriumFluid("balecorium").setDensity(31200).setViscosity(500).setTemperature(5000 + 273);
		FluidRegistry.registerFluid(balecorium);
		balecorium = FluidRegistry.getFluid("balecorium");

		concrete = new ConcreteFluid("leafia_concrete").setDensity(31200).setViscosity(2000);
		FluidRegistry.registerFluid(concrete);
		concrete = FluidRegistry.getFluid("leafia_concrete");

		lox = new LOXFluid("leafia_lox").setTemperature(-100 + 273);
		FluidRegistry.registerFluid(lox);
		lox = FluidRegistry.getFluid("leafia_lox");

		// NTM purges every externally registered fluid whenever it reloads its fluid list, which includes its own postInit,
		// so the fluids are registered again on each load. The same instances come back, tanks keep pointing at them.
		CompatExternal.registerFluidRegisterListener(new IFluidRegisterListener() {
			@Override
			public void onFluidsLoad() {
				registerFluids();
			}
		});
		registerFluids();
	}

	private static void registerFluids() {

		pyrogel = CompatFluidRegistry.registerFluid("PYROGEL", PYROGEL_ID, 0xFFA53B, 5, 0, 0, EnumSymbol.NOWATER,
				guiTex("pyrogel")).setTemp(2250).addTraits(Fluids.LIQUID, Fluids.VISCOUS,
				new FT_DFCFuel(2.0F), new FT_APRCoolable(Fluids.CRYOGEL, 1, 1));

		// The interstage coolant between coolant and cryogel, which is no longer mixed directly
		cryointer = CompatFluidRegistry.registerFluid("CRYOINTER", CRYOINTER_ID, 0x92CABE, 2, 0, 0, EnumSymbol.CROYGENIC,
				guiTex("cryointer")).setTemp(-90).addTraits(Fluids.LIQUID,
				new FT_Heatable().setEff(HeatingType.PA, 2.5D).setEff(HeatingType.BOILER, 1.0D).addStep(750, 1, Fluids.COOLANT, 1));

		FLUORIDE = CompatFluidRegistry.registerFluid("FLIBE", FLUORIDE_ID, 0xD3D8B9, 5, 0, 0, EnumSymbol.NONE,
				guiTex("flibe")).setTemp(500).addTraits(Fluids.LIQUID,
				new FT_Polluting().release(PollutionType.POISON, Fluids.POISON_EXTREME / 2F).release(PollutionType.HEAVYMETAL, Fluids.LEAD_FUEL),
				new FT_LFTRCoolant(1.0F));

		UF6_233 = CompatFluidRegistry.registerFluid("UF6_233", UF6_233_ID, Fluids.UF6.getColor(), Fluids.UF6.poison, Fluids.UF6.flammability,
				Fluids.UF6.reactivity, Fluids.UF6.symbol, Fluids.UF6.getTexture()).setTemp(Fluids.UF6.temperature);
		copyTraits(Fluids.UF6, UF6_233, false);

		UF6_235 = CompatFluidRegistry.registerFluid("UF6_235", UF6_235_ID, Fluids.UF6.getColor(), Fluids.UF6.poison, Fluids.UF6.flammability,
				Fluids.UF6.reactivity, Fluids.UF6.symbol, Fluids.UF6.getTexture()).setTemp(Fluids.UF6.temperature);
		copyTraits(Fluids.UF6, UF6_235, false);

		HOT_WATER = CompatFluidRegistry.registerFluid("HOT_WATER", HOT_WATER_ID, Fluids.WATER.getColor(), Fluids.WATER.poison, Fluids.WATER.flammability,
				Fluids.WATER.reactivity, Fluids.WATER.symbol, Fluids.WATER.getTexture()).setTemp(70);
		copyTraits(Fluids.WATER, HOT_WATER, true);

		HOT_AIR = CompatFluidRegistry.registerFluid("HOT_AIR", HOT_AIR_ID, Fluids.AIR.getColor(), Fluids.AIR.poison, Fluids.AIR.flammability,
				Fluids.AIR.reactivity, Fluids.AIR.symbol, Fluids.AIR.getTexture()).setTemp(50);
		copyTraits(Fluids.AIR, HOT_AIR, true);

		RADSPICE_SLOP = CompatFluidRegistry.registerFluid("RADSPICE_SLOP", RADSPICE_SLOP_ID, 0x8BAF2D, 9999999, 99999999, 9999999,
				EnumSymbol.RADIATION, guiTex("radspice_slop")).addTraits(Fluids.LIQUID, Fluids.VISCOUS, new FT_VentRadiation(20.0F));

		COOLANT_MAL = CompatFluidRegistry.registerFluid("COOLANT_MAL", COOLANT_MAL_ID, 0x880F12, 1, 0, 0,
				EnumSymbol.NONE, guiTex("coolant_mal")).setTemp(1000).addTraits(Fluids.GASEOUS,
				new FT_Coolable(Fluids.COOLANT_HOT, 1, 1, 700).setEff(CoolingType.HEATEXCHANGER, 1.0D));

		DEATHSTEAM = CompatFluidRegistry.registerFluid("DEATHSTEAM", DEATHSTEAM_ID, 0x7C0000, 4, 0, 0,
				EnumSymbol.NONE, guiTex("deathsteam")).setTemp(900).addTraits(Fluids.GASEOUS, Fluids.UNSIPHONABLE,
				new FT_Coolable(Fluids.ULTRAHOTSTEAM, 1, 10, 960).setEff(CoolingType.HEATEXCHANGER, 0.5D));

		HF = CompatFluidRegistry.registerFluid("HF", HF_ID, 0x3EA7FF, 4, 0, 1,
				EnumSymbol.ACID, guiTex("hf")).addTraits(Fluids.GASEOUS, new FT_Corrosive(40), new FT_Poison(true, 1));

		N2O = CompatFluidRegistry.registerFluid("N2O", N2O_ID, 0x6FAF30, 2, 0, 0,
				EnumSymbol.OXIDIZER, guiTex("n2o")).addTraits(Fluids.GASEOUS, new FT_DFCFuel(1.4F),
				new FT_Description("Will you stop begging me?", false));

		FluidType existingFluorine = Fluids.fromName("FLUORINE");
		if (existingFluorine != Fluids.NONE) {
			FLUORINE = existingFluorine;
		} else {
			FLUORINE = CompatFluidRegistry.registerFluid("FLUORINE", FLUORINE_ID, 0xC5B055, 4, 0, 4,
					EnumSymbol.NOWATER, guiTex("fluorine")).addTraits(Fluids.GASEOUS);
		}

		OXYGEN_GAS = CompatFluidRegistry.registerFluid("OXYGEN_GAS", OXYGEN_GAS_ID, 0x9FD5EB, 0, 0, 0,
				EnumSymbol.OXIDIZER, guiTex("oxygen_gas")).setTemp(20).addTraits(Fluids.GASEOUS,
				new FT_APRCoolant(Fluids.OXYGEN, 50, 1));

		// A reload of the trait config rebuilds the traits of NTM's own fluids, so this is done again every time too
		Fluids.DEUTERIUM.addTraits(new FT_DFCFuel(1.2F));
		Fluids.TRITIUM.addTraits(new FT_DFCFuel(1.3F));
		Fluids.OXYGEN.addTraits(new FT_DFCFuel(1.1F), MAGNETIC, new FT_Heatable().setEff(HeatingType.BOILER, 1.0D).addStep(1, 1, OXYGEN_GAS, 50));
		Fluids.HYDROGEN.addTraits(new FT_DFCFuel(1.0F));
		Fluids.NITAN.addTraits(new FT_DFCFuel(1.6F));
		Fluids.UF6.addTraits(new FT_DFCFuel(1.3F));
		Fluids.PUF6.addTraits(new FT_DFCFuel(1.4F));
		Fluids.SAS3.addTraits(new FT_DFCFuel(1.5F));
		Fluids.SCHRABIDIC.addTraits(new FT_DFCFuel(1.7F));
		Fluids.AMAT.addTraits(new FT_DFCFuel(2.2F), MAGNETIC);
		Fluids.ASCHRAB.addTraits(new FT_DFCFuel(2.5F), MAGNETIC);
		Fluids.PEROXIDE.addTraits(new FT_DFCFuel(1.05F));
		Fluids.SULFURIC_ACID.addTraits(new FT_DFCFuel(1.3F));
		Fluids.NITRIC_ACID.addTraits(new FT_DFCFuel(1.4F));
		Fluids.SOLVENT.addTraits(new FT_DFCFuel(1.45F));
		Fluids.RADIOSOLVENT.addTraits(new FT_DFCFuel(1.6F));
		Fluids.NITROGLYCERIN.addTraits(new FT_DFCFuel(1.5F));
		Fluids.DEATH.addTraits(new FT_DFCFuel(1.8F));
		Fluids.WATZ.addTraits(new FT_DFCFuel(1.5F));
		Fluids.XENON.addTraits(new FT_DFCFuel(1.25F));
		Fluids.BALEFIRE.addTraits(new FT_DFCFuel(2.4F));
		Fluids.STELLAR_FLUX.addTraits(new FT_DFCFuel(2.65F), MAGNETIC);

		Fluids.COOLANT_HOT.temperature = 400;
		Fluids.COOLANT_HOT.addTraits(new FT_Heatable().setEff(HeatingType.BOILER, 1.0D).setEff(HeatingType.HEATEXCHANGER, 1.0D).addStep(700, 1, COOLANT_MAL, 1));
		Fluids.ULTRAHOTSTEAM.addTraits(new FT_Heatable().setEff(HeatingType.BOILER, 1.0D).setEff(HeatingType.HEATEXCHANGER, 0.25D).addStep(960, 10, DEATHSTEAM, 1));
		Fluids.CRYOGEL.addTraits(new FT_Description("Lord bob asked me to$change his horrendous snowball recipe", false));

		ffToNtm.clear();
		if (fluoride != null) ffToNtm.put(fluoride, FLUORIDE);
		if (concrete != null) ffToNtm.put(concrete, Fluids.CONCRETE);
		if (lox != null) ffToNtm.put(lox, Fluids.OXYGEN);
	}
}
