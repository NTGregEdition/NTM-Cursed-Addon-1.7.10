package com.ntmcursed.llib.technical;

import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.math.range.RangeInt;

import java.util.ArrayList;
import java.util.List;

/**
 * writeUTF, readUTF algorithms for BitByteBuf / LeafiaBuf format.
 */
public class LeafiaBitByteUTF {
	public static final RangeInt ascii = new RangeInt(0x1, 0x7f);

	public static int writeUTF(LeafiaBuf buf, String string) {
		int utfLength = 0;
		int allocation = buf.writerIndex;
		buf.writeShort(0);
		for (char c : string.toCharArray()) {
			if (ascii.isInRange(c)) {
				utfLength++;
				buf.writeByte(c);
			} else if (c >= 0x800) {
				utfLength += 3;
				buf.writeMedium(
					0b1110_0000_1000_0000_1000_0000
						| (c & 0b0000_0000_0011_1111)
						| (c & 0b0000_1111_1100_0000) << 2
						| (c & 0b1111_0000_0000_0000) << 4
				);
			} else {
				utfLength += 2;
				buf.writeShort(
					0b1100_0000_1000_0000
						| (c & 0b0000_0011_1111)
						| (c & 0b1111_1100_0000) << 2
				);
			}
		}
		if (utfLength > 65535)
			throw new LeafiaDevFlaw("encoded string too long: " + utfLength + " bytes");
		int pos = buf.writerIndex;
		buf.writerIndex = allocation;
		buf.writeShort(utfLength);
		buf.writerIndex = pos;
		return utfLength * 8 + 16;
	}

	public static String readUTF(LeafiaBuf buf) {
		int utfLength = buf.readUnsignedShort();
		int writtenBytes = 0;
		List<Character> chars = new ArrayList<>();
		while (writtenBytes < utfLength) {
			int preview = buf.forecast(24);
			if ((preview >> 7 & 1) == 0) {
				writtenBytes++;
				chars.add((char) buf.readUnsignedByte());
			} else {
				if (((preview >> 14) & 1) == 0) {
					writtenBytes += 3;
					int med = buf.readUnsignedMedium();
					int med0 = med & 0b0000_0000_0000_0000_0011_1111;
					int med1 = med & 0b0000_0000_0011_1111_0000_0000;
					int med2 = med & 0b0000_1111_0000_0000_0000_0000;
					chars.add((char) (med2 >> 4 | med1 >> 2 | med0));
				} else {
					writtenBytes += 2;
					int sh = buf.readUnsignedShort();
					int sh0 = sh & 0b0000_0000_0011_1111;
					int sh1 = sh & 0b0001_1111_0000_0000;
					chars.add((char) (sh1 >> 2 | sh0));
				}
			}
		}
		char[] outArray = new char[chars.size()];
		for (int i = 0; i < outArray.length; i++)
			outArray[i] = chars.get(i);
		return new String(outArray);
	}

	public static int writeUTFLeafia(LeafiaBuf buf, String string) {
		if (string.length() > 65535)
			throw new LeafiaDevFlaw("string too long: " + string.length() + " bytes");
		int indexStart = buf.writerIndex;
		buf.writeShort(string.length());
		for (char c : string.toCharArray()) {
			if (ascii.isInRange(c))
				buf.writeByte(c << 1);
			else if (c >= 0x800)
				buf.insert((c & 0b11_1111_1111_1111_11) << 2 | 0b11, 18);
			else
				buf.insert((c & 0b1_1111_1111_11) << 2 | 0b01, 13);
		}
		return buf.writerIndex - indexStart;
	}

	public static String readUTFLeafia(LeafiaBuf buf) {
		char[] chars = new char[buf.readUnsignedShort()];
		for (int i = 0; i < chars.length; i++) {
			if (buf.extract(1) == 0)
				chars[i] = (char) buf.extract(7);
			else if (buf.extract(1) == 0)
				chars[i] = (char) buf.extract(11);
			else
				chars[i] = (char) buf.extract(16);
		}
		return new String(chars);
	}
}
