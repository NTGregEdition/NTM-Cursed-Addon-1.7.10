package com.ntmcursed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import cpw.mods.fml.relauncher.FMLLaunchHandler;

@LateMixin
public class CursedLateMixins implements ILateMixinLoader {

	@Override
	public String getMixinConfig() {
		return "mixins.ntmcursed.late.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedMods) {
		List<String> list = new ArrayList<String>(Arrays.asList(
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
				"controlpanel.MixinTileEntityRBMKBase",
				// Wave 1B
				"wave1b.MixinUpgradeManagerNT",
				"wave1b.MixinTileEntityHeatBoilerFuzzy",
				"wave1b.MixinTileEntityHeatBoilerIndustrialTweaks",
				"wave1b.MixinTileEntityTurbineBaseFuzzy",
				"wave1b.MixinTileEntityMachineLargeTurbineFuzzy",
				"wave1b.MixinTileEntityMachineArcWelderVfx",
				"wave1b.MixinMachineArcWelderTooltip",
				"wave1b.MixinTileEntityMachineSolderingStationVfx",
				"wave1b.MixinTileEntityMachineChemicalPlantFirestorm",
				"wave1b.MixinMachineChemicalPlantFirestorm",
				// Wave 1C RBMK
				"rbmk.MixinTileEntityRBMKBaseExtra",
				"rbmk.MixinTileEntityRBMKConsole",
				"rbmk.MixinTileEntityRBMKControlAuto",
				"rbmk.MixinTileEntityRBMKRod",
				"rbmk.MixinRBMKColumn",
				"rbmk.MixinEntityRBMKDebris",
				// Wave 1D Networks & Fluid
				"network.MixinFluidNetMK2",
				"network.MixinFluidTankNTM",
				"network.AccessorFluidNetProvider",
				"network.MixinTilePortAmat",
				"network.MixinTileEntityBarrelExtra",
				"network.MixinTileEntityLoadedBaseExtra",
				"network.MixinFT_HEatable",
				"network.MixinFT_Polluting",
				"network.AccessorTESirenPacket",
				"network.MixinTileEntityMachineSirenExtra",
				// Wave 1E Building & Crate Labelling
				"building.MixinTileEntityCrateBaseLabel",
				"building.MixinTileEntityCrateLabelGuis",
				"building.MixinBlockStorageCrate",
				"building.MixinBlockSpeedy",
				// Wave 2A Rods
				"rods.MixinTileEntityDiFurnaceRTG",
				"rods.MixinContainerMachineDiFurnaceRTG",
				"rods.MixinTileEntityReactorResearch",
				"rods.MixinContainerReactorResearch",
				"rods.MixinTileEntityWasteDrum"
		));
		if (FMLLaunchHandler.side().isClient()) {
			list.add("wave1b.MixinRenderChemicalPlantFirestorm");
			list.add("rbmk.MixinGUIRBMKConsole");
			list.add("rbmk.MixinParticleRBMKMush");
			list.add("rbmk.MixinRenderRBMKControlRod");
			list.add("rbmk.MixinRenderRBMKFuelChannel");
			list.add("network.MixinFluidTankNTMClient");
			list.add("network.MixinItemFluidIcon");
			list.add("network.MixinTESirenPacketHandler");
			list.add("rods.MixinGUIMachineDiFurnaceRTG");
		}
		return list;
	}
}
