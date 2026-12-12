package com.ntmcursed.contents.gear.wands;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbm.blocks.BlockDummyable;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.llib.LeafiaLib;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.technical.FifthString;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 1.7.10 port of NTMStructBuffer for {@link ItemWandLoading} and {@link ItemWandSaving}.
 */
public class NTMStructBuffer {
	public static final MethodHandle fillSpaceHandle;

	static {
		try {
			Method reflected = BlockDummyable.class.getDeclaredMethod("fillSpace", World.class, int.class, int.class, int.class, ForgeDirection.class, int.class);
			reflected.setAccessible(true);
			fillSpaceHandle = MethodHandles.lookup().unreflect(reflected);
		} catch (NoSuchMethodException | IllegalAccessException e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	public enum NTMStructVersion {
		V0_FIRST_TEST,
		V1_REPLACEMENT_MAP_ADDITION,
		V2_BETTER_TE_COMPRESSION,
		V3_METADATA_FIX;

		public boolean isUpOrNewerThan(NTMStructVersion other) {
			return this.ordinal() >= other.ordinal();
		}

		public boolean isNewerThan(NTMStructVersion other) {
			return this.ordinal() > other.ordinal();
		}

		public boolean isOlderThan(NTMStructVersion other) {
			return this.ordinal() < other.ordinal();
		}

		public boolean isUpOrOlderThan(NTMStructVersion other) {
			return this.ordinal() <= other.ordinal();
		}

		public static final NTMStructVersion latest = V3_METADATA_FIX;
	}

	public enum NTMStructAngle {
		ORIGINAL(1, 1, 0, 0),
		RIGHT(0, 0, -1, 1),
		BACK(-1, -1, 0, 0),
		LEFT(0, 0, 1, -1);

		final int xx;
		final int zz;
		final int xz;
		final int zx;

		NTMStructAngle(int xx, int zz, int xz, int zx) {
			this.xx = xx;
			this.zz = zz;
			this.xz = xz;
			this.zx = zx;
		}

		public NTMStructAngle getRight() {
			return NTMStructAngle.values()[Math.floorMod(this.ordinal() + 1, 4)];
		}

		public NTMStructAngle getLeft() {
			return NTMStructAngle.values()[Math.floorMod(this.ordinal() - 1, 4)];
		}

		public int getX(int x, int z) {
			return x * xx + z * xz;
		}

		public int getZ(int x, int z) {
			return z * zz + x * zx;
		}
	}

	public static class StructData {
		public LeafiaBuf buf;
		public String name;
		public boolean terrarinAware = false;

		public StructData() {
		}

		public String getName() {
			return name;
		}
	}

	public static class StructLoader {
		public static final JsonParser parser = new JsonParser();
		public static final Map<String, StructData> structs = new LinkedHashMap<String, StructData>();

		static void addStructMeta(String name, JsonObject object) {
			StructData data = structs.get(name);
			if (data == null) {
				data = new StructData();
				structs.put(name, data);
			}
			if (object.has("name")) {
				data.name = object.get("name").getAsString();
			}
			if (object.has("terrarinAware")) {
				data.terrarinAware = object.get("terrarinAware").getAsBoolean();
			}
			MainRegistry.logger.info("[NTMSTRUCT META] Loaded structure meta {}", name);
		}

		public static void init() {
			structs.clear();
		}
	}

	public static class SavingProperty {
		public Block block;
		public int meta = 0;
		public Integer entity = null;
		public boolean replaceAirOnly = false;
		public boolean ignore = false;

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof SavingProperty) {
				SavingProperty other = (SavingProperty) obj;
				if (this.block != other.block || this.meta != other.meta) {
					return false;
				}
				if (this.entity != null || other.entity != null) {
					return false;
				}
				if (this.replaceAirOnly != other.replaceAirOnly) {
					return false;
				}
				return this.ignore == other.ignore;
			}
			return false;
		}
	}

	public static int horizontalIndex(ForgeDirection dir) {
		switch (dir) {
			case SOUTH:
				return 0;
			case WEST:
				return 1;
			case NORTH:
				return 2;
			case EAST:
				return 3;
			default:
				return 0;
		}
	}

	public static ForgeDirection horizontalFromIndex(int idx) {
		switch (Math.floorMod(idx, 4)) {
			case 0:
				return ForgeDirection.SOUTH;
			case 1:
				return ForgeDirection.WEST;
			case 2:
				return ForgeDirection.NORTH;
			case 3:
				return ForgeDirection.EAST;
			default:
				return ForgeDirection.NORTH;
		}
	}

