package com.ntmcursed.controlpanel.nodes;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;

import java.util.function.Function;
import java.util.function.Supplier;

public class NodeGetVar extends Node {

	public Control ctrl;
	public boolean global = false;
	public String varName;
	public NodeDropdown varSelector;

	public NodeGetVar(float x, float y, Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;
		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.GENERIC, new DataValueFloat(0)));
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
				outputs.get(0).type = evaluate(0).getType();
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
		tag.setString("nodeType", "getVar");
		tag.setBoolean("global", global);
		tag.setString("varName", varName);
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		global = tag.getBoolean("global");
		varName = tag.getString("varName");
		super.readFromNBT(tag, sys);
		refreshVariableReference();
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
	public DataValue evaluate(int idx) {
		if (varName.isEmpty()) {
			return new DataValueFloat(0);
		}
		if (global) {
			return ctrl.getGlobalVar(varName);
		} else {
			return ctrl.getVar(varName);
		}
	}

	public NodeGetVar setData(String varName, boolean isGlobal) {
		this.varName = varName;
		this.global = isGlobal;
		refreshVariableReference();
		return this;
	}

	private void refreshVariableReference() {
		setVarSelector();
		if (!varName.isEmpty()) {
			this.outputs.get(0).type = evaluate(0).getType();
		}
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorInput;
	}

	@Override
	public String getDisplayName() {
		return "Get Variable";
	}
}
