package com.ntmcursed.passive;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.lwjgl.opengl.GL11;

import java.util.Random;
import java.util.function.Predicate;

@SideOnly(Side.CLIENT)
public class AddonRainRender {
	public static final AddonRainRender INSTANCE = new AddonRainRender();
	private static final ResourceLocation texLight = new ResourceLocation("hbm", "textures/entity/fallout.png");
	private static final ResourceLocation texDense = new ResourceLocation(CursedAddon.MODID, "textures/fallout_dense.png");
	private static final ResourceLocation texBlood = new ResourceLocation(CursedAddon.MODID, "textures/bloodrain.png");

	public static final String SOUND_ROTTEN_RAIN = CursedAddon.MODID + ":external.sbesrottenrain";
	public static final String SOUND_ROTTEN_RAIN_ABOVE = CursedAddon.MODID + ":external.sbesrottenrain.above";

	public interface BloodRainParticleFactory {
		void spawn(World world, double x, double y, double z);
	}

	public interface FalloutProvider {
		boolean hasFallout(World world, EntityLivingBase viewer);
		float getRawStrength();
		float getDistanceMultiplier(double x, double z);
	}

	/**
	 * Decoupled hooks populated when DigammaCrater, ParticleRainBlood, and FalloutSavedData are ported.
	 */
	public static Predicate<BiomeGenBase> digammaBiomePredicate = null;
	public static BloodRainParticleFactory bloodRainParticleFactory = null;
	public static FalloutProvider falloutProvider = null;

	private final Minecraft mc;
	private final Random random = new Random();
	float[] rainXCoords;
	float[] rainYCoords;
	public int rendererUpdateCount;
	private int rainSoundCounter;

	public AddonRainRender() {
		this.mc = Minecraft.getMinecraft();
		this.rainXCoords = new float[1024];
		this.rainYCoords = new float[1024];
		for (int i = 0; i < 32; ++i) {
			for (int j = 0; j < 32; ++j) {
				float f = (float) (j - 16);
				float f1 = (float) (i - 16);
				float f2 = MathHelper.sqrt_float(f * f + f1 * f1);
				this.rainXCoords[i << 5 | j] = -f1 / f2;
				this.rainYCoords[i << 5 | j] = f / f2;
			}
		}
	}

	public void render(float partialTicks) {
		LeafiaGls.pushMatrix();
		LeafiaGls.disableCull();
		boolean light = GL11.glIsEnabled(GL11.GL_LIGHTING);
		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		LeafiaGls.disableLighting();

		renderFalloutRain(partialTicks);
		renderBloodRain(partialTicks);

		if (light) {
			LeafiaGls.enableLighting();
		}
		LeafiaGls.enableCull();
		LeafiaGls.popMatrix();
	}

	public void update() {
		rendererUpdateCount++;
		addRainParticles();
	}

