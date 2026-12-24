package com.ntmcursed.passive;

import com.hbm.util.Tuple.Pair;
import com.ntmcursed.contents.gear.ILockonWeapon.GetLockonResponsePacket;
import com.ntmcursed.contents.gear.combat.shields.AddonShieldItem;
import com.ntmcursed.contents.machines.reactors.pwr.PWRDiagnosis;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.WorldGlobalSyncPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class LeafiaPassiveServer {
	static final ConcurrentLinkedQueue<Runnable> queue = new ConcurrentLinkedQueue<Runnable>();
	public static final Set<Node> tickedNodes = new HashSet<Node>();
	private static final Map<Integer, Float> LAST_SYNCED_SEISMIC = new ConcurrentHashMap<Integer, Float>();

	public static void onTick() {
		PWRDiagnosis.preventScan.clear();
		PWRMeshedWreck.rmCache.clear();
		LeafiaServerListener.Unsorted.digammaRainCounter = (LeafiaServerListener.Unsorted.digammaRainCounter + 1) % 70;
		LeafiaServerListener.Unsorted.expireNotifyListeners();
		LeafiaServerListener.SharpEdges.pruneDeadCache();
	}

	public static void onTickWorld(World world) {
		LeafiaDebug.Tracker.postTick(world);
	}

	public static void priorTick() {
		if (!GetLockonResponsePacket.lockons.isEmpty()) {
			long now = System.currentTimeMillis();
			List<UUID> ids = new ArrayList<UUID>(GetLockonResponsePacket.lockons.keySet());
			for (int i = 0; i < ids.size(); i++) {
				UUID id = ids.get(i);
				Pair<Entity, Long> pair = GetLockonResponsePacket.lockons.get(id);
				if (pair == null || pair.getValue() == null || now > pair.getValue().longValue() + 60_000L) {
					GetLockonResponsePacket.lockons.remove(id);
				}
			}
		}
		tickedNodes.clear();
		Wind.update();
		// Drain currently queued callbacks before running so callbacks queued during execution defer to the next tick.
		List<Runnable> running = new ArrayList<Runnable>();
		Runnable queued;
		while ((queued = queue.poll()) != null) {
			running.add(queued);
		}
		for (int i = 0; i < running.size(); i++) {
			Runnable callback = running.get(i);
			if (callback != null) {
				callback.run();
			}
		}
	}

	public static void priorTickWorld(World world) {
		if (world == null || world.isRemote) {
			return;
		}
		Wind.updateWorld(world);
		LeafiaDebug.Tracker.preTick(world);

		for (int i = 0; i < world.playerEntities.size(); i++) {
			Object obj = world.playerEntities.get(i);
			if (obj instanceof EntityPlayer) {
				AddonShieldItem.tickChargeDash(world, (EntityPlayer) obj);
			}
		}

		int dim = world.provider.dimensionId;
		float seismic = LeafiaServerListener.Tom.getSeismic(world);
		Float prev = LAST_SYNCED_SEISMIC.get(Integer.valueOf(dim));
		boolean wasActive = prev != null && prev.floatValue() > 0.0F;
		if (seismic > 0.0F || wasActive) {
			LAST_SYNCED_SEISMIC.put(Integer.valueOf(dim), Float.valueOf(seismic));
			if (CursedNet.wrapper != null) {
				CursedNet.wrapper.sendToDimension(new WorldGlobalSyncPacket(seismic), dim);
			}
		}
	}

	/** Immediately broadcasts the world's global seismic state to all clients in its dimension. */
	public static void syncWorldGlobalNow(World world) {
		if (world == null || world.isRemote) {
			return;
		}
		int dim = world.provider.dimensionId;
		float seismic = LeafiaServerListener.Tom.getSeismic(world);
		LAST_SYNCED_SEISMIC.put(Integer.valueOf(dim), Float.valueOf(seismic));
		if (CursedNet.wrapper != null) {
			CursedNet.wrapper.sendToDimension(new WorldGlobalSyncPacket(seismic), dim);
		}
	}

	/** Sends the player's current dimension seismic state to that player when active (or when forced to reset to 0). */
	public static void syncWorldGlobalToPlayer(EntityPlayerMP player, boolean sendIfZero) {
		if (player == null || player.worldObj == null || player.worldObj.isRemote || CursedNet.wrapper == null) {
			return;
		}
		float seismic = LeafiaServerListener.Tom.getSeismic(player.worldObj);
		if (seismic > 0.0F || sendIfZero) {
			CursedNet.wrapper.sendTo(new WorldGlobalSyncPacket(seismic), player);
		}
	}

	public static boolean wasDimensionSeismicActive(int dim) {
		Float prev = LAST_SYNCED_SEISMIC.get(Integer.valueOf(dim));
		return prev != null && prev.floatValue() > 0.0F;
	}

	public static void clearDimensionSyncState(int dim) {
		LAST_SYNCED_SEISMIC.remove(Integer.valueOf(dim));
	}

	public static void queueFunction(Runnable callback) {
		if (callback != null)
			queue.add(callback);
	}
}
