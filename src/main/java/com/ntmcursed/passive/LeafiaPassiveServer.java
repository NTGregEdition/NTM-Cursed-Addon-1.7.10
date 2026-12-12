package com.ntmcursed.passive;

import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.dev.LeafiaDebug;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

public class LeafiaPassiveServer {
	static final ConcurrentLinkedQueue<Runnable> queue = new ConcurrentLinkedQueue<Runnable>();
	public static final Set<Node> tickedNodes = new HashSet<Node>();

	public static void onTick() {
	}

	public static void onTickWorld(World world) {
		LeafiaDebug.Tracker.postTick(world);
	}

	public static void priorTick() {
		tickedNodes.clear();
		Wind.update();
		Runnable callback;
		while ((callback = queue.poll()) != null) {
			callback.run();
		}
	}

	public static void priorTickWorld(World world) {
		Wind.updateWorld(world);
		LeafiaDebug.Tracker.preTick(world);
	}

	public static void queueFunction(Runnable callback) {
		if (callback != null)
			queue.add(callback);
	}
}
