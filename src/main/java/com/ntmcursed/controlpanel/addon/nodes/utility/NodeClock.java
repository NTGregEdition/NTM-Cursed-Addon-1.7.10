package com.ntmcursed.controlpanel.addon.nodes.utility;

import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.addon.AddonNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.passive.LeafiaPassiveServer;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;

public class NodeClock extends Node {

	public int internalCounter = 0;

	public NodeClock(float x, float y) {
		super(x, y);
		this.outputs.add(new NodeConnection("Clock Signal", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Uptime", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(1)));
		this.inputs.add(new NodeConnection("Downtime", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(1)));
		evalCache = new DataValue[1];
		recalcSize();
	}

	@Override
	public DataValue evaluate(int idx) {
		if (cacheValid) {
			return evalCache[0];
		}
		cacheValid = true;

		DataValue up = inputs.get(0).evaluate();
		DataValue down = inputs.get(1).evaluate();
		int uptime = Math.max(up != null ? (int) up.getNumber() : 1, 1);
		int downtime = Math.max(down != null ? (int) down.getNumber() : 1, 1);
		int total = uptime + downtime;

		if (!LeafiaPassiveServer.tickedNodes.contains(this)) {
			LeafiaPassiveServer.tickedNodes.add(this);
			internalCounter = Math.floorMod(internalCounter + 1, total);
		}
		return evalCache[0] = new DataValueFloat(Math.floorMod(internalCounter, total) < uptime ? 1 : 0);
	}

	@Override
	public float[] getColor() {
		return AddonNodesRegister.colorUtility;
	}

	@Override
	public String getDisplayName() {
		return "Clock";
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
		internalCounter = tag.getInteger("counter");
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_clock");
		tag.setInteger("counter", internalCounter);
		return super.writeToNBT(tag, sys);
	}
}
