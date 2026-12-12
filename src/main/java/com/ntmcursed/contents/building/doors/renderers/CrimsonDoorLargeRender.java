package com.ntmcursed.contents.building.doors.renderers;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.tileentity.door.IRenderDoors;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.nio.DoubleBuffer;

@SideOnly(Side.CLIENT)
public class CrimsonDoorLargeRender implements IRenderDoors {

	public static final CrimsonDoorLargeRender INSTANCE = new CrimsonDoorLargeRender();
	public static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/models/decoration/doors/crimdoorlarge/texture.png");
	public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/decoration/doors/crimdoorlarge/crimdoorlarge.obj"));
	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");

	public static class CrimsonDoorLargeItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -2.5D, 0.0D);
			GL11.glScaled(1.8D, 1.8D, 1.8D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(0.6D, 0.6D, 0.6D);
		}

		@Override
		public void renderCommon() {
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			MODEL.renderAllExcept("Light");
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void render(TileEntityDoorGeneric te, DoubleBuffer buf) {
		double doorRatio = 0.0D;
		if (te.state == TileEntityDoorGeneric.STATE_OPEN) {
			doorRatio = 1.0D;
		}
		if (te.currentAnimation != null) {
			doorRatio = IRenderDoors.getRelevantTransformation("DOOR", te.currentAnimation)[1];
		}

		Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
		GL11.glEnable(GL11.GL_CLIP_PLANE0);
		buf.put(new double[] { 0.0D, 0.0D, 1.0D, 3.499D });
		buf.rewind();
		GL11.glClipPlane(GL11.GL_CLIP_PLANE0, buf);
		GL11.glEnable(GL11.GL_CLIP_PLANE1);
		buf.put(new double[] { 0.0D, 0.0D, -1.0D, 3.499D });
		buf.rewind();
		GL11.glClipPlane(GL11.GL_CLIP_PLANE1, buf);

		GL11.glPushMatrix();
		GL11.glTranslated(0.0D, 0.0D, 3.0D * doorRatio);
		MODEL.renderPart("DoorLeft");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0.0D, 0.0D, -3.0D * doorRatio);
		MODEL.renderPart("DoorRight");
		GL11.glPopMatrix();

		GL11.glDisable(GL11.GL_CLIP_PLANE0);
		GL11.glDisable(GL11.GL_CLIP_PLANE1);

		MODEL.renderPart("Track");
		MODEL.renderPart("OuterFrame");
		MODEL.renderPart("InnerFrame");

		Minecraft.getMinecraft().getTextureManager().bindTexture(SOLID);
		float prevLx = OpenGlHelper.lastBrightnessX;
		float prevLy = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		GL11.glDisable(GL11.GL_LIGHTING);
		if (te.state == TileEntityDoorGeneric.STATE_OPEN) {
			GL11.glColor3f(0.0F, 1.0F, 0.0F);
		} else if (te.state == TileEntityDoorGeneric.STATE_CLOSED) {
			GL11.glColor3f(1.0F, 0.0F, 0.0F);
		} else {
			GL11.glColor3f(1.0F, 0.9F, 0.0F);
		}
		MODEL.renderPart("Light");
		GL11.glEnable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLx, prevLy);
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
	}
}
