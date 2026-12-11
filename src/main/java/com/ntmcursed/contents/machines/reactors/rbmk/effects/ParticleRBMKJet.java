package com.ntmcursed.contents.machines.reactors.rbmk.effects;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleRBMKJet extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm:textures/particle/rbmk_jet_steam.png");

	public ParticleRBMKJet(World worldIn, double posXIn, double posYIn, double posZIn, int maxAge) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.particleMaxAge = Math.max(1, maxAge);
		this.particleScale = this.rand.nextFloat() + 1.0F;
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void renderParticle(Tessellator tes, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(getTexture());

		boolean fog = GL11.glIsEnabled(GL11.GL_FOG);
		if (fog) {
			GL11.glDisable(GL11.GL_FOG);
		}

		GL11.glPushMatrix();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDepthMask(false);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		RenderHelper.disableStandardItemLighting();

		if (this.particleAge > this.particleMaxAge) {
			this.particleAge = this.particleMaxAge;
		}

		int texIndex = Math.min(19, Math.max(0, this.particleAge * 20 / this.particleMaxAge));
		float f0 = 1.0F / 20.0F;
		float uMin = texIndex * f0;
		float uMax = uMin + f0;
		float vMin = 0.0F;
		float vMax = 1.0F;

		this.particleAlpha = 1.0F;
		if (this.particleAge < 20) {
			this.particleAlpha = this.particleAge / 20.0F;
		}
		if (this.particleAge > this.particleMaxAge - 20) {
			this.particleAlpha = (this.particleMaxAge - this.particleAge) / 20.0F;
		}
		this.particleAlpha *= 0.5F;

		GL11.glNormal3f(0.0F, 1.0F, 0.0F);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, this.particleAlpha);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

		float pX = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
		float pY = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
		float pZ = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);

		GL11.glTranslatef(pX + rotationX, pY + rotationZ, pZ + rotationYZ);
		GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);

		tes.startDrawingQuads();
		tes.setNormal(0.0F, 1.0F, 0.0F);
		tes.setBrightness(240);
		tes.setColorRGBA_F(1.0F, 1.0F, 1.0F, this.particleAlpha);
		tes.addVertexWithUV((double) (-this.particleScale - 1.0F), 0.0D, 0.0D, uMax, vMax);
		tes.addVertexWithUV((double) (-this.particleScale - 1.0F), (double) (this.particleScale * 4.0F), 0.0D, uMax, vMin);
		tes.addVertexWithUV((double) (this.particleScale - 1.0F), (double) (this.particleScale * 4.0F), 0.0D, uMin, vMin);
		tes.addVertexWithUV((double) (this.particleScale - 1.0F), 0.0D, 0.0D, uMin, vMax);
		tes.draw();

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPolygonOffset(0.0F, 0.0F);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glDepthMask(true);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopMatrix();

		if (fog) {
			GL11.glEnable(GL11.GL_FOG);
		}
	}

	protected ResourceLocation getTexture() {
		return TEXTURE;
	}
}
