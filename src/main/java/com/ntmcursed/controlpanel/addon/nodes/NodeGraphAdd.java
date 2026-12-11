package com.ntmcursed.controlpanel.addon.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.instruments.types.graph.Graph;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.NodeOutput;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;

public class NodeGraphAdd extends NodeOutput {

	public Control ctrl;

	public NodeGraphAdd(float x, float y, Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;
		inputs.add(new NodeConnection("Value", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		recalcSize();
	}

	@Override
	public boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> positions) {
		if (inputs.get(0) == null) return false;
		if (ctrl instanceof Graph) {
			((Graph) ctrl).pushValue(inputs.get(0).evaluate().getNumber());
		}
		return false;
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorOutput;
	}

	@Override
	public String getDisplayName() {
		return "Graph Add";
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_graph");
		return super.writeToNBT(tag, sys);
	}
}
