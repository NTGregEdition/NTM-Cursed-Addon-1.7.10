package com.ntmcursed.controlpanel.addon.nodes.utility;

import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.addon.AddonNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import net.minecraft.nbt.NBTTagCompound;

public class NodeParseFloat extends Node {

	public NodeParseFloat(float x, float y) {
		super(x, y);
		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));
		this.outputs.add(new NodeConnection("Is Error", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Input", this, inputs.size(), true, DataType.STRING, new DataValueString("0")));
		evalCache = new DataValue[2];
		recalcSize();
	}

	@Override
	public DataValue evaluate(int idx) {
		if (cacheValid) {
			return evalCache[idx];
		}
		cacheValid = true;

		DataValue in = inputs.get(0).evaluate();
		if (in == null) {
			evalCache[0] = new DataValueFloat(0);
			evalCache[1] = new DataValueFloat(1);
			return evalCache[idx];
		}

		try {
			float val = Float.parseFloat(in.toString());
			evalCache[0] = new DataValueFloat(val);
			evalCache[1] = new DataValueFloat(0);
		} catch (NumberFormatException e) {
			evalCache[0] = new DataValueFloat(0);
			evalCache[1] = new DataValueFloat(1);
		}
		return evalCache[idx];
	}

	@Override
	public float[] getColor() {
		return AddonNodesRegister.colorUtility;
	}

	@Override
	public String getDisplayName() {
		return "Text to Number";
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_parse_float");
		return super.writeToNBT(tag, sys);
	}
}