	private void addRainParticles() {
		if (digammaBiomePredicate == null || this.mc.theWorld == null) {
			return;
		}
		float f = 1.0F;
		if (!this.mc.gameSettings.fancyGraphics) {
			f /= 2.0F;
		}
		if (f != 0.0F) {
			this.random.setSeed((long) this.rendererUpdateCount * 312987231L);
			EntityLivingBase entity = this.mc.renderViewEntity;
			if (entity == null) {
				return;
			}
			World world = this.mc.theWorld;
			int baseX = MathHelper.floor_double(entity.posX);
			int baseY = MathHelper.floor_double(entity.posY);
			int baseZ = MathHelper.floor_double(entity.posZ);
			double d0 = 0.0D;
			double d1 = 0.0D;
			double d2 = 0.0D;
			int j = 0;
			int k = (int) (100.0F * f * f);

			if (this.mc.gameSettings.particleSetting == 1) {
				k >>= 1;
			} else if (this.mc.gameSettings.particleSetting == 2) {
				k = 0;
			}

			for (int l = 0; l < k; ++l) {
				int px = baseX + this.random.nextInt(10) - this.random.nextInt(10);
				int pz = baseZ + this.random.nextInt(10) - this.random.nextInt(10);
				int py = world.getPrecipitationHeight(px, pz);
				BiomeGenBase biome = world.getBiomeGenForCoords(px, pz);
				int groundY = py - 1;
				Block block = world.getBlock(px, groundY, pz);

				if (py <= baseY + 10 && py >= baseY - 10 && digammaBiomePredicate.test(biome)) {
					double d3 = this.random.nextDouble();
					double d4 = this.random.nextDouble();
					block.setBlockBoundsBasedOnState(world, px, groundY, pz);
					double maxY = block.getBlockBoundsMaxY();
					double minY = block.getBlockBoundsMinY();

					if (block.getMaterial() != Material.lava && block != Blocks.fire) {
						if (block.getMaterial() != Material.air) {
							++j;
							if (this.random.nextInt(j) == 0) {
								d0 = (double) px + d3;
								d1 = (double) ((float) groundY + 0.1F) + maxY - 1.0D;
								d2 = (double) pz + d4;
							}
							double spawnY = (double) ((float) groundY + 0.1F) + maxY;
							if (bloodRainParticleFactory != null) {
								bloodRainParticleFactory.spawn(world, (double) px + d3, spawnY, (double) pz + d4);
							}
						}
					} else {
						this.mc.theWorld.spawnParticle("smoke", (double) px + d3, (double) ((float) py + 0.1F) - minY, (double) pz + d4, 0.0D, 0.0D, 0.0D);
					}
				}
			}

			if (j > 0 && this.random.nextInt(3) < this.rainSoundCounter++) {
				this.rainSoundCounter = 0;
				if (d1 > (double) (baseY + 1) && world.getPrecipitationHeight(baseX, baseZ) > baseY) {
					this.mc.theWorld.playSound(d0, d1, d2, SOUND_ROTTEN_RAIN_ABOVE, 0.3F, 1.0F, false);
				} else {
					this.mc.theWorld.playSound(d0, d1, d2, SOUND_ROTTEN_RAIN, 0.3F, 1.0F, false);
				}
			}
		}
	}

