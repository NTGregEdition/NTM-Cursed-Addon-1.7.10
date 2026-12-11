package com.ntmcursed.client.fx.particles;

import com.hbm.particle.helper.IParticleCreator;
import com.hbm.particle.helper.ParticleCreators;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.util.Random;

@SideOnly(Side.CLIENT)
public class ParticleRedstoneLight extends EntityReddustFX {

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	public ParticleRedstoneLight(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, float scale, double mx, double my, double mz, float red, float green, float blue) {
		super(worldIn, xCoordIn, yCoordIn, zCoordIn, scale, 0.0F, 0.0F, 0.0F);
		this.motionX = mx;
		this.motionY = my;
		this.motionZ = mz;

		if (red == 0.0F) {
			red = 1.0F;
		}
		this.particleRed = red;
		this.particleGreen = green;
		this.particleBlue = blue;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		tess.draw();
		GL11.glPushMatrix();
		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDepthMask(false);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		tess.startDrawingQuads();
		tess.setBrightness(this.getBrightnessForRender(partialTicks));
		super.renderParticle(tess, partialTicks, rotX, rotXZ, rotZ, rotYZ, rotXY);
		tess.draw();

		GL11.glPopAttrib();
		GL11.glPopMatrix();
		tess.startDrawingQuads();
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 255;
	}

	public static void spawnFromNBT(World world, double x, double y, double z, NBTTagCompound data) {
		if (world == null) return;
		float size = data.getFloat("scale");
		ParticleRedstoneLight fx = new ParticleRedstoneLight(
			world, x, y, z, (size == 0.0F) ? 1.0F : size,
			data.getDouble("mX"),
			data.getDouble("mY"),
			data.getDouble("mZ"),
			data.getFloat("red"),
			data.getFloat("green"),
			data.getFloat("blue")
		);
		Minecraft.getMinecraft().effectRenderer.addEffect(fx);
	}

	public static void registerCreator() {
		ParticleCreators.particleCreators.put("rslight", new IParticleCreator() {
			@Override
			public void makeParticle(World world, EntityPlayer player, TextureManager tex, Random rand, double x, double y, double z, NBTTagCompound data) {
				spawnFromNBT(world, x, y, z, data);
			}
		});
	}
}
