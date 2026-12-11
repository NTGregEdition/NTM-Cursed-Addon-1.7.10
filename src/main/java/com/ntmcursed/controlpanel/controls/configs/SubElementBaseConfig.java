package com.ntmcursed.controlpanel.controls.configs;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.SubElement;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class SubElementBaseConfig extends SubElement {
	protected static final int[] DEFAULT_PREVIEW_RECT = new int[] { 84, 80, 88, 88 };

	public SubElementBaseConfig(GuiControlEdit gui, Map<String, DataValue> map) {
		super(gui);
	}

	public Map<String, DataValue> getConfigs() {
		Map<String, DataValue> configs = new HashMap<String, DataValue>();
		fillConfigs(configs);
		return configs;
	}

	public void fillConfigs(Map<String, DataValue> configs) {
	}

	public int[] getPreviewTransform() {
		return DEFAULT_PREVIEW_RECT;
	}

	protected static void putFloatConfig(Map<String, DataValue> configs, String key, float value) {
		DataValue dataValue = configs.get(key);
		if (dataValue instanceof DataValueFloat) {
			((DataValueFloat) dataValue).num = value;
		} else {
			configs.put(key, new DataValueFloat(value));
		}
	}

	protected static void putStringConfig(Map<String, DataValue> configs, String key, String value) {
		DataValue dataValue = configs.get(key);
		if (dataValue instanceof DataValueString) {
			((DataValueString) dataValue).set(value);
		} else {
			configs.put(key, new DataValueString(value));
		}
	}
}
