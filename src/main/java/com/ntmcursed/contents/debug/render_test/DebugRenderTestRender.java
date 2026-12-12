package com.ntmcursed.contents.debug.render_test;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class DebugRenderTestRender extends TileEntitySpecialRenderer {
	private static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/models/decoration/doors/crimdoorlarge/texture.png");
	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "models/decoration/doors/crimdoorsmall/crimdoorsmall.obj");
	private static HFRWavefrontObject mdl;

	private static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return mdl;
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(SOLID);
		bindTexture(TEX);
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);

		getModel().renderAll();

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glPopMatrix();
	}
}
