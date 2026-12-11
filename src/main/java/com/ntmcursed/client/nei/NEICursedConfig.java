package com.ntmcursed.client.nei;

import com.hbm.main.NEIConfig;
import com.ntmcursed.CursedAddon;

import codechicken.nei.api.IConfigureNEI;

public class NEICursedConfig implements IConfigureNEI {

	@Override
	public void loadConfig() {
		NEIConfig.registerHandler(new DfcCrateRecipeHandler());
	}

	@Override
	public String getName() {
		return "NTM Cursed Addon NEI Plugin";
	}

	@Override
	public String getVersion() {
		return CursedAddon.VERSION;
	}
}
