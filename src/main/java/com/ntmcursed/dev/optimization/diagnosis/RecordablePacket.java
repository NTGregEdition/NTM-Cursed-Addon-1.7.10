package com.ntmcursed.dev.optimization.diagnosis;

import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

public abstract class RecordablePacket implements IMessage {
	public static double bytesUsage = 0;
	public static double previousByteUsage = 0;
	public static double bytesUsageSec = 0;
	public static double previousByteUsageSec = 0;
	public static double bytesUsageMin = 0;
	public static double previousByteUsageMin = 0;

	@Override
	public final void fromBytes(ByteBuf buf) {
		LeafiaBuf compress = new LeafiaBuf(buf);
		compress.writerIndex = buf.readInt();
		int payload = (compress.writerIndex + 7) >> 3;
		if (buf.hasArray() && payload <= buf.readableBytes()) {
			compress.wrapShared(buf.array(), buf.arrayOffset() + buf.readerIndex(), payload);
			buf.skipBytes(payload);
		} else {
			byte[] bytes = new byte[payload];
			buf.readBytes(bytes);
			compress.wrapOwned(bytes);
		}
		int cap = buf.writerIndex();
		bytesUsage += cap;
		bytesUsageSec += cap;
		bytesUsageMin += cap;
		fromBits(compress);
	}

	@Override
	public final void toBytes(ByteBuf buf) {
		LeafiaBuf compress = new LeafiaBuf(buf);
		toBits(compress);
		buf.writeInt(compress.writerIndex);
		compress.writePayloadTo(buf);
		int cap = buf.writerIndex();
		bytesUsage += cap;
		bytesUsageSec += cap;
		bytesUsageMin += cap;
	}

	protected abstract void fromBits(LeafiaBuf buf);
	protected abstract void toBits(LeafiaBuf buf);
}
