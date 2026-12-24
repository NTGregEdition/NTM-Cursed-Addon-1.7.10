package com.ntmcursed.net;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.database.ImpactSeismic;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.World;

/**
 * Server-to-client synchronization packet for global world state (Tom impact seismic intensity).
 */
public class WorldGlobalSyncPacket implements IMessage {

	public static final int PACKET_ID = 50;

	public float seismic;

	public WorldGlobalSyncPacket() {
	}

	public WorldGlobalSyncPacket(float seismic) {
		this.seismic = seismic;
	}

	public WorldGlobalSyncPacket(World world) {
		this.seismic = LeafiaServerListener.Tom.getSeismic(world);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeFloat(this.seismic);
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.seismic = buf.readFloat();
	}

	public static class Handler implements IMessageHandler<WorldGlobalSyncPacket, IMessage> {

		@Override
		public IMessage onMessage(WorldGlobalSyncPacket message, MessageContext ctx) {
			if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) {
				return null;
			}
			final float value = message.seismic;
			CursedAddon.proxy.queueClientTask(new Runnable() {
				@Override
				public void run() {
					ImpactSeismic.seismic = value;
				}
			});
			return null;
		}
	}
}
