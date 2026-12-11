package com.ntmcursed;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

@LateMixin
public class CursedLateMixins implements ILateMixinLoader {

	@Override
	public String getMixinConfig() {
		return "mixins.ntmcursed.late.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedMods) {
		return Arrays.asList(
				"MixinCoreCore",
				"MixinEntityMeteor",
				"MixinTileEntityCore",
				"MixinTileEntityCoreEmitter",
				"MixinTileEntityCoreReceiver",
				"MixinTileEntityCoreStabilizer",
				"MixinTileEntityCoreInjector",
				"MixinTileEntityCrateTungsten",
				"MixinItemCatalyst",
				"MixinItemAMSCore",
				"MixinItemLens",
				"MixinCoreComponent",
				"MixinTileEntityFEL",
				"MixinItemDesignator",
				"MixinItemDesignatorRange",
				"MixinEnumBatteryPack",
				"controlpanel.MixinTileEntityLoadedBase",
				"controlpanel.MixinTileEntityBarrel",
				"controlpanel.MixinTileEntityBatterySocket",
				"controlpanel.MixinTileEntityCableGauge",
				"controlpanel.MixinTileEntityPipeGauge",
				"controlpanel.MixinTileEntityFluidPump",
				"controlpanel.MixinTileEntityHeaterElectric",
				"controlpanel.MixinTileEntityFireboxBase",
				"controlpanel.MixinTileEntityHeaterHeatex",
				"controlpanel.MixinTileEntityHeaterOilburner",
				"controlpanel.MixinTileEntityMachineLargeTurbine",
				"controlpanel.MixinTileEntityTurbineBase",
				"controlpanel.MixinTileEntityReactorZirnox",
				"controlpanel.MixinTileEntityDoorGeneric",
				"controlpanel.MixinTileEntityBlastDoor",
				"controlpanel.MixinTileEntityMachineSiren",
				"controlpanel.MixinTileEntityTurretBaseNT",
				"controlpanel.MixinTileEntityCraneConsole",
				"controlpanel.MixinTileEntityRBMKBase"
		);
	}
}
