package com.ntmcursed.overwrite_contents.packets;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.util.Vec3;

import java.util.function.Consumer;

/**
 * Packet sent to clients to render redstone beam particles for the laser detonator.
 */
public class LaserDetonatorPacket extends RecordablePacket {
	/**
	 * Client-only handler populated by {@link com.ntmcursed.init.Wave4CombatClient}.
	 */
	public static Consumer<LaserDetonatorPacket> clientBeamRenderer;

	public Vec3 startPoint;
	public Vec3 direction;

	public LaserDetonatorPacket() {
	}

	public LaserDetonatorPacket set(Vec3 startPoint, Vec3 direction) {
		this.startPoint = startPoint;
		this.direction = direction;
		return this;
	}

	@Override
	public void fromBits(LeafiaBuf buf) {
		this.startPoint = Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
		this.direction = Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
	}

	@Override
	public void toBits(LeafiaBuf buf) {
		Vec3 sp = this.startPoint != null ? this.startPoint : Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
		Vec3 dir = this.direction != null ? this.direction : Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
		buf.writeDouble(sp.xCoord);
		buf.writeDouble(sp.yCoord);
		buf.writeDouble(sp.zCoord);
		buf.writeDouble(dir.xCoord);
		buf.writeDouble(dir.yCoord);
		buf.writeDouble(dir.zCoord);
	}

	public static class Handler implements IMessageHandler<LaserDetonatorPacket, IMessage> {
		@Override
		public IMessage onMessage(final LaserDetonatorPacket message, MessageContext ctx) {
			if (ctx.side.isClient() && clientBeamRenderer != null) {
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						if (clientBeamRenderer != null) {
							clientBeamRenderer.accept(message);
						}
					}
				});
			}
			return null;
		}
	}
}
