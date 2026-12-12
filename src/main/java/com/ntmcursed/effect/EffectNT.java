package com.ntmcursed.effect;

import com.hbm.main.MainRegistry;
import com.ntmcursed.client.fx.particles.ParticleRedstoneLight;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityAuraFX;
import net.minecraft.client.particle.EntityBlockDustFX;
import net.minecraft.client.particle.EntityCloudFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 1.7.10 client dispatcher for Leafia/LCE {@code effectNT} particle NBT payloads.
 */
@SideOnly(Side.CLIENT)
public final class EffectNT {

	private EffectNT() { }

	public static void effectNT(NBTTagCompound data) {
		if (data == null) return;
		Minecraft mc = Minecraft.getMinecraft();
		World world = mc.theWorld;
		if (world == null) return;

		Random rand = world.rand;
		String type = data.getString("type");
		double x = data.getDouble("posX");
		double y = data.getDouble("posY");
		double z = data.getDouble("posZ");

		if ("rslight".equals(type)) {
			ParticleRedstoneLight.spawnFromNBT(world, x, y, z, data);
			return;
		}

		if ("vanillaExt".equals(type)) {
			double mX = data.getDouble("mX");
			double mY = data.getDouble("mY");
			double mZ = data.getDouble("mZ");
			String mode = data.getString("mode");

			EntityFX fx = null;

			if ("flame".equals(mode)) {
				fx = new EntityFlameFX(world, x, y, z, mX, mY, mZ);
			} else if ("lava".equals(mode)) {
				world.spawnParticle("lava", x, y, z, mX, mY, mZ);
			} else if ("smoke".equals(mode)) {
				fx = new EntitySmokeFX(world, x, y, z, mX, mY, mZ);
			} else if ("volcano".equals(mode)) {
				EntitySmokeFX smoke = new EntitySmokeFX(world, x, y, z, mX, mY, mZ);
				LCEParticleUtility.setSmokeScale(smoke, 100.0F);
				LCEParticleUtility.setMaxAge(smoke, 200 + rand.nextInt(50));
				LCEParticleUtility.setNoClip(smoke);
				LCEParticleUtility.setMotion(smoke, rand.nextGaussian() * 0.2D, 2.5D + rand.nextDouble(), rand.nextGaussian() * 0.2D);
				fx = smoke;
			} else if ("cloud".equals(mode)) {
				fx = new EntityCloudFX(world, x, y, z, mX, mY, mZ);
			} else if ("reddust".equals(mode)) {
				fx = new EntityReddustFX(world, x, y, z, (float) mX, (float) mY, (float) mZ);
			} else if ("bluedust".equals(mode)) {
				fx = new EntityReddustFX(world, x, y, z, 0.01F, 0.01F, 1.0F);
			} else if ("greendust".equals(mode)) {
				fx = new EntityReddustFX(world, x, y, z, 0.01F, 0.5F, 0.1F);
			} else if ("largeexplode".equals(mode)) {
				fx = new EntityLargeExplodeFX(mc.renderEngine, world, x, y, z, data.getFloat("size"), 0.0D, 0.0D);
				float r = 1.0F - rand.nextFloat() * 0.2F;
				fx.setRBGColorF(1.0F * r, 0.9F * r, 0.5F * r);

				int count = data.getByte("count");
				for (int i = 0; i < count; i++) {
					EntityExplodeFX sec = new EntityExplodeFX(world, x, y, z, 0.0D, 0.0D, 0.0D);
					float r2 = 1.0F - rand.nextFloat() * 0.5F;
					sec.setRBGColorF(0.5F * r2, 0.5F * r2, 0.5F * r2);
					sec.multipleParticleScaleBy(i + 1);
					mc.effectRenderer.addEffect(sec);
				}
			} else if ("townaura".equals(mode)) {
				fx = new EntityAuraFX(world, x, y, z, 0.0D, 0.0D, 0.0D);
				float color = 0.5F + rand.nextFloat() * 0.5F;
				fx.setRBGColorF(0.8F * color, 0.9F * color, 1.0F * color);
				LCEParticleUtility.setMotion(fx, mX, mY, mZ);
			} else if ("blockdust".equals(mode)) {
				Block b = Block.getBlockById(data.getInteger("block"));
				if (b != null) {
					int meta = data.getByte("meta") & 15;
					fx = new EntityBlockDustFX(world, x, y, z, mX, mY + 0.2D, mZ, b, meta);
					LCEParticleUtility.setMaxAge(fx, 10 + rand.nextInt(20));
				}
			}

			if (fx != null) {
				mc.effectRenderer.addEffect(fx);
			}
			return;
		}

		MainRegistry.proxy.effectNT(data);
	}
}
