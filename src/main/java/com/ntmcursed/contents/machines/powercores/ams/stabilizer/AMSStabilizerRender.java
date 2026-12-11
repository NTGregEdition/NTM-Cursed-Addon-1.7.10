package com.ntmcursed.contents.machines.powercores.ams.stabilizer;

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
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TESR and item renderer for {@link AMSStabilizerBlock}. */
@SideOnly(Side.CLIENT)
public class AMSStabilizerRender extends TileEntitySpecialRenderer {

	private static final ResourceLocation MDL0_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_limiter.obj");
	private static final ResourceLocation MDLD_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_limiter_destroyed.obj");
	public static final ResourceLocation texd = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_destroyed.png");
	public static final ResourceLocation tex0 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_limiter.png");
	public static final ResourceLocation tex1 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/balefire/ams_limiter.png");
	private static HFRWavefrontObject mdl0;
	private static HFRWavefrontObject mdld;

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

	public static class AMSStabilizerItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.2D, 0.0D);
			GL11.glScaled(1.9D, 1.9D, 1.9D);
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
		AMSStabilizerTE te = (AMSStabilizerTE) tileEntity;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glRotatef(180F, 0F, 1F, 0F);
		GL11.glRotatef(-90F, 0F, 1F, 0F);

		int meta = AMSStabilizerTE.rotateShitfuck(te.getBlockMetadata()) - 10;
		switch (meta) {
			case 2:
				GL11.glRotatef(90F, 0F, 1F, 0F);
				break;
			case 4:
				GL11.glRotatef(180F, 0F, 1F, 0F);
				break;
			case 3:
				GL11.glRotatef(270F, 0F, 1F, 0F);
				break;
			case 5:
			default:
				GL11.glRotatef(0F, 0F, 1F, 0F);
				break;
		}

		if (te.locked) {
			bindTexture(texd);
		} else {
			AMSBaseTE base = findPairedBase(te, meta);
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

	private static AMSBaseTE findPairedBase(AMSStabilizerTE te, int meta) {
		TileEntity found = null;
		if (meta == 2) {
			found = te.getWorldObj().getTileEntity(te.xCoord, te.yCoord, te.zCoord - 6);
		} else if (meta == 3) {
			found = te.getWorldObj().getTileEntity(te.xCoord, te.yCoord, te.zCoord + 6);
		} else if (meta == 4) {
			found = te.getWorldObj().getTileEntity(te.xCoord - 6, te.yCoord, te.zCoord);
		} else if (meta == 5) {
			found = te.getWorldObj().getTileEntity(te.xCoord + 6, te.yCoord, te.zCoord);
		}
		return found instanceof AMSBaseTE ? (AMSBaseTE) found : null;
	}

	public void renderTileEntityAt2(AMSStabilizerTE limiter, double x, double y, double z, float f) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glRotatef(180F, 0F, 1F, 0F);
		GL11.glRotatef(-90F, 0F, 1F, 0F);

		int meta = AMSStabilizerTE.rotateShitfuck(limiter.getBlockMetadata()) - 10;
		switch (meta) {
			case 2:
				GL11.glRotatef(90F, 0F, 1F, 0F);
				break;
			case 4:
				GL11.glRotatef(180F, 0F, 1F, 0F);
				break;
			case 3:
				GL11.glRotatef(270F, 0F, 1F, 0F);
				break;
			case 5:
			default:
				GL11.glRotatef(0F, 0F, 1F, 0F);
				break;
		}

		AMSBaseTE base = !limiter.locked ? findPairedBase(limiter, meta) : null;
		if (base != null) {
			float prevLX = OpenGlHelper.lastBrightnessX;
			float prevLY = OpenGlHelper.lastBrightnessY;
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

			GL11.glRotatef(-90F, 0F, 1F, 0F);

			double posX = 0;
			double posY = 0;
			double posZ = 0;
			double length = 4;
			double radius = 0.12;
			GL11.glTranslated(2.5D, 5.5D, 0.0D);

			RenderHelper.disableStandardItemLighting();
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDepthMask(false);

			float r = 0.408F - 0.175F;
			float g = 0.686F - 0.175F;
			float b = 0.686F - 0.175F;

			LeafiaBrush brush = LeafiaBrush.instance;
			brush.startDrawing(BrushMode.QUADS);

			drawBeamQuads(brush, posX, posY, posZ, length, radius, r, g, b);

			if (limiter.efficiency > 0) {
				drawBeamQuads(brush, posX, posY, posZ, length, radius * 2.0D, r, g, b);
			}

			brush.draw();

			GL11.glDisable(GL11.GL_BLEND);
			GL11.glEnable(GL11.GL_ALPHA_TEST);
			GL11.glShadeModel(GL11.GL_FLAT);
			RenderHelper.enableStandardItemLighting();
			GL11.glDepthMask(true);
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLX, prevLY);
		}

		GL11.glPopMatrix();
	}

	private static void drawBeamQuads(LeafiaBrush brush, double posX, double posY, double posZ, double length, double radius, float r, float g, float b) {
		brush.addVertexWithColor(posX + length, posY - radius, posZ - radius, r, g, b, 0F);
		brush.addVertexWithColor(posX + length, posY - radius, posZ + radius, r, g, b, 0F);
		brush.addVertexWithColor(posX, posY - radius, posZ + radius, r, g, b, 1F);
		brush.addVertexWithColor(posX, posY - radius, posZ - radius, r, g, b, 1F);

		brush.addVertexWithColor(posX + length, posY + radius, posZ + radius, r, g, b, 0F);
		brush.addVertexWithColor(posX + length, posY + radius, posZ - radius, r, g, b, 0F);
		brush.addVertexWithColor(posX, posY + radius, posZ - radius, r, g, b, 1F);
		brush.addVertexWithColor(posX, posY + radius, posZ + radius, r, g, b, 1F);

		brush.addVertexWithColor(posX + length, posY - radius, posZ - radius, r, g, b, 0F);
		brush.addVertexWithColor(posX + length, posY + radius, posZ - radius, r, g, b, 0F);
		brush.addVertexWithColor(posX, posY + radius, posZ - radius, r, g, b, 1F);
		brush.addVertexWithColor(posX, posY - radius, posZ - radius, r, g, b, 1F);

		brush.addVertexWithColor(posX + length, posY - radius, posZ + radius, r, g, b, 0F);
		brush.addVertexWithColor(posX + length, posY + radius, posZ + radius, r, g, b, 0F);
		brush.addVertexWithColor(posX, posY + radius, posZ + radius, r, g, b, 1F);
		brush.addVertexWithColor(posX, posY - radius, posZ + radius, r, g, b, 1F);
	}
}
