package com.ntmcursed.hooks.network;

import com.hbm.inventory.fluid.FluidType;
import com.ntmcursed.dev.LeafiaClientUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;

import java.util.function.Consumer;

/**
 * Client-only hook for HBM tank gauge clicks inside {@link com.hbm.inventory.fluid.tank.FluidTank#renderTankInfo}.
 */
@SideOnly(Side.CLIENT)
public final class FluidTankClientHooks {

	private static boolean lastClicked = false;

	private FluidTankClientHooks() {
	}

	public static void initClient() {
		NetworkHooks.tankClickHook = new Consumer<FluidType>() {
			@Override
			public void accept(FluidType type) {
				boolean down = Mouse.isButtonDown(0);
				if (down && !lastClicked && LeafiaClientUtil.onTankClickHook != null) {
					LeafiaClientUtil.onTankClickHook.accept(type);
				}
				lastClicked = down;
			}
		};
	}
}
