package com.ntmcursed.net;

import com.ntmcursed.CursedAddon;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client visual/audio effect request. One generic layout keeps the network surface to a single message. */
public class FxPacket implements IMessage {

	public static final byte BLAST = 0;
	public static final byte FLASH = 1;
	public static final byte NUKE = 2;
	public static final byte SHAKE = 3;
	public static final byte SHOCK = 4;
	public static final byte CORE_SOUND = 5;
	/** Answer to a pulser keypad code; i0 is 1 when the code was accepted. Sent to a single player. */
	public static final byte PULSER_AUTH = 6;
	/** Sound and particles of a DfcExplosion; a is its strength, i0 the number of affected blocks, i1 its flags. */
	public static final byte EXPLOSION = 7;
	/** Rings of smoke racing outwards along the ground, as thrown up by a meteor impact; a is the radius step per tick, b the particle scale, c the maximum radius, i0 the particle lifetime. */
	public static final byte SMOKE_SHOCKWAVE = 8;

	public byte type;
	public double x;
	public double y;
	public double z;
	public float a;
	public float b;
	public float c;
	public int i0;
	public int i1;
	public int i2;
	/** Flat xyz triples, only used by SHOCK. */
	public float[] points;
	/** Shake arguments in the original packet syntax, only used by SHAKE. */
	public String[] args;

	public FxPacket() { }

	public FxPacket(byte type, double x, double y, double z) {
		this.type = type;
		this.x = x;
		this.y = y;
		this.z = z;
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(type);
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeFloat(a);
		buf.writeFloat(b);
		buf.writeFloat(c);
		buf.writeInt(i0);
		buf.writeInt(i1);
		buf.writeInt(i2);
		int length = points == null ? 0 : points.length;
		buf.writeShort(length);
		for(int i = 0; i < length; i++) buf.writeFloat(points[i]);
		int count = args == null ? 0 : args.length;
		buf.writeByte(count);
		for(int i = 0; i < count; i++) ByteBufUtils.writeUTF8String(buf, args[i]);
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		type = buf.readByte();
		x = buf.readDouble();
		y = buf.readDouble();
		z = buf.readDouble();
		a = buf.readFloat();
		b = buf.readFloat();
		c = buf.readFloat();
		i0 = buf.readInt();
		i1 = buf.readInt();
		i2 = buf.readInt();
		int length = buf.readShort();
		points = new float[length];
		for(int i = 0; i < length; i++) points[i] = buf.readFloat();
		args = new String[buf.readByte()];
		for(int i = 0; i < args.length; i++) args[i] = ByteBufUtils.readUTF8String(buf);
	}

	public static class Handler implements IMessageHandler<FxPacket, IMessage> {

		@Override
		public IMessage onMessage(FxPacket message, MessageContext ctx) {
			CursedAddon.proxy.handleFx(message);
			return null;
		}
	}
}
