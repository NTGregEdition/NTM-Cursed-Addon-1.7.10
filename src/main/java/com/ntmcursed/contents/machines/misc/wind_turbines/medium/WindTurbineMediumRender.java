package com.ntmcursed.contents.machines.misc.wind_turbines.medium;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class WindTurbineMediumRender extends TileEntitySpecialRenderer {
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/wind_turbines/windturbine_upright.png");
	public static final HFRWavefrontObject mdl = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/wind_turbines/windturbine_upgright.obj"));

	public static class WindTurbineMediumItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -4.5D, 0.0D);
			GL11.glScaled(1.6D, 1.6D, 1.6D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.4D, 0.4D, 0.4D);
		}

		@Override
		public void renderCommon() {
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			mdl.renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof WindTurbineMediumTE)) return;
		WindTurbineMediumTE te = (WindTurbineMediumTE) tile;

		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(tex);
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);

		mdl.renderPart("Base");
		GL11.glRotatef(te.bladeAnglePrev + (te.bladeAngle - te.bladeAnglePrev) * partialTicks, 0.0F, -1.0F, 0.0F);
		mdl.renderPart("Blades");

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glPopMatrix();
	}
}
