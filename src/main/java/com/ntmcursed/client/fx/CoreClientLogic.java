package com.ntmcursed.client.fx;

import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.dfc.CoreHazards;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.FxSender;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Client tick of a DFC core: looped sounds while it runs and the collapse pull on the local player. */
public final class CoreClientLogic {

	/** Indexed by DfcCoreState.coreType. */
	private static final String[] HUM = {
			CursedSoundNames.DFC_VS, CursedSoundNames.DFC_TW, CursedSoundNames.DFC_EOH, CursedSoundNames.DFC_GLITCH, CursedSoundNames.DFC_THINGY
	};

	private static final int CORE_EYE_OF_HARMONY = 2;
	private static final double PULL_RANGE = 150.0D;

	private static final float HUM_RANGE = 150.0F;
	private static final float ALARM_RANGE = 250.0F;
	/** Ticks a looped sound survives without being refreshed, so unloading the core silences it. */
	private static final int KEEP_ALIVE = 20;

	/** Stored in DfcCoreState.client. */
	private static final class Loops {
		AudioWrapper hum;
		int humType = -1;
		AudioWrapper meltdown;
		AudioWrapper overload;
		boolean meltdownOn;
		boolean overloadOn;
		final CoreAnim anim = new CoreAnim();
	}

	private CoreClientLogic() { }

	private static Loops loops(DfcCoreState state) {
		if(state.client == null) state.client = new Loops();
		return (Loops) state.client;
	}

	/** Animation values the core renderer reads. */
	public static CoreAnim anim(DfcCoreState state) {
		return loops(state).anim;
	}

	public static void tick(TileEntity core, DfcCoreState s) {

		Loops loops = loops(s);
		loops.anim.tick(s);
		float x = core.xCoord + 0.5F;
		float y = core.yCoord + 0.5F;
		float z = core.zCoord + 0.5F;

		int type = s.coreType >= 0 && s.coreType < HUM.length && s.temperature >= 100.0D ? s.coreType : -1;
		if(type != loops.humType) {
			loops.hum = loop(loops.hum, false, null, x, y, z, 0.0F, 0.0F);
			loops.humType = type;
		}
		loops.hum = loop(loops.hum, type >= 0, type >= 0 ? HUM[type] : null, x, y, z, 1.5F, HUM_RANGE);
		loops.meltdown = loop(loops.meltdown, loops.meltdownOn, CursedSoundNames.DFC_MELTDOWN, x, y, z, 2.0F, ALARM_RANGE);
		loops.overload = loop(loops.overload, loops.overloadOn, CursedSoundNames.DFC_OVERLOAD, x, y, z, 2.0F, ALARM_RANGE);

		if(s.temperature > 100.0D && s.coreType == CORE_EYE_OF_HARMONY && core instanceof TileEntityCore) spawnEyeOfHarmony((TileEntityCore) core, s, x, y, z);

		if(s.collapsing > 0.0D) pullPlayer(x, y, z, s.collapsing);
		if(s.collapsing > 0.666D) spawnVacuum(core.getWorldObj(), x, y, z);
	}

	private static void spawnEyeOfHarmony(TileEntityCore core, DfcCoreState s, float x, float y, float z) {
		float red = (core.color >> 16 & 255) / 255.0F;
		float green = (core.color >> 8 & 255) / 255.0F;
		float blue = (core.color & 255) / 255.0F;
		float scale = (float) Math.log(s.temperature / 50.0D + 1.0D);
		Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleEyeOfHarmony(core.getWorldObj(), x, y, z, red, green, blue, scale));
	}

	/** A haze particle somewhere inside the pull range, which then drifts into the core. */
	private static void spawnVacuum(World world, double x, double y, double z) {

		double yaw = world.rand.nextDouble() * Math.PI * 2.0D;
		double pitch = world.rand.nextDouble() * Math.PI * 2.0D;
		double distance = world.rand.nextDouble() * PULL_RANGE;
		double px = x + Math.sin(yaw) * Math.cos(pitch) * distance;
		double py = y - Math.sin(pitch) * distance;
		double pz = z + Math.cos(yaw) * Math.cos(pitch) * distance;

		Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleFleijaVacuum(world, px, py, pz, world.rand.nextFloat() * 2.0F + 2.0F, world.rand.nextFloat() * 0.1F + 0.1F, x, y, z, PULL_RANGE));
	}

	/** Applies a FxSender.SOUND_ command to the core owning the state. */
	public static void command(DfcCoreState state, int command, World world, double x, double y, double z) {

		Loops loops = loops(state);

		switch(command) {
		case FxSender.SOUND_MELTDOWN:
			loops.meltdownOn = true;
			break;
		case FxSender.SOUND_STOP:
			loops.meltdownOn = false;
			loops.overloadOn = false;
			break;
		case FxSender.SOUND_OVERLOAD:
			loops.overloadOn = true;
			break;
		case FxSender.SOUND_OVERLOAD_STOP:
			loops.overloadOn = false;
			break;
		case FxSender.SOUND_EXPLOSIONS:
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, CursedSoundNames.DFC_LONG_EXPLOSION, 100.0F, 1.0F, false);
			break;
		default:
			break;
		}
	}

	/** Keeps a loop alive while it should play, starts it when it should begin and stops it otherwise. */
	private static AudioWrapper loop(AudioWrapper current, boolean on, String name, float x, float y, float z, float volume, float range) {

		if(!on) {
			if(current != null) current.stopSound();
			return null;
		}

		if(current != null) {
			current.keepAlive();
			return current;
		}

		AudioWrapper started = MainRegistry.proxy.getLoopedSound(name, x, y, z, volume, range, 1.0F, KEEP_ALIVE);
		if(started != null) started.startSound();
		return started;
	}

	private static void pullPlayer(double cx, double cy, double cz, double collapsing) {

		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if(player == null) return;

		double dx = cx - player.posX;
		double dy = cy - player.posY;
		double dz = cz - player.posZ;
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if(distance < 1.0E-4D) return;

		double pull = CoreHazards.pullStrength(distance, collapsing);
		if(pull > 0.0D) player.addVelocity(dx / distance * pull, dy / distance * pull, dz / distance * pull);
	}
}
