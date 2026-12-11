package com.ntmcursed.unsorted.fluids;

import com.hbm.inventory.fluid.FluidType;
import com.ntmcursed.dfc.CursedFluids;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Icon overlay names for {@link com.hbm.items.machine.ItemFluidIcon} isotope fluids. */
public final class FluidIconOverlays {

	public static final String PREFIX = "fluid_icon_overlays/";
	public static final List<String> OVERLAYS = Collections.unmodifiableList(
			Arrays.asList("isotope_lime", "isotope_orange")
	);

	private FluidIconOverlays() { }

	public static String getOverlay(FluidType fluid) {
		if (fluid == null) {
			return null;
		}
		if (fluid == CursedFluids.UF6_233) {
			return "isotope_orange";
		}
		if (fluid == CursedFluids.UF6_235) {
			return "isotope_lime";
		}
		return null;
	}
}
