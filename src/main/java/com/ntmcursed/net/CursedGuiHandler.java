package com.ntmcursed.net;

import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class CursedGuiHandler implements IGuiHandler {
	@Override
	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof IGUIProvider)
			return ((IGUIProvider) te).provideContainer(ID, player, world, x, y, z);

		Block block = world.getBlock(x, y, z);
		if (block instanceof IGUIProvider)
			return ((IGUIProvider) block).provideContainer(ID, player, world, x, y, z);

		Object evServerGui = com.ntmcursed.init.Wave3ElevatorRegistrar.provideServerGui(ID, player, world, x, y, z);
		if (evServerGui != null)
			return evServerGui;

		Object w4CombatServerGui = com.ntmcursed.init.Wave4CombatRegistrar.provideServerGui(ID, player, world, x, y, z);
		if (w4CombatServerGui != null)
			return w4CombatServerGui;

		Object w4GearServerGui = com.ntmcursed.init.Wave4GearRegistrar.provideServerGui(ID, player, world, x, y, z);
		if (w4GearServerGui != null)
			return w4GearServerGui;

		return null;
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof IGUIProvider)
			return ((IGUIProvider) te).provideGUI(ID, player, world, x, y, z);

		Block block = world.getBlock(x, y, z);
		if (block instanceof IGUIProvider)
			return ((IGUIProvider) block).provideGUI(ID, player, world, x, y, z);

		Object evClientGui = com.ntmcursed.init.Wave3ElevatorRegistrar.provideClientGui(ID, player, world, x, y, z);
		if (evClientGui != null)
			return evClientGui;

		Object w4CombatClientGui = com.ntmcursed.init.Wave4CombatRegistrar.provideClientGui(ID, player, world, x, y, z);
		if (w4CombatClientGui != null)
			return w4CombatClientGui;

		Object w4GearClientGui = com.ntmcursed.init.Wave4GearRegistrar.provideClientGui(ID, player, world, x, y, z);
		if (w4GearClientGui != null)
			return w4GearClientGui;

		return null;
	}
}
