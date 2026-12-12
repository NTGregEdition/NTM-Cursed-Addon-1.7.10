package com.ntmcursed.contents.gear;

import com.hbm.util.Tuple.Pair;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Interface and client/server lock-on tracking utilities for weapons with target lock-on.
 */
public interface ILockonWeapon {
	boolean canLockon(ItemStack stack);

	double maxInclination(ItemStack stack);

	default boolean freezeTick(ItemStack stack) {
		return false;
	}

	static Entity getLoadedLockon(EntityPlayer player) {
		if (player == null) {
			return null;
		}
		Pair<Entity, Long> pair = GetLockonResponsePacket.lockons.get(player.getUniqueID());
		if (pair != null) {
			Entity target = pair.getKey();
			if (target != null && !target.isDead && target.worldObj == player.worldObj) {
				return target;
			}
			GetLockonResponsePacket.lockons.remove(player.getUniqueID());
		}
		return null;
	}

	/**
	 * Server -> Client packet requesting the player's current lock-on target UUID.
	 */
	class GetLockonRequestPacket extends RecordablePacket {
		/**
		 * Client-only callback populated by {@link com.ntmcursed.init.Wave4CombatClient}.
		 */
		public static Runnable clientRequestHandler;

		public GetLockonRequestPacket() {
		}

		@Override
		public void fromBits(LeafiaBuf buf) {
		}

		@Override
		public void toBits(LeafiaBuf buf) {
		}

		public static class Handler implements IMessageHandler<GetLockonRequestPacket, IMessage> {
			@Override
			public IMessage onMessage(GetLockonRequestPacket message, MessageContext ctx) {
				if (ctx.side.isClient() && clientRequestHandler != null) {
					CursedAddon.proxy.queueClientTask(clientRequestHandler);
				}
				return null;
			}
		}
	}

	/**
	 * Client -> Server packet reporting the locked target UUID (or absence of lock).
	 */
	class GetLockonResponsePacket extends RecordablePacket {
		public static final Map<UUID, Pair<Entity, Long>> lockons = new HashMap<UUID, Pair<Entity, Long>>();
		private boolean hasTarget;
		private long msb;
		private long lsb;

		public GetLockonResponsePacket() {
		}

		public GetLockonResponsePacket(Entity target) {
			if (target != null) {
				UUID uuid = target.getUniqueID();
				this.hasTarget = true;
				this.msb = uuid.getMostSignificantBits();
				this.lsb = uuid.getLeastSignificantBits();
			} else {
				this.hasTarget = false;
			}
		}

		@Override
		public void fromBits(LeafiaBuf buf) {
			this.hasTarget = buf.readBoolean();
			if (this.hasTarget) {
				this.msb = buf.readLong();
				this.lsb = buf.readLong();
			}
		}

		@Override
		public void toBits(LeafiaBuf buf) {
			buf.writeBoolean(this.hasTarget);
			if (this.hasTarget) {
				buf.writeLong(this.msb);
				buf.writeLong(this.lsb);
			}
		}

		public static class Handler implements IMessageHandler<GetLockonResponsePacket, IMessage> {
			@Override
			public IMessage onMessage(final GetLockonResponsePacket message, final MessageContext ctx) {
				if (ctx.side.isServer()) {
					final EntityPlayerMP plr = ctx.getServerHandler().playerEntity;
					LeafiaPassiveServer.queueFunction(new Runnable() {
						@SuppressWarnings("unchecked")
						@Override
						public void run() {
							if (plr == null || plr.worldObj == null) {
								return;
							}
							if (message.hasTarget) {
								UUID uuid = new UUID(message.msb, message.lsb);
								List<Object> entities = plr.worldObj.loadedEntityList;
								for (int i = 0; i < entities.size(); i++) {
									Object obj = entities.get(i);
									if (obj instanceof Entity) {
										Entity entity = (Entity) obj;
										if (entity.getUniqueID().equals(uuid)) {
											lockons.put(plr.getUniqueID(), new Pair<Entity, Long>(entity, System.currentTimeMillis()));
											return;
										}
									}
								}
							}
							lockons.remove(plr.getUniqueID());
						}
					});
				}
				return null;
			}
		}
	}
}
