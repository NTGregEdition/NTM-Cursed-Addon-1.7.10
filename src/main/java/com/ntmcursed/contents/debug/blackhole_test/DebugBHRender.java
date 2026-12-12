package com.ntmcursed.contents.debug.blackhole_test;

import com.ntmcursed.unsorted.BlackholeRenderer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class DebugBHRender extends TileEntitySpecialRenderer {
	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		BlackholeRenderer.draw(true);
		GL11.glPopMatrix();
	}
}
