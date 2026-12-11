package com.ntmcursed.passive;

import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.math.MathLeafia;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

import java.util.concurrent.ConcurrentLinkedQueue;

@SideOnly(Side.CLIENT)
public class LeafiaPassiveLocal {
	static final ConcurrentLinkedQueue<Runnable> queue = new ConcurrentLinkedQueue<>();
	static short t0 = 0;
	static int packetRecordTimer1s = 1_000;
	static int packetRecordTimer1m = 60;

	public static void onTick(World world) {
		Runnable callback;
		while ((callback = queue.poll()) != null) {
			callback.run();
		}
	}

	public static void priorTick(World world) {
		RecordablePacket.previousByteUsage = RecordablePacket.bytesUsage;
		RecordablePacket.bytesUsage = 0;
		short t1 = MathLeafia.getTime32s();
		int dT = MathLeafia.getTimeDifference32s(t0, t1);
		t0 = t1;
		packetRecordTimer1s -= dT;
		if (packetRecordTimer1s < 0) {
			packetRecordTimer1s = Math.floorMod(packetRecordTimer1s, 1000);
			packetRecordTimer1m--;
			RecordablePacket.previousByteUsageSec = RecordablePacket.bytesUsageSec;
			RecordablePacket.bytesUsageSec = 0;
			if (packetRecordTimer1m <= 0) {
				packetRecordTimer1m = 60;
				RecordablePacket.previousByteUsageMin = RecordablePacket.bytesUsageMin;
				RecordablePacket.bytesUsageMin = 0;
			}
		}
	}

	public static void queueFunctionPost(Runnable callback) {
		if (callback != null)
			queue.add(callback);
	}
}
