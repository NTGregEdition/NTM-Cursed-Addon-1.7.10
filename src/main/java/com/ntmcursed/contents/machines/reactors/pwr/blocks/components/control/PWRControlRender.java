package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class PWRControlRender extends TileEntitySpecialRenderer {

	public static final ResourceLocation controlSide = new ResourceLocation(CursedAddon.MODID, "textures/blocks/pwr/pwr_control_side.png");
	public static final ResourceLocation controlTop = new ResourceLocation(CursedAddon.MODID, "textures/blocks/pwr/pwr_control_top.png");
	public static final ResourceLocation oldSide = new ResourceLocation(CursedAddon.MODID, "textures/blocks/reactor_control_side.png");
	public static final ResourceLocation oldTop = new ResourceLocation(CursedAddon.MODID, "textures/blocks/reactor_control_top.png");
	private static HFRWavefrontObject meshPWR;
	private static HFRWavefrontObject meshOld;

	private static HFRWavefrontObject getMesh(boolean oldStyle) {
		if (oldStyle) {
			if (meshOld == null) {
				meshOld = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/pwr_control_classic.obj"));
			}
			return meshOld;
		}
		if (meshPWR == null) {
			meshPWR = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/pwr_control_final.obj"));
		}
		return meshPWR;
	}

	private void setLight(World world, int x, int y, int z) {
		int light = world.getLightBrightnessForSkyBlocks(x, y, z, 0);
		int lx = light % 65536;
		int ly = light / 65536;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) lx, (float) ly);
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (!(te instanceof PWRControlTE)) {
			return;
		}
		PWRControlTE entity = (PWRControlTE) te;
		World world = entity.getWorldObj();
		if (world == null) {
			return;
		}

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);

		boolean oldStyle = entity.getBlockType() == Wave2PwrCoreRegistrar.PWR.reactor_control;
		HFRWavefrontObject mesh = getMesh(oldStyle);
		ResourceLocation side = oldStyle ? oldSide : controlSide;
		ResourceLocation top = oldStyle ? oldTop : controlTop;

		int cx = entity.xCoord;
		int cy = entity.yCoord;
		int cz = entity.zCoord;

		GL11.glPushMatrix();
		bindTexture(side);
		for (int i = 1; i <= entity.height; i++) {
			setLight(world, cx, cy - (i - 1), cz);
			mesh.renderPart("FrameSide");
			GL11.glTranslated(0.0D, -1.0D, 0.0D);
		}
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		bindTexture(top);
		for (int i = 1; i <= entity.height; i++) {
			setLight(world, cx, cy - (i - 1), cz);
			mesh.renderPart("FrameEnd");
			if (i == 1) {
				mesh.renderPart("FrameEndTop");
			}
			if (i == entity.height) {
				mesh.renderPart("FrameEndBtm");
			}
			GL11.glTranslated(0.0D, -1.0D, 0.0D);
		}
		GL11.glPopMatrix();

		double lift = entity.position * entity.height;
		int liftBlocks = (int) lift;

		GL11.glTranslated(0.0D, lift, 0.0D);
		GL11.glPushMatrix();
		bindTexture(side);
		for (int i = 1; i <= entity.height; i++) {
			setLight(world, cx, cy - (i - 1) + liftBlocks, cz);
			mesh.renderPart("RodsSide");
			GL11.glTranslated(0.0D, -1.0D, 0.0D);
		}
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		for (int i = 1; i <= entity.height; i++) {
			setLight(world, cx, cy - (i - 1) + liftBlocks, cz);
			double mod = ((lift % 1.0D) + 1.0D) % 1.0D;
			if (mod != 0.0D || (lift - i + 1 > 0.0D)) {
				if (side == oldSide) {
					bindTexture(side);
				} else {
					bindTexture(top);
				}
				mesh.renderPart("RodsEnd");
			}
			bindTexture(top);
			if (i == 1) {
				mesh.renderPart("RodsEndTop");
			}
			if (i == entity.height) {
				mesh.renderPart("RodsEndBtm");
			}
			GL11.glTranslated(0.0D, -1.0D, 0.0D);
		}
		GL11.glPopMatrix();

		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_FLAT);

		GL11.glPopMatrix();
	}
}
