package com.ntmcursed.client.fx.particles;

import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleBalefire extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/particle/leafia/particle_balefire.png");
	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	public ParticleBalefire(World worldIn, double posXIn, double posYIn, double posZIn) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.posX += (double) ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F);
		this.posY += (double) ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F);
		this.posZ += (double) ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F);
		this.particleRed = 1.0F;
		this.particleGreen = 1.0F;
		this.particleBlue = 1.0F;
		this.particleScale = this.particleScale * 0.08F;
		this.particleMaxAge = (int) (8.0D / (Math.random() * 0.8D + 0.2D)) + 4;
		this.noClip = true;
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		if (view != null) {
			interpPosX = view.lastTickPosX + (view.posX - view.lastTickPosX) * (double) partialTicks;
			interpPosY = view.lastTickPosY + (view.posY - view.lastTickPosY) * (double) partialTicks;
			interpPosZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * (double) partialTicks;
		}
		Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);

		float f = ((float) this.particleAge + partialTicks) / (float) this.particleMaxAge;

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDepthMask(false);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		RenderHelper.disableStandardItemLighting();

		GL11.glNormal3f(0.0F, 1.0F, 0.0F);
		tess.startDrawingQuads();
		tess.setBrightness(this.getBrightnessForRender(partialTicks));
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);

		float scale = this.particleScale * (1.0F - f * f * 0.5F);
		float px = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
		float py = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
		float pz = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);

		tess.addVertexWithUV((double) (px - rotX * scale - rotYZ * scale), (double) (py - rotXZ * scale), (double) (pz - rotZ * scale - rotXY * scale), 1.0D, 1.0D);
		tess.addVertexWithUV((double) (px - rotX * scale + rotYZ * scale), (double) (py + rotXZ * scale), (double) (pz - rotZ * scale + rotXY * scale), 1.0D, 0.0D);
		tess.addVertexWithUV((double) (px + rotX * scale + rotYZ * scale), (double) (py + rotXZ * scale), (double) (pz + rotZ * scale + rotXY * scale), 0.0D, 0.0D);
		tess.addVertexWithUV((double) (px + rotX * scale - rotYZ * scale), (double) (py - rotXZ * scale), (double) (pz + rotZ * scale - rotXY * scale), 0.0D, 1.0D);
		tess.draw();

		GL11.glPopAttrib();
	}
}
