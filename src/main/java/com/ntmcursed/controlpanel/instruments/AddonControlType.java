package com.ntmcursed.controlpanel.instruments;

import com.ntmcursed.controlpanel.controls.ControlType;

public final class AddonControlType {

	public static final ControlType RBMK_DISPLAY = ControlType.registerOrGet("RBMK Display");
	public static final ControlType GRAPH = ControlType.registerOrGet("Graph");
	public static final ControlType LEVER = ControlType.registerOrGet("Lever");

	private AddonControlType() {
	}

	public static void init() {
	}
}
