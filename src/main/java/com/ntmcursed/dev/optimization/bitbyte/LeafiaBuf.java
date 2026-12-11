package com.ntmcursed.dev.optimization.bitbyte;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.technical.BitByteBuf;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.llib.technical.FifthString.ControlType;
import com.ntmcursed.llib.technical.LeafiaBitByteUTF;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.EncoderException;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class LeafiaBuf extends BitByteBuf {
	public static class Config {
		public enum PacketStringEncoding { UTF, MODIFIED, FIFTH }
		public static PacketStringEncoding stringMode = PacketStringEncoding.FIFTH;
		public static boolean singleBitBooleans = true;
	}

	final ByteBuf buffer;
	public int writerIndex = 0;
	public int readerIndex = 0;
	public int writerIndexMarker = 0;
	public int readerIndexMarker = 0;

	public LeafiaBuf(ByteBuf buffer) {
		super();
		this.buffer = buffer;
	}

	public void insert(int value, int length) {
		writerIndex = this.insertBits(writerIndex, value, length);
	}

	public int extract(int length) {
		int value = this.extractBits(readerIndex, readerIndex + length - 1);
		readerIndex += length;
		return value;
	}

	public String extractToString(int length) {
		String str = Long.toBinaryString(extract(length) & 0xFFFFFFFFL);
		while (str.length() < length)
			str = "0" + str;
		return str;
	}

	byte[] shift(int startBit) {
		int newLength = payloadLength() - Math.floorDiv(startBit, 8);
		if (newLength < 0)
			return new byte[0];
		byte[] outArray = new byte[newLength];
		int bitOffset = Math.floorMod(startBit, 8);
		System.arraycopy(bytes, payloadOffset(), outArray, 0, newLength);
		for (int i = outArray.length - 1; i >= 0; i--) {
			int next = (i == 0) ? 0 : outArray[i - 1] & 0xFF;
			outArray[i] = (byte) ((outArray[i] & 0xFF) >> bitOffset | ((next & ((1 << (bitOffset + 1)) - 1)) << (8 - bitOffset)));
		}
		return outArray;
	}

	ByteBuf substitute(int startBit) {
		byte[] subBytes = shift(startBit);
		for (int i = 0, j = subBytes.length - 1; i < j; i++, j--) {
			byte swap = subBytes[i];
			subBytes[i] = subBytes[j];
			subBytes[j] = swap;
		}
		return Unpooled.wrappedBuffer(subBytes);
	}

	public LeafiaBuf writePayloadTo(ByteBuf dst) {
		dst.writeBytes(bytes, payloadOffset(), payloadLength());
		return this;
	}

	public LeafiaBuf resetReaderIndex() {
		readerIndex = readerIndexMarker;
		return this;
	}

	public LeafiaBuf resetWriterIndex() {
		writerIndex = writerIndexMarker;
		return this;
	}

	public LeafiaBuf markReaderIndex() {
		readerIndexMarker = readerIndex;
		return this;
	}

	public LeafiaBuf markWriterIndex() {
		writerIndexMarker = writerIndex;
		return this;
	}

	public int readableBits() {
		return writerIndex - readerIndex;
	}

	public boolean isReadable() {
		return readableBits() > 0;
	}

	public boolean isReadable(int size) {
		return readableBits() >= size;
	}

	public boolean readBoolean() {
		return extract(Config.singleBitBooleans ? 1 : 8) >= 1;
	}

	public byte readByte() {
		return (byte) extract(8);
	}

	public short readUnsignedByte() {
		return (short) (extract(8) & 0xFF);
	}

	public short readShort() {
		return (short) extract(16);
	}

	public int readUnsignedShort() {
		return extract(16) & 0xFFFF;
	}

	public int readMedium() {
		return extract(24);
	}

	public int readUnsignedMedium() {
		return extract(24) & 0xFFFFFF;
	}

	public int readInt() {
		return extract(32);
	}

	public BlockPos readPos() {
		return new BlockPos(readInt(), readInt(), readInt());
	}

	public BlockPos readVec3i() {
		return new BlockPos(readInt(), readInt(), readInt());
	}

	public Vec3 readVec3d() {
		return Vec3.createVectorHelper(readDouble(), readDouble(), readDouble());
	}

	public long readUnsignedInt() {
		return (long) extract(32) & 0xFFFFFFFFL;
	}

	public long readLong() {
		return (long) extract(32) & 0xFFFFFFFFL | ((long) extract(32) << 32L);
	}

	public char readChar() {
		return (char) extract(16);
	}

	public float readFloat() {
		return Float.intBitsToFloat(readInt());
	}

	public double readDouble() {
		return Double.longBitsToDouble(readLong());
	}

	public LeafiaBuf readBytes(byte[] dst, int dstIndex, int length) {
		if ((readerIndex & 7) == 0 && (readerIndex >> 3) + length <= payloadLength()) {
			extractAlignedBytes(readerIndex, dst, dstIndex, length);
			readerIndex += length << 3;
		} else {
			for (int i = 0; i < length; i++)
				dst[dstIndex + i] = readByte();
		}
		return this;
	}

	public LeafiaBuf readBytes(byte[] dst) {
		readBytes(dst, 0, dst.length);
		return this;
	}

	public int forecast(int maxBits) {
		return this.extractBits(readerIndex, readerIndex + Math.min(maxBits, readableBits()) - 1);
	}

	public LeafiaBuf skipBytes(int length) {
		return skipBits(length * 8);
	}

	public LeafiaBuf skipBits(int length) {
		readerIndex += length;
		return this;
	}

	public LeafiaBuf writeBoolean(boolean value) {
		insert(value ? 1 : 0, Config.singleBitBooleans ? 1 : 8);
		return this;
	}

	public LeafiaBuf writeByte(int value) {
		insert(value & 0xFF, 8);
		return this;
	}

	public LeafiaBuf writeShort(int value) {
		insert(value & 0xFFFF, 16);
		return this;
	}

	public LeafiaBuf writeMedium(int value) {
		insert(value & 0xFFFFFF, 24);
		return this;
	}

	public LeafiaBuf writeInt(int value) {
		insert(value, 32);
		return this;
	}

	public LeafiaBuf writePos(BlockPos pos) {
		writeInt(pos.getX());
		writeInt(pos.getY());
		writeInt(pos.getZ());
		return this;
	}

	public LeafiaBuf writeVec3i(BlockPos vec) {
		writeInt(vec.getX());
		writeInt(vec.getY());
		writeInt(vec.getZ());
		return this;
	}

	public LeafiaBuf writeVec3d(Vec3 vec) {
		writeDouble(vec.xCoord);
		writeDouble(vec.yCoord);
		writeDouble(vec.zCoord);
		return this;
	}

	public LeafiaBuf writeLong(long value) {
		insert((int) value, 32);
		insert((int) (value >>> 32), 32);
		return this;
	}

	public LeafiaBuf writeChar(int value) {
		insert(value & 0xFFFF, 16);
		return this;
	}

	public LeafiaBuf writeFloat(float value) {
		writeInt(Float.floatToIntBits(value));
		return this;
	}

	public LeafiaBuf writeDouble(double value) {
		writeLong(Double.doubleToLongBits(value));
		return this;
	}

	public LeafiaBuf writeBytes(ByteBuf src) {
		int length = src.readableBytes();
		if ((writerIndex & 7) == 0) {
			allocateBits(writerIndex + (length << 3));
			int base = payloadBase() - (writerIndex >> 3);
			for (int i = 0; i < length; i++)
				bytes[base - i] = src.readByte();
			writerIndex += length << 3;
		} else {
			while (src.isReadable())
				writeByte(src.readByte());
		}
		return this;
	}

	public LeafiaBuf writeBytes(byte[] src) {
		return writeBytes(src, 0, src.length);
	}

	public LeafiaBuf writeBytes(byte[] src, int srcIndex, int length) {
		if ((writerIndex & 7) == 0) {
			insertAlignedBytes(writerIndex, src, srcIndex, length);
			writerIndex += length << 3;
		} else {
			for (int i = 0; i < length; i++)
				writeByte(src[srcIndex + i]);
		}
		return this;
	}

	public LeafiaBuf writeZero(int length) {
		return writeZeroBits(length * 8);
	}

	public LeafiaBuf writeZeroBits(int length) {
		insert(0, length);
		return this;
	}

	public String toString(Charset charset) {
		return buffer.toString(charset);
	}

	public String toString(int index, int length, Charset charset) {
		return buffer.toString(index, length, charset);
	}

	@Override
	public String toString() {
		return substitute(readerIndex).toString();
	}

	@Nullable
	public NBTTagCompound readNBT() {
		byte b0 = this.readByte();
		if (b0 == 0) {
			return null;
		} else {
			readerIndex -= 8;
			try {
				return CompressedStreamTools.func_152456_a(new LeafiaBufInputStream(this), new NBTSizeTracker(2097152L));
			} catch (IOException ioexception) {
				throw new EncoderException(ioexception);
			} catch (NullPointerException e) {
				System.err.println("[ntmcursed] LeafiaBuf.readNBT failed with NullPointerException:");
				e.printStackTrace();
			}
		}
		return null;
	}

	@Nullable
	public ItemStack readItemStack() {
		int id = this.readShort();
		if (id < 0) {
			return null;
		}
		int count = this.readByte();
		int meta = this.readShort();
		Item item = Item.getItemById(id);
		if (item == null) {
			this.readNBT();
			return null;
		}
		ItemStack itemstack = new ItemStack(item, count, meta);
		itemstack.setTagCompound(this.readNBT());
		return itemstack;
	}

	public String readUTF8String() {
		int length = 0;
		int read = 0;
		byte b;
		do {
			b = readByte();
			length |= (b & 127) << (read++ * 7);
			if (read > 2)
				throw new LeafiaDevFlaw("VarInt too big");
		} while ((b & 128) == 128);
		byte[] utf8 = new byte[length];
		readBytes(utf8);
		return new String(utf8, StandardCharsets.UTF_8);
	}

	public LeafiaBuf writeUTF8String(String string) {
		byte[] utf8 = string.getBytes(StandardCharsets.UTF_8);
		if (utf8.length > 16383)
			throw new LeafiaDevFlaw("The string is too long for this encoding.");
		int remaining = utf8.length;
		while ((remaining & -128) != 0) {
			writeByte(remaining & 127 | 128);
			remaining >>>= 7;
		}
		writeByte(remaining);
		writeBytes(utf8);
		return this;
	}

	public LeafiaBuf writeNBT(@Nullable NBTTagCompound nbt) {
		if (nbt == null) {
			this.writeByte(0);
		} else {
			try {
				CompressedStreamTools.write(nbt, new LeafiaBufOutputStream(this));
			} catch (IOException ioexception) {
				throw new EncoderException(ioexception);
			}
		}
		return this;
	}

	public LeafiaBuf writeItemStack(@Nullable ItemStack stack) {
		if (stack == null || stack.getItem() == null) {
			this.writeShort(-1);
		} else {
			this.writeShort(Item.getIdFromItem(stack.getItem()));
			this.writeByte(stack.stackSize);
			this.writeShort(stack.getItemDamage());
			NBTTagCompound nbttagcompound = null;
			if (stack.getItem().isDamageable() || stack.getItem().getShareTag()) {
				nbttagcompound = stack.getTagCompound();
			}
			this.writeNBT(nbttagcompound);
		}
		return this;
	}

	public FifthString readFifthString() {
		FifthString fifth = new FifthString();
		for (int code; readableBits() >= 5 && (code = extract(5)) * 0 == 0;) {
			fifth.append(code);
			if (code == ControlType.END.code)
				break;
			else if (code == ControlType.SPECIAL.code)
				fifth.append(LeafiaBitByteUTF.readUTFLeafia(this));
		}
		return fifth;
	}

	public LeafiaBuf writeFifthString(FifthString string) {
		int utfIndex = 0;
		for (int i = 0; i < string.codeCount; i++) {
			int code = string.codes[i];
			insert(code, 5);
			if (code == ControlType.END.code)
				break;
			else if (code == ControlType.SPECIAL.code) {
				LeafiaBitByteUTF.writeUTFLeafia(this, string.utfs[utfIndex]);
				utfIndex++;
			}
		}
		return this;
	}
}
