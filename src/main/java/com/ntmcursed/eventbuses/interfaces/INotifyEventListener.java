package com.ntmcursed.eventbuses.interfaces;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Listener notified when blocks change and trigger neighbor notifications on the server.
 */
public interface INotifyEventListener {

	List<WeakReference<INotifyEventListener>> LISTENERS = new CopyOnWriteArrayList<WeakReference<INotifyEventListener>>();

	void onNeighborChange(World world, int x, int y, int z, Block neighborBlock);

	/**
	 * Idempotently subscribes this listener (safe to call every tick as in APRCoreTE).
	 */
	default void subscribeToBlockNotification() {
		if (this instanceof TileEntity && ((TileEntity) this).isInvalid()) {
			return;
		}
		synchronized (LISTENERS) {
			List<WeakReference<INotifyEventListener>> stale = null;
			boolean present = false;
			for (WeakReference<INotifyEventListener> ref : LISTENERS) {
				INotifyEventListener listener = ref.get();
				if (listener == null || (listener instanceof TileEntity && ((TileEntity) listener).isInvalid())) {
					if (stale == null) stale = new ArrayList<WeakReference<INotifyEventListener>>();
					stale.add(ref);
				} else if (listener == this) {
					present = true;
				}
			}
			if (stale != null) {
				LISTENERS.removeAll(stale);
			}
			if (!present) {
				LISTENERS.add(new WeakReference<INotifyEventListener>(this));
			}
		}
	}

	default void unsubscribeFromBlockNotification() {
		synchronized (LISTENERS) {
			List<WeakReference<INotifyEventListener>> stale = null;
			for (WeakReference<INotifyEventListener> ref : LISTENERS) {
				INotifyEventListener listener = ref.get();
				if (listener == null || listener == this || (listener instanceof TileEntity && ((TileEntity) listener).isInvalid())) {
					if (stale == null) stale = new ArrayList<WeakReference<INotifyEventListener>>();
					stale.add(ref);
				}
			}
			if (stale != null) {
				LISTENERS.removeAll(stale);
			}
		}
	}

	static void dispatchNeighborChange(World world, int x, int y, int z, Block neighborBlock) {
		if (LISTENERS.isEmpty()) return;
		List<WeakReference<INotifyEventListener>> stale = null;
		for (WeakReference<INotifyEventListener> ref : LISTENERS) {
			INotifyEventListener listener = ref.get();
			if (listener == null || (listener instanceof TileEntity && ((TileEntity) listener).isInvalid())) {
				if (stale == null) stale = new ArrayList<WeakReference<INotifyEventListener>>();
				stale.add(ref);
			} else {
				listener.onNeighborChange(world, x, y, z, neighborBlock);
			}
		}
		if (stale != null) {
			synchronized (LISTENERS) {
				LISTENERS.removeAll(stale);
			}
		}
	}
}
