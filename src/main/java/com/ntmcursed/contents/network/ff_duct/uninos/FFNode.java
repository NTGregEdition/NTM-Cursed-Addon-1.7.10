package com.ntmcursed.contents.network.ff_duct.uninos;

import com.hbm.uninos.GenNode;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;

/**
 * UniNodespace node for Forge Fluid conduits.
 */
public class FFNode extends GenNode<FFNet> {

	public FFNode(BlockPos... positions) {
		super(FFNet.PROVIDER, positions);
	}

	@Override
	public FFNode setConnections(DirPos... connections) {
		super.setConnections(connections);
		return this;
	}
}
