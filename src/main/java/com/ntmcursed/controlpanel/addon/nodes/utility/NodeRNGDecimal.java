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

public class NodeRNGDecimal extends Node {

	public World world;
	private Control parentControl;

	public NodeRNGDecimal(float x, float y, World world) {
		this(x, y, world, null);
	}

	public NodeRNGDecimal(float x, float y, World world, Control parentControl) {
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

		DataValue minData = inputs.get(0).evaluate();
		DataValue maxData = inputs.get(1).evaluate();
		float minVal = minData != null ? minData.getNumber() : 0.0F;
		float maxVal = maxData != null ? maxData.getNumber() : 1.0F;
		World targetWorld = resolveWorld();
		if (targetWorld == null) {
			return evalCache[0] = new DataValueFloat(minVal);
		}
		float range = maxVal - minVal;
		float value = range > 0 ? minVal + targetWorld.rand.nextFloat() * range : (range == 0 ? minVal : Float.NaN);
		return evalCache[0] = new DataValueFloat(value);
	}

	@Override
	public float[] getColor() {
		return AddonNodesRegister.colorUtility;
	}

	@Override
	public String getDisplayName() {
		return "Decimal RNG";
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
		tag.setString("nodeType", "leafia_rng_d");
		return super.writeToNBT(tag, sys);
	}
}