	public static ForgeDirection rotateHorizontal(ForgeDirection dir, NTMStructAngle angle) {
		if (dir == null || (dir.offsetY != 0) || angle == NTMStructAngle.ORIGINAL) {
			return dir;
		}
		int steps;
		switch (angle) {
			case RIGHT:
				steps = 1;
				break;
			case BACK:
				steps = 2;
				break;
			case LEFT:
				steps = 3;
				break;
			default:
				steps = 0;
				break;
		}
		ForgeDirection cur = dir;
		for (int i = 0; i < steps; i++) {
			cur = cur.getRotation(ForgeDirection.UP);
		}
		return cur;
	}

	public final LeafiaBuf buf;
	public final int bitNeedle;
	public final Block[] paletteBlock;
	public final NBTTagCompound[] paletteTEs;
	public final BlockPos size;
	public final BlockPos offset;
	public final ForgeDirection originalFace;
	public final NTMStructVersion version;
	public NTMStructAngle rotation = NTMStructAngle.ORIGINAL;
	public boolean terrarinAware = false;

	public static NTMStructBuffer fromFiles(String path) {
		LeafiaBuf buffer = new LeafiaBuf(null);
		try {
			buffer.wrapOwned(Files.readAllBytes(Paths.get(path)));
			buffer.writerIndex = buffer.payloadLength() * 8;
		} catch (IOException exception) {
			LeafiaDevFlaw flaw = new LeafiaDevFlaw("Exception while trying to read " + path + " as .ntmstruct");
			flaw.setStackTrace(exception.getStackTrace());
			throw flaw;
		}
		return new NTMStructBuffer(buffer);
	}

	public static NTMStructBuffer fromMetadata(StructData data) {
		LeafiaBuf buffer = new LeafiaBuf(null);
		buffer.wrapShared(data.buf);
		buffer.writerIndex = data.buf.writerIndex;
		NTMStructBuffer struct = new NTMStructBuffer(buffer);
		struct.terrarinAware = data.terrarinAware;
		return struct;
	}

	public NTMStructBuffer(LeafiaBuf buf) {
		version = NTMStructVersion.values()[buf.readUnsignedByte()];
		offset = buf.readPos();
		size = buf.readPos();
		originalFace = horizontalFromIndex(buf.readByte());
		paletteBlock = new Block[buf.readUnsignedShort()];
		for (int i = 0; i < paletteBlock.length; i++) {
			boolean hasNext = true;
			while (hasNext) {
				FifthString fifth = buf.readFifthString();
				if (paletteBlock[i] == null) {
					String rid = LeafiaLib.stringSwap(fifth.toString(), ' ', ':');
					paletteBlock[i] = Block.getBlockFromName(rid);
					if (paletteBlock[i] == null && rid.startsWith("hbm:")) {
						String alt = "ntmcursed:" + rid.substring("hbm:".length());
						paletteBlock[i] = Block.getBlockFromName(alt);
					}
					if (paletteBlock[i] == null && rid.startsWith("leafia:")) {
						String alt = "ntmcursed:" + rid.substring("leafia:".length());
						paletteBlock[i] = Block.getBlockFromName(alt);
					}
				}
				hasNext = buf.extract(1) > 0;
			}
		}
		if (version.isOlderThan(NTMStructVersion.V2_BETTER_TE_COMPRESSION)) {
			paletteTEs = new NBTTagCompound[buf.readUnsignedShort()];
			for (int i = 0; i < paletteTEs.length; i++) {
				byte[] bytes = new byte[buf.readInt()];
				buf.readBytes(bytes);
				ByteArrayInputStream stream = new ByteArrayInputStream(bytes);
				try {
					paletteTEs[i] = CompressedStreamTools.readCompressed(stream);
				} catch (IOException ignored) {
				}
			}
		} else {
			byte[] bytes = new byte[buf.readInt()];
			if (bytes.length > 0) {
				buf.readBytes(bytes);
				ByteArrayInputStream stream = new ByteArrayInputStream(bytes);
				try {
					NBTTagCompound attr = CompressedStreamTools.readCompressed(stream);
					NBTTagList entities = attr.getTagList("te", 10);
					paletteTEs = new NBTTagCompound[entities.tagCount()];
					for (int i = 0; i < paletteTEs.length; i++) {
						paletteTEs[i] = entities.getCompoundTagAt(i);
					}
				} catch (IOException fatal) {
					LeafiaDevFlaw flaw = new LeafiaDevFlaw("Error trying to decode NBTStruct V2+ attributes");
					flaw.setStackTrace(fatal.getStackTrace());
					throw flaw;
				}
			} else {
				paletteTEs = new NBTTagCompound[0];
			}
		}
		this.buf = buf;
		bitNeedle = buf.readerIndex;
	}

