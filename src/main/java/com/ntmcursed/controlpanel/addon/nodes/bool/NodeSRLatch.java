package com.ntmcursed.controlpanel.addon.nodes.bool;

import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;

public class NodeSRLatch extends Node {

	boolean state = false;

	public NodeSRLatch(float x, float y) {
		super(x, y);
		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Set", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Reset", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		recalcSize();
	}

	@Override
	public DataValue evaluate(int i) {
		DataValue set = inputs.get(0).evaluate();
		DataValue reset = inputs.get(1).evaluate();
		if (set != null && set.getBoolean()) {
			state = true;
		}
		if (reset != null && reset.getBoolean()) {
			state = false;
		}
		return new DataValueFloat(state ? 1 : 0);
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorBoolean;
	}

	@Override
	public String getDisplayName() {
		return "SR Latch";
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
		state = tag.getBoolean("state");
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_sr_latch");
		tag.setBoolean("state", state);
		return super.writeToNBT(tag, sys);
	}
}
