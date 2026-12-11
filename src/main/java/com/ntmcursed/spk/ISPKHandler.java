package com.ntmcursed.spk;

public interface ISPKHandler extends ISPKConnector {

	long getSPK();

	void setSPK(long power);

	long getMaxSPK();
}
