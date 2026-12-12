package com.ntmcursed.contents.machines.misc.modular_turbine;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheelTE;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.sound.LCEAudioWrapper;
import com.ntmcursed.sound.LCEAudioWrapperClientStartStop;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import java.util.function.BiFunction;

@SideOnly(Side.CLIENT)
public final class MTClientHelper {
	private MTClientHelper() { }

	public static void init() {
		MTCoreTE.clientAudioFactory = new MTCoreTE.ClientAudioFactory() {
			@Override
			public LCEAudioWrapper create(World world, BlockPos p, BiFunction<Float, Double, Double> attenuation) {
				return new LCEAudioWrapperClientStartStop(world, CursedSoundNames.MODULAR_TURBINE, null, null, 0.01f)
					.updatePosition(p.getX() + 0.5f, p.getY() + 0.5f, p.getZ() + 0.5f)
					.setLooped(true)
					.setCustomAttenuation(attenuation)
					.startSound();
			}
		};
		MTCoreTE.clientSteamParticleSpawner = new MTCoreTE.ClientSteamParticleSpawner() {
			@Override
			public void spawn(World world, double x, double y, double z, double mx, double my, double mz, int travelDistance) {
				Minecraft mc = Minecraft.getMinecraft();
				if (mc != null && mc.effectRenderer != null) {
					mc.effectRenderer.addEffect(new ParticleMTSteam(world, x, y, z, mx, my, mz, travelDistance));
				}
			}
		};
		MTFlywheelTE.clientLocalPlayerChecker = new MTFlywheelTE.ClientLocalPlayerChecker() {
			@Override
			public boolean isLocalPlayer(Entity entity) {
				Minecraft mc = Minecraft.getMinecraft();
				return mc != null && mc.thePlayer != null && mc.thePlayer.equals(entity);
			}
		};
	}
}