	protected void renderBloodRain(float partialTick) {
		if (digammaBiomePredicate == null || this.mc.theWorld == null) {
			return;
		}
		EntityLivingBase entitylivingbase = this.mc.renderViewEntity;
		if (entitylivingbase == null) {
			return;
		}
		if (this.rainXCoords == null) {
			this.rainXCoords = new float[1024];
			this.rainYCoords = new float[1024];
			for (int i = 0; i < 32; ++i) {
				for (int j = 0; j < 32; ++j) {
					float f2 = j - 16;
					float f3 = i - 16;
					float f4 = MathHelper.sqrt_float(f2 * f2 + f3 * f3);
					this.rainXCoords[i << 5 | j] = -f3 / f4;
					this.rainYCoords[i << 5 | j] = f2 / f4;
				}
			}
		}

		WorldClient worldclient = this.mc.theWorld;
		int k2 = MathHelper.floor_double(entitylivingbase.posX);
		int l2 = MathHelper.floor_double(entitylivingbase.posY);
		int i3 = MathHelper.floor_double(entitylivingbase.posZ);
		Tessellator tessellator = Tessellator.instance;
		LeafiaGls.disableCull();
		GL11.glNormal3f(0.0F, 1.0F, 0.0F);
		LeafiaGls.enableBlend();
		LeafiaGls.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
		LeafiaGls.alphaFunc(GL11.GL_GREATER, 0.1F);
		double d0 = entitylivingbase.lastTickPosX + (entitylivingbase.posX - entitylivingbase.lastTickPosX) * partialTick;
		double d1 = entitylivingbase.lastTickPosY + (entitylivingbase.posY - entitylivingbase.lastTickPosY) * partialTick;
		double d2 = entitylivingbase.lastTickPosZ + (entitylivingbase.posZ - entitylivingbase.lastTickPosZ) * partialTick;
		int k = MathHelper.floor_double(d1);
		byte b0 = (byte) (this.mc.gameSettings.fancyGraphics ? 10 : 5);
		byte b1 = -1;

		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		for (int l = i3 - b0; l <= i3 + b0; ++l) {
			for (int i1 = k2 - b0; i1 <= k2 + b0; ++i1) {
				int j1 = (l - i3 + 16) * 32 + i1 - k2 + 16;
				float f6 = this.rainXCoords[j1] * 0.5F;
				float f7 = this.rainYCoords[j1] * 0.5F;
				BiomeGenBase biomegenbase = worldclient.getBiomeGenForCoords(i1, l);

				if (digammaBiomePredicate.test(biomegenbase)) {
					int k1 = worldclient.getPrecipitationHeight(i1, l);
					int l1 = l2 - b0;
					int i2 = l2 + b0;
					if (l1 < k1) l1 = k1;
					if (i2 < k1) i2 = k1;
					int j2 = Math.max(k1, k);

					if (l1 != i2) {
						this.random.setSeed((long) i1 * i1 * 3121 + (long) i1 * 45238971 ^ (long) l * l * 418711 + (long) l * 13761);
						biomegenbase.getFloatTemperature(i1, l1, l);
						if (b1 != 0) {
							if (b1 >= 1) {
								tessellator.draw();
							}
							b1 = 0;
							this.mc.getTextureManager().bindTexture(texBlood);
							tessellator.startDrawingQuads();
						}

						double f11 = -((double) (this.rendererUpdateCount + l1 * l1 * 3121 + l1 * 45238971 + k1 * k1 * 418711 + k1 * 13761 & 31) + (double) partialTick) / 32.0D * (3.0D + this.random.nextDouble());
						double d4 = i1 + 0.5F - entitylivingbase.posX;
						double d5 = l + 0.5F - entitylivingbase.posZ;
						float f14 = MathHelper.sqrt_double(d4 * d4 + d5 * d5) / b0;
						float f15 = 1.0F;
						worldclient.getLightBrightness(i1, j2, l);
						tessellator.setTranslation(-d0, -d1, -d2);
						tessellator.setColorRGBA_F(f15, f15, f15, ((1.0F - f14 * f14) * 0.3F + 0.5F) * f15);
						tessellator.addVertexWithUV(i1 - f6 + 0.5D, l1, l - f7 + 0.5D, 0.0F, l1 / 4.0F - f11);
						tessellator.addVertexWithUV(i1 + f6 + 0.5D, l1, l + f7 + 0.5D, 1.0F, l1 / 4.0F - f11);
						tessellator.addVertexWithUV(i1 + f6 + 0.5D, i2, l + f7 + 0.5D, 1.0F, i2 / 4.0F - f11);
						tessellator.addVertexWithUV(i1 - f6 + 0.5D, i2, l - f7 + 0.5D, 0.0F, i2 / 4.0F - f11);
						tessellator.setTranslation(0.0D, 0.0D, 0.0D);
					}
				}
			}
		}

		if (b1 >= 0) {
			tessellator.draw();
		}

		LeafiaGls.enableCull();
		LeafiaGls.disableBlend();
		LeafiaGls.alphaFunc(GL11.GL_GREATER, 0.1F);
	}