	public NTMStructBuffer rotateToFace(ForgeDirection face) {
		rotation = NTMStructAngle.values()[Math.floorMod(horizontalIndex(face) - horizontalIndex(originalFace), 4)];
		return this;
	}

	public void build(World world, BlockPos origin) {
		buf.readerIndex = bitNeedle;
		BlockPos start = origin.add(rotation.getX(offset.getX(), offset.getZ()), offset.getY(), rotation.getZ(offset.getX(), offset.getZ()));
		int sx = size.getX() + 1;
		int sy = size.getY() + 1;
		int sz = size.getZ() + 1;
		Map<BlockPos, NBTTagCompound> tebuffer = new LeafiaMap<BlockPos, NBTTagCompound>();
		SavingProperty property = null;
		int repeats = 0;
		for (int i = 0; i < sx * sy * sz; i++) {
			int x = Math.floorMod(i, sx);
			int y = Math.floorMod(i / sx, sy);
			int z = Math.floorMod(i / sx / sy, sz);
			BlockPos pos = start.add(rotation.getX(x, z), y, rotation.getZ(x, z));
			if (terrarinAware) {
				int topY = world.getHeightValue(pos.getX(), pos.getZ());
				pos = new BlockPos(pos.getX(), topY + offset.getY() + y, pos.getZ());
			}
			if (repeats <= 0) {
				property = new SavingProperty();
				int value = buf.readUnsignedShort();
				int modifier = (value >>> 13) & 0b11;
				repeats = value & ((1 << 13) - 1);
				if (modifier == 0b01) {
					property.ignore = true;
				} else {
					if (modifier == 0b10) {
						property.replaceAirOnly = true;
					}
					Block block = paletteBlock[buf.readUnsignedShort()];
					int meta = 0;
					if (((value >>> 15) & 1) > 0) {
						meta = version.isUpOrNewerThan(NTMStructVersion.V3_METADATA_FIX) ? buf.extract(4) : buf.readInt();
					}
					if (block == null) {
						block = Blocks.air;
						meta = 0;
					}
					property.block = block;
					property.meta = meta & 15;
					if (modifier == 0b11) {
						property.entity = buf.readUnsignedShort();
					}
				}
			}
			if (property != null && !property.ignore) {
				Block block = property.block;
				int meta = property.meta;
				if (!property.replaceAirOnly || world.isAirBlock(pos.getX(), pos.getY(), pos.getZ())) {
					if (block instanceof BlockDummyable) {
						BlockDummyable dummyable = (BlockDummyable) block;
						if (meta >= BlockDummyable.offset) {
							ForgeDirection dir = ForgeDirection.getOrientation(meta - BlockDummyable.offset);
							dir = rotateHorizontal(dir, rotation);
							int rotatedMeta = dir.ordinal() + BlockDummyable.offset;
							world.setBlock(pos.getX(), pos.getY(), pos.getZ(), dummyable, rotatedMeta, 2);
							try {
								BlockPos pos1 = pos.offset(dir, -dummyable.getOffset());
								fillSpaceHandle.invokeExact((BlockDummyable) dummyable, (World) world, pos1.getX(), pos1.getY(), pos1.getZ(), dir, dummyable.getOffset());
							} catch (Throwable e) {
								throw new LeafiaDevFlaw(e);
							}
						}
					} else {
						world.setBlock(pos.getX(), pos.getY(), pos.getZ(), block, meta, 2);
					}
				}
				if (property.entity != null && property.entity >= 0 && property.entity < paletteTEs.length && paletteTEs[property.entity] != null) {
					tebuffer.put(pos, paletteTEs[property.entity]);
				}
			}
			repeats--;
		}
		for (Entry<BlockPos, NBTTagCompound> entry : tebuffer.entrySet()) {
			BlockPos p = entry.getKey();
			TileEntity te = world.getTileEntity(p.getX(), p.getY(), p.getZ());
			if (te != null) {
				NBTTagCompound tag = (NBTTagCompound) entry.getValue().copy();
				tag.setInteger("x", p.getX());
				tag.setInteger("y", p.getY());
				tag.setInteger("z", p.getZ());
				te.readFromNBT(tag);
				te.xCoord = p.getX();
				te.yCoord = p.getY();
				te.zCoord = p.getZ();
				te.markDirty();
				world.markBlockForUpdate(p.getX(), p.getY(), p.getZ());
			}
		}
	}
}
