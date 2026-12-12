package com.ntmcursed.contents.control.battery;

import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;

/**
 * Resolves and holds the Leafia-added {@link EnumBatteryPack} entries appended by {@link com.ntmcursed.mixin.MixinEnumBatteryPack}.
 */
public final class AddonEnumBatteryPack {

	public static EnumBatteryPack BATTERY_DESH;
	public static EnumBatteryPack BATTERY_EUPHEMIUM;
	public static EnumBatteryPack BATTERY_SLOP;
	public static EnumBatteryPack BATTERY_SPK;
	public static EnumBatteryPack BATTERY_ELECTRO;
	public static EnumBatteryPack BATTERY_SATURNITE;

	static {
		init();
	}

	private AddonEnumBatteryPack() { }

	public static void init() {
		BATTERY_DESH = resolve("BATTERY_DESH");
		BATTERY_EUPHEMIUM = resolve("BATTERY_EUPHEMIUM");
		BATTERY_SLOP = resolve("BATTERY_SLOP");
		BATTERY_SPK = resolve("BATTERY_SPK");
		BATTERY_ELECTRO = resolve("BATTERY_ELECTRO");
		BATTERY_SATURNITE = resolve("BATTERY_SATURNITE");
	}

	private static EnumBatteryPack resolve(String name) {
		try {
			return EnumBatteryPack.valueOf(name);
		} catch (IllegalArgumentException ignored) {
			return null;
		}
	}
}
