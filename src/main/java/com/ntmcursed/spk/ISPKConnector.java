package com.ntmcursed.spk;

import net.minecraftforge.common.util.ForgeDirection;

public interface ISPKConnector {

	default boolean canConnectSPK(ForgeDirection dir) {
		return dir != ForgeDirection.UNKNOWN;
	}
}
