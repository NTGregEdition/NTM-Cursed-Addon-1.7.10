package com.ntmcursed.dfc;

import java.util.HashMap;
import java.util.Map;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.ntmcursed.fluids.traits.FT_DFCFuel;

/** Fuel efficiency per fluid for the reworked DFC; fluids not listed cannot fuel the core. */
public final class DfcFuels {

	private static final Map<FluidType, Float> EFFICIENCY = new HashMap<FluidType, Float>();

	private DfcFuels() { }

	static {
		put(Fluids.DEUTERIUM, 1.2F);
		put(Fluids.TRITIUM, 1.3F);
		put(Fluids.OXYGEN, 1.1F);
		put(Fluids.HYDROGEN, 1.0F);
		put(Fluids.NITAN, 1.6F);
		put(Fluids.UF6, 1.3F);
		put(Fluids.PUF6, 1.4F);
		put(Fluids.SAS3, 1.5F);
		put(Fluids.SCHRABIDIC, 1.7F);
		put(Fluids.AMAT, 2.2F);
		put(Fluids.ASCHRAB, 2.5F);
		put(Fluids.PEROXIDE, 1.05F);
		put(Fluids.SULFURIC_ACID, 1.3F);
		put(Fluids.NITRIC_ACID, 1.4F);
		put(Fluids.SOLVENT, 1.45F);
		put(Fluids.RADIOSOLVENT, 1.6F);
		put(Fluids.NITROGLYCERIN, 1.5F);
		put(Fluids.DEATH, 1.8F);
		put(Fluids.WATZ, 1.5F);
		put(Fluids.XENON, 1.25F);
		put(Fluids.BALEFIRE, 2.4F);
		put(Fluids.STELLAR_FLUX, 2.65F);
	}

	private static void put(FluidType type, float efficiency) {
		if(type != null) EFFICIENCY.put(type, efficiency);
	}

	public static float efficiency(FluidType type) {
		if(type == null) return 0.0F;
		FT_DFCFuel trait = type.getTrait(FT_DFCFuel.class);
		if(trait != null) return trait.getModifier();
		Float value = EFFICIENCY.get(type);
		return value == null ? 0.0F : value;
	}
}
