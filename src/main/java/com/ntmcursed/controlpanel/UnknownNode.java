package com.ntmcursed.controlpanel;

import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueComposite;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Set;

public class UnknownNode extends Node {
	NBTTagCompound tagBase;

	public UnknownNode(float x, float y, NBTTagCompound tag) {
		super(x, y);
		tagBase = tag;
		NBTTagCompound inputs = tag.getCompoundTag("in");
		for (int i = 0; i < inputs.func_150296_c().size(); i++) {
			NodeConnection c = new NodeConnection(null, this, 0, false, null, new DataValueFloat(0));
			c.buildFromNBT(inputs.getCompoundTag("con" + i));
			this.inputs.add(c);
		}
		NBTTagCompound outputs = tag.getCompoundTag("out");
		for (int i = 0; i < outputs.func_150296_c().size(); i++) {
			NodeConnection c = new NodeConnection(null, this, 0, false, null, new DataValueFloat(0));
			c.buildFromNBT(outputs.getCompoundTag("con" + i));
			this.outputs.add(c);
		}
		recalcSize();
	}

	@Override
	public DataValue evaluate(int idx) {
		switch (outputs.get(idx).type) {
			case ENUM:
				throw new UnsupportedOperationException("Control panel contains unresolved node type!");
			case COMPOSITE:
				return new DataValueComposite();
			case NUMBER:
				return new DataValueFloat(Float.NaN);
			case STRING:
			case GENERIC:
				return new DataValueString("ERROR");
			default:
				return null;
		}
	}

	@Override
	public float[] getColor() {
		return new float[] { 1, 1, 1 };
	}

	@Override
	public String getDisplayName() {
		return "Unknown";
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
	}

	@Override
	@SuppressWarnings("unchecked")
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		for (String s : (Set<String>) tagBase.func_150296_c()) {
			tag.setTag(s, tagBase.getTag(s));
		}
		return super.writeToNBT(tag, sys);
	}
}
