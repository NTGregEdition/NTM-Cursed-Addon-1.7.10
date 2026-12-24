package com.ntmcursed;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.commands.Wave4CommandsHelper;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.net.ShakecamPacket;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommandLeaf extends CommandBase {

	public static class DebugTargetClass {
		public static final List<DebugTargetClass> list = new ArrayList<>();

		public final Class<?> target;

		public DebugTargetClass(Class<?> target) {
			this.target = target;
			list.add(this);
		}

		public static DebugTargetClass register(Class<?> target) {
			for (DebugTargetClass existing : list) {
				if (existing.target == target) return existing;
			}
			return new DebugTargetClass(target);
		}
	}

	public interface Subcommand {
		void execute(ICommandSender sender, String[] args) throws CommandException;

		List<String> tabComplete(ICommandSender sender, String[] args);
	}

	private static final Map<String, Subcommand> SUBCOMMANDS = new HashMap<>();
	private static final String[] SHAKE_PRESETS = {
		"RUPTURE", "EXPLOSION", "QUAKE", "PWR_NEAR", "PWR_FAR"
	};
	private static final String[] SHAKE_PRESET_DESCS = {
		"r=25.0 i=8.0 c=2.0 s=8.0",
		"r=62.5 i=12.0 c=3.0 s=8.0",
		"r=350.0 i=4.0 c=3.0 s=4.0",
		"i*2 s*2 d/1.5 bloomD*0.75",
		"i/2 s/2 blurD*2"
	};
	private static final String[] SHAKE_NUMERICS = {
		"range", "intensity", "curve", "speed", "duration",
		"blurDulling", "blurExponent", "bloomDulling", "bloomExponent"
	};

	static {
		registerSubcommand("eases", new Subcommand() {
			@Override
			public void execute(ICommandSender sender, String[] args) {
				ChatStyle header = new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE);
				sender.addChatMessage(new ChatComponentText("Available eases:").setChatStyle(header));
				for (String s : LeafiaEase.listEasesForCommands()) {
					sender.addChatMessage(new ChatComponentText("  " + s));
				}
			}

			@Override
			public List<String> tabComplete(ICommandSender sender, String[] args) {
				return Collections.emptyList();
			}
		});

		registerSubcommand("shake", new Subcommand() {
			@Override
			public void execute(ICommandSender sender, String[] args) throws CommandException {
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf shake ?\nOR /hbmleaf shake <player> [<x> <y> <z>] [params...]");
				}
				if ("?".equals(args[0])) {
					ChatStyle header = new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE);
					boolean darkRow = false;
					sender.addChatMessage(new ChatComponentText("Many examples:").setChatStyle(header));
					String[] examples = {
						"/hbmleaf shake @a",
						"/hbmleaf shake @a ~ ~ ~",
						"/hbmleaf shake @a ~ ~ ~ duration*2",
						"/hbmleaf shake @a intensity=9 range=30 duration=15",
						"/hbmleaf shake @a type=smooth",
						"/hbmleaf shake @a type=smooth preset=RUPTURE",
						"/hbmleaf shake @a type=smooth preset=RUPTURE intensity*2",
						"/hbmleaf shake @a ~ ~ ~ type=smooth curve=60 intensity=20 duration=30"
					};
					for (String ex : examples) {
						sender.addChatMessage(genSuggestion(ex, darkRow));
						darkRow = !darkRow;
					}
					sender.addChatMessage(new ChatComponentText(""));
					sender.addChatMessage(new ChatComponentText("Available types:").setChatStyle(header));
					sender.addChatMessage(new ChatComponentText("  simple | smooth"));
					sender.addChatMessage(new ChatComponentText(""));
					sender.addChatMessage(new ChatComponentText("Available presets:").setChatStyle(header));
					boolean isDarkRow = false;
					for (int i = 0; i < SHAKE_PRESETS.length; i++) {
						sender.addChatMessage(
							new ChatComponentText("  " + SHAKE_PRESETS[i])
								.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE).setItalic(true))
								.appendSibling(
									new ChatComponentText(" (" + SHAKE_PRESET_DESCS[i] + ")")
										.setChatStyle(new ChatStyle().setColor(isDarkRow ? EnumChatFormatting.GRAY : EnumChatFormatting.DARK_GRAY))
								)
						);
						isDarkRow = !isDarkRow;
					}
					sender.addChatMessage(new ChatComponentText(""));
					sender.addChatMessage(new ChatComponentText("Default parameters:").setChatStyle(header));
					sender.addChatMessage(new ChatComponentText("  range=25 intensity=4 curve=2 speed=4 duration=5 ease=expoOut"));
					sender.addChatMessage(new ChatComponentText("  blurExponent=2 blurDulling=16 bloomExponent=6 bloomDulling=16"));
					sender.addChatMessage(new ChatComponentText(""));
					sender.addChatMessage(new ChatComponentText("Use /hbmleaf eases to see all available eases.").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
					return;
				}
				List<EntityPlayerMP> players = resolvePlayers(sender, args[0]);
				args = shiftArgs(args, 1);
				BlockPos pos = null;
				if (args.length > 0 && isCoordinateToken(args[0])) {
					if (args.length < 3) {
						throw new WrongUsageException("/hbmleaf shake <player> [<x> <y> <z>] [params...]");
					}
					ChunkCoordinates coords = sender.getPlayerCoordinates();
					int x = (int) Math.floor(func_110666_a(sender, coords.posX, args[0]));
					int y = (int) Math.floor(func_110666_a(sender, coords.posY, args[1]));
					int z = (int) Math.floor(func_110666_a(sender, coords.posZ, args[2]));
					pos = new BlockPos(x, y, z);
					args = shiftArgs(args, 3);
				}
				for (EntityPlayerMP player : players) {
					ShakecamPacket packet = new ShakecamPacket(args).setPos(pos);
					LeafiaPacket._sendToClient(packet, player);
				}
			}

			@Override
			public List<String> tabComplete(ICommandSender sender, String[] args) {
				List<String> list = new ArrayList<>();
				if (args.length <= 1) {
					list.add("?");
					MinecraftServer srv = MinecraftServer.getServer();
					if (srv != null) {
						list.addAll(Arrays.asList(srv.getAllUsernames()));
					}
					return list;
				}
				if ("?".equals(args[0])) {
					return Collections.emptyList();
				}
				args = shiftArgs(args, 1);
				boolean showCoords = false;
				boolean showParams = true;
				if (args.length - 1 > 0) {
					if (isCoordinateToken(args[0]) && args.length <= 3) {
						showCoords = true;
						showParams = false;
					}
				} else {
					showCoords = true;
				}
				if (showCoords) {
					ChunkCoordinates coords = sender.getPlayerCoordinates();
					if (coords != null) {
						switch (args.length - 1) {
							case 0: list.add(String.valueOf(coords.posX)); break;
							case 1: list.add(String.valueOf(coords.posY)); break;
							case 2: list.add(String.valueOf(coords.posZ)); break;
						}
					}
				}
				if (showParams) {
					list.add("type=simple");
					list.add("type=smooth");
					for (String preset : SHAKE_PRESETS) {
						list.add("preset=" + preset);
					}
					for (String s : SHAKE_NUMERICS) {
						list.add(s + "=");
						list.add(s + "+");
						list.add(s + "-");
						list.add(s + "*");
						list.add(s + "/");
					}
					for (String s : LeafiaEase.listEasesForCommands()) {
						list.add("ease=" + s);
					}
					list.add("ease=none");
				}
				return list;
			}
		});

		registerSubcommand("field", new Subcommand() {
			@Override
			public void execute(ICommandSender sender, String[] args) throws CommandException {
				if (!LeafiaDebug.isDevEnv) {
					throw new WrongUsageException("LeafiaDebug.isDevEnv has to be true to use this command!");
				}
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf field <class> <field> [newValue]");
				}
				Class<?> cl = null;
				for (DebugTargetClass c : DebugTargetClass.list) {
					if (c.target.getSimpleName().equalsIgnoreCase(args[0])) {
						cl = c.target;
						break;
					}
				}
				if (cl == null) {
					throw new WrongUsageException(args[0] + " is not a valid /hbmleaf field target");
				}
				args = shiftArgs(args, 1);
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf field <class> <field> [newValue]");
				}
				Field field;
				try {
					field = cl.getDeclaredField(args[0]);
				} catch (NoSuchFieldException e) {
					throw new WrongUsageException("Field " + args[0] + " doesn't exist for class " + cl.getSimpleName());
				}
				if (!Modifier.isStatic(field.getModifiers())) {
					throw new WrongUsageException("Field " + field.getName() + " is not static");
				}
				args = shiftArgs(args, 1);
				try {
					if (args.length < 1) {
						notifyListener(sender, cl.getSimpleName() + "." + field.getName() + " = " + field.get(null));
					} else {
						Object arg = args[0];
						if (field.getType() == Byte.class || field.getType() == byte.class) arg = Byte.parseByte(args[0]);
						else if (field.getType() == Short.class || field.getType() == short.class) arg = Short.parseShort(args[0]);
						else if (field.getType() == Integer.class || field.getType() == int.class) arg = Integer.parseInt(args[0]);
						else if (field.getType() == Long.class || field.getType() == long.class) arg = Long.parseLong(args[0]);
						else if (field.getType() == Float.class || field.getType() == float.class) arg = Float.parseFloat(args[0]);
						else if (field.getType() == Double.class || field.getType() == double.class) arg = Double.parseDouble(args[0]);
						else if (field.getType() == Boolean.class || field.getType() == boolean.class) arg = Boolean.parseBoolean(args[0]);
						field.set(null, arg);
						notifyListener(sender, cl.getSimpleName() + "." + field.getName() + " set to " + arg);
					}
				} catch (IllegalAccessException ignored) {
					throw new WrongUsageException("Field " + field.getName() + " couldn't be accessed");
				} catch (Exception e) {
					throw new WrongUsageException(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
				}
			}

			@Override
			public List<String> tabComplete(ICommandSender sender, String[] args) {
				if (!LeafiaDebug.isDevEnv) return Collections.emptyList();
				List<String> list = new ArrayList<>();
				if (args.length <= 1) {
					for (DebugTargetClass cl : DebugTargetClass.list) {
						list.add(cl.target.getSimpleName());
					}
					return list;
				}
				if (args.length == 2) {
					for (DebugTargetClass cl : DebugTargetClass.list) {
						if (cl.target.getSimpleName().equalsIgnoreCase(args[0])) {
							for (Field f : cl.target.getDeclaredFields()) {
								if (Modifier.isStatic(f.getModifiers()) && Modifier.isPublic(f.getModifiers())) {
									list.add(f.getName());
								}
							}
							break;
						}
					}
				}
				return list;
			}
		});
	}

	private static boolean isCoordinateToken(String token) {
		return token != null && (token.matches("-?\\d+(\\.\\d+)?") || token.startsWith("~"));
	}

	private static void ensureSubcommandsRegistered() {
		if (!SUBCOMMANDS.containsKey("torex")) {
			Wave4CommandsHelper.register();
		}
	}

	private static CommandLeaf instance;

	public CommandLeaf() {
		instance = this;
	}

	public static void notifyListener(ICommandSender sender, String msg, Object... args) {
		if (instance != null) {
			func_152373_a(sender, instance, msg, args);
		} else {
			sender.addChatMessage(new ChatComponentText(String.format(msg, args)));
		}
	}

	public static void registerSubcommand(String name, Subcommand subcommand) {
		SUBCOMMANDS.put(name, subcommand);
	}

	public static String[] shiftArgs(String[] args, int n) {
		if (n >= args.length) return new String[0];
		String[] argsOut = new String[args.length - n];
		System.arraycopy(args, n, argsOut, 0, args.length - n);
		return argsOut;
	}

	private static List<EntityPlayerMP> resolvePlayers(ICommandSender sender, String selector) throws CommandException {
		EntityPlayerMP[] matched = PlayerSelector.matchPlayers(sender, selector);
		List<EntityPlayerMP> players = new ArrayList<>();
		if (matched != null) {
			Collections.addAll(players, matched);
		} else {
			players.add(getPlayer(sender, selector));
		}
		return players;
	}

	private static IChatComponent genSuggestion(String c, boolean darkRow) {
		ChatComponentText compo = new ChatComponentText("  " + c);
		ChatStyle style = new ChatStyle()
			.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Click to try out")))
			.setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, c))
			.setColor(darkRow ? EnumChatFormatting.DARK_GRAY : EnumChatFormatting.GRAY);
		return compo.setChatStyle(style);
	}

	@Override
	public String getCommandName() {
		return "hbmleaf";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "myaaaaa";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	@SuppressWarnings("rawtypes")
	public List addTabCompletionOptions(ICommandSender sender, String[] args) {
		ensureSubcommandsRegistered();
		if (args.length == 0) {
			return Collections.emptyList();
		}
		String lastArg = args[args.length - 1];
		List<String> candidates = new ArrayList<>();
		if (args.length == 1) {
			for (String key : SUBCOMMANDS.keySet()) {
				if ("field".equals(key) && !LeafiaDebug.isDevEnv) continue;
				candidates.add("visualizer".equals(key) ? "AAvisualizer" : key);
			}
			Collections.sort(candidates, new Comparator<String>() {
				@Override
				public int compare(String a, String b) {
					return a.compareTo(b);
				}
			});
			for (int i = 0; i < candidates.size(); i++) {
				if ("AAvisualizer".equals(candidates.get(i))) {
					candidates.set(i, "visualizer");
				}
			}
		} else {
			Subcommand sub = SUBCOMMANDS.get(args[0]);
			if (sub != null) {
				candidates.addAll(sub.tabComplete(sender, shiftArgs(args, 1)));
			}
		}
		List<String> filtered = new ArrayList<>();
		for (String candidate : candidates) {
			if (candidate != null && doesStringStartWith(lastArg, candidate)) {
				filtered.add(candidate);
			}
		}
		return filtered;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		ensureSubcommandsRegistered();
		if (args.length == 0) {
			throw new WrongUsageException(getCommandUsage(sender));
		}
		Subcommand sub = SUBCOMMANDS.get(args[0]);
		if (sub == null) {
			throw new WrongUsageException("Unknown subcommand: " + args[0]);
		}
		sub.execute(sender, shiftArgs(args, 1));
	}
}
