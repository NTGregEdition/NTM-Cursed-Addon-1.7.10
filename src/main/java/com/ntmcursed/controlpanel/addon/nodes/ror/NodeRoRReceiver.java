package com.ntmcursed.controlpanel.addon.nodes.ror;

import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.tileentity.network.RTTYSystem.RTTYChannel;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueString;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class NodeRoRReceiver extends Node {

	World world;
	Control parentControl;
	String lastValue = "0";

	public NodeRoRReceiver(float x, float y, World world) {
		this(x, y, world, null);
	}

	public NodeRoRReceiver(float x, float y, World world, Control parentControl) {
		super(x, y);
		this.world = world;
		this.parentControl = parentControl;
		outputs.add(new NodeConnection("Signal", this, outputs.size(), false, DataType.STRING, new DataValueString("")));
		inputs.add(new NodeConnection("Frequency", this, inputs.size(), true, DataType.STRING, new DataValueString("")));
		recalcSize();
		evalCache = new DataValue[1];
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
	public DataValue evaluate(int i) {
		if (cacheValid) {
			return evalCache[0];
		}
		String value = lastValue;
		DataValue in = inputs.get(0).evaluate();
		World targetWorld = resolveWorld();
		if (in != null && targetWorld != null) {
			RTTYChannel chan = RTTYSystem.listen(targetWorld, in.toString());
			if (chan != null) {
				value = String.valueOf(chan.signal);
			}
		}
		lastValue = value;
		evalCache[0] = new DataValueString(value);
		cacheValid = true;
		return evalCache[0];
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorInput;
	}

	@Override
	public String getDisplayName() {
		return "Receive RoR";
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
		if (parentControl == null && sys != null) {
			parentControl = sys.parent;
		}
		lastValue = tag.getString("lastValue");
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_ror_receiver");
		tag.setString("lastValue", lastValue);
		return super.writeToNBT(tag, sys);
	}
}
