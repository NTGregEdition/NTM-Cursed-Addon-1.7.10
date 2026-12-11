package com.ntmcursed.controlpanel.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;

public class NodeCancelEvent extends NodeOutput {

	public NodeCancelEvent(float x, float y) {
		super(x, y);
		this.inputs.add(new NodeConnection("do cancel", this, 0, true, DataType.NUMBER, new DataValueFloat(0)));
		recalcSize();
	}

	@Override
	public boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> positions) {
		return !inputs.get(0).evaluate().getBoolean();
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorOutput;
	}

	@Override
	public String getDisplayName() {
		return "Cancel Event";
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "cancelEvent");
		return super.writeToNBT(tag, sys);
	}
}
