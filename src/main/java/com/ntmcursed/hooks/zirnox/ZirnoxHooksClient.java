package com.ntmcursed.hooks.zirnox;

import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.ntmcursed.contents.machines.reactors.zirnox.ZirnoxGUI;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Client-only GUI hooks for {@link TileEntityReactorZirnox}.
 */
@SideOnly(Side.CLIENT)
public final class ZirnoxHooksClient {

	private ZirnoxHooksClient() { }

	public static Object provideGUI(EntityPlayer player, TileEntityReactorZirnox te) {
		return new ZirnoxGUI(player.inventory, te);
	}
}
