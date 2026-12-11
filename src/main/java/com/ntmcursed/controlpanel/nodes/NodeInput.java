package com.ntmcursed.controlpanel.nodes;

import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

public class NodeInput extends Node {

	public String name;

	public NodeInput(float x, float y, String name) {
		super(x, y);
		this.name = name != null ? name : "";
	}

	@Override
	public DataValue evaluate(int idx) {
		return outputs.get(idx).defaultValue;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "input");
		tag.setString("name", name);
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		this.name = tag.getString("name");
		super.readFromNBT(tag, sys);
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorInput;
	}

	@Override
	public String getDisplayName() {
		return name;
	}

	public NodeInput setVars(Map<String, DataValue> vars) {
		outputs.clear();
		for (Entry<String, DataValue> e : vars.entrySet()) {
			NodeConnection c = new NodeConnection(e.getKey(), this, outputs.size(), false, e.getValue().getType(), e.getValue().copy());
			outputs.add(c);
		}
		this.recalcSize();
		return this;
	}

	public NodeInput setOutputFromVars(Map<String, DataValue> vars) {
		for (NodeConnection c : outputs) {
			if (Objects.equals(c.name, "from index")) {
				c.enumSelector = null;
				continue;
			}
			DataValue val = vars.get(c.name);
			if (val != null) {
				c.setDefault(val);
			}
		}
		return this;
	}
}
