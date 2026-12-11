package com.ntmcursed.spk;

import com.hbm.uninos.GenNode;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;

public class SPKNode extends GenNode<SPKNet> {

	public SPKNode(BlockPos... positions) {
		super(SPKNet.THE_NETWORK_PROVIDER, positions);
	}

	@Override
	public SPKNode setConnections(DirPos... connections) {
		super.setConnections(connections);
		return this;
	}
}
