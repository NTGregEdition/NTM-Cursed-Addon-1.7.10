package com.ntmcursed.controlpanel.addon.nodes.utility;

import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.addon.AddonNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class NodeRNG extends Node {

	public World world;
	private Control parentControl;

	public NodeRNG(float x, float y, World world) {
		this(x, y, world, null);
	}

	public NodeRNG(float x, float y, World world, Control parentControl) {
		super(x, y);
		this.world = world;
		this.parentControl = parentControl;
		this.outputs.add(new NodeConnection("Random", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Min", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Max", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(1)));
		evalCache = new DataValue[1];
		recalcSize();
	}

	private World resolveWorld() {
		if (world != null) {
			return world;
		}
		if (parentControl != null && parentControl.panel != null && parentControl.panel.parent != null) {
			return parentControl.panel.parent.getControlWorld();
		}
		return null;
	}

	@Override
	public DataValue evaluate(int idx) {
		if (cacheValid) {
			return evalCache[0];
		}
		cacheValid = true;

		DataValue minVal = inputs.get(0).evaluate();
		DataValue maxVal = inputs.get(1).evaluate();
		int min = minVal != null ? (int) minVal.getNumber() : 0;
		int max = maxVal != null ? (int) maxVal.getNumber() : 1;
		World targetWorld = resolveWorld();
		if (targetWorld == null) {
			return evalCache[0] = new DataValueFloat(min);
		}
		int bound = max - min + 1;
		if (bound <= 0) {
			return evalCache[0] = new DataValueFloat(Float.NaN);
		}
		return evalCache[0] = new DataValueFloat(targetWorld.rand.nextInt(bound) + min);
	}

	@Override
	public float[] getColor() {
		return AddonNodesRegister.colorUtility;
	}

	@Override
	public String getDisplayName() {
		return "RNG";
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
		if (parentControl == null && sys != null) {
			parentControl = sys.parent;
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_rng");
		return super.writeToNBT(tag, sys);
	}
}
