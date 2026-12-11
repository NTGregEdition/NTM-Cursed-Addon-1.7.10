package com.ntmcursed.controlpanel.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeSetVar extends NodeOutput {

	public Control ctrl;
	public boolean global = false;
	public NodeDropdown varSelector;
	public String varName;

	public NodeSetVar(float x, float y, final Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;
		this.inputs.add(new NodeConnection("Input", this, 0, true, DataType.GENERIC, new DataValueFloat(0)));
		NodeDropdown globalSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				if ("Global".equals(s) && !global) {
					global = true;
					varName = "";
				}
				if ("Local".equals(s) && global) {
					global = false;
					varName = "";
				}
				setVarSelector();
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return global ? "Global" : "Local";
			}
		});
		globalSelector.list.addItems("Global", "Local");
		this.otherElements.add(globalSelector);

		varSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				varName = s;
				DataValue val = global ? ctrl.getGlobalVar(s) : ctrl.getVar(s);
				inputs.get(0).type = val.getType();
				inputs.get(0).setDefault(val);
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return varName;
			}
		});
		setVarSelector();
		this.otherElements.add(varSelector);

		varName = "";
		recalcSize();
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "setVar");
		tag.setBoolean("global", global);
		tag.setString("varName", varName);
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		global = tag.getBoolean("global");
		varName = tag.getString("varName");
		super.readFromNBT(tag, sys);
		refreshVariableReference(true);
	}

	public void setVarSelector() {
		varSelector.list.itemNames.clear();
		if (global) {
			for (String name : ctrl.panel.globalVars.keySet()) {
				varSelector.list.addItems(name);
			}
		} else {
			for (String name : ctrl.vars.keySet()) {
				varSelector.list.addItems(name);
			}
		}
	}

	@Override
	public boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> positions) {
		if (varName.isEmpty()) {
			return true;
		}
		if (global) {
			ctrl.panel.globalVars.put(varName, inputs.get(0).evaluate());
		} else {
			ctrl.vars.put(varName, inputs.get(0).evaluate());
		}
		return true;
	}

	public NodeSetVar setData(String varName, boolean isGlobal) {
		this.varName = varName;
		this.global = isGlobal;
		refreshVariableReference(false);
		return this;
	}

	private void refreshVariableReference(boolean preserveDefault) {
		setVarSelector();
		if (varName.isEmpty()) {
			return;
		}
		DataValue val = global ? ctrl.panel.globalVars.get(varName) : ctrl.vars.get(varName);
		if (val == null) {
			return;
		}
		NodeConnection in = this.inputs.get(0);
		in.type = val.getType();
		if (!preserveDefault || in.defaultValue == null || in.defaultValue.getType() != val.getType()) {
			in.setDefault(val.copy());
		} else {
			// Rebuild enumSelector if needed without overwriting the deserialized value
			in.setDefault(in.defaultValue);
		}
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorOutput;
	}

	@Override
	public String getDisplayName() {
		return "Set Variable";
	}
}
