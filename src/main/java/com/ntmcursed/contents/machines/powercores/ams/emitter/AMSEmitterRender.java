package com.ntmcursed.contents.machines.powercores.ams.emitter;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.powercores.ams.base.AMSBaseTE;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.dev.render.LeafiaBrush.BrushMode;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/** TESR and item renderer for {@link AMSEmitterBlock}. */
@SideOnly(Side.CLIENT)
public class AMSEmitterRender extends TileEntitySpecialRenderer {

	private static final ResourceLocation MDL0_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_emitter.obj");
	private static final ResourceLocation MDLD_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_emitter_destroyed.obj");
	public static final ResourceLocation texd = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_destroyed.png");
	public static final ResourceLocation tex0 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_emitter.png");
	public static final ResourceLocation tex1 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/balefire/ams_emitter.png");
	private static HFRWavefrontObject mdl0;
	private static HFRWavefrontObject mdld;

	private final Random rand = new Random();

	public static HFRWavefrontObject getModel() {
		if (mdl0 == null) {
			mdl0 = new HFRWavefrontObject(MDL0_LOC);
		}
		return mdl0;
	}

	public static HFRWavefrontObject getDestroyedModel() {
		if (mdld == null) {
			mdld = new HFRWavefrontObject(MDLD_LOC);
		}
		return mdld;
	}

	public static class AMSEmitterItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.0D, 0.0D);
			GL11.glScaled(2.0D, 2.0D, 2.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.35D, 0.35D, 0.35D);
		}

		@Override
		public void renderCommon() {
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex0);
			getModel().renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
		AMSEmitterTE te = (AMSEmitterTE) tileEntity;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glRotatef(180F, 0F, 1F, 0F);

		if (te.locked) {
			bindTexture(texd);
		} else {
			AMSBaseTE base = null;
			TileEntity below = te.getWorldObj().getTileEntity(te.xCoord, te.yCoord - 9, te.zCoord);
			if (below instanceof AMSBaseTE) {
				base = (AMSBaseTE) below;
			}
			if (base != null && ((base.tanks[2].getTankType() == Fluids.ASCHRAB && base.tanks[3].getTankType() == Fluids.BALEFIRE)
					|| (base.tanks[2].getTankType() == Fluids.BALEFIRE && base.tanks[3].getTankType() == Fluids.ASCHRAB))) {
				bindTexture(tex1);
			} else {
				bindTexture(tex0);
			}
		}

		if (te.locked) {
			getDestroyedModel().renderAll();
		} else {
			getModel().renderAll();
		}

		GL11.glPopMatrix();
		renderTileEntityAt2(te, x, y, z, partialTicks);
		GL11.glEnable(GL11.GL_CULL_FACE);
	}

	public void renderTileEntityAt2(AMSEmitterTE emitter, double x, double y, double z, float f) {
		float radius = 0.04F;
		int distance = 1;
		int layers = 3;

		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glTranslatef((float) x + 0.5F, (float) y - 7.0F, (float) z + 0.5F);

		if (emitter.getWorldObj().getTileEntity(emitter.xCoord, emitter.yCoord - 9, emitter.zCoord) instanceof AMSBaseTE && !emitter.locked) {
			LeafiaBrush brush = LeafiaBrush.instance;
			brush.startDrawing(BrushMode.QUADS);

			if (emitter.efficiency > 0) {
				double lastPosX = 0;
				double lastPosZ = 0;

				for (int i = 7; i > 0; i -= distance) {
					double posX = rand.nextDouble() - 0.5;
					double posZ = rand.nextDouble() - 0.5;

					for (int j = 1; j <= layers; j++) {
						brush.addVertexWithColor(lastPosX + (radius * j), i, lastPosZ + (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(lastPosX + (radius * j), i, lastPosZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX + (radius * j), i - distance, posZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX + (radius * j), i - distance, posZ + (radius * j), 1F, 0.5F, 0F, 1F);

						brush.addVertexWithColor(lastPosX - (radius * j), i, lastPosZ + (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(lastPosX - (radius * j), i, lastPosZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX - (radius * j), i - distance, posZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX - (radius * j), i - distance, posZ + (radius * j), 1F, 0.5F, 0F, 1F);

						brush.addVertexWithColor(lastPosX + (radius * j), i, lastPosZ + (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(lastPosX - (radius * j), i, lastPosZ + (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX - (radius * j), i - distance, posZ + (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX + (radius * j), i - distance, posZ + (radius * j), 1F, 0.5F, 0F, 1F);

						brush.addVertexWithColor(lastPosX + (radius * j), i, lastPosZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(lastPosX - (radius * j), i, lastPosZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX - (radius * j), i - distance, posZ - (radius * j), 1F, 0.5F, 0F, 1F);
						brush.addVertexWithColor(posX + (radius * j), i - distance, posZ - (radius * j), 1F, 0.5F, 0F, 1F);
					}

					lastPosX = posX;
					lastPosZ = posZ;
				}
			}

			for (int j = 1; j <= 2; j++) {
				brush.addVertexWithColor(0 + (radius * j), 7, 0 + (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 + (radius * j), 7, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 + (radius * j), 0, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 + (radius * j), 0, 0 + (radius * j), 1F, 1F, 0F, 1F);

				brush.addVertexWithColor(0 - (radius * j), 7, 0 + (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 7, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 0, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 0, 0 + (radius * j), 1F, 1F, 0F, 1F);

				brush.addVertexWithColor(0 + (radius * j), 7, 0 + (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 7, 0 + (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 0, 0 + (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 + (radius * j), 0, 0 + (radius * j), 1F, 1F, 0F, 1F);

				brush.addVertexWithColor(0 + (radius * j), 7, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 7, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 - (radius * j), 0, 0 - (radius * j), 1F, 1F, 0F, 1F);
				brush.addVertexWithColor(0 + (radius * j), 0, 0 - (radius * j), 1F, 1F, 0F, 1F);
			}
			brush.draw();
		}

		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPopMatrix();
	}
}
