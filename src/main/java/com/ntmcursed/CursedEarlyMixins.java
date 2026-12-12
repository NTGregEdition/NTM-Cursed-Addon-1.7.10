package com.ntmcursed;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.Name("NTM Cursed Addon Early Mixins")
public class CursedEarlyMixins implements IFMLLoadingPlugin, IEarlyMixinLoader {

	@Override
	public String[] getASMTransformerClass() {
		return new String[0];
	}

	@Override
	public String getModContainerClass() {
		return null;
	}

	@Override
	public String getSetupClass() {
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data) {
	}

	@Override
	public String getAccessTransformerClass() {
		return null;
	}

	@Override
	public String getMixinConfig() {
		return "mixins.ntmcursed.early.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedCoreMods) {
		List<String> mixins = new ArrayList<String>();
		mixins.add("MixinWorld");
		mixins.add("MixinBlockFire");
		mixins.add("MixinEntityItem");
		mixins.add("MixinEntityPlayer");
		mixins.add("MixinServerWorldEventHandler");
		if (FMLLaunchHandler.side().isClient()) {
			mixins.add("MixinGuiMainMenu_WackySplashes");
			mixins.add("MixinEntityRenderer_AcidRain");
			mixins.add("MixinMinecraft");
			mixins.add("MixinRenderGlobal");
			mixins.add("wave4.MixinMinecraft_DigammaMusic");
		}
		return mixins;
	}
}
