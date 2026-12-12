package com.ntmcursed.database;

import com.hbm.items.ModItems;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Missiles that detonate in mid-air above their target when descending.
 */
public final class AirbustMissiles {
	public static final List<Item> defaultAirDetonationMissiles = new ArrayList<Item>();
	private static boolean initialized = false;

	private AirbustMissiles() {
	}

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;
		addIfPresent(ModItems.missile_micro);
		addIfPresent(ModItems.missile_nuclear);
		addIfPresent(ModItems.missile_nuclear_cluster);
		addIfPresent(ModItems.missile_doomsday);
		addIfPresent(ModItems.missile_emp);
		addIfPresent(ModItems.missile_emp_strong);
	}

	private static void addIfPresent(Item item) {
		if (item != null && !defaultAirDetonationMissiles.contains(item)) {
			defaultAirDetonationMissiles.add(item);
		}
	}
}
