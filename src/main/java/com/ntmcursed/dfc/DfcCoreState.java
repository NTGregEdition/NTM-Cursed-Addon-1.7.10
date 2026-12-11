package com.ntmcursed.dfc;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;

/** All mutable DFC core state added on top of NTM's TileEntityCore. Server authoritative, mirrored to clients. */
public final class DfcCoreState {

	public static final double FAILSAFE_LEVEL = 250000000.0D;
	public static final double MAX_ENERGY = 10000.0D;
	/** Temperature from which the plasma burns and the core item can no longer be removed. */
	public static final double IGNITION_TEMPERATURE = 100.0D;
	public static final int DETONATION_TICKS = 20 * 30;
	public static final double COUNTDOWN_SECONDS = 120.0D;
	public static final double FINAL_PHASE_SECONDS = 15.0D;

	public double temperature;
	public double stabilization;
	/** 1 = 1 MSPK. */
	public double containedEnergy;
	public double expellingEnergy;
	public double potentialGain;
	public double gainedEnergy;
	/** 0..1, how far the jammed meltdown countdown has progressed. */
	public double collapsing;
	public double incomingSpk;
	public double expellingSpk;
	public double energyMod = 1.0D;
	public int meltingPoint = 2250;
	public int colorCatalyst = 0xFFFFFF;
	public boolean hasCore;
	public boolean wasActive;
	public boolean finalPhase;
	public boolean wasBoosted;
	public boolean destroyed;
	public int stabilizers;
	public int lastStabilizers;
	public final double[] expelTicks = new double[20];

	public boolean hasJammer;
	public int jammerX;
	public int jammerY;
	public int jammerZ;
	public double explosionIn = -1.0D;
	public long explosionClock;
	public int overloadTimer;
	public int shockCooldown;
	public int particleTicks;
	public int ticks;

	public boolean detonation;
	public int detonationTimer;
	public int lastPulserCount;
	/** absorbers.size() as of the last server tick; the list itself only exists on the server. */
	public int absorberCount;

	/** Index into CoreStats core table, -1 when no core item is inserted. */
	public int coreType = -1;

	/** Rebuilt every tick by the aimed components. */
	public final List<TileEntity> absorbers = new ArrayList<TileEntity>();
	public final List<TileEntity> pulsers = new ArrayList<TileEntity>();
	public PosBuffer components = new PosBuffer();
	public PosBuffer prevComponents = new PosBuffer();

	/** Client-only data owned by com.ntmcursed.client.fx.CoreClientLogic; null on the server. */
	public Object client;

	public void swapComponents() {
		PosBuffer swap = prevComponents;
		prevComponents = components;
		components = swap;
		components.clear();
	}

	public static final class PosBuffer {

		private static final int MAX = 32;

		public final int[] data = new int[MAX * 3];
		public int count;

		public void clear() {
			count = 0;
		}

		public void add(int x, int y, int z) {
			if(count >= MAX) return;
			int i = count * 3;
			data[i] = x;
			data[i + 1] = y;
			data[i + 2] = z;
			count++;
		}

		public int x(int index) { return data[index * 3]; }
		public int y(int index) { return data[index * 3 + 1]; }
		public int z(int index) { return data[index * 3 + 2]; }
	}
}
