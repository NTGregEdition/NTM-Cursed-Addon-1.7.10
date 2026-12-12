package com.ntmcursed.commands;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CommandLeaf;
import com.ntmcursed.CommandLeaf.DebugTargetClass;
import com.ntmcursed.CommandLeaf.Subcommand;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.effects.torex.LCETorex;
import com.ntmcursed.contents.gear.wands.ItemWandV;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.Item;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registers Wave 4 {@code /hbmleaf} subcommands ({@code torex}, {@code visualizer}, {@code wand})
 * and debug field targets without modifying {@link CommandLeaf}.
 */
public final class Wave4CommandsHelper {

	public interface WandBridge {
		int trySave(EntityPlayer player, String name);

		boolean tryRemove(EntityPlayer player);
	}

	/** Optional bridge populated if Saving Wand ({@code wand_leaf}) is registered. */
	public static WandBridge wandBridge = null;

	private static boolean registered = false;

	private Wave4CommandsHelper() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;

		DebugTargetClass.register(StructuralIntegrityHandler.class);

		CommandLeaf.registerSubcommand("torex", new TorexSubcommand());
		CommandLeaf.registerSubcommand("visualizer", new VisualizerSubcommand());
		CommandLeaf.registerSubcommand("wand", new WandSubcommand());
	}

	private static int parseCoord(ICommandSender sender, int baseCoord, String raw) throws CommandException {
		return MathHelper.floor_double(CommandBase.func_110666_a(sender, baseCoord, raw));
	}

	private static final class TorexSubcommand implements Subcommand {
		private static final String USAGE =
			"/hbmleaf torex statFac|statFacBale|statFacEndo <x> <y> <z> <scale> [sound]";

		@Override
		public void execute(ICommandSender sender, String[] args) throws CommandException {
			if (args.length < 1) {
				throw new WrongUsageException(USAGE);
			}
			if (args[0].startsWith("statFac")) {
				if (args.length < 5) {
					throw new WrongUsageException(USAGE);
				}
				ChunkCoordinates coords = sender.getPlayerCoordinates();
				double x = parseCoord(sender, coords.posX, args[1]);
				double y = parseCoord(sender, coords.posY, args[2]);
				double z = parseCoord(sender, coords.posZ, args[3]);
				float scale = (float) CommandBase.parseDouble(sender, args[4]);
				String key = args[0] + args.length;
				if ("statFac5".equals(key)) {
					LCETorex.statFac(sender.getEntityWorld(), x, y, z, scale);
				} else if ("statFacBale5".equals(key)) {
					LCETorex.statFacBale(sender.getEntityWorld(), x, y, z, scale);
				} else if ("statFacEndo5".equals(key)) {
					LCETorex.statFacEndo(sender.getEntityWorld(), x, y, z, scale);
				} else if ("statFac6".equals(key)) {
					LCETorex.statFac(sender.getEntityWorld(), x, y, z, scale, CommandBase.parseBoolean(sender, args[5]));
				} else if ("statFacBale6".equals(key)) {
					LCETorex.statFacBale(sender.getEntityWorld(), x, y, z, scale, CommandBase.parseBoolean(sender, args[5]));
				} else if ("statFacEndo6".equals(key)) {
					LCETorex.statFacEndo(sender.getEntityWorld(), x, y, z, scale, CommandBase.parseBoolean(sender, args[5]));
				} else {
					throw new WrongUsageException(USAGE);
				}
				CommandLeaf.notifyListener(sender, "commands.summon.success");
			} else {
				throw new WrongUsageException(USAGE);
			}
		}

		@Override
		public List<String> tabComplete(ICommandSender sender, String[] args) {
			List<String> list = new ArrayList<String>();
			if (args.length <= 1) {
				list.add("statFac");
				list.add("statFacBale");
				list.add("statFacEndo");
				return list;
			}
			if ("statFac".equals(args[0]) || "statFacBale".equals(args[0]) || "statFacEndo".equals(args[0])) {
				ChunkCoordinates coords = sender.getPlayerCoordinates();
				switch (args.length - 1) {
					case 1:
						list.add(String.valueOf(coords.posX));
						break;
					case 2:
						list.add(String.valueOf(coords.posY));
						break;
					case 3:
						list.add(String.valueOf(coords.posZ));
						break;
					case 4:
						list.add("1");
						break;
					case 5:
						list.add("true");
						list.add("false");
						break;
					default:
						break;
				}
			}
			return list;
		}
	}

	private static final class VisualizerSubcommand implements Subcommand {
		private static final String USAGE = "/hbmleaf visualizer select|remove|rename|side|teleport|display|exclude [...]";

		@Override
		public void execute(ICommandSender sender, String[] args) throws CommandException {
			if (args.length < 1) {
				throw new WrongUsageException(USAGE);
			}
			BlockPos selectPos = Tracker.selected;
			String sub = args[0];
			if ("select".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf visualizer select <watchLabel>");
				}
				if (!Tracker.getSubjects().containsValue(args[0])) {
					throw new CommandException("Watch " + args[0] + " does not exist");
				}
				Tracker.selected = Tracker.getSubjects().getKeyFor(args[0]);
				Tracker.notifySelectionChange();
				CommandLeaf.notifyListener(sender, "Moved selection to " + args[0]);
			} else if ("rename".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf visualizer rename <newName>");
				} else if (args.length < 2) {
					if (!Tracker.getSubjects().containsKey(Tracker.selected)) {
						throw new CommandException("Select watch by shift+right clicking a block with Debug Wand first!");
					}
				} else {
					if (!Tracker.getSubjects().containsValue(args[0])) {
						throw new CommandException("Watch " + args[0] + " does not exist");
					}
					selectPos = Tracker.getSubjects().getKeyFor(args[0]);
					args = CommandLeaf.shiftArgs(args, 1);
				}
				Tracker.getSubjects().put(selectPos, args[0]);
				CommandLeaf.notifyListener(sender, "Successfully renamed watch");
				Tracker.notifySubjectMapChanges(ItemWandV.remote);
			} else if ("remove".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					if (!Tracker.getSubjects().containsKey(Tracker.selected)) {
						throw new CommandException("Select watch by shift+right clicking a block with Debug Wand first!");
					}
				} else {
					if (!Tracker.getSubjects().containsValue(args[0])) {
						throw new CommandException("Watch " + args[0] + " does not exist");
					}
					selectPos = Tracker.getSubjects().getKeyFor(args[0]);
				}
				Tracker.getSubjects().remove(selectPos);
				if (selectPos != null && selectPos.equals(Tracker.selected)) {
					Tracker.selected = null;
					Tracker.notifySelectionChange();
				}
				CommandLeaf.notifyListener(sender, "Successfully removed watch");
				Tracker.notifySubjectMapChanges(ItemWandV.remote);
			} else if ("teleport".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				EntityPlayerMP player = CommandBase.getCommandSenderAsPlayer(sender);
				if (args.length < 1) {
					if (!Tracker.getSubjects().containsKey(Tracker.selected)) {
						throw new WrongUsageException("/hbmleaf visualizer teleport [watchLabel]");
					}
					player.setPositionAndUpdate(Tracker.selected.getX() + 0.5D, Tracker.selected.getY() + 0.5D, Tracker.selected.getZ() + 0.5D);
				} else {
					if (!Tracker.getSubjects().containsValue(args[0])) {
						throw new CommandException("Watch " + args[0] + " does not exist");
					}
					BlockPos pos = Tracker.getSubjects().getKeyFor(args[0]);
					player.setPositionAndUpdate(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
				}
			} else if ("side".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf visualizer side remote|server");
				}
				LeafiaDebug.flagDebug();
				boolean remote;
				if ("remote".equals(args[0])) {
					remote = true;
				} else if ("server".equals(args[0])) {
					remote = false;
				} else {
					throw new WrongUsageException("/hbmleaf visualizer side remote|server");
				}
				LeafiaDebug.debugLog(sender.getEntityWorld(), "New watches will be created on " + (remote ? "remote" : "server"));
				ItemWandV.remote = remote;
				Tracker.changeSide(remote);
			} else if ("display".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf visualizer display all|first|last|step|trailer");
				}
				Tracker.stepperEnabled = false;
				Tracker.trailerEnabled = false;
				Tracker.priorityMode = 0;
				String mode = args[0];
				if ("all".equals(mode)) {
					CommandLeaf.notifyListener(sender, "Updated visualizer display mode");
				} else if ("first".equals(mode)) {
					Tracker.priorityMode = 1;
					CommandLeaf.notifyListener(sender, "Updated visualizer display mode");
				} else if ("last".equals(mode)) {
					Tracker.priorityMode = 2;
					CommandLeaf.notifyListener(sender, "Updated visualizer display mode");
				} else if ("step".equals(mode)) {
					Tracker.stepperEnabled = true;
					sender.addChatMessage(new ChatComponentText("=== STEPPER MODE ===")
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE)));
					sender.addChatMessage(new ChatComponentText("  ")
						.appendSibling(new ChatComponentText("[CHANGE SPEED]").setChatStyle(
							new ChatStyle()
								.setColor(EnumChatFormatting.GRAY)
								.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Change speed in ticks, or pause it. (Default 65, set 0 to pause)")))
								.setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/hbmleaf visualizer stepper delay 65"))
						)));
					sender.addChatMessage(new ChatComponentText("  ")
						.appendSibling(new ChatComponentText("[<<]").setChatStyle(
							new ChatStyle()
								.setColor(EnumChatFormatting.DARK_GRAY)
								.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Previous step")))
								.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer stepper previous"))
						))
						.appendSibling(new ChatComponentText("  "))
						.appendSibling(new ChatComponentText("[>>]").setChatStyle(
							new ChatStyle()
								.setColor(EnumChatFormatting.DARK_GRAY)
								.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Next step")))
								.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer stepper next"))
						)));
					sender.addChatMessage(new ChatComponentText(""));
					sender.addChatMessage(new ChatComponentText("  ")
						.appendSibling(new ChatComponentText("[RESTART]").setChatStyle(
							new ChatStyle()
								.setColor(EnumChatFormatting.DARK_RED)
								.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Record another tick")))
								.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer stepper reset"))
						)));
				} else if ("trailer".equals(mode)) {
					Tracker.trailerEnabled = true;
					sender.addChatMessage(new ChatComponentText("=== TRAILER MODE ===")
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
					sender.addChatMessage(new ChatComponentText("  ")
						.appendSibling(new ChatComponentText("[TOGGLE VISIBILITY]").setChatStyle(
							new ChatStyle()
								.setColor(EnumChatFormatting.GRAY)
								.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Toggle visibility of trailing visualizers")))
								.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer trailer togglevis"))
						)));
					sender.addChatMessage(new ChatComponentText(""));
					sender.addChatMessage(new ChatComponentText("  ")
						.appendSibling(new ChatComponentText("[CLEAR]").setChatStyle(
							new ChatStyle()
								.setColor(EnumChatFormatting.DARK_RED)
								.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Record another tick")))
								.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer trailer clear"))
						)));
				} else {
					throw new WrongUsageException("/hbmleaf visualizer display all|first|last|step|trailer");
				}
			} else if ("stepper".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					return;
				}
				if ("previous".equals(args[0])) {
					Tracker.stepperIndex = Math.max(Tracker.stepperIndex - 1, 0);
					Tracker.stepDelay = 0;
				} else if ("next".equals(args[0])) {
					Tracker.stepperIndex = Math.min(Tracker.stepperIndex + 1, Tracker.stepperTraces.size());
					Tracker.stepDelay = 0;
				} else if ("delay".equals(args[0])) {
					args = CommandLeaf.shiftArgs(args, 1);
					if (args.length < 1) {
						return;
					}
					Tracker.stepDelay = CommandBase.parseInt(sender, args[0]);
					CommandLeaf.notifyListener(sender, "Visualizer will now advance step every " + Tracker.stepDelay + " ticks");
				} else if ("reset".equals(args[0])) {
					Tracker.resetStepper();
					Tracker.stepDelay = 65;
				}
			} else if ("trailer".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					return;
				}
				if ("clear".equals(args[0])) {
					Tracker.trailerEnabledCurrent = false;
				} else if ("togglevis".equals(args[0])) {
					Tracker.trailerOpaqueTrails = !Tracker.trailerOpaqueTrails;
				}
			} else if ("exclude".equals(sub)) {
				args = CommandLeaf.shiftArgs(args, 1);
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf visualizer exclude add|remove|clear");
				}
				if (!Tracker.getSubjects().containsKey(Tracker.selected)) {
					throw new CommandException("Select watch by shift+right clicking a block with Debug Wand first!");
				}
				LeafiaSet<String> profiles = null;
				if ("add".equals(args[0])) {
					args = CommandLeaf.shiftArgs(args, 1);
					if (args.length < 1) {
						profiles = Tracker.getShownProfiles(Tracker.selected);
						sender.addChatMessage(new ChatComponentText("Specify profiles to exclude from visualizer")
							.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
						sender.addChatMessage(new ChatComponentText("Currently visible:")
							.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GRAY)));
					} else {
						Tracker.getBlacklistedProfiles(Tracker.selected).add(args[0]);
					}
				} else if ("remove".equals(args[0])) {
					args = CommandLeaf.shiftArgs(args, 1);
					profiles = Tracker.getBlacklistedProfiles(Tracker.selected);
					if (args.length < 1) {
						sender.addChatMessage(new ChatComponentText("Specify hidden profiles to remove from blacklist")
							.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
						sender.addChatMessage(new ChatComponentText("Currently hidden:")
							.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GRAY)));
					} else {
						if (!profiles.contains(args[0])) {
							throw new CommandException("Profile " + args[0] + " does not exist in blacklist");
						}
						profiles.remove(args[0]);
					}
				} else if ("toggle".equals(args[0])) {
					args = CommandLeaf.shiftArgs(args, 1);
					if (args.length < 1) {
						return;
					}
					LeafiaSet<String> blacklist = Tracker.getBlacklistedProfiles(Tracker.selected);
					if (!blacklist.contains(args[0])) {
						blacklist.add(args[0]);
					} else {
						blacklist.remove(args[0]);
					}
				} else if ("clear".equals(args[0])) {
					Tracker.getBlacklistedProfiles(Tracker.selected).clear();
					CommandLeaf.notifyListener(sender, "Blacklist cleared");
				}
				if (profiles != null) {
					for (String profile : profiles) {
						sender.addChatMessage(new ChatComponentText("  ")
							.appendSibling(new ChatComponentText(profile).setChatStyle(
								new ChatStyle()
									.setColor(EnumChatFormatting.DARK_GRAY)
									.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Click to toggle")))
									.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer exclude toggle " + profile))
							)));
					}
				}
			} else {
				throw new WrongUsageException(USAGE);
			}
		}

		@Override
		public List<String> tabComplete(ICommandSender sender, String[] args) {
			List<String> list = new ArrayList<String>();
			if (args.length <= 1) {
				list.add("select");
				list.add("remove");
				list.add("rename");
				list.add("side");
				list.add("teleport");
				list.add("display");
				list.add("exclude");
				return list;
			}
			String sub = args[0];
			if ("select".equals(sub) || "remove".equals(sub) || "rename".equals(sub) || "teleport".equals(sub)) {
				String[] rest = CommandLeaf.shiftArgs(args, 1);
				if (rest.length <= 1) {
					list.addAll(Tracker.getSubjects().values());
				}
			} else if ("side".equals(sub)) {
				if (args.length <= 2) {
					list.add("server");
					list.add("remote");
				}
			} else if ("display".equals(sub)) {
				if (args.length <= 2) {
					list.add("all");
					list.add("first");
					list.add("last");
					list.add("step");
					list.add("trailer");
				}
			} else if ("exclude".equals(sub)) {
				String[] rest = CommandLeaf.shiftArgs(args, 1);
				if (rest.length <= 1) {
					list.add("add");
					list.add("remove");
					list.add("clear");
				} else if ("add".equals(rest[0])) {
					list.addAll(Tracker.getShownProfiles(Tracker.selected));
				} else if ("remove".equals(rest[0])) {
					list.addAll(Tracker.getBlacklistedProfiles(Tracker.selected));
				}
			}
			return list;
		}
	}

	private static final class WandSubcommand implements Subcommand {
		@Override
		public void execute(ICommandSender sender, String[] args) throws CommandException {
			if (args.length < 1) {
				throw new WrongUsageException("/hbmleaf wand save|remove");
			}
			EntityPlayerMP player = CommandBase.getCommandSenderAsPlayer(sender);
			if ("save".equals(args[0])) {
				String[] rest = CommandLeaf.shiftArgs(args, 1);
				if (rest.length < 1) {
					throw new WrongUsageException("/hbmleaf wand save <name>");
				}
				int status = trySave(player, rest[0]);
				switch (status) {
					case 0:
						CommandLeaf.notifyListener(sender, "Saving structure! This might lag af");
						break;
					case 1:
						throw new CommandException("You must be holding Saving Wand in hand to use this command");
					case 2:
						throw new CommandException("You must have area selected with your Saving Wand");
					case 3:
						throw new CommandException("Server error");
					case 4:
						throw new CommandException("Saving Wand is not registered");
					default:
						throw new CommandException("Unknown error!! myaw");
				}
			} else if ("remove".equals(args[0])) {
				if (tryRemove(player)) {
					CommandLeaf.notifyListener(sender, "Successfully removed selection area");
				} else {
					throw new CommandException("You must be holding Saving Wand in hand to use this command");
				}
			} else {
				throw new WrongUsageException("/hbmleaf wand save|remove");
			}
		}

		private static int trySave(EntityPlayer player, String name) {
			if (wandBridge != null) {
				return wandBridge.trySave(player, name);
			}
			Item item = GameRegistry.findItem(CursedAddon.MODID, "wand_leaf");
			if (item != null) {
				try {
					Method m = item.getClass().getMethod("trySave", EntityPlayer.class, String.class);
					Object res = m.invoke(item, player, name);
					if (res instanceof Integer) {
						return ((Integer) res).intValue();
					}
				} catch (Exception ignored) {
				}
			}
			return 4;
		}

		private static boolean tryRemove(EntityPlayer player) {
			if (wandBridge != null) {
				return wandBridge.tryRemove(player);
			}
			Item item = GameRegistry.findItem(CursedAddon.MODID, "wand_leaf");
			if (item != null) {
				try {
					Method m = item.getClass().getMethod("tryRemove", EntityPlayer.class);
					Object res = m.invoke(item, player);
					if (res instanceof Boolean) {
						return ((Boolean) res).booleanValue();
					}
				} catch (Exception ignored) {
				}
			}
			return false;
		}

		@Override
		public List<String> tabComplete(ICommandSender sender, String[] args) {
			if (args.length <= 1) {
				List<String> list = new ArrayList<String>();
				list.add("save");
				list.add("remove");
				return list;
			}
			return Collections.emptyList();
		}
	}
}
