package com.ntmcursed.unsorted;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Novelty ("sludge/bullshit") unit conversion helpers for GUI tooltips when {@code CursedConfig.bullshitUnits} is enabled.
 */
@SideOnly(Side.CLIENT)
public class BullshitInDavenportIowa {

	// TIME
	public static double SToSj(double v) { return v / 37.0D; }
	public static double PSToPSj(double v) { return v * 37.0D; }

	// DISTANCE
	public static double MToBn(double v) { return v / 0.2D; }

	// ENERGY (1 HE = 3 J = 15 cn)
	public static double HEToCn(double v) { return v * 15.0D; }
	public static double HEPSToCnPSj(double v) { return PSToPSj(HEToCn(v)); }

	// TEMPERATURE
	public static double CelsiusToBm(double v) { return (v + 273.15D) / 8.26446281D; }
	public static double BmToG(double v) {
		return (v > (121.0D / 1000.0D) * 324.15D)
				? (-14.0D + Math.sqrt(196.0D - 32.0D * (324.15D - (1000.0D / 121.0D) * v))) / 16.0D
				: (14.0D - Math.sqrt(196.0D + 32.0D * (324.15D - (1000.0D / 121.0D) * v))) / 16.0D;
	}
	public static double CelsiusToG(double v) { return BmToG(CelsiusToBm(v)); }

	// RADIATION
	public static double RADToGy(double v) { return v / 100.0D; }
	public static double GyToEx(double v) { return v / 0.8571429D; }
	public static double RADToEx(double v) { return GyToEx(RADToGy(v)); }
	public static double SvToDy(double v) { return v / 6.0D; }
	public static double RADToDy(double v) { return SvToDy(RADToGy(v)); }
	public static double RADPSToExPSj(double v) { return PSToPSj(RADToEx(v)); }
	public static double SvPSToDyPSJ(double v) { return PSToPSj(SvToDy(v)); }
}
