package com.ntmcursed.controlpanel;

import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueEnum;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ControlEvent {

	private static final Map<String, ControlEvent> REGISTRY = new HashMap<String, ControlEvent>();
	private static boolean initialized = false;

	public String name;
	public Map<String, DataValue> vars = new LinkedHashMap<String, DataValue>();

	public ControlEvent(String name) {
		this.name = name;
	}

	public ControlEvent setVar(String key, DataValue val) {
		vars.put(key, val);
		return this;
	}

	public ControlEvent setVar(String key, float f) {
		vars.put(key, new DataValueFloat(f));
		return this;
	}

	public ControlEvent setVar(String key, boolean b) {
		vars.put(key, new DataValueFloat(b));
		return this;
	}

	public ControlEvent setVar(String key, String str) {
		vars.put(key, new DataValueString(str));
		return this;
	}

	public <E extends Enum<E>> ControlEvent setVar(String key, E enm) {
		vars.put(key, new DataValueEnum<E>(enm));
		return this;
	}

	public ControlEvent copy() {
		ControlEvent evt = new ControlEvent(name);
		for (Entry<String, DataValue> def : vars.entrySet()) {
			evt.vars.put(def.getKey(), def.getValue().copy());
		}
		return evt;
	}

	public NBTTagCompound writeToNBT(NBTTagCompound tag) {
		tag.setString("name", this.name);
		NBTTagCompound vars = new NBTTagCompound();
		for (Entry<String, DataValue> e : this.vars.entrySet()) {
			vars.setTag(e.getKey(), e.getValue().writeToNBT());
		}
		tag.setTag("vars", vars);
		return tag;
	}

	@SuppressWarnings("unchecked")
	public static ControlEvent readFromNBT(NBTTagCompound tag) {
		ControlEvent evt = ControlEvent.newEvent(tag.getString("name"));
		NBTTagCompound vars = tag.getCompoundTag("vars");
		for (String k : (Set<String>) vars.func_150296_c()) {
			DataValue val = DataValue.newFromNBT(vars.getTag(k));
			if (val != null) {
				evt.vars.put(k, val);
			}
		}
		return evt;
	}

	public static ControlEvent newEvent(String name) {
		return getRegisteredEvent(name).copy();
	}

	public static ControlEvent getRegisteredEvent(String name) {
		ControlEvent e = REGISTRY.get(name);
		if (e == null) {
			throw new RuntimeException("Unregistered control event: " + name);
		}
		return e;
	}

	public static void register(ControlEvent c) {
		REGISTRY.put(c.name, c);
	}

	public static void init() {
		if (initialized) return;
		initialized = true;

		// NTM:CE stock events
		register(new ControlEvent("tick").setVar("time", 0));
		register(new ControlEvent("door_open_state").setVar("state", 0));
		register(new ControlEvent("door_toggle").setVar("passcode", 0));
		register(new ControlEvent("turret_set_target").setVar("players", false).setVar("passive", false).setVar("hostile", true).setVar("machines", true));
		register(new ControlEvent("turret_switch").setVar("isOn", true).setVar("isBlacklistFilter", true));
		register(new ControlEvent("lever_toggle").setVar("isOn", false));
		register(new ControlEvent("spinny_light_power").setVar("isOn", false));
		register(new ControlEvent("siren_set_state").setVar("isOn", false));
		register(new ControlEvent("tank_set_mode").setVar("mode", 0));
		register(new ControlEvent("rbmk_ctrl_set_color").setVar("color", 0));
		register(new ControlEvent("rbmk_ctrl_set_level").setVar("level", 0));
		register(new ControlEvent("rbmk_crane_move").setVar("up", 0).setVar("down", 0).setVar("left", 0).setVar("right", 0));
		register(new ControlEvent("rbmk_crane_load"));
		register(new ControlEvent("ctrl_press").setVar("isSneaking", false));
		register(new ControlEvent("redstone_input")
				.setVar("facing", ForgeDirection.NORTH)
				.setVar("power", 0)
				.setVar("weak", 0)
				.setVar("strong", 0)
				.setVar("isPowered", false)
				.setVar("isWeaklyPowered", false)
				.setVar("isStronglyPowered", false));
		register(new ControlEvent("initialize"));

		// LCA addon events (from MixinControlEvent)
		register(new ControlEvent("set_booster_level").setVar("level", 0));
		register(new ControlEvent("set_booster_active").setVar("active", 0));
		register(new ControlEvent("set_absorber_level").setVar("level", 0));
		register(new ControlEvent("set_stabilizer_level").setVar("level", 0));
		register(new ControlEvent("torch_set_state").setVar("isOn", 0));
		register(new ControlEvent("pwr_ctrl_set_level").setVar("level", 0));
		register(new ControlEvent("lftr_ctrl_set_level").setVar("level", 0));
		register(new ControlEvent("pwr_computer_set_master").setVar("level", 0));
		register(new ControlEvent("pwr_computer_set_level").setVar("name", "").setVar("level", 0));
		register(new ControlEvent("set_pump_buffer").setVar("size", 0));
		register(new ControlEvent("set_pump_pressure").setVar("pu", 0));
		register(new ControlEvent("set_pump_priority").setVar("priority", 2));
		register(new ControlEvent("zirnox_ctrl_set_level").setVar("level", 0));
		register(new ControlEvent("setGlobalVar").setVar("name", "").setVar("value", ""));
		register(new ControlEvent("setIOMode").setVar("mode", 0));
		register(new ControlEvent("heater_set").setVar("heatPerTick", 0));
		register(new ControlEvent("burner_set").setVar("isOn", 0));
		register(new ControlEvent("set_pulser_active").setVar("active", 0).setVar("code", ""));
		register(new ControlEvent("set_pulser_detonation").setVar("charge", 0).setVar("code", ""));
	}
}
