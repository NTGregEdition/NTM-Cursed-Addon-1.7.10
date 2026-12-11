package com.ntmcursed.dfc;

import java.util.HashMap;
import java.util.Map;

import com.hbm.items.ModItems;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Catalyst and core stats of the reworked DFC. NTM 1.7.10's own AMS values use different units, so the model keeps its own tables. */
public final class CoreStats {

	public static final class Catalyst {

		public final long powerAbs;
		public final float powerMod;
		public final float heatMod;
		public final float fuelMod;
		public final int melting;

		Catalyst(long powerAbs, float powerMod, float heatMod, float fuelMod, int melting) {
			this.powerAbs = powerAbs;
			this.powerMod = powerMod;
			this.heatMod = heatMod;
			this.fuelMod = fuelMod;
			this.melting = melting;
		}
	}

	public static final class Core {

		public final int index;
		public final int power;
		public final float heat;
		public final float fuel;

		Core(int index, int power, float heat, float fuel) {
			this.index = index;
			this.power = power;
			this.heat = heat;
			this.fuel = fuel;
		}
	}

	private static final Map<Item, Catalyst> CATALYSTS = new HashMap<Item, Catalyst>();
	private static final Map<Item, Core> CORES = new HashMap<Item, Core>();

	private CoreStats() { }

	public static void init() {

		catalyst(ModItems.ams_catalyst_iron, 10L, 0.5F, 1.5F, 1.5F, 2900);
		catalyst(ModItems.ams_catalyst_copper, 100L, 0.6F, 1.2F, 0.6F, 2250);
		catalyst(ModItems.ams_catalyst_aluminium, 250L, 0.7F, 0.85F, 0.85F, 2250);
		catalyst(ModItems.ams_catalyst_lithium, 500L, 0.8F, 0.75F, 1.15F, 600);
		catalyst(ModItems.ams_catalyst_beryllium, 1000L, 0.9F, 1.15F, 0.75F, 1287);
		catalyst(ModItems.ams_catalyst_tungsten, 5000L, 1.0F, 1.0F, 0.95F, 3422);
		catalyst(ModItems.ams_catalyst_cobalt, 10000L, 1.02F, 0.95F, 1.0F, 1495);
		catalyst(ModItems.ams_catalyst_niobium, 25000L, 1.05F, 1.15F, 1.0F, 2900);
		catalyst(ModItems.ams_catalyst_cerium, 50000L, 1.05F, 1.0F, 1.15F, 2900);
		catalyst(ModItems.ams_catalyst_thorium, 100000L, 1.1F, 0.95F, 1.2F, 800);
		catalyst(ModItems.ams_catalyst_strontium, 200000L, 1.15F, 0.9F, 1.3F, 3200);
		catalyst(ModItems.ams_catalyst_caesium, 400000L, 1.2F, 0.85F, 1.4F, 1952);
		catalyst(ModItems.ams_catalyst_schrabidium, 600000L, 1.3F, 0.7F, 1.25F, 3000);
		catalyst(ModItems.ams_catalyst_euphemium, 800000L, 1.5F, 1.25F, 0.7F, 4000);
		catalyst(ModItems.ams_catalyst_dineutronium, 1000000L, 2.0F, 1.5F, 2.0F, 6000);

		core(ModItems.ams_core_sing, 0, 500, 0.8F, 1.5F);
		core(ModItems.ams_core_wormhole, 1, 650, 1.5F, 0.8F);
		core(ModItems.ams_core_eyeofharmony, 2, 800, 1.5F, 2.0F);
		core(ModItems.glitch, 3, 7500, 0.4F, 3.0F);
		core(ModItems.ams_core_thingy, 4, 2500, 0.7F, 0.7F);
	}

	private static void catalyst(Item item, long powerAbs, float powerMod, float heatMod, float fuelMod, int melting) {
		if(item != null) CATALYSTS.put(item, new Catalyst(powerAbs, powerMod, heatMod, fuelMod, melting));
	}

	private static void core(Item item, int index, int power, float heat, float fuel) {
		if(item != null) CORES.put(item, new Core(index, power, heat, fuel));
	}

	/** @return the catalyst stats, or null when the stack is not a catalyst. */
	public static Catalyst catalyst(ItemStack stack) {
		return stack == null ? null : CATALYSTS.get(stack.getItem());
	}

	/** @return the core stats, or null when the stack is not a core. */
	public static Core core(ItemStack stack) {
		return stack == null ? null : CORES.get(stack.getItem());
	}

	public static double stabilizationDiv(double stabilization) {
		return 1.0D + Math.sqrt(stabilization * 10.0D);
	}

	public static double stabilizationDivAlt(double stabilization) {
		return Math.pow(stabilization / 3.0D, 2.0D) * 3.0D + 1.0D;
	}
}
