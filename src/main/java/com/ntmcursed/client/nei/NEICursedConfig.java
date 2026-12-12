package com.ntmcursed.client.nei;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import com.hbm.blocks.ModBlocks;
import com.hbm.main.NEIConfig;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.init.Wave2PwrCoreRegistrar.PWR;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class NEICursedConfig implements IConfigureNEI {

	@Override
	public void loadConfig() {
		NEIConfig.registerHandler(new DfcCrateRecipeHandler());
		com.ntmcursed.init.Wave1BRegistrar.registerNEI();
		com.ntmcursed.init.Wave2ARegistrar.registerNEI();
		com.ntmcursed.init.Wave3LftrRegistrar.registerNEI();
		com.ntmcursed.client.nei.Wave4NeiRegistrar.registerWave4Nei();

		Block[] toHide = !CursedConfig.disableAddonPWR
				? new Block[] {
					ModBlocks.pwr_block, ModBlocks.pwr_casing, ModBlocks.pwr_channel,
					ModBlocks.pwr_control, ModBlocks.pwr_fuel, ModBlocks.pwr_controller,
					ModBlocks.pwr_heatex, ModBlocks.pwr_heatsink, ModBlocks.pwr_neutron_source,
					ModBlocks.pwr_port, ModBlocks.pwr_reflector
				}
				: new Block[] {
					PWR.occs_in, PWR.occs_out, PWR.port, PWR.hatch, PWR.hatch_alt,
					PWR.terminal, PWR.computer, PWR.element, PWR.element_old, PWR.element_old_blank,
					PWR.channel, PWR.conductor, PWR.exchanger, PWR.control, PWR.reactor_control,
					PWR.hull, PWR.reflector
				};
		for (Block block : toHide) {
			if (block != null) {
				API.hideItem(new ItemStack(block));
			}
		}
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
