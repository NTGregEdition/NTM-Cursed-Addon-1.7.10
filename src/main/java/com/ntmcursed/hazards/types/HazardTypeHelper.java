package com.ntmcursed.hazards.types;

import com.ntmcursed.CursedConfig;

public final class HazardTypeHelper {
	private HazardTypeHelper() {}

	public static double accountConfig(double value) {
		return CursedConfig.enableRadClassification ? value : 1.0;
	}
}
