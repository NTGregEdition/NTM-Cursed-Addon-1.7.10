package com.ntmcursed.dev.custompacket;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.passive.LeafiaPassiveServer;
import com.ntmcursed.passive.Wind.WindSyncPacket;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class LeafiaCustomPacket extends RecordablePacket {
	public enum CustomPacketType {
		NONE,
		WIND_SYNC(new WindSyncPacket()),
		SYNC_VELOCITY(new SyncVelocityPacket()),
		CCP_LARGE_SWITCH(new com.ntmcursed.controlpanel.instruments.types.starbound.LargeSwitch.CCPLargeSwitchSyncPacket()),
		CCP_TEXT_INDICATOR(new com.ntmcursed.controlpanel.instruments.types.textindicator.TextIndicator.CCPTextIndicatorSyncPacket()),
		CCP_METER_VERTICAL(new com.ntmcursed.controlpanel.instruments.types.meters.vertical.MeterVertical.CCPMeterVerticalSyncPacket()),
		CCP_GRAPH(new com.ntmcursed.controlpanel.instruments.types.graph.Graph.CCPGraphSyncPacket()),
		CCP_LEVER(new com.ntmcursed.controlpanel.instruments.types.lever.LeverBase.CCPLeverSyncPacket()),
		TRACKER(new com.ntmcursed.dev.LeafiaDebug.Tracker.LeafiaTrackerPacket()),
		VISUALIZER(new com.ntmcursed.dev.LeafiaDebug.Tracker.VisualizerPacket()),
		ENTITY_SOUND(new com.ntmcursed.passive.EntityAttachedSounds.AttachedSoundPacket()),
		CONTROL_UPGRADE(new com.ntmcursed.contents.control.upgrades.AddonUpgradeItem.ControlUpgradeFreqPacket()),
		REQUEST_POINT(new com.ntmcursed.interfaces.wave4.IMixinItemLaserDetonator.RequestLaserPointPacket());

		final LeafiaCustomPacketEncoder encoder;

		CustomPacketType() { this.encoder = null; }
		CustomPacketType(LeafiaCustomPacketEncoder encoder) { this.encoder = encoder; }
	}

	public static class SyncVelocityPacket implements LeafiaCustomPacketEncoder {
		public Vec3 velocity;

		public SyncVelocityPacket() {}

		public SyncVelocityPacket(Vec3 velocity) {
			this.velocity = velocity;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			buf.writeVec3d(velocity);
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final Vec3 v = buf.readVec3d();
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					CursedAddon.proxy.setClientPlayerVelocity(v.xCoord, v.yCoord, v.zCoord);
				}
			};
		}
	}

	CustomPacketType packetType = CustomPacketType.NONE;
	LeafiaCustomPacketEncoder encoder = null;
	Consumer<MessageContext> callback = null;

	public static LeafiaCustomPacket __start(LeafiaCustomPacketEncoder encoder) {
		for (CustomPacketType type : CustomPacketType.values()) {
			if (type.encoder != null && type.encoder.getClass().isInstance(encoder)) {
				LeafiaCustomPacket packet = new LeafiaCustomPacket();
				packet.encoder = encoder;
				packet.packetType = type;
				return packet;
			}
		}
		throw new LeafiaDevFlaw("Encoder " + encoder.getClass().getSimpleName() + " isn't registered to enum CustomPacketType");
	}

	public void __sendToAll() {
		CursedNet.wrapper.sendToAll(this);
	}

	public void __sendToAllAround(int dim, BlockPos pos, double range) {
		CursedNet.wrapper.sendToAllAround(this, new TargetPoint(dim, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, range));
	}

	public void __sendToAllAround(int dim, Vec3 pos, double range) {
		CursedNet.wrapper.sendToAllAround(this, new TargetPoint(dim, pos.xCoord, pos.yCoord, pos.zCoord, range));
	}

	public void __sendToAllInDimension(int dimension) {
		CursedNet.wrapper.sendToDimension(this, dimension);
	}

	public void __sendToServer() {
		CursedNet.wrapper.sendToServer(this);
	}

	public void __sendToClient(EntityPlayer player) {
		_sendToClient(this, player);
	}

	public static void _sendToClient(IMessage message, EntityPlayer player) {
		if (player instanceof EntityPlayerMP)
			CursedNet.wrapper.sendTo(message, (EntityPlayerMP) player);
		else
			CursedNet.wrapper.sendToAll(message);
	}

	@Override
	public void fromBits(LeafiaBuf buf) {
		final short protocol = buf.readShort();
		if ((protocol & 0xFF) != CustomPacketType.values().length) {
			packetType = CustomPacketType.NONE;
			callback = new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					IChatComponent reason = new ChatComponentText("########").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
						.appendSibling(new ChatComponentText(" NTM:LCE FATAL ERROR ").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.WHITE)))
						.appendSibling(new ChatComponentText("########\nInvalid protocol on LeafiaCustomPacket").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)))
						.appendSibling(new ChatComponentText("\nThe server supports " + (protocol & 0xFF) + " custom packet variations. Your client supports " + CustomPacketType.values().length).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.WHITE)));
					if (ctx.side.isClient())
						CursedAddon.proxy.disconnectClient(reason);
					else if (ctx.side.isServer())
						ctx.getServerHandler().kickPlayerFromServer(reason.getUnformattedText());
				}
			};
			return;
		}
		int idx = protocol >> 8;
		if (idx < 0 || idx >= CustomPacketType.values().length) {
			packetType = CustomPacketType.NONE;
			return;
		}
		packetType = CustomPacketType.values()[idx];
		if (packetType.encoder != null)
			callback = packetType.encoder.decode(buf);
	}

	@Override
	public void toBits(LeafiaBuf buf) {
		buf.writeShort(packetType.ordinal() << 8 | CustomPacketType.values().length);
		if (encoder != null)
			encoder.encode(buf);
	}

	public static class Handler implements IMessageHandler<LeafiaCustomPacket, IMessage> {
		@Override
		public IMessage onMessage(final LeafiaCustomPacket message, final MessageContext ctx) {
			if (message.callback != null) {
				Runnable task = new Runnable() {
					@Override
					public void run() {
						message.callback.accept(ctx);
					}
				};
				if (ctx.side.isClient())
					CursedAddon.proxy.queueClientTask(task);
				else
					LeafiaPassiveServer.queueFunction(task);
			}
			return null;
		}
	}
}
