package com.ntmcursed.contents.machines.reactors.apr;

import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.apr.blocks.APRComponentBlock.APRComponentType;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.container.APRMBUI;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.container.APRMainUI;
import com.ntmcursed.init.Wave3AprRegistrar;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.sound.LCEAudioWrapperClientStartStop;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Map.Entry;
import java.util.function.BiFunction;

@SideOnly(Side.CLIENT)
public final class APRClientHooks implements IAPRClientBridge {
	@Override
	public Object provideGUI(APRCoreTE te, EntityPlayer player, boolean assembled) {
		if (!assembled) {
			return new APRMBUI(te);
		}
		return new APRMainUI(player, te);
	}

	@Override
	public void updateClientEffects(final APRCoreTE te) {
		World world = te.getWorldObj();
		if (world == null) {
			return;
		}
		if (te.turbineSnd == null) {
			te.controlSnd = new LCEAudioWrapperClientStartStop(
				world,
				CursedSoundNames.PWR_ROD_LOOP,
				CursedSoundNames.PWR_ROD_START,
				CursedSoundNames.PWR_ROD_STOP,
				0.15F
			).updatePosition(te.xCoord + 0.5F, te.yCoord + 0.5F, te.zCoord + 0.5F).updatePitch(0.75F);

			te.turbineSnd = new LCEAudioWrapperClientStartStop(
				world,
				CursedSoundNames.MODULAR_TURBINE,
				(String) null,
				(String) null,
				0.01F
			).updatePosition(te.xCoord + 0.5F, te.yCoord + 0.5F, te.zCoord + 0.5F)
			 .updatePitch(0.5F)
			 .setLooped(true)
			 .setCustomAttenuation(new BiFunction<Float, Double, Double>() {
				 @Override
				 public Double apply(Float vol, Double dist) {
					 return te.attenuationFunc(vol, dist);
				 }
			 }).startSound();
		}
		if (te.control != te.targetControl) {
			if (!te.controlSoundPlaying) {
				te.controlSoundPlaying = true;
				te.controlSnd.startSound();
			}
		} else if (te.controlSoundPlaying) {
			te.controlSoundPlaying = false;
			te.controlSnd.stopSound();
		}

		float ratio = (float) Math.pow(te.rps / 60.0D, 0.75D);
		te.turbineSnd.updatePitch(0.5F + ratio);
		te.turbineSnd.updateVolume(ratio);

		if (te.stressSoundTimer <= 0) {
			te.stressSoundTimer = 70;
			double vol = Math.pow(Math.max(te.rps - 65.0D, 0.0D) / 35.0D, 3.0D) * 0.8D;
			if (vol > 0.0D) {
				world.playSound(te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D, CursedSoundNames.PIPESTRESSED, (float) vol, 0.65F, false);
			}
		}
		te.stressSoundTimer--;

		double stress = te.damage / (double) APRCoreTE.maxDamage;
		te.stressTimer -= Math.pow(stress, 0.9D) * 64.0D;
		if (te.stressTimer <= 0.0D) {
			te.stressTimer = 300.0D;
			double t = MathHelper.clamp_double(Math.pow(stress, 4.0D), 0.0D, 1.0D);
			float vol = (float) (0.25D + (14.0D - 0.25D) * t);
			world.playSound(
				te.xCoord + 0.5D,
				te.yCoord + 0.5D,
				te.zCoord + 0.5D,
				CursedSoundNames.STRESS_SOUNDS[world.rand.nextInt(CursedSoundNames.STRESS_SOUNDS.length)],
				vol,
				1.0F,
				false
			);
		}

		if (te.hullTemp >= 650.0D) {
			for (Entry<BlockPos, MetaBlock> entry : te.mbRequirement.entrySet()) {
				MetaBlock state = entry.getValue();
				if (state.block == Wave3AprRegistrar.apr_component && APRComponentType.byMeta(state.meta) == APRComponentType.HULL_ASSEMBLED) {
					if (world.rand.nextInt(te.hullTemp > 850.0D ? 20 : 150) == 0) {
						Vec3 ranVec = te.getRandomVector(entry.getKey());
						world.spawnParticle("largesmoke", ranVec.xCoord, ranVec.yCoord, ranVec.zCoord, 0.0D, 0.0D, 0.0D);
					}
					if (te.hullTemp >= 1100.0D && world.rand.nextInt(10) == 0) {
						Vec3 ranVec = te.getRandomVector(entry.getKey());
						world.spawnParticle("flame", ranVec.xCoord, ranVec.yCoord, ranVec.zCoord, 0.0D, 0.0D, 0.0D);
					}
				}
			}
		}
	}
}
