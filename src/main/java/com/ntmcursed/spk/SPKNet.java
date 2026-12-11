package com.ntmcursed.spk;

import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.NodeNet;
import com.hbm.util.fauxpointtwelve.BlockPos;

/** Copy of PowerNetMK2 for SPK. Providers push into it themselves (ISPKProvider.tryProvideSPK), so the net has nothing to do per tick. */
public class SPKNet extends NodeNet<ISPKReceiver, ISPKProvider, SPKNode> {

	public static final INetworkProvider<SPKNet> THE_NETWORK_PROVIDER = new INetworkProvider<SPKNet>() {

		@Override
		public SPKNet provideNetwork() {
			return new SPKNet();
		}

		@Override
		public GenNode<SPKNet> provideNode(BlockPos... positions) {
			return new SPKNode(positions);
		}
	};

	@Override
	public void update() { }
}
