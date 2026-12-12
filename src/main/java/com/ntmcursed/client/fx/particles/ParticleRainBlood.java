package com.ntmcursed.client.fx.particles;

import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleRainBlood extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/particle/leafia/bloodrain.png");
	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	public ParticleRainBlood(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn) {
		super(worldIn, xCoordIn, yCoordIn, zCoordIn);
		this.particleRed = 1.0F;
		this.particleGreen = 1.0F;
		this.particleBlue = 1.0F;
		this.setSize(0.01F, 0.01F);
		this.particleGravity = 0.06F;
		this.particleMaxAge = 3 + worldIn.rand.nextInt(3);
		this.noClip = true;
	}

	@Override
	public void onUpdate() {
		if (++this.particleAge >= this.particleMaxAge) {
			this.setDead();
		}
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

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDepthMask(false);

		GL11.glNormal3f(0.0F, 1.0F, 0.0F);
		tess.startDrawingQuads();
		tess.setBrightness(this.getBrightnessForRender(partialTicks));
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);

		float scale = this.particleScale * 0.1F;
		float px = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
		float py = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
		float pz = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);

		double o = Math.floorDiv(this.particleAge * 4, this.particleMaxAge) / 4.0D;

		tess.addVertexWithUV((double) (px - rotX * scale - rotYZ * scale), (double) (py - rotXZ * scale), (double) (pz - rotZ * scale - rotXY * scale), 0.25D + o, 1.0D);
		tess.addVertexWithUV((double) (px - rotX * scale + rotYZ * scale), (double) (py + rotXZ * scale), (double) (pz - rotZ * scale + rotXY * scale), 0.25D + o, 0.0D);
		tess.addVertexWithUV((double) (px + rotX * scale + rotYZ * scale), (double) (py + rotXZ * scale), (double) (pz + rotZ * scale + rotXY * scale), o, 0.0D);
		tess.addVertexWithUV((double) (px + rotX * scale - rotYZ * scale), (double) (py - rotXZ * scale), (double) (pz + rotZ * scale - rotXY * scale), o, 1.0D);
		tess.draw();

		GL11.glPopAttrib();
	}
}
