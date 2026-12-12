package com.ntmcursed.contents.network.pipe_amat.uninos;

import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;

public class AmatNode extends GenNode<AmatNet> {

	public AmatNode(INetworkProvider<AmatNet> provider, BlockPos... positions) {
		super(provider, positions);
	}

	@Override
	public AmatNode setConnections(DirPos... connections) {
		super.setConnections(connections);
		return this;
	}
}
