package com.ntmcursed.contents.machines.elevators.items;

import com.hbm.render.item.ItemRenderBase;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender.S6;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EvSpawnItemRender extends ItemRenderBase {
	@Override
	public void renderInventory() {
		GL11.glTranslated(0.0D, -4.0D, 0.0D);
		GL11.glScaled(3.8D, 3.8D, 3.8D);
	}

	@Override
	public void renderNonInv() {
		GL11.glTranslated(0.0D, -0.5D, 0.0D);
		GL11.glScaled(0.4D, 0.4D, 0.4D);
	}

	@Override
	public void renderCommonWithStack(ItemStack stack) {
		GL11.glScaled(0.8D, 0.8D, 0.8D);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ElevatorRender.support);
		S6.getMdl().renderPart("Frames");
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_CULL_FACE);
	}
}
