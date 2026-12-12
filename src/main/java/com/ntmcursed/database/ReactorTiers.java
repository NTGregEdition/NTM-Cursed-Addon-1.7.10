package com.ntmcursed.database;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.dfc.block.CursedBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReactorTiers {
	public static final List<String> names = new ArrayList<>();
	public static final List<String> classes = new ArrayList<>();
	public static final Map<Item, Integer> redirection = new HashMap<>();
	public static final Map<String, Integer> nameRedirection = new HashMap<>();
	public static final Map<String, Integer> tierIndexByName = new HashMap<>();
	static int tier = 0;

	public static void register() {
		if (!names.isEmpty()) {
			return;
		}
		addTier("zirnox", "fission", ModBlocks.reactor_zirnox);
		addTier("pwr", "fission");
		addTierNames("pwr",
			"pwr_element", "pwr_element_old", "pwr_element_old_blank",
			"pwr_control", "pwr_reactor_control",
			"pwr_channel", "pwr_conductor",
			"pwr_exchanger",
			"pwr_terminal", "pwr_hatch", "pwr_hatch_alt",
			"pwr_port", "pwr_occs_in", "pwr_occs_out",
			"pwr_computer"
		);
		addTier("rbmk", "fission",
			ModBlocks.rbmk_absorber, ModBlocks.rbmk_autoloader,
			ModBlocks.rbmk_blank, ModBlocks.rbmk_boiler,
			ModBlocks.rbmk_control, ModBlocks.rbmk_control_mod,
			ModBlocks.rbmk_control_auto, ModBlocks.rbmk_control_reasim, ModBlocks.rbmk_control_reasim_auto,
			ModBlocks.rbmk_console, ModBlocks.rbmk_crane_console,
			ModBlocks.rbmk_cooler, ModBlocks.rbmk_heater, ModBlocks.rbmk_storage,
			ModBlocks.rbmk_rod, ModBlocks.rbmk_rod_mod,
			ModBlocks.rbmk_rod_reasim, ModBlocks.rbmk_rod_reasim_mod
		);
		addTierNames("rbmk", "rbmk_rod_realersim", "rbmk_rod_realersim_mod");
		addTier("watz", "fission",
			ModBlocks.watz, ModBlocks.struct_watz_core,
			ModBlocks.watz_end, ModBlocks.watz_cooler,
			ModBlocks.watz_element, ModBlocks.watz_pump
		);
		addTier("apr", "particle");
		addTierNames("apr", "apr_core", "apr_port", "apr_component", "apr_outlet");
		addTier("fusion", "fusion",
			ModBlocks.fusion_torus, ModBlocks.fusion_klystron,
			ModBlocks.fusion_component, ModBlocks.struct_torus_core,
			ModBlocks.fusion_boiler,
			ModBlocks.fusion_mhdt, ModBlocks.fusion_breeder,
			ModBlocks.fusion_collector, ModBlocks.fusion_coupler
		);
		addTier("icf", "fusion",
			ModBlocks.icf, ModBlocks.struct_icf_core,
			ModBlocks.icf_component,
			ModBlocks.icf_controller, ModBlocks.icf_laser_component
		);
		addTier("ams", "core");
		addTierNames("ams", "ams_base", "ams_emitter", "ams_limiter");
		addTier("dfc", "core",
			ModBlocks.dfc_core,
			ModBlocks.dfc_emitter, ModBlocks.dfc_receiver,
			ModBlocks.dfc_stabilizer, ModBlocks.dfc_injector,
			CursedBlocks.dfc_exchanger, CursedBlocks.dfc_reinforced
		);
	}

	static void addTier(String translationKey, String reactorClass, Block... blocks) {
		int idx = tier;
		names.add(translationKey);
		classes.add(reactorClass);
		tierIndexByName.put(translationKey, idx);
		for (Block block : blocks) {
			if (block != null) {
				Item item = Item.getItemFromBlock(block);
				if (item != null) {
					redirection.put(item, idx);
				}
			}
		}
		tier++;
	}

	/**
	 * Registers additional blocks under an already-defined tier (used by Waves 1-4).
	 */
	public static void addToTier(String tierName, Block... blocks) {
		Integer idx = tierIndexByName.get(tierName);
		if (idx == null) {
			return;
		}
		for (Block block : blocks) {
			if (block != null) {
				Item item = Item.getItemFromBlock(block);
				if (item != null) {
					redirection.put(item, idx);
				}
			}
		}
	}

	/**
	 * Registers registry path aliases under a tier before or after blocks exist.
	 */
	public static void addTierNames(String tierName, String... paths) {
		Integer idx = tierIndexByName.get(tierName);
		if (idx == null) {
			return;
		}
		for (String path : paths) {
			nameRedirection.put(path, idx);
		}
	}

	@Nullable
	public static Integer getTier(Item item) {
		if (item == null) {
			return null;
		}
		Integer direct = redirection.get(item);
		if (direct != null) {
			return direct;
		}
		Object regName = Item.itemRegistry.getNameForObject(item);
		if (regName != null) {
			String full = regName.toString();
			int colon = full.indexOf(':');
			String path = colon >= 0 ? full.substring(colon + 1) : full;
			if (path.startsWith("tile.")) {
				path = path.substring(5);
			} else if (path.startsWith("item.")) {
				path = path.substring(5);
			}
			Integer byName = nameRedirection.get(path);
			if (byName != null) {
				redirection.put(item, byName);
				return byName;
			}
		}
		return null;
	}
}
