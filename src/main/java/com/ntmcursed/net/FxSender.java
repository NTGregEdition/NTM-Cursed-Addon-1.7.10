package com.ntmcursed.net;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/** Server side entry point for effects that only exist on clients. */
public final class FxSender {

	public static final int SOUND_MELTDOWN = 0;
	public static final int SOUND_STOP = 1;
	public static final int SOUND_OVERLOAD = 2;
	public static final int SOUND_EXPLOSIONS = 3;
	public static final int SOUND_OVERLOAD_STOP = 4;

	private FxSender() { }

	private static void send(World world, FxPacket packet, double range) {
		CursedNet.wrapper.sendToAllAround(packet, new TargetPoint(world.provider.dimensionId, packet.x, packet.y, packet.z, range));
	}

	/** Burst of glowing spheres. */
	public static void blast(World world, double x, double y, double z, int rgb, int count, double range) {
		FxPacket packet = new FxPacket(FxPacket.BLAST, x, y, z);
		packet.a = (rgb >> 16 & 255) / 255.0F;
		packet.b = (rgb >> 8 & 255) / 255.0F;
		packet.c = (rgb & 255) / 255.0F;
		packet.i0 = count;
		send(world, packet, range);
	}

	public static void flash(World world, double x, double y, double z, int ticksIn, int ticksOut, float scale, double range) {
		FxPacket packet = new FxPacket(FxPacket.FLASH, x, y, z);
		packet.i0 = ticksIn;
		packet.i1 = ticksOut;
		packet.a = scale;
		send(world, packet, range);
	}

	/** Expanding white sphere that whites out the screen of anybody it reaches. */
	public static void nuke(World world, double x, double y, double z, int radius, int maxAge, int flashTime, double range) {
		FxPacket packet = new FxPacket(FxPacket.NUKE, x, y, z);
		packet.i0 = radius;
		packet.i1 = maxAge;
		packet.i2 = flashTime;
		send(world, packet, range);
	}

	/**
	 * Camera shake with screen blur and bloom, centred on x/y/z.
	 * @param range how far from x/y/z clients receive the packet
	 * @param args shake parameters in the original syntax, for example "type=smooth", "preset=RUPTURE", "intensity/2", "range=100"
	 */
	public static void shake(World world, double x, double y, double z, double range, String... args) {
		FxPacket packet = new FxPacket(FxPacket.SHAKE, x, y, z);
		packet.args = args;
		send(world, packet, range);
	}

	/** @param points flat xyz triples of the arc polyline, in world coordinates. */
	public static void shock(World world, double x, double y, double z, float[] points, double range) {
		FxPacket packet = new FxPacket(FxPacket.SHOCK, x, y, z);
		packet.points = points;
		send(world, packet, range);
	}

	public static void explosion(World world, double x, double y, double z, float strength, int affectedBlocks, int flags, double range) {
		FxPacket packet = new FxPacket(FxPacket.EXPLOSION, x, y, z);
		packet.a = strength;
		packet.i0 = affectedBlocks;
		packet.i1 = flags;
		send(world, packet, range);
	}

	public static void smokeShockwave(World world, double x, double y, double z, double increment, float scale, double maxRadius, int lifetime, double range) {
		FxPacket packet = new FxPacket(FxPacket.SMOKE_SHOCKWAVE, x, y, z);
		packet.a = (float) increment;
		packet.b = scale;
		packet.c = (float) maxRadius;
		packet.i0 = lifetime;
		send(world, packet, range);
	}

	public static void pulserAuth(EntityPlayerMP player, boolean granted) {
		FxPacket packet = new FxPacket(FxPacket.PULSER_AUTH, 0.0D, 0.0D, 0.0D);
		packet.i0 = granted ? 1 : 0;
		CursedNet.wrapper.sendTo(packet, player);
	}

	/** @param command one of the SOUND_ constants, applied to the core at x/y/z. */
	public static void coreSound(World world, int x, int y, int z, int command, double range) {
		FxPacket packet = new FxPacket(FxPacket.CORE_SOUND, x, y, z);
		packet.i0 = command;
		send(world, packet, range);
	}
}
