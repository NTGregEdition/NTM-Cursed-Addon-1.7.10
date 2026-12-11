package com.ntmcursed.client.fx;

import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TilePulser;
import com.ntmcursed.net.CursedSoundNames;

import net.minecraft.tileentity.TileEntity;

/** Looped beam sounds of the DFC components, with a one-shot when the beam starts and stops. */
public final class ComponentSounds {

	/** start, loop, stop; start and stop may be null. */
	private static final String[] LASER_1 = {CursedSoundNames.LASER1_START, CursedSoundNames.LASER1_LOOP, CursedSoundNames.LASER1_STOP};
	private static final String[] LASER_2 = {CursedSoundNames.LASER2_START, CursedSoundNames.LASER2_LOOP, CursedSoundNames.LASER2_STOP};
	private static final String[] PULSER = {null, CursedSoundNames.PULSER_ACTIVE, null};

	private static final float RANGE = 40.0F;
	private static final int KEEP_ALIVE = 20;

	private ComponentSounds() { }

	private static String[] soundsFor(TileEntity te) {
		if(te instanceof TileEntityCoreEmitter || te instanceof TileCEmitter) return LASER_1;
		if(te instanceof TileEntityCoreStabilizer) return LASER_2;
		if(te instanceof TilePulser) return PULSER;
		return null;
	}

	public static void tick(TileEntity te, IDfcComponent component) {

		String[] sounds = soundsFor(te);
		if(sounds == null) return;

		DfcAim aim = component.dfcAim();
		AudioWrapper loop = (AudioWrapper) aim.sound;

		if(aim.beamActive) {

			if(loop != null) {
				loop.keepAlive();
				return;
			}

			loop = MainRegistry.proxy.getLoopedSound(sounds[1], te.xCoord + 0.5F, te.yCoord + 0.5F, te.zCoord + 0.5F, 1.0F, RANGE, 1.0F, KEEP_ALIVE);
			if(loop == null) return;

			loop.startSound();
			aim.sound = loop;
			oneShot(te, sounds[0]);

		} else if(loop != null) {

			loop.stopSound();
			aim.sound = null;
			oneShot(te, sounds[2]);
		}
	}

	private static void oneShot(TileEntity te, String name) {
		if(name != null) te.getWorldObj().playSound(te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D, name, 1.0F, 1.0F, false);
	}
}
