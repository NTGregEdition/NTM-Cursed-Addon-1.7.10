package com.ntmcursed.contents.control.fuel.nuclearfuel;

/**
 * Novelty ("sludge/bullshit") unit conversion helpers for nuclear fuel rod tooltips.
 */
public final class BullshitUnits {

	private BullshitUnits() { }

	public static double sToSj(double v) { return v / 37.0D; }
	public static double pSToPSj(double v) { return v * 37.0D; }

	public static double mToBn(double v) { return v / 0.2D; }

	public static double heToCn(double v) { return v * 15.0D; }
	public static double hePSToCnPSj(double v) { return pSToPSj(heToCn(v)); }

	public static double celsiusToBm(double v) { return (v + 273.15D) / 8.26446281D; }

	public static double bmToG(double v) {
		return (v > (121.0D / 1000.0D) * 324.15D)
				? (-14.0D + Math.sqrt(196.0D - 32.0D * (324.15D - (1000.0D / 121.0D) * v))) / 16.0D
				: (14.0D - Math.sqrt(196.0D + 32.0D * (324.15D - (1000.0D / 121.0D) * v))) / 16.0D;
	}

	public static double celsiusToG(double v) { return bmToG(celsiusToBm(v)); }
}
