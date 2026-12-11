package com.ntmcursed.controlpanel.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.types.DataValue;

import java.util.Map;

public abstract class NodeOutput extends Node {

	public NodeOutput(float x, float y) {
		super(x, y);
	}

	@Override
	public DataValue evaluate(int idx) {
		return null;
	}

	public abstract boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> links);
}
