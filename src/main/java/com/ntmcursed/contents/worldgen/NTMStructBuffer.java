package com.ntmcursed.contents.worldgen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.building.generic.lined_asphalt.LinedAsphaltBlock;
import com.ntmcursed.contents.building.generic.lined_asphalt.LinedAsphaltBlock.AsphaltLine;
import com.ntmcursed.contents.building.generic.lined_asphalt.LinedAsphaltTE;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.init.Wave1ERegistrar;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Binary structure decoder & rotated world placer for {@code .ntmstruct} assets (1.7.10 port).
 */
public class NTMStructBuffer {
	private static final Logger LOGGER = LogManager.getLogger(CursedAddon.MODID);
	public static final MethodHandle fillSpaceHandle;

	static {
		try {
			Method reflected = BlockDummyable.class.getDeclaredMethod("fillSpace", World.class, int.class, int.class, int.class, ForgeDirection.class, int.class);
			reflected.setAccessible(true);
			fillSpaceHandle = MethodHandles.lookup().unreflect(reflected);
		} catch (NoSuchMethodException e) {
			throw new LeafiaDevFlaw(e);
		} catch (IllegalAccessException e) {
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

	public static final class PaletteEntry {
		public final Block block;
		public final String linedPattern;

		public PaletteEntry(Block block, String linedPattern) {
			this.block = block;
			this.linedPattern = linedPattern;
		}
	}

	public static final class SavingProperty {
		public Block block;
		public String linedPattern;
		public int meta = -1;
		public Integer entity = null;
		public boolean replaceAirOnly = false;
		public boolean ignore = false;
	}

	public static class StructData {
		LeafiaBuf buf;
		String name;
		boolean terrarinAware = false;

		public StructData() { }

		public String getName() {
			return name;
		}
	}

	public static class StructLoader {
		private static final String STRUCT_ROOT = "assets/" + CursedAddon.MODID + "/structs";
		private static final String[] BUILTIN_ROADS = {
			"roads/road_cross",
			"roads/road_curve",
			"roads/road_straight",
			"roads/road_t"
		};
		public static final JsonParser parser = new JsonParser();
		public static final Map<String, StructData> structs = new HashMap<String, StructData>();

		static StructData getOrCreate(String key) {
			StructData data = structs.get(key);
			if (data == null) {
				data = new StructData();
				structs.put(key, data);
			}
			return data;
		}

		static void addStructMeta(String name, JsonObject object) {
			StructData data = getOrCreate(name);
			if (object.has("name")) {
				data.name = object.get("name").getAsString();
			}
			if (object.has("terrarinAware")) {
				data.terrarinAware = object.get("terrarinAware").getAsBoolean();
			}
			LOGGER.info("[NTMSTRUCT META] Loaded structure meta {}", name);
		}

		public static void init() {
			structs.clear();
			loadBuiltinStructs();
			ensureFallbackRoads();
		}

		private static void loadBuiltinStructs() {
			ClassLoader cl = StructLoader.class.getClassLoader();
			try {
				Enumeration<URL> resources = cl.getResources(STRUCT_ROOT);
				while (resources.hasMoreElements()) {
					URL url = resources.nextElement();
					String protocol = url.getProtocol();
					if ("file".equals(protocol)) {
						loadFromDirectory(Paths.get(url.toURI()));
					} else if ("jar".equals(protocol)) {
						loadFromJar(url);
					}
				}
			} catch (Exception ex) {
				LOGGER.error("[NTMSTRUCT] Error scanning {}", STRUCT_ROOT, ex);
			}
		}

		private static void loadFromDirectory(final Path root) throws IOException {
			if (!Files.exists(root)) return;
			try (Stream<Path> walk = Files.walk(root)) {
				walk.forEach(new java.util.function.Consumer<Path>() {
					@Override
					public void accept(Path file) {
						if (!Files.isRegularFile(file)) return;
						String relative = root.relativize(file).toString().replace('\\', '/');
						try {
							if (relative.endsWith(".ntmstruct")) {
								try (InputStream in = Files.newInputStream(file)) {
									loadStructStream(relative, in);
								}
							} else if (relative.endsWith(".json")) {
								try (InputStream in = Files.newInputStream(file)) {
									loadStructMetaStream(relative, in);
								}
							}
						} catch (Exception ex) {
							LOGGER.error("[NTMSTRUCT] Error loading {}", relative, ex);
						}
					}
				});
			}
		}

		private static void loadFromJar(URL url) throws IOException {
			JarURLConnection conn = (JarURLConnection) url.openConnection();
			JarFile jar = conn.getJarFile();
			String prefix = STRUCT_ROOT + "/";
			Enumeration<JarEntry> entries = jar.entries();
			while (entries.hasMoreElements()) {
				JarEntry entry = entries.nextElement();
				if (entry.isDirectory()) continue;
				String name = entry.getName();
				if (!name.startsWith(prefix)) continue;
				String relative = name.substring(prefix.length());
				if (relative.endsWith(".ntmstruct")) {
					try (InputStream in = jar.getInputStream(entry)) {
						loadStructStream(relative, in);
					}
				} else if (relative.endsWith(".json")) {
					try (InputStream in = jar.getInputStream(entry)) {
						loadStructMetaStream(relative, in);
					}
				}
			}
		}

		private static void ensureFallbackRoads() {
			ClassLoader cl = StructLoader.class.getClassLoader();
			for (String key : BUILTIN_ROADS) {
				StructData existing = structs.get(key);
				if (existing == null || existing.buf == null) {
					String structPath = STRUCT_ROOT + "/" + key + ".ntmstruct";
					try (InputStream in = cl.getResourceAsStream(structPath)) {
						if (in != null) {
							loadStructStream(key + ".ntmstruct", in);
						}
					} catch (IOException ex) {
						LOGGER.error("[NTMSTRUCT] Error loading fallback {}", structPath, ex);
					}
				}
				String jsonPath = STRUCT_ROOT + "/" + key + ".json";
				try (InputStream in = cl.getResourceAsStream(jsonPath)) {
					if (in != null) {
						loadStructMetaStream(key + ".json", in);
					}
				} catch (IOException ex) {
					LOGGER.error("[NTMSTRUCT] Error loading fallback meta {}", jsonPath, ex);
				}
			}
		}

		private static byte[] readAllBytes(InputStream in) throws IOException {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			byte[] buffer = new byte[4096];
			int read;
			while ((read = in.read(buffer)) != -1) {
				out.write(buffer, 0, read);
			}
			return out.toByteArray();
		}

		private static void loadStructStream(String relative, InputStream in) throws IOException {
			byte[] bytes = readAllBytes(in);
			LeafiaBuf buf = new LeafiaBuf(null);
			buf.wrapOwned(bytes);
			buf.writerIndex = bytes.length * 8;
			String key = relative.substring(0, relative.length() - 10);
			StructData data = getOrCreate(key);
			data.buf = buf;
			if (data.name == null) {
				data.name = relative;
			}
			LOGGER.info("[NTMSTRUCT] Loaded structure {}", relative);
		}

		private static void loadStructMetaStream(String relative, InputStream in) throws IOException {
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
				JsonObject obj = (JsonObject) parser.parse(reader);
				addStructMeta(relative.substring(0, relative.length() - 5), obj);
			}
		}
	}

	public final LeafiaBuf buf;
	public final int bitNeedle;
	public final PaletteEntry[] palette;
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
			LeafiaDevFlaw flaw = new LeafiaDevFlaw("Exception while tryina read " + path + " as .ntmstruct");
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
		super();
		version = NTMStructVersion.values()[buf.readUnsignedByte()];
		offset = buf.readVec3i();
		size = buf.readVec3i();
		originalFace = fromHorizontalIndex(buf.readByte());
		palette = new PaletteEntry[buf.readUnsignedShort()];
		for (int i = 0; i < palette.length; i++) {
			boolean hasNext = true;
			while (hasNext) {
				FifthString fifth = buf.readFifthString();
				if (palette[i] == null) {
					String rid = LeafiaLib.stringSwap(fifth.toString(), ' ', ':');
					palette[i] = resolvePaletteEntry(rid);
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
				} catch (IOException ignored) { }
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

	private static PaletteEntry resolvePaletteEntry(String rid) {
		if (rid == null || rid.isEmpty()) return null;

		String linedSuffix = extractLinedAsphaltSuffix(rid);
		if (linedSuffix != null && Wave1ERegistrar.asphalt_lined != null) {
			return new PaletteEntry(Wave1ERegistrar.asphalt_lined, linedSuffix);
		}
		if ("hbm:asphalt".equals(rid) || "hbm:tile.asphalt".equals(rid)) {
			return new PaletteEntry(ModBlocks.asphalt, null);
		}

		Block resolved = Block.getBlockFromName(rid);
		if (resolved == null && rid.startsWith("hbm:")) {
			String name = rid.substring("hbm:".length());
			resolved = Block.getBlockFromName("hbm:tile." + name);
			if (resolved == null) resolved = Block.getBlockFromName(CursedAddon.MODID + ":" + name);
			if (resolved == null) resolved = Block.getBlockFromName(CursedAddon.MODID + ":tile." + name);
		} else if (resolved == null && rid.startsWith("leafia:")) {
			String name = rid.substring("leafia:".length());
			resolved = Block.getBlockFromName(CursedAddon.MODID + ":" + name);
			if (resolved == null) resolved = Block.getBlockFromName(CursedAddon.MODID + ":tile." + name);
		}

		return resolved != null ? new PaletteEntry(resolved, null) : null;
	}

	private static String extractLinedAsphaltSuffix(String rid) {
		int idx = rid.indexOf(":asphalt_lined_");
		if (idx >= 0) {
			return rid.substring(idx + ":asphalt_lined_".length());
		}
		return null;
	}

	/** Matches MC 1.12.2 horizontal index mapping: 0=SOUTH, 1=WEST, 2=NORTH, 3=EAST. */
	public static int toHorizontalIndex(ForgeDirection dir) {
		if (dir == ForgeDirection.SOUTH) return 0;
		if (dir == ForgeDirection.WEST) return 1;
		if (dir == ForgeDirection.NORTH) return 2;
		if (dir == ForgeDirection.EAST) return 3;
		return 2;
	}

	public static ForgeDirection fromHorizontalIndex(int index) {
		switch (Math.floorMod(index, 4)) {
			case 0: return ForgeDirection.SOUTH;
			case 1: return ForgeDirection.WEST;
			case 2: return ForgeDirection.NORTH;
			case 3: return ForgeDirection.EAST;
			default: return ForgeDirection.NORTH;
		}
	}

	private static ForgeDirection rotateHorizontal(ForgeDirection dir, NTMStructAngle angle) {
		if (dir == null || angle == NTMStructAngle.ORIGINAL) return dir;
		int idx = toHorizontalIndex(dir);
		if (idx < 0) return dir;
		if (angle == NTMStructAngle.RIGHT) return fromHorizontalIndex(idx + 1);
		if (angle == NTMStructAngle.BACK) return fromHorizontalIndex(idx + 2);
		if (angle == NTMStructAngle.LEFT) return fromHorizontalIndex(idx + 3);
		return dir;
	}

	public NTMStructBuffer rotateToFace(ForgeDirection face) {
		rotation = NTMStructAngle.values()[Math.floorMod(toHorizontalIndex(face) - toHorizontalIndex(originalFace), 4)];
		return this;
	}

	public void build(World world, BlockPos origin) {
		build(world, origin.getX(), origin.getY(), origin.getZ());
	}

	public void build(World world, int ox, int oy, int oz) {
		buf.readerIndex = bitNeedle;
		int startX = ox + rotation.getX(offset.getX(), offset.getZ());
		int startY = oy + offset.getY();
		int startZ = oz + rotation.getZ(offset.getX(), offset.getZ());
		int sx = size.getX() + 1;
		int sy = size.getY() + 1;
		int sz = size.getZ() + 1;
		Map<BlockPos, NBTTagCompound> tebuffer = new LeafiaMap<BlockPos, NBTTagCompound>();
		SavingProperty property = null;
		int repeats = 0;

		for (int i = 0; i < sx * sy * sz; i++) {
			int lx = Math.floorMod(i, sx);
			int ly = Math.floorMod(i / sx, sy);
			int lz = Math.floorMod(i / sx / sy, sz);
			int px = startX + rotation.getX(lx, lz);
			int py = startY + ly;
			int pz = startZ + rotation.getZ(lx, lz);
			if (terrarinAware) {
				py = world.getHeightValue(px, pz) + offset.getY() + ly;
			}

			if (repeats <= 0) {
				property = new SavingProperty();
				int value = buf.readUnsignedShort();
				int modifier = (value >>> 13) & 0b11;
				repeats = value & ((1 << 13) - 1);
				if (modifier == 0b01) {
					property.ignore = true;
				} else {
					if (modifier == 0b10) property.replaceAirOnly = true;
					PaletteEntry entry = palette[buf.readUnsignedShort()];
					int meta = -1;
					if (((value >>> 15) & 1) > 0) {
						meta = version.isUpOrNewerThan(NTMStructVersion.V3_METADATA_FIX) ? buf.extract(4) : buf.readInt();
					}
					if (entry == null || entry.block == null) {
						property.block = Blocks.air;
						property.meta = 0;
						property.linedPattern = null;
					} else {
						property.block = entry.block;
						property.meta = meta;
						property.linedPattern = entry.linedPattern;
					}
					if (modifier == 0b11) {
						property.entity = buf.readUnsignedShort();
					}
				}
			}

			if (!property.ignore && py >= 0 && py < 256) {
				if (!property.replaceAirOnly || world.isAirBlock(px, py, pz)) {
					Block block = property.block;
					if (block instanceof LinedAsphaltBlock && property.linedPattern != null) {
						AsphaltLine line = new AsphaltLine(property.linedPattern);
						if (rotation == NTMStructAngle.RIGHT) {
							line = line.rotate();
						} else if (rotation == NTMStructAngle.BACK) {
							line = line.rotate().rotate();
						} else if (rotation == NTMStructAngle.LEFT) {
							line = line.rotate().rotate().rotate();
						}
						String canonical = LinedAsphaltBlock.canonicalPattern(line.toString());
						world.setBlock(px, py, pz, block, 0, 2);
						TileEntity tile = world.getTileEntity(px, py, pz);
						if (tile instanceof LinedAsphaltTE) {
							((LinedAsphaltTE) tile).pattern = canonical;
							tile.markDirty();
						}
					} else if (block instanceof BlockDummyable) {
						BlockDummyable dummyable = (BlockDummyable) block;
						int meta = property.meta >= 0 ? property.meta : 12;
						if (meta >= 12) {
							ForgeDirection dir = ForgeDirection.getOrientation(meta - BlockDummyable.offset);
							dir = rotateHorizontal(dir, rotation);
							world.setBlock(px, py, pz, dummyable, dir.ordinal() + BlockDummyable.offset, 2);
							try {
								int off = dummyable.getOffset();
								int fx = px - dir.offsetX * off;
								int fy = py - dir.offsetY * off;
								int fz = pz - dir.offsetZ * off;
								fillSpaceHandle.invokeExact(dummyable, world, fx, fy, fz, dir, off);
							} catch (Throwable e) {
								throw new LeafiaDevFlaw(e);
							}
						} else {
							world.setBlock(px, py, pz, dummyable, meta, 2);
						}
					} else {
						int meta = property.meta >= 0 ? property.meta : 0;
						world.setBlock(px, py, pz, block, meta, 2);
					}

					if (property.entity != null && property.entity >= 0 && property.entity < paletteTEs.length && paletteTEs[property.entity] != null) {
						tebuffer.put(new BlockPos(px, py, pz), paletteTEs[property.entity]);
					}
				}
			}
			repeats--;
		}

		for (Entry<BlockPos, NBTTagCompound> entry : tebuffer.entrySet()) {
			BlockPos pos = entry.getKey();
			TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (te != null) {
				int tx = te.xCoord;
				int ty = te.yCoord;
				int tz = te.zCoord;
				te.readFromNBT(entry.getValue());
				te.xCoord = tx;
				te.yCoord = ty;
				te.zCoord = tz;
				te.markDirty();
			}
		}
	}
}
