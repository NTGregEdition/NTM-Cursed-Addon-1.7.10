package com.ntmcursed.contents.debug.ff_test.tank;

import com.hbm.blocks.ILookOverlay;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

import java.util.ArrayList;
import java.util.List;

public class DebugTankBlock extends AddonBlockContainer implements ILookOverlay {
	public DebugTankBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new DebugTankTE();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(Pre pre, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof DebugTankTE) {
			DebugTankTE tank = (DebugTankTE) te;
			List<String> text = new ArrayList<String>();
			text.add(tank.zaza.getFluidAmount() + "mB");
			ILookOverlay.printGeneric(pre, "Test Tank Block", 0xFF00FF, 0x400040, text);
		}
	}
}
