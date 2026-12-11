package com.ntmcursed.dfc.block;

import com.hbm.blocks.ModBlocks;
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.BlockControlPanel;
import com.ntmcursed.controlpanel.ControlTorchBlock;
import com.ntmcursed.controlpanel.ControlTorchTE;
import com.ntmcursed.controlpanel.ItemBlockControlTorch;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TileExchanger;
import com.ntmcursed.dfc.tile.TilePulser;
import com.ntmcursed.fluids.BaleCoriumFluid;
import com.ntmcursed.fluids.ConcreteFluid;
import com.ntmcursed.fluids.FluorideFluid;
import com.ntmcursed.fluids.LOXFluid;
import com.ntmcursed.meteor.DiverterBlock;
import com.ntmcursed.meteor.ItemBlockDiverter;
import com.ntmcursed.meteor.DiverterTE;
import com.ntmcursed.spk.SPKCableBlock;
import com.ntmcursed.spk.SPKCableTE;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public final class CursedBlocks {

	public static Block dfc_pulser;
	public static Block dfc_exchanger;
	public static Block dfc_cemitter;
	public static Block dfc_reinforced;
	public static Block block_welded_osmiridium;
	public static Block block_xanaxium;
	public static Block spk_cable;
	public static Block fluid_osmiridium;
	public static Block fluid_fluoride;
	public static Block fluid_balecorium;
	public static Block fluid_concrete;
	public static Block fluid_lox;
	public static Block diverter;
	public static Block diverter_unlit;
	public static Block control_panel_custom;
	public static Block control_torch;
	public static Block control_torch_unlit;

	private CursedBlocks() { }

	public static void register() {

		// NTM ships these at resistance 10, so any blast or the FEL beam destroys the core
		ModBlocks.dfc_core.setResistance(108333334.0F);
		ModBlocks.dfc_emitter.setResistance(50.0F);
		ModBlocks.dfc_receiver.setResistance(50.0F);
		ModBlocks.dfc_injector.setResistance(50.0F);
		ModBlocks.dfc_stabilizer.setResistance(50.0F);

		if(!CursedConfig.disableAddonDFC) {
			dfc_pulser = new BlockDfcPart(BlockDfcPart.Kind.PULSER).setBlockName("dfc_pulser");
			dfc_exchanger = new BlockDfcPart(BlockDfcPart.Kind.EXCHANGER).setBlockName("dfc_exchanger");
			dfc_cemitter = new BlockDfcPart(BlockDfcPart.Kind.CEMITTER).setBlockName("dfc_cemitter");
			dfc_reinforced = new BlockReinforcedAbsorber().setBlockName("dfc_reinforced");
			spk_cable = new SPKCableBlock(Material.iron).setBlockName("spk_cable").setHardness(5.0F).setResistance(10.0F)
					.setCreativeTab(MainRegistry.machineTab).setBlockTextureName("ntmcursed:leafia/cable_spk");
		}

		block_welded_osmiridium = new BlockOsmiridium().setBlockName("block_welded_osmiridium").setHardness(15.0F).setResistance(6500000.0F)
				.setCreativeTab(MainRegistry.machineTab).setBlockTextureName("ntmcursed:block_welded_osmiridium");
		block_xanaxium = new BlockOsmiridium().setBlockName("block_xanaxium").setHardness(15.0F).setResistance(6500000.0F)
				.setCreativeTab(MainRegistry.machineTab).setBlockTextureName("ntmcursed:block_xanaxium");

		fluid_osmiridium = new OsmiridiumFluid.OsmiridiumFluidBlock(CursedFluids.osmiridium, Material.lava).setBlockName("osmiridium_fluid");
		fluid_fluoride = new FluorideFluid.FluorideFluidBlock(CursedFluids.fluoride, Material.lava).setBlockName("fluoride_fluid");
		fluid_balecorium = new BaleCoriumFluid.BaleCoriumFluidBlock(CursedFluids.balecorium, ModBlocks.fluidcorium).setBlockName("balecorium_fluid");
		fluid_concrete = new ConcreteFluid.ConcreteFluidBlock(CursedFluids.concrete, new net.minecraft.block.material.MaterialLiquid(net.minecraft.block.material.MapColor.stoneColor)).setBlockName("leafia_concrete_fluid");
		fluid_lox = new LOXFluid.LOXFluidBlock(CursedFluids.lox, Material.water).setBlockName("oxygen_fluid");

		// Both variants share one translation key, the lit one is only ever created by the tile entity
		diverter = new DiverterBlock(true).setBlockName("meteor_diverter").setCreativeTab(null).setLightLevel(0.5F);
		diverter_unlit = new DiverterBlock(false).setBlockName("meteor_diverter").setCreativeTab(MainRegistry.machineTab);

		control_panel_custom = new BlockControlPanel(Material.iron);
		control_torch = new ControlTorchBlock(true);
		control_torch_unlit = new ControlTorchBlock(false);

		if(!CursedConfig.disableAddonDFC) {
			GameRegistry.registerBlock(dfc_pulser, dfc_pulser.getUnlocalizedName());
			GameRegistry.registerBlock(dfc_exchanger, dfc_exchanger.getUnlocalizedName());
			GameRegistry.registerBlock(dfc_cemitter, dfc_cemitter.getUnlocalizedName());
			GameRegistry.registerBlock(dfc_reinforced, dfc_reinforced.getUnlocalizedName());
			GameRegistry.registerBlock(spk_cable, spk_cable.getUnlocalizedName());
		}
		GameRegistry.registerBlock(block_welded_osmiridium, block_welded_osmiridium.getUnlocalizedName());
		GameRegistry.registerBlock(block_xanaxium, block_xanaxium.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_osmiridium, fluid_osmiridium.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_fluoride, fluid_fluoride.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_balecorium, fluid_balecorium.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_concrete, fluid_concrete.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_lox, fluid_lox.getUnlocalizedName());
		GameRegistry.registerBlock(diverter, ItemBlockDiverter.class, "tile.meteor_diverter");
		GameRegistry.registerBlock(diverter_unlit, ItemBlockDiverter.class, "tile.meteor_diverter_unlit");
		GameRegistry.registerBlock(control_panel_custom, "tile.control_panel_custom");
		GameRegistry.registerBlock(control_torch, ItemBlockControlTorch.class, "tile.control_torch");
		GameRegistry.registerBlock(control_torch_unlit, ItemBlockControlTorch.class, "tile.control_torch_unlit");

		HazardSystem.register(block_welded_osmiridium, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.04F));
		HazardSystem.register(block_xanaxium, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.04F));
	}

	public static void registerTileEntities() {
		GameRegistry.registerTileEntity(DiverterTE.class, "ntmcursed_diverter");
		GameRegistry.registerTileEntity(TileEntityControlPanel.class, "ntmcursed_control_panel");
		GameRegistry.registerTileEntity(ControlTorchTE.class, "ntmcursed_control_torch");
		if(CursedConfig.disableAddonDFC) return;
		GameRegistry.registerTileEntity(TilePulser.class, "ntmcursed_dfc_pulser");
		GameRegistry.registerTileEntity(TileExchanger.class, "ntmcursed_dfc_exchanger");
		GameRegistry.registerTileEntity(TileCEmitter.class, "ntmcursed_dfc_cemitter");
		GameRegistry.registerTileEntity(SPKCableTE.class, "ntmcursed_spk_cable");
	}
}
