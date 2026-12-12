package com.ntmcursed.effect;

import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntitySmokeFX;

import java.lang.reflect.Field;

/**
 * 1.7.10 helper accessing protected/package-private vanilla {@link EntityFX} and {@link EntitySmokeFX} fields.
 */
@SideOnly(Side.CLIENT)
public final class LCEParticleUtility {
	private static final Field FIELD_MAX_AGE = ReflectionHelper.findField(EntityFX.class, "particleMaxAge", "field_70547_e");
	private static final Field FIELD_SCALE = ReflectionHelper.findField(EntityFX.class, "particleScale", "field_70544_f");
	private static final Field FIELD_SMOKE_SCALE = ReflectionHelper.findField(EntitySmokeFX.class, "smokeParticleScale", "field_70587_a");

	static {
		FIELD_MAX_AGE.setAccessible(true);
		FIELD_SCALE.setAccessible(true);
		FIELD_SMOKE_SCALE.setAccessible(true);
	}

	private LCEParticleUtility() { }

	public static void setNoClip(EntityFX p) {
		if (p != null) {
			p.noClip = true;
		}
	}

	public static void setMotion(EntityFX p, double mX, double mY, double mZ) {
		if (p != null) {
			p.motionX = mX;
			p.motionY = mY;
			p.motionZ = mZ;
		}
	}

	public static void setMaxAge(EntityFX p, int maxAge) {
		if (p == null) return;
		try {
			FIELD_MAX_AGE.setInt(p, maxAge);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}

	public static void setSmokeScale(EntitySmokeFX p, float scale) {
		if (p == null) return;
		try {
			FIELD_SMOKE_SCALE.setFloat(p, scale);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}

	public static void resetSmokeScaleWithMult(EntitySmokeFX p, float mult) {
		if (p == null) return;
		try {
			float scaled = FIELD_SCALE.getFloat(p) * mult;
			FIELD_SCALE.setFloat(p, scaled);
			FIELD_SMOKE_SCALE.setFloat(p, scaled);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}
}
