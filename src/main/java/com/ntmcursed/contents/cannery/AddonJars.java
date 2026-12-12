package com.ntmcursed.contents.cannery;

import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.cannery.cannery.CanneryLFTR;
import com.ntmcursed.contents.cannery.cannery.CanneryPWR;
import com.ntmcursed.contents.cannery.cannery.CanneryTest;
import com.ntmcursed.init.Wave2PwrCoreRegistrar.PWR;
import com.ntmcursed.init.Wave3LftrRegistrar;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;

import static com.hbm.wiaj.cannery.Jars.canneries;

@SideOnly(Side.CLIENT)
public class AddonJars {
	private static boolean registered = false;

	public static void initJars() {
		if (registered) {
			return;
		}
		registered = true;

		registerTestJar(GameRegistry.findBlock(CursedAddon.MODID, "test_ff_source"));

		CanneryPWR pwr = new CanneryPWR();
		putSafe(PWR.element, pwr);
		putSafe(PWR.element_old, pwr);
		putSafe(PWR.element_old_blank, pwr);
		putSafe(PWR.channel, pwr);
		putSafe(PWR.control, pwr);
		putSafe(PWR.reactor_control, pwr);

		CanneryLFTR lftr = new CanneryLFTR();
		putSafe(Wave3LftrRegistrar.element, lftr);
		putSafe(Wave3LftrRegistrar.control, lftr);
		putSafe(Wave3LftrRegistrar.plug, lftr);
		putSafe(Wave3LftrRegistrar.arbitrary, lftr);
	}

	/** Optional hook if the {@code ffsource} test block is registered later. */
	public static void registerTestJar(Block ffsource) {
		if (ffsource != null) {
			canneries.put(new ComparableStack(ffsource), new CanneryTest());
		}
	}

	private static void putSafe(Block block, com.hbm.wiaj.cannery.CanneryBase cannery) {
		if (block != null) {
			canneries.put(new ComparableStack(block), cannery);
		}
	}
}
