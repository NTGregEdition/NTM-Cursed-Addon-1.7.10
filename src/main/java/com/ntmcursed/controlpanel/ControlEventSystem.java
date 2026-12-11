package com.ntmcursed.controlpanel;

import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class ControlEventSystem {

	public static final ControlEventSystem INSTANCE = new ControlEventSystem();

	private static final Map<World, ControlEventSystem> systems = new IdentityHashMap<World, ControlEventSystem>();

	private final Set<IControllable> allControllables = new HashSet<IControllable>();
	private final Set<IControllable> tickables = new HashSet<IControllable>();
	private final Map<String, Map<BlockPos, IControllable>> controllablesByEventName = new HashMap<String, Map<BlockPos, IControllable>>();
	private final Map<BlockPos, Set<IControllable>> positionSubscriptions = new HashMap<BlockPos, Set<IControllable>>();
	private final Set<TileEntity> wasValid = new HashSet<TileEntity>();

	public void addControllable(IControllable c) {
		if (c == null || allControllables.contains(c)) {
			return;
		}
		BlockPos controlPos = c.getControlPos();
		for (String s : c.getInEvents()) {
			if ("tick".equals(s)) {
				tickables.add(c);
				continue;
			}
			Map<BlockPos, IControllable> map = controllablesByEventName.get(s);
			if (map == null) {
				map = new HashMap<BlockPos, IControllable>();
				controllablesByEventName.put(s, map);
			}
			map.put(controlPos, c);
		}
		allControllables.add(c);
	}

	public void removeControllable(IControllable c) {
		if (c == null) {
			return;
		}
		BlockPos controlPos = c.getControlPos();
		for (String s : c.getInEvents()) {
			if ("tick".equals(s)) {
				tickables.remove(c);
				continue;
			}
			Map<BlockPos, IControllable> map = controllablesByEventName.get(s);
			if (map != null) {
				map.remove(controlPos);
				if (map.isEmpty()) {
					controllablesByEventName.remove(s);
				}
			}
		}
		// Keep subscribers for this target position so they survive ordinary unload/reload cycles.
		// Only remove the unloaded controllable from lists where it was itself the subscriber.
		Iterator<Map.Entry<BlockPos, Set<IControllable>>> it = positionSubscriptions.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, Set<IControllable>> entry = it.next();
			Set<IControllable> subscribers = entry.getValue();
			subscribers.remove(c);
			if (subscribers.isEmpty()) {
				it.remove();
			}
		}
		if (c instanceof TileEntity) {
			wasValid.remove(c);
		}
		allControllables.remove(c);
	}

	public boolean isValid(IControllable c) {
		return allControllables.contains(c);
	}

	public void subscribeTo(IControllable subscriber, IControllable target) {
		subscribeTo(subscriber, target.getControlPos());
	}

	public void subscribeTo(IControllable subscriber, BlockPos target) {
		Set<IControllable> subscribers = positionSubscriptions.get(target);
		if (subscribers == null) {
			subscribers = new HashSet<IControllable>();
			positionSubscriptions.put(target, subscribers);
		}
		subscribers.add(subscriber);
	}

	public void unsubscribeFrom(IControllable subscriber, IControllable target) {
		unsubscribeFrom(subscriber, target.getControlPos());
	}

	public void unsubscribeFrom(IControllable subscriber, BlockPos target) {
		Set<IControllable> subscribers = positionSubscriptions.get(target);
		if (subscribers != null) {
			subscribers.remove(subscriber);
			if (subscribers.isEmpty()) {
				positionSubscriptions.remove(target);
			}
		}
	}

	public void broadcastEvent(BlockPos from, ControlEvent evt, BlockPos pos) {
		Map<BlockPos, IControllable> map = controllablesByEventName.get(evt.name);
		if (map == null) {
			return;
		}
		IControllable c = map.get(pos);
		if (c != null) {
			if (c instanceof TileEntity && ((TileEntity) c).isInvalid()) {
				removeControllable(c);
				return;
			}
			c.receiveEvent(from, evt);
		}
	}

	public void broadcastEvent(BlockPos from, ControlEvent evt, Collection<BlockPos> positions) {
		Map<BlockPos, IControllable> map = controllablesByEventName.get(evt.name);
		if (map == null) {
			return;
		}
		if (positions == null) {
			for (IControllable c : new HashSet<IControllable>(map.values())) {
				if (c instanceof TileEntity && ((TileEntity) c).isInvalid()) {
					removeControllable(c);
					continue;
				}
				c.receiveEvent(from, evt);
			}
		} else {
			for (BlockPos pos : positions) {
				IControllable c = map.get(pos);
				if (c != null) {
					if (c instanceof TileEntity && ((TileEntity) c).isInvalid()) {
						removeControllable(c);
						continue;
					}
					c.receiveEvent(from, evt);
				}
			}
		}
	}

	public void broadcastEvent(BlockPos from, ControlEvent c) {
		broadcastEvent(from, c, (Collection<BlockPos>) null);
	}

	public void broadcastToSubscribed(IControllable ctrl, ControlEvent evt) {
		Set<IControllable> subscribed = positionSubscriptions.get(ctrl.getControlPos());
		if (subscribed == null) {
			return;
		}
		for (IControllable sub : new HashSet<IControllable>(subscribed)) {
			sub.receiveEvent(ctrl.getControlPos(), evt);
		}
	}

	public static ControlEventSystem get(World w) {
		ControlEventSystem system = systems.get(w);
		if (system == null) {
			system = new ControlEventSystem();
			systems.put(w, system);
		}
		return system;
	}

	@SubscribeEvent
	public void tick(WorldTickEvent evt) {
		if (evt.phase != Phase.START || evt.world.isRemote) {
			return;
		}
		ControlEventSystem s = systems.get(evt.world);
		if (s != null) {
			long time = evt.world.getTotalWorldTime();
			Set<IControllable> controllables = new HashSet<IControllable>(s.tickables);
			for (IControllable c : controllables) {
				if (c instanceof TileEntity) {
					TileEntity te = (TileEntity) c;
					World tw = te.getWorldObj();
					if (tw == null || !tw.blockExists(te.xCoord, te.yCoord, te.zCoord)) {
						if (s.wasValid.contains(te)) {
							s.tickables.remove(c);
							s.wasValid.remove(te);
						}
						continue;
					} else {
						s.wasValid.add(te);
					}
				}
				c.receiveEvent(c.getControlPos(), ControlEvent.newEvent("tick").setVar("time", time));
			}
		}
	}

	@SubscribeEvent
	public void worldUnload(WorldEvent.Unload evt) {
		systems.remove(evt.world);
	}
}
