package com.ntmcursed.dev;

import com.hbm.util.Tuple.Pair;
import com.hbm.util.Tuple.Triplet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.LeafiaDebug.Tracker.Action;
import com.ntmcursed.dev.LeafiaDebug.Tracker.ActionData;
import com.ntmcursed.dev.LeafiaDebug.Tracker.LeafiaTrackerPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacketEncoder;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.passive.TopRender.Highlight;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class LeafiaDebug {
	public static final boolean isDevEnv;
	static {
		isDevEnv = Paths.get(".").toAbsolutePath().toString().replace("\\", "/").contains("run/client");
	}

	/**
	 * Items (such as wand_v) registered by gear waves that enable debug wand chat/highlights/NBT inspection.
	 */
	public static final Set<Item> debugWandItems = new HashSet<>();
	public static Predicate<EntityPlayer> debugViewerPredicate = null;

	public static boolean isHoldingDebugWand(EntityPlayer player) {
		if (player == null) {
			return false;
		}
		if (debugViewerPredicate != null && debugViewerPredicate.test(player)) {
			return true;
		}
		ItemStack held = player.getHeldItem();
		return held != null && debugWandItems.contains(held.getItem());
	}

	private static boolean flagDebugger = false;

	public static void flagDebug() {
		flagDebugger = true;
	}

	public static void debugLog(World world, Object text) {
		String msg = text == null ? "NULL" : text.toString();
		boolean visual = flagDebugger;
		flagDebugger = false;
		if (isDevEnv) {
			String consolePrefix = (world != null && world.isRemote) ? "[REMOTE] " : "[SERVER] ";
			if (visual) {
				consolePrefix = "[VISUAL] ";
			}
			System.out.println(consolePrefix + msg);
		}
		if (world != null) {
			String prefix = world.isRemote ? EnumChatFormatting.LIGHT_PURPLE + "[REMOTE] " : EnumChatFormatting.AQUA + "[SERVER] ";
			if (visual) {
				prefix = EnumChatFormatting.GOLD + "[VISUAL] ";
			}
			sendMessage(world, new ChatComponentText(prefix + EnumChatFormatting.RESET + msg));
		}
	}

	static void sendMessage(World world, IChatComponent component) {
		for (Object obj : world.playerEntities) {
			EntityPlayer plr = (EntityPlayer) obj;
			if (isHoldingDebugWand(plr)) {
				plr.addChatMessage(component);
			}
		}
	}

	public static void debugMat(World world, FiaMatrix mat, float duration, int color, String... message) {
		if (world != null && world.isRemote) {
			Tracker.TrackerLocal.showMat(mat, duration, color, message);
		}
	}

	public static void debugAABB(World world, AxisAlignedBB aabb, float duration, int color) {
		if (world != null && world.isRemote) {
			Tracker.TrackerLocal.showAABB(aabb, duration, color);
		}
	}

	public static void debugPos(World world, BlockPos pos, float duration, int color, final String... message) {
		if (world == null) {
			return;
		}
		if (world.isRemote) {
			Tracker.TrackerLocal.showBox(pos, duration, color, message);
		} else {
			LeafiaTrackerPacket packet = null;
			for (Object obj : world.playerEntities) {
				EntityPlayer plr = (EntityPlayer) obj;
				if (isHoldingDebugWand(plr)) {
					if (packet == null) {
						packet = new LeafiaTrackerPacket();
						packet.mode = Action.SHOW_BOX;
						packet.writer = new Consumer<LeafiaBuf>() {
							@Override
							public void accept(LeafiaBuf buf) {
								buf.writeFloat(duration);
								buf.writeInt(color);
								buf.writeByte(message.length);
								for (String s : message) {
									buf.writeFifthString(new FifthString(s));
								}
								buf.writePos(pos);
							}
						};
					}
					LeafiaCustomPacket.__start(packet).__sendToClient(plr);
				}
			}
		}
	}

	public static class Tracker {
		public static boolean remote = false;

		public static final LeafiaSet<BlockPos> recorded = new LeafiaSet<>();
		public static boolean stepperEnabled = false;
		public static boolean stepperEnabledCurrent = false;
		public static boolean stepperBlockTracing = false;
		public static boolean trailerEnabled = false;
		public static boolean trailerEnabledCurrent = false;
		public static boolean trailerOpaqueTrails = true;
		public static List<VisualizerTrace> stepperTraces = new ArrayList<>();
		public static int stepperIndex = 0;
		public static int stepDelay = 64;
		public static int stepTick = 0;

		public static void resetStepper() {
			recorded.clear();
			stepperTraces.clear();
			stepTick = 0;
			stepperIndex = 0;
			stepperEnabledCurrent = false;
			stepperBlockTracing = false;
		}

		static boolean resetProfiles = false;

		public static void preTick(World world) {
			if (!trailerEnabledCurrent) {
				Tracker.visibleTraces.clear();
				resetProfiles = true;
			} else {
				for (VisualizerTrace trace : Tracker.visibleTraces) {
					trace.multiplier = trailerOpaqueTrails ? VisualizerTrace.default_multiplier : 0b11111111_01011111_01011111_01011111;
					if (trace.label != null) {
						for (int i = 0; i < trace.label.length; i++) {
							trace.label[i] = trace.label[i]
								.replace(EnumChatFormatting.BLUE.toString(), EnumChatFormatting.DARK_BLUE.toString())
								.replace(EnumChatFormatting.GREEN.toString(), EnumChatFormatting.DARK_GREEN.toString())
								.replace(EnumChatFormatting.AQUA.toString(), EnumChatFormatting.DARK_AQUA.toString())
								.replace(EnumChatFormatting.RED.toString(), EnumChatFormatting.DARK_RED.toString())
								.replace(EnumChatFormatting.LIGHT_PURPLE.toString(), EnumChatFormatting.DARK_PURPLE.toString())
								.replace(EnumChatFormatting.YELLOW.toString(), EnumChatFormatting.GOLD.toString())
								.replace(EnumChatFormatting.GRAY.toString(), EnumChatFormatting.DARK_GRAY.toString())
								.replace(EnumChatFormatting.WHITE.toString(), EnumChatFormatting.DARK_GRAY.toString());
						}
					}
					if (getBlacklistedProfiles(new BlockPos(trace.pos.xCoord, trace.pos.yCoord, trace.pos.zCoord)).contains(trace.profile)) {
						Tracker.visibleTraces.remove(trace);
					}
				}
			}
			Tracker.stepperEnabledCurrent = Tracker.stepperEnabled;
			Tracker.trailerEnabledCurrent = Tracker.trailerEnabled;
			Tracker.linkMap.clear();
			Tracker.profileStacks.clear();
			if (!Tracker.stepperEnabled) {
				Tracker.recorded.clear();
				Tracker.stepperTraces.clear();
				Tracker.stepperIndex = 0;
				Tracker.stepTick = 0;
			} else if (Tracker.stepDelay > 0 && Tracker.stepperIndex < Tracker.stepperTraces.size()) {
				Tracker.stepTick++;
				if (Tracker.stepTick >= Tracker.stepDelay) {
					Tracker.stepTick = 0;
					Tracker.stepperIndex++;
				}
			}
			Tracker.stepperBlockTracing = Tracker.stepperEnabledCurrent && (Tracker.getSubjects().size() == Tracker.recorded.size());
		}

		static int sleepTimer = 0;

		public static void postTick(World world) {
			if (Tracker.stepperEnabledCurrent) {
				Tracker.visibleTraces.clear();
				for (int i = 0; i < Math.min(Tracker.stepperTraces.size(), stepperIndex + 1); i++) {
					VisualizerTrace trace = Tracker.stepperTraces.get(i);
					trace.opacity = 1d / Math.pow(2, Math.min(stepperIndex - i, 15));
					Tracker.visibleTraces.add(trace);
				}
			} else {
				for (VisualizerTrace trace : Tracker.visibleTraces) {
					trace.opacity = 1;
				}
			}
			if (subjects.size() > 0 || subjectsRemote.size() > 0) {
				sleepTimer = 20;
			}
			if (sleepTimer > 0) {
				VisualizerPacket encoder = new VisualizerPacket();
				encoder.remote = world != null && world.isRemote;
				encoder.traces.addAll(Tracker.visibleTraces);
				LeafiaCustomPacket packet = LeafiaCustomPacket.__start(encoder);
				if (world != null) {
					for (Object obj : world.playerEntities) {
						packet.__sendToClient((EntityPlayer) obj);
					}
				}
				sleepTimer--;
			}
		}

		public static int priorityMode = 0;
		public static LeafiaSet<VisualizerTrace> visibleTraces = new LeafiaSet<>();
		public static LeafiaMap<BlockPos, VisualizerTrace> linkMap = new LeafiaMap<>();

		static final LeafiaMap<BlockPos, String> subjects = new LeafiaMap<>();
		static final LeafiaMap<BlockPos, String> subjectsRemote = new LeafiaMap<>();
		public static BlockPos selected = null;

		public static LeafiaMap<BlockPos, String> getSubjects() {
			return remote ? subjectsRemote : subjects;
		}

		public static LeafiaMap<BlockPos, List<String>> profileStacks = new LeafiaMap<>();
		public static LeafiaSet<String> profileFilter = new LeafiaSet<>();
		static LeafiaMap<BlockPos, LeafiaSet<String>> shownProfiles = new LeafiaMap<>();

		static List<String> getProfileStack(BlockPos pos) {
			if (!profileStacks.containsKey(pos)) {
				profileStacks.put(pos, new ArrayList<String>());
			}
			return profileStacks.get(pos);
		}

		public static LeafiaSet<String> getShownProfiles(BlockPos pos) {
			if (!shownProfiles.containsKey(pos)) {
				shownProfiles.put(pos, new LeafiaSet<String>());
			}
			return shownProfiles.get(pos);
		}

		public static LeafiaSet<String> getBlacklistedProfiles(BlockPos pos) {
			return profileFilter;
		}

		public static void _startProfile(TileEntity entity, String method) {
			BlockPos tePos = new BlockPos(entity);
			LeafiaMap<BlockPos, String> mop = entity.getWorldObj().isRemote ? subjectsRemote : subjects;
			if (!mop.containsKey(tePos)) {
				return;
			}
			resetProfiles();
			List<String> stacc = getProfileStack(tePos);
			stacc.add(0, method);
			for (String s : profileFilter) {
				if (stacc.contains(s)) {
					return;
				}
			}
			getShownProfiles(tePos).add(method);
		}

		public static void _endProfile(TileEntity entity) {
			BlockPos tePos = new BlockPos(entity);
			LeafiaMap<BlockPos, String> mop = entity.getWorldObj().isRemote ? subjectsRemote : subjects;
			if (!mop.containsKey(tePos)) {
				return;
			}
			List<String> stack = getProfileStack(tePos);
			if (!stack.isEmpty()) {
				stack.remove(0);
			} else {
				flagDebug();
				debugLog(entity.getWorldObj(), "endProfile called, but there no exists corresponding stack! This should NOT happen!");
			}
		}

		public static VisualizerTrace _tracePosition(TileEntity entity, final BlockPos pos, Object... details) {
			Triplet<String, String, Integer> triplet = traceCheck(entity, new BiFunction<EnumChatFormatting, EnumChatFormatting, String>() {
				@Override
				public String apply(EnumChatFormatting sideColor, EnumChatFormatting gray) {
					return "" + pos.getX() + sideColor + "," + gray + pos.getY() + sideColor + "," + gray + pos.getZ();
				}
			}, details);
			if (triplet == null) {
				return new VisualizerTrace(entity);
			}
			String message = triplet.getX();
			String profile = triplet.getY();
			VisualizerTrace trace = new VisualizerTrace(
				Vec3.createVectorHelper(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
				message.split("\n"),
				triplet.getZ(),
				profile
			);
			return addTrace(entity, trace);
		}

		public static VisualizerTrace _traceLine(TileEntity entity, final Vec3 start, final Vec3 end, Object... details) {
			Triplet<String, String, Integer> triplet = traceCheck(entity, new BiFunction<EnumChatFormatting, EnumChatFormatting, String>() {
				@Override
				public String apply(EnumChatFormatting sideColor, EnumChatFormatting gray) {
					return "" + Math.round(start.distanceTo(end) * 100) / 100d + sideColor + "m";
				}
			}, details);
			if (triplet == null) {
				return new VisualizerTrace(entity);
			}
			String message = triplet.getX();
			String profile = triplet.getY();
			VisualizerTrace trace = new VisualizerTrace(start, message.split("\n"), triplet.getZ(), profile);
			trace.tgtPos = end;
			return addTrace(entity, trace);
		}

		static void resetProfiles() {
			if (resetProfiles && !stepperBlockTracing) {
				resetProfiles = false;
				Tracker.shownProfiles.clear();
			}
		}

		@Nullable
		static Triplet<String, String, Integer> traceCheck(TileEntity entity, BiFunction<EnumChatFormatting, EnumChatFormatting, String> header, Object... details) {
			resetProfiles();
			BlockPos tePos = new BlockPos(entity);
			LeafiaMap<BlockPos, String> mop = entity.getWorldObj().isRemote ? subjectsRemote : subjects;
			if (!mop.containsKey(tePos)) {
				return null;
			}
			if (stepperBlockTracing) {
				return null;
			}
			List<String> stack = getProfileStack(tePos);
			for (String s : profileFilter) {
				if (stack.contains(s)) {
					return null;
				}
			}
			String profile = "";
			if (!stack.isEmpty()) {
				profile = stack.get(0);
				getShownProfiles(tePos).add(profile);
			}
			EnumChatFormatting sideColor = entity.getWorldObj().isRemote ? EnumChatFormatting.LIGHT_PURPLE : EnumChatFormatting.AQUA;
			StringBuilder message = new StringBuilder(sideColor + "[" + EnumChatFormatting.GRAY + header.apply(sideColor, EnumChatFormatting.GRAY) + sideColor + "]\n" + mop.get(tePos) + " [" + profile + "]");
			boolean first = true;
			for (Object detail : details) {
				if (first) {
					message.append("\n");
				}
				first = false;
				message.append("\n");
				String str = detail == null ? "null" : detail.toString();
				message.append(str.isEmpty() ? "---" : str);
			}
			return new Triplet<>(message.toString(), profile, calculateColor(mop.get(tePos)));
		}

		static VisualizerTrace addTrace(TileEntity entity, VisualizerTrace trace) {
			BlockPos tePos = new BlockPos(entity);
			if (stepperEnabledCurrent) {
				recorded.add(tePos);
				stepperTraces.add(trace);
			} else {
				if (linkMap.containsKey(tePos)) {
					if (priorityMode == 1) {
						return trace;
					} else if (priorityMode == 2) {
						visibleTraces.remove(linkMap.get(tePos));
					}
				}
				visibleTraces.addAnyway(trace);
				linkMap.put(tePos, trace);
			}
			return trace;
		}

		public static class VisualizerTrace {
			final Vec3 pos;
			final String[] label;
			public int color;
			final String profile;
			static final int default_multiplier = 0b11111111_11111111_11111111_11111111;
			public int multiplier = default_multiplier;
			public double opacity = 1;
			final boolean replicated;
			Vec3 tgtPos = null;

			public VisualizerTrace(Vec3 pos, String[] label, int color, String profile) {
				this.pos = pos;
				this.label = label;
				this.color = color;
				this.profile = profile;
				this.replicated = false;
			}

			public VisualizerTrace(LeafiaBuf buf) {
				this.profile = buf.readFifthString().toString();
				this.label = new String[buf.readByte()];
				for (int i = 0; i < label.length; i++) {
					this.label[i] = buf.readFifthString().toString();
				}
				this.color = buf.readInt();
				this.multiplier = buf.readInt();
				this.pos = Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
				this.replicated = true;
				if (buf.readBoolean()) {
					this.tgtPos = Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
				}
			}

			public VisualizerTrace(TileEntity entity) {
				this.pos = Vec3.createVectorHelper(entity.xCoord + 0.5, entity.yCoord + 0.5, entity.zCoord + 0.5);
				this.label = null;
				this.profile = null;
				this.color = 0xFFFFFF;
				this.replicated = false;
			}

			void encode(LeafiaBuf buf) {
				buf.writeFifthString(new FifthString(profile));
				buf.writeByte((opacity >= 1 && label != null) ? label.length : 0);
				if (opacity >= 1 && label != null) {
					for (String s : label) {
						buf.writeFifthString(new FifthString(s));
					}
				}
				buf.writeInt(color | ((int) (255 * (1 - opacity)) << 24));
				buf.writeInt(multiplier);
				buf.writeDouble(pos.xCoord);
				buf.writeDouble(pos.yCoord);
				buf.writeDouble(pos.zCoord);
				if (tgtPos == null) {
					buf.writeBoolean(false);
				} else {
					buf.writeBoolean(true);
					buf.writeDouble(tgtPos.xCoord);
					buf.writeDouble(tgtPos.yCoord);
					buf.writeDouble(tgtPos.zCoord);
				}
			}

			@Override
			public boolean equals(Object obj) {
				if (obj instanceof VisualizerTrace && !stepperEnabledCurrent && !replicated) {
					VisualizerTrace other = (VisualizerTrace) obj;
					return other.pos.xCoord == this.pos.xCoord
						&& other.pos.yCoord == this.pos.yCoord
						&& other.pos.zCoord == this.pos.zCoord
						&& (other.profile == null ? this.profile == null : other.profile.equals(this.profile));
				}
				return super.equals(obj);
			}
		}

		public static class VisualizerPacket implements LeafiaCustomPacketEncoder {
			public boolean remote = false;
			public List<VisualizerTrace> traces = new ArrayList<>();

			@Override
			public void encode(LeafiaBuf buf) {
				buf.writeBoolean(remote);
				for (VisualizerTrace trace : traces) {
					trace.encode(buf);
				}
			}

			@Nullable
			@Override
			public Consumer<MessageContext> decode(LeafiaBuf buf) {
				final boolean isRemote = buf.readBoolean();
				final List<VisualizerTrace> tracez = new ArrayList<>();
				while (buf.isReadable()) {
					tracez.add(new VisualizerTrace(buf));
				}
				return new Consumer<MessageContext>() {
					@Override
					public void accept(MessageContext ctx) {
						if (ctx.side.isClient()) {
							CursedAddon.proxy.queueClientTask(new Runnable() {
								@Override
								public void run() {
									TrackerLocal.applyVisualizer(isRemote, tracez);
								}
							});
						}
					}
				};
			}
		}

		static int calculateColor(String name) {
			int ref = Math.floorMod(name.hashCode(), 6 + 6 * 4);
			int paletteBits = Math.floorDiv(ref, 6);
			int colorBits = ref - paletteBits * 6 + 1;

			int bit1 = 0x9F + (paletteBits >> 1) * 0x60;
			int bit0 = 2 * 0x20 * ((paletteBits >> 1) + 1);

			int bitD = bit1 - bit0;
			return (bit0 + (colorBits >> 2 & 1) * bitD) << 16 | (bit0 + (colorBits >> 1 & 1) * bitD) << 8 | (bit0 + (colorBits & 1) * bitD);
		}

		@SideOnly(Side.CLIENT)
		public static class TrackerLocal {
			static final LeafiaMap<BlockPos, Highlight> highlights = new LeafiaMap<>();
			static final LeafiaMap<BlockPos, Highlight> highlightsRemote = new LeafiaMap<>();
			static final List<Highlight> subHighlights = new ArrayList<>();
			static final Highlight selection = new Highlight(new BlockPos(0, 0, 0));

			static void showMat(FiaMatrix mat, float duration, int color, String[] message) {
				Highlight highlight = new Highlight();
				double s = 0.125;
				highlight.setArea(
					Vec3.createVectorHelper(mat.position.xCoord - s, mat.position.yCoord - s, mat.position.zCoord - s),
					Vec3.createVectorHelper(mat.position.xCoord + s, mat.position.yCoord + s, mat.position.zCoord + s)
				);
				highlight.ray = mat.frontVector;
				highlight.textSize /= 4;
				highlight.label = message;
				highlight.lifetime = duration;
				highlight.setColor(color);
				highlight.show();
			}

			static void showAABB(AxisAlignedBB aabb, float duration, int color) {
				Highlight highlight = new Highlight();
				highlight.setArea(
					Vec3.createVectorHelper(aabb.minX, aabb.minY, aabb.minZ),
					Vec3.createVectorHelper(aabb.maxX, aabb.maxY, aabb.maxZ)
				);
				highlight.setColor(color);
				highlight.lifetime = duration;
				highlight.show();
			}

			static void showBox(BlockPos pos, float duration, int color, String[] message) {
				Highlight highlight = new Highlight(pos);
				highlight.setColor(color);
				highlight.label = message;
				highlight.lifetime = duration;
				highlight.show();
			}

			static void applyVisualizer(boolean remoteSide, List<VisualizerTrace> tracez) {
				for (Highlight subHighlight : subHighlights) {
					subHighlight.hide();
				}
				subHighlights.clear();
				for (VisualizerTrace trace : tracez) {
					Highlight highlight = new Highlight(trace.pos);
					highlight.color = (trace.color & 0xFF000000) | (LeafiaUtil.colorFromTextFormat(remoteSide ? EnumChatFormatting.LIGHT_PURPLE : EnumChatFormatting.AQUA) & trace.multiplier);
					highlight.colorTop = trace.color & trace.multiplier;
					highlight.size = Vec3.createVectorHelper(highlight.size.xCoord * 0.2, highlight.size.yCoord * 0.2, highlight.size.zCoord * 0.2);
					highlight.textSize = 0.35;
					highlight.label = trace.label != null ? trace.label : new Object[0];
					subHighlights.add(highlight);
					highlight.show();
					if (trace.tgtPos != null) {
						highlight.ray = Vec3.createVectorHelper(
							trace.tgtPos.xCoord - trace.pos.xCoord,
							trace.tgtPos.yCoord - trace.pos.yCoord,
							trace.tgtPos.zCoord - trace.pos.zCoord
						);
						double dx = Math.abs(highlight.ray.xCoord) * 4 + 1;
						double dy = Math.abs(highlight.ray.yCoord) * 4 + 1;
						double dz = Math.abs(highlight.ray.zCoord) * 4 + 1;
						highlight.size = Vec3.createVectorHelper(highlight.size.xCoord / dx, highlight.size.yCoord / dy, highlight.size.zCoord / dz);
						if (trace.opacity < 1) {
							highlight.ray = Vec3.createVectorHelper(0, 0, 0);
							continue;
						}
						Highlight ptr = new Highlight(trace.tgtPos);
						ptr.setColor(highlight.colorTop);
						ptr.size = Vec3.createVectorHelper(0.1 / dx, 0.1 / dy, 0.1 / dz);
						subHighlights.add(ptr);
						ptr.show();
					}
				}
			}

			static void applyAction(ActionData data) {
				switch (data.action) {
					case SELECTION:
						if (data.pos != null) {
							Tracker.selected = data.pos;
							selection.setBlock(data.pos);
							selection.show();
						} else {
							Tracker.selected = null;
							selection.hide();
						}
						break;
					case SUBJECTS:
						subjects.clear();
						for (Pair<BlockPos, String> pair : data.subjects) {
							subjects.put(pair.getKey(), pair.getValue());
						}
						updateHighlights(subjects, highlights, LeafiaUtil.colorFromTextFormat(EnumChatFormatting.AQUA));
						break;
					case SUBJECTS_REMOTE:
						subjectsRemote.clear();
						for (Pair<BlockPos, String> pair : data.subjects) {
							subjectsRemote.put(pair.getKey(), pair.getValue());
						}
						updateHighlights(subjectsRemote, highlightsRemote, LeafiaUtil.colorFromTextFormat(EnumChatFormatting.LIGHT_PURPLE));
						break;
					case CHANGE_SIDE:
						Tracker.remote = data.remoteSide;
						break;
					case SHOW_BOX:
						Highlight highlight = new Highlight(data.pos);
						int i = 0;
						while (i < Highlight.instances.size()) {
							Highlight instance = Highlight.instances.get(i);
							if (instance.center.xCoord == highlight.center.xCoord
								&& instance.center.yCoord == highlight.center.yCoord
								&& instance.center.zCoord == highlight.center.zCoord
								&& instance.size.xCoord == highlight.size.xCoord
								&& instance.size.yCoord == highlight.size.yCoord
								&& instance.size.zCoord == highlight.size.zCoord) {
								instance.hide();
								continue;
							}
							i++;
						}
						highlight.setColor(data.color);
						highlight.label = data.label;
						highlight.lifetime = data.duration;
						highlight.show();
						break;
					default:
						break;
				}
			}

			static void updateHighlights(LeafiaMap<BlockPos, String> internal, LeafiaMap<BlockPos, Highlight> visual, int sideColor) {
				for (Entry<BlockPos, Highlight> entry : visual.entrySet()) {
					if (!internal.containsKey(entry.getKey())) {
						visual.remove(entry.getKey());
						entry.getValue().hide();
					}
				}
				for (Entry<BlockPos, String> entry : internal.entrySet()) {
					Highlight highlight = visual.get(entry.getKey());
					if (!visual.containsKey(entry.getKey())) {
						highlight = new Highlight(entry.getKey());
						highlight.size = Vec3.createVectorHelper(highlight.size.xCoord - 0.2, highlight.size.yCoord - 0.2, highlight.size.zCoord - 0.2);
						highlight.color = sideColor;
						visual.put(entry.getKey(), highlight);
						highlight.show();
					}
					highlight.label = new Object[]{entry.getValue()};
					highlight.colorTop = calculateColor(entry.getValue());
				}
			}
		}

		public static void notifySubjectMapChanges(final boolean remoteSide) {
			LeafiaTrackerPacket packet = new LeafiaTrackerPacket();
			packet.mode = remoteSide ? Action.SUBJECTS_REMOTE : Action.SUBJECTS;
			final LeafiaMap<BlockPos, String> map = remoteSide ? subjectsRemote : subjects;
			packet.writer = new Consumer<LeafiaBuf>() {
				@Override
				public void accept(LeafiaBuf buf) {
					for (Entry<BlockPos, String> entry : map.entrySet()) {
						buf.writeInt(entry.getKey().getX());
						buf.writeInt(entry.getKey().getY());
						buf.writeInt(entry.getKey().getZ());
						buf.writeUTF8String(entry.getValue());
					}
				}
			};
			LeafiaCustomPacket.__start(packet).__sendToAll();
		}

		public static void notifySelectionChange() {
			LeafiaTrackerPacket packet = new LeafiaTrackerPacket();
			packet.mode = Action.SELECTION;
			packet.writer = new Consumer<LeafiaBuf>() {
				@Override
				public void accept(LeafiaBuf buf) {
					if (selected != null) {
						buf.writeInt(selected.getX());
						buf.writeInt(selected.getY());
						buf.writeInt(selected.getZ());
					}
				}
			};
			LeafiaCustomPacket.__start(packet).__sendToAll();
		}

		public static void changeSide(final boolean remoteSide) {
			Tracker.remote = remoteSide;
			LeafiaTrackerPacket packet = new LeafiaTrackerPacket();
			packet.mode = Action.CHANGE_SIDE;
			packet.writer = new Consumer<LeafiaBuf>() {
				@Override
				public void accept(LeafiaBuf buf) {
					buf.writeBoolean(remoteSide);
				}
			};
			LeafiaCustomPacket.__start(packet).__sendToAll();
		}

		public static final class ActionData {
			public final Action action;
			public BlockPos pos;
			public List<Pair<BlockPos, String>> subjects;
			public boolean remoteSide;
			public float duration;
			public int color;
			public String[] label;

			ActionData(Action action) {
				this.action = action;
			}
		}

		public enum Action {
			NONE,
			SELECTION(new Function<LeafiaBuf, ActionData>() {
				@Override
				public ActionData apply(LeafiaBuf buf) {
					ActionData data = new ActionData(Action.SELECTION);
					if (buf.isReadable()) {
						data.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
					}
					return data;
				}
			}),
			SUBJECTS(new Function<LeafiaBuf, ActionData>() {
				@Override
				public ActionData apply(LeafiaBuf buf) {
					ActionData data = new ActionData(Action.SUBJECTS);
					data.subjects = new ArrayList<>();
					while (buf.isReadable()) {
						data.subjects.add(new Pair<>(new BlockPos(buf.readInt(), buf.readInt(), buf.readInt()), buf.readUTF8String()));
					}
					return data;
				}
			}),
			SUBJECTS_REMOTE(new Function<LeafiaBuf, ActionData>() {
				@Override
				public ActionData apply(LeafiaBuf buf) {
					ActionData data = new ActionData(Action.SUBJECTS_REMOTE);
					data.subjects = new ArrayList<>();
					while (buf.isReadable()) {
						data.subjects.add(new Pair<>(new BlockPos(buf.readInt(), buf.readInt(), buf.readInt()), buf.readUTF8String()));
					}
					return data;
				}
			}),
			CHANGE_SIDE(new Function<LeafiaBuf, ActionData>() {
				@Override
				public ActionData apply(LeafiaBuf buf) {
					ActionData data = new ActionData(Action.CHANGE_SIDE);
					data.remoteSide = buf.readBoolean();
					return data;
				}
			}),
			SHOW_BOX(new Function<LeafiaBuf, ActionData>() {
				@Override
				public ActionData apply(LeafiaBuf buf) {
					ActionData data = new ActionData(Action.SHOW_BOX);
					data.duration = buf.readFloat();
					data.color = buf.readInt();
					String[] label = new String[buf.readByte()];
					for (int i = 0; i < label.length; i++) {
						label[i] = buf.readFifthString().toString();
					}
					data.label = label;
					data.pos = buf.readPos();
					return data;
				}
			});

			final Function<LeafiaBuf, ActionData> reader;

			Action() {
				this.reader = null;
			}

			Action(Function<LeafiaBuf, ActionData> reader) {
				this.reader = reader;
			}
		}

		public static class LeafiaTrackerPacket implements LeafiaCustomPacketEncoder {
			public Action mode = Action.NONE;
			public Consumer<LeafiaBuf> writer;

			@Override
			public void encode(LeafiaBuf buf) {
				buf.writeInt(mode.ordinal());
				if (writer != null) {
					writer.accept(buf);
				}
			}

			@Nullable
			@Override
			public Consumer<MessageContext> decode(LeafiaBuf buf) {
				Action action = Action.values()[buf.readInt()];
				final ActionData data = action.reader != null ? action.reader.apply(buf) : null;
				return new Consumer<MessageContext>() {
					@Override
					public void accept(MessageContext ctx) {
						if (ctx.side.isClient() && data != null) {
							CursedAddon.proxy.queueClientTask(new Runnable() {
								@Override
								public void run() {
									TrackerLocal.applyAction(data);
								}
							});
						}
					}
				};
			}
		}
	}
}
