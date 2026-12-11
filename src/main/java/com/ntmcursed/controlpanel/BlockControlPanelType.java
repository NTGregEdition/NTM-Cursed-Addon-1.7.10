package com.ntmcursed.controlpanel;

import java.util.Locale;

public enum BlockControlPanelType {
	CUSTOM_PANEL,
	FRONT_PANEL;

	public String getName() {
		return toString().toLowerCase(Locale.ENGLISH);
	}
}