	protected void renderFalloutRain(float partialTick) {
		World world = this.mc.theWorld;
		EntityLivingBase entitylivingbase = this.mc.renderViewEntity;
		if (falloutProvider == null || world == null || entitylivingbase == null) {
			return;
		}
		if (!falloutProvider.hasFallout(world, entitylivingbase)) {
			return;
		}
		float rawStrength = falloutProvider.getRawStrength();
		float f1 = (float) Math.min(Math.pow(rawStrength * 2.0D, 0.5D), 1.0D);
		if (f1 <= 0.0F) {
			return;
		}

		if (this.rainXCoords == null) {
			this.rainXCoords = new float[1024];
			this.rainYCoords = new float[1024];
			for (int i = 0; i < 32; ++i) {
				for (int j = 0; j < 32; ++j) {
					float f2 = j - 16;
					float f3 = i - 16;
					float f4 = MathHelper.sqrt_float(f2 * f2 + f3 * f3);
					this.rainXCoords[i << 5 | j] = -f3 / f4;
					this.rainYCoords[i << 5 | j] = f2 / f4;
				}
			}
		}

		WorldClient worldclient = this.mc.theWorld;
		int k2 = MathHelper.floor_double(entitylivingbase.posX);
		int l2 = MathHelper.floor_double(entitylivingbase.posY);
		int i3 = MathHelper.floor_double(entitylivingbase.posZ);
		Tessellator tessellator = Tessellator.instance;
		LeafiaGls.disableCull();
		GL11.glNormal3f(0.0F, 1.0F, 0.0F);
		LeafiaGls.enableBlend();
		LeafiaGls.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
		LeafiaGls.alphaFunc(GL11.GL_GREATER, 0.1F);
		double d0 = entitylivingbase.lastTickPosX + (entitylivingbase.posX - entitylivingbase.lastTickPosX) * partialTick;
		double d1 = entitylivingbase.lastTickPosY + (entitylivingbase.posY - entitylivingbase.lastTickPosY) * partialTick;
		double d2 = entitylivingbase.lastTickPosZ + (entitylivingbase.posZ - entitylivingbase.lastTickPosZ) * partialTick;
		int k = MathHelper.floor_double(d1);
		byte b0 = (byte) (this.mc.gameSettings.fancyGraphics ? 10 : 5);
		byte b1 = -1;
		float f5 = this.rendererUpdateCount + partialTick;

		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		for (int l = i3 - b0; l <= i3 + b0; ++l) {
			for (int i1 = k2 - b0; i1 <= k2 + b0; ++i1) {
				int j1 = (l - i3 + 16) * 32 + i1 - k2 + 16;
				float f6 = this.rainXCoords[j1] * 0.5F;
				float f7 = this.rainYCoords[j1] * 0.5F;
				BiomeGenBase biomegenbase = worldclient.getBiomeGenForCoords(i1, l);
				float mul = falloutProvider.getDistanceMultiplier(i1 + 0.5D, l + 0.5D);
				float alpha = f1 * mul;

				int k1 = worldclient.getPrecipitationHeight(i1, l);
				int l1 = l2 - b0;
				int i2 = l2 + b0;
				if (l1 < k1) l1 = k1;
				if (i2 < k1) i2 = k1;
				int j2 = Math.max(k1, k);

				if (l1 != i2) {
					this.random.setSeed((long) i1 * i1 * 3121 + (long) i1 * 45238971 ^ (long) l * l * 418711 + (long) l * 13761);
					biomegenbase.getFloatTemperature(i1, l1, l);
					if (b1 != 1) {
						if (b1 >= 0) {
							tessellator.draw();
						}
						b1 = 1;
						this.mc.getTextureManager().bindTexture(texDense);
						tessellator.startDrawingQuads();
					}

					float f8 = 1.0F;
					float f10 = ((this.rendererUpdateCount & 511) + partialTick) / 512.0F;
					float f16 = this.random.nextFloat() + f5 * 0.01F * (float) this.random.nextGaussian();
					float f11 = this.random.nextFloat() + f5 * (float) this.random.nextGaussian() * 0.001F;
					double d4 = i1 + 0.5F - entitylivingbase.posX;
					double d5 = l + 0.5F - entitylivingbase.posZ;
					float f14 = MathHelper.sqrt_double(d4 * d4 + d5 * d5) / b0;
					float f15 = 1.0F;
					worldclient.getLightBrightness(i1, j2, l);
					tessellator.setTranslation(-d0, -d1, -d2);
					tessellator.setColorRGBA_F(f15, f15, f15, ((1.0F - f14 * f14) * 0.3F + 0.5F) * alpha);
					tessellator.addVertexWithUV(i1 - f6 + 0.5D, l1, l - f7 + 0.5D, f16, l1 * f8 / 4.0F + f10 * f8 + f11);
					tessellator.addVertexWithUV(i1 + f6 + 0.5D, l1, l + f7 + 0.5D, f8 + f16, l1 * f8 / 4.0F + f10 * f8 + f11);
					tessellator.addVertexWithUV(i1 + f6 + 0.5D, i2, l + f7 + 0.5D, f8 + f16, i2 * f8 / 4.0F + f10 * f8 + f11);
					tessellator.addVertexWithUV(i1 - f6 + 0.5D, i2, l - f7 + 0.5D, f16, i2 * f8 / 4.0F + f10 * f8 + f11);
					tessellator.setTranslation(0.0D, 0.0D, 0.0D);
				}
			}
		}

		if (b1 >= 0) {
			tessellator.draw();
		}

		LeafiaGls.enableCull();
		LeafiaGls.disableBlend();
		LeafiaGls.alphaFunc(GL11.GL_GREATER, 0.1F);
	}
}
