package com.ntmcursed.contents.machines.elevators.car.styles;

import com.ntmcursed.dev.items.itembase.AddonItemBase;

public class EvStyleItem extends AddonItemBase {
	public enum StyleType {
		FLOOR, CEILING, WALL
	}

	final String res;
	public final StyleType type;

	public EvStyleItem(String s, StyleType type) {
		super(s, "leafia/elevators/chip");
		this.res = s.substring(3);
		this.type = type;
	}

	public String getStyleId() {
		return res;
	}
}
