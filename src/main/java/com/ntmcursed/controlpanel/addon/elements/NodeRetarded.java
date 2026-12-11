package com.ntmcursed.controlpanel.addon.elements;

import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;

public class NodeRetarded extends NodeConnection {

	public NodeRetarded(String name, Node p, int idx, boolean isInput, DataType type, DataValue defaultVal) {
		super(name, p, idx, isInput, type, defaultVal);
	}

	@Override
	public void resetOffset() {
		super.resetOffset();
		offsetY -= 8;
	}
}
