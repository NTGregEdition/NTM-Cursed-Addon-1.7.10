package com.ntmcursed.hooks.wave4;

import com.ntmcursed.hooks.EarlyMixinHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Pure-vanilla/Forge hook helper for {@link com.ntmcursed.mixin.early.wave4.MixinMinecraft_DigammaMusic}.
 * Kept free of HBM-NTM and mod-lifecycle imports so early classloading of {@link Minecraft} is always safe.
 */
@SideOnly(Side.CLIENT)
public final class Wave4EarlyClientHooks {

	private static volatile MusicTicker.MusicType cachedSilence;

	private Wave4EarlyClientHooks() {
	}

	public static MusicTicker.MusicType getDigammaSilenceMusicType() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.theWorld == null || mc.thePlayer == null) {
			return null;
		}
		int px = MathHelper.floor_double(mc.thePlayer.posX);
		int pz = MathHelper.floor_double(mc.thePlayer.posZ);
		BiomeGenBase biome = mc.theWorld.getBiomeGenForCoords(px, pz);
		if (!EarlyMixinHooks.isDigammaBiome(biome)) {
			return null;
		}
		if (cachedSilence == null) {
			try {
				Class<?> digamma = Class.forName("com.ntmcursed.eventbuses.LeafiaClientListener$Digamma");
				Object val = digamma.getField("silence").get(null);
				if (val instanceof MusicTicker.MusicType) {
					cachedSilence = (MusicTicker.MusicType) val;
				}
			} catch (Throwable ignored) {
			}
		}
		return cachedSilence;
	}
}
