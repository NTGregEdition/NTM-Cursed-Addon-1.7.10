package com.ntmcursed.contents.machines.elevators.items;

import com.hbm.render.item.ItemRenderBase;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightRender;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class WeightSpawnItemRender extends ItemRenderBase {
	@Override
	public void renderInventory() {
		GL11.glTranslated(0.0D, -4.0D, 0.0D);
		GL11.glScaled(4.2D, 4.2D, 4.2D);
	}

	@Override
	public void renderNonInv() {
		GL11.glTranslated(0.0D, -0.5D, 0.0D);
		GL11.glScaled(0.45D, 0.45D, 0.45D);
	}

	@Override
	public void renderCommon() {
		GL11.glDisable(GL11.GL_CULL_FACE);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ElevatorRender.support);
		EvWeightRender.getModel().renderAll();
		GL11.glEnable(GL11.GL_CULL_FACE);
	}
}
