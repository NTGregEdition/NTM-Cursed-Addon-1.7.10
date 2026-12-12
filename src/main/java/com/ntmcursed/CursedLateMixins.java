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
				"rods.MixinTileEntityWasteDrum",
				// Wave 2A/2B ZIRNOX & PWR
				"zirnox.MixinTileEntityReactorZirnox2",
				"pwr.MixinBunkerComponentsPowerRoom",
				"pwr.MixinHbmChestContents",
				"pwr.MixinItemPool",
				"pwr.MixinHbmWorldGen",
				"pwr.MixinNTMWorldGenerator",
				// Wave 2D Bombs, Effects & World Hazards
				"bombs.MixinBalefire",
				"bombs.MixinBlockGasExplosive",
				"bombs.MixinBlockGasRadon",
				"bombs.MixinCoriumFinite",
				"bombs.MixinEntityCloudFleija",
				"bombs.MixinEntityCloudFleijaRainbow",
				"bombs.MixinEntityFalloutRain",
				"bombs.MixinEntityNukeExplosionMK3",
				"bombs.MixinEntityNukeExplosionMK5",
				"bombs.MixinEntityNukeTorex",
				"bombs.MixinExplosionBalefire",
				"bombs.MixinExplosionNukeGeneric",
				"bombs.MixinExplosionNukeRayBatched",
				"bombs.MixinExplosionNukeRayParallelized",
				"bombs.MixinExplosionSolinium",
				"bombs.MixinHazardTypeHot",
				"bombs.MixinImpactWorldHandler",
				"bombs.MixinLandmine",
				"bombs.MixinTileEntityLandmine",
				"bombs.MixinTomSaveData",
				"wave4.MixinBlockGasRadonDense",
				"wave4.MixinBossSpawnHandler",
				"wave4.MixinChunkRadiationHandler3D",
				"wave4.MixinChunkRadiationHandlerPRISM",
				"wave4.MixinChunkRadiationHandlerSimple",
				"wave4.MixinContaminationUtil",
				"wave4.MixinDictFrame",
				"wave4.MixinEntityChemical",
				"wave4.MixinEntityEffectHandler",
				"wave4.MixinEntityMissileBaseNT",
				"wave4.MixinEntityThrowableNT",
				"wave4.MixinEntityZirnoxDebris",
				"wave4.MixinEnumGrenadeFilling",
				"wave4.MixinItemDiscord",
				"wave4.MixinItemGeigerCounter",
				"wave4.MixinItemLaserDetonator",
				"wave4.MixinMachineSiren",
				"wave4.MixinSpaceship",
				"wave4.MixinTileEntityCondenser",
				"wave4.MixinTileEntityLaunchPadBase",
				"wave4.MixinTileEntityRadiobox",
				"wave4.MixinTileEntityTurretChekhov",
				"wave4.MixinTileEntityTurretJeremy",
				"wave4.MixinWeaponModLasShotgun",
				"wave4.MixinWeaponModScope",
				"wave4.MixinWeaponSpecial",
				"wave4.MixinWeaponizedCell",
				// Wave 5
				"wave5.MixinTileEntityVolcanoCore",
				"wave5.MixinItemDesignatorRangeCoords",
				"wave5.MixinItemDrop",
				"wave5.MixinChunkRadiationRadGlasses",
				"wave5.MixinModBlocks"
		));
		if (loadedMods.contains("OpenComputers")) {
			list.add("zirnox.MixinTileEntityReactorZirnoxOC");
			list.add("wave4.MixinTileEntityCoreReceiverOC");
		}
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
			list.add("zirnox.MixinTileEntityReactorZirnoxClient");
			list.add("bombs.MixinBlockSellafieldSlakedClient");
			list.add("bombs.MixinCoriumBlockClient");
			list.add("bombs.MixinCoriumFiniteClient");
			list.add("bombs.MixinRenderTorexClient");
			list.add("wave4.client.MixinBlockSellafieldClient");
			list.add("wave4.client.MixinDiamondPronter");
			list.add("wave4.client.MixinHazardSystemClient");
			list.add("wave4.client.MixinItemRenderDetonatorLaser");
			list.add("wave4.client.MixinModEventHandlerClient");
			list.add("wave4.client.MixinParticleCoolingTower");
			list.add("wave4.client.MixinParticleGasFlame");
			list.add("wave4.client.MixinRenderInfoSystem");
			list.add("wave4.client.MixinWasteEarthClient");
			list.add("wave5.client.MixinBullshitGuiInfoContainer");
			list.add("wave5.client.MixinBullshitFluidTank");
		}
		return list;
	}
}
