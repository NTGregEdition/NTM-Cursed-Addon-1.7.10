package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CommandLeaf;
import com.ntmcursed.CommandLeaf.Subcommand;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.debug.blackhole_test.DebugBHBlock;
import com.ntmcursed.contents.debug.blackhole_test.DebugBHTE;
import com.ntmcursed.contents.debug.circle_test.CircleTestBlock;
import com.ntmcursed.contents.debug.explosion_test.DebugBoomBlock;
import com.ntmcursed.contents.debug.ff_test.source.DebugSourceBlock;
import com.ntmcursed.contents.debug.ff_test.source.DebugSourceTE;
import com.ntmcursed.contents.debug.ff_test.tank.DebugTankBlock;
import com.ntmcursed.contents.debug.ff_test.tank.DebugTankTE;
import com.ntmcursed.contents.debug.fluid_voider.VoiderBlock;
import com.ntmcursed.contents.debug.fluid_voider.VoiderTE;
import com.ntmcursed.contents.debug.rbmk_jet.DebugRBMKJetEmitter;
import com.ntmcursed.contents.debug.render_test.DebugRenderTestBlock;
import com.ntmcursed.contents.debug.render_test.DebugRenderTestTE;
import com.ntmcursed.contents.debug.tom_test.TomTest;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.advisor.AdvisorItem;
import com.ntmcursed.contents.gear.ntmfbottle.ItemNTMFBottle;
import com.ntmcursed.contents.gear.utility.fuzzy.FuzzyIdentifierItem;
import com.ntmcursed.contents.gear.utility.radglasses.RadGlassesItem;
import com.ntmcursed.contents.gear.wands.ItemWandLoading;
import com.ntmcursed.contents.gear.wands.ItemWandSaving;
import com.ntmcursed.contents.gear.wands.ItemWandV;
import com.ntmcursed.contents.gear.wands.NTMStructBuffer.StructLoader;
import com.ntmcursed.contents.potion.LeafiaPotion;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.gui.DummyContainer;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.hooks.EarlyMixinHooks.JukeboxOverrideHandler;
import com.ntmcursed.hooks.bombs.HazardHooks;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.BottleChecker;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Registrar for Wave 4B: Advisor, Utility Gear, NTMF Bottle, Wands, Debug Blocks, and Digamma Record.
 */
public final class Wave4GearRegistrar {
	public static final int GUI_ID_ADVISOR = 370;
	public static final int GUI_ID_ADVISOR_READ = 371;

	public interface ClientGuiBridge {
		Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z);
	}

	public static ClientGuiBridge clientGuiBridge;

	// Items
	public static Item advisor;
	public static Item fuzzy_identifier;
	public static Item radglasses;
	public static Item ntmfbottle;
	public static Item wand_v;
	public static ItemWandSaving wand_leaf;
	public static Item wand_l;
	public static ItemRecord record_digamma;

	// Debug TestBlocks
	public static Block test_ff_source;
	public static Block test_ff_tank;
	public static Block test_boom;
	public static Block test_rbmk_jet;
	public static Block test_blackhole_render;
	public static Block test_fluid_voider;
	public static Block test_render;
	public static Block test_tom;
	public static Block test_circle;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean assemblerListenerRegistered = false;

	private Wave4GearRegistrar() {
	}

	public static class DigammaRecord extends ItemRecord {
		public DigammaRecord(String recordName) {
			super(recordName);
			this.setUnlocalizedName("record_" + recordName);
			this.setTextureName("record_11");
			this.setCreativeTab(null);
		}

		@Override
		public String getRecordNameLocal() {
			return EnumChatFormatting.OBFUSCATED + "digma balls" + EnumChatFormatting.RESET;
		}

		@Override
		public ResourceLocation getRecordResource(String name) {
			return new ResourceLocation(CursedSoundNames.DIGAMMA_RECORD);
		}
	}

	public static void preInit() {
		if (preInited) {
			return;
		}
		preInited = true;

		// Items
		advisor = new AdvisorItem("advisor").setCreativeTab(MainRegistry.consumableTab);
		fuzzy_identifier = new FuzzyIdentifierItem("fuzzy_identifier").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab);
		radglasses = new RadGlassesItem(ArmorMaterial.IRON, 0, 0, "radglasses").setMaxStackSize(1);
		ntmfbottle = new ItemNTMFBottle("ntmfbottle");
		wand_v = new ItemWandV("wand_v", "wands/wand_v").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab);
		wand_leaf = (ItemWandSaving) new ItemWandSaving("wand_leaf", "wands/wand_leaf").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab);
		wand_l = new ItemWandLoading("wand_l", "wands/wand_loading").setMaxStackSize(1).setCreativeTab(MainRegistry.consumableTab);
		record_digamma = new DigammaRecord("digamma");

		GameRegistry.registerItem(advisor, "advisor");
		GameRegistry.registerItem(fuzzy_identifier, "fuzzy_identifier");
		GameRegistry.registerItem(radglasses, "radglasses");
		GameRegistry.registerItem(ntmfbottle, "ntmfbottle");
		GameRegistry.registerItem(wand_v, "wand_v");
		GameRegistry.registerItem(wand_leaf, "wand_leaf");
		GameRegistry.registerItem(wand_l, "wand_l");
		GameRegistry.registerItem(record_digamma, "record_digamma");

		// Debug Blocks
		test_ff_source = new DebugSourceBlock(Material.anvil, "test_ff_source");
		test_ff_tank = new DebugTankBlock(Material.anvil, "test_ff_tank");
		test_boom = new DebugBoomBlock(Material.anvil, "test_boom");
		test_rbmk_jet = new DebugRBMKJetEmitter(Material.anvil, "test_rbmk_jet");
		test_blackhole_render = new DebugBHBlock(Material.anvil, "test_blackhole_render");
		test_fluid_voider = new VoiderBlock(Material.anvil, "test_fluid_voider");
		test_render = new DebugRenderTestBlock(Material.anvil, "test_render");
		test_tom = new TomTest(Material.anvil, "test_tom");
		test_circle = new CircleTestBlock(Material.anvil, "test_circle");

		GameRegistry.registerBlock(test_ff_source, ItemBlockBase.class, "test_ff_source");
		GameRegistry.registerBlock(test_ff_tank, ItemBlockBase.class, "test_ff_tank");
		GameRegistry.registerBlock(test_boom, ItemBlockBase.class, "test_boom");
		GameRegistry.registerBlock(test_rbmk_jet, ItemBlockBase.class, "test_rbmk_jet");
		GameRegistry.registerBlock(test_blackhole_render, ItemBlockBase.class, "test_blackhole_render");
		GameRegistry.registerBlock(test_fluid_voider, ItemBlockBase.class, "test_fluid_voider");
		GameRegistry.registerBlock(test_render, ItemBlockBase.class, "test_render");
		GameRegistry.registerBlock(test_tom, ItemBlockBase.class, "test_tom");
		GameRegistry.registerBlock(test_circle, ItemBlockBase.class, "test_circle");

		// TileEntities
		GameRegistry.registerTileEntity(DebugSourceTE.class, "ntmcursed_test_ff_source");
		GameRegistry.registerTileEntity(DebugTankTE.class, "ntmcursed_test_ff_tank");
		GameRegistry.registerTileEntity(DebugBHTE.class, "ntmcursed_test_blackhole_render");
		GameRegistry.registerTileEntity(VoiderTE.class, "ntmcursed_test_fluid_voider");
		GameRegistry.registerTileEntity(DebugRenderTestTE.class, "ntmcursed_test_render");

		// Reserved packet IDs 42..45 (uses 42 C2S, 43 S2C)
		Wave4GearPackets.register();

		// Wire common hooks immediately
		LeafiaDebug.debugWandItems.add(wand_v);
		StructLoader.init();

		CursedFluidCompat.bottleChecker = new BottleChecker() {
			@Override
			public boolean isBottle(Item item) {
				return item == ntmfbottle;
			}

			@Override
			public boolean isValidFluid(FluidType type) {
				return ItemNTMFBottle.isValidFluid(type);
			}

			@Override
			public Item getBottleItem() {
				return ntmfbottle;
			}
		};

		LeafiaServerListener.HandlerServer.advisorItem = new Supplier<Item>() {
			@Override
			public Item get() {
				return advisor;
			}
		};

		LeafiaPotion.advisorWarningHook = new BiConsumer<EntityPlayer, Integer>() {
			@Override
			public void accept(EntityPlayer player, Integer amplifier) {
				if (amplifier != null) {
					if (amplifier == 1) {
						Wave4GearPackets.sendAdvisorWarning(player, 1);
					} else if (amplifier >= 2) {
						Wave4GearPackets.sendAdvisorWarning(player, 2);
					}
				}
			}
		};

		HazardHooks.hotWarningCallback = new Consumer<EntityPlayer>() {
			@Override
			public void accept(EntityPlayer player) {
				Wave4GearPackets.sendAdvisorWarning(player, 0);
			}
		};

		EarlyMixinHooks.registerJukeboxOverrideHandler(new JukeboxOverrideHandler() {
			@Override
			public boolean onJukeboxPlay(World world, EntityPlayer player, int x, int y, int z, int data) {
				int digammaId = Item.getIdFromItem(record_digamma);
				if (EarlyMixinHooks.isDigammaBiome(world.getBiomeGenForCoords(x, z)) && data != 0 && data != digammaId) {
					world.playAuxSFXAtEntity(null, 1005, x, y, z, digammaId);
					return true;
				}
				return false;
			}
		});
	}

	public static void init() {
		if (inited) {
			return;
		}
		inited = true;

		registerCraftingRecipes();
		registerAssemblerListener();
		registerCommandSubcommands();
	}

	public static void postInit() {
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		Wave4GearClient.initClient();
	}

	public static Object provideServerGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id == GUI_ID_ADVISOR || id == GUI_ID_ADVISOR_READ) {
			AdvisorItem.setCover(player, true);
			return new DummyContainer();
		}
		return null;
	}

	public static Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		return clientGuiBridge != null ? clientGuiBridge.provideClientGui(id, player, world, x, y, z) : null;
	}

	private static void registerCraftingRecipes() {
		CraftingManager.addRecipeAuto(
				new ItemStack(fuzzy_identifier, 1),
				"=  ", "@CS", "@MP",
				'@', OreDictManager.GOLD.wireFine(),
				'P', OreDictManager.ANY_PLASTIC.ingot(),
				'=', new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal()),
				'M', ModItems.motor_desh,
				'C', ModItems.coil_gold,
				'S', ModItems.screwdriver_desh
		);
		CraftingManager.addRecipeAuto(
				new ItemStack(radglasses, 1),
				"I I", "GPG", " C ",
				'C', new ItemStack(ModItems.circuit, 1, EnumCircuitType.ADVANCED.ordinal()),
				'I', OreDictManager.ANY_RUBBER.ingot(),
				'G', Blocks.glass_pane,
				'P', OreDictManager.ANY_PLASTIC.ingot()
		);
	}

	private static void registerAssemblerListener() {
		if (!assemblerListenerRegistered) {
			assemblerListenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("AssemblyMachineRecipes".equals(className)) {
						applyAssemblerRecipes();
					}
				}
			});
		}
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes instance = AssemblyMachineRecipes.INSTANCE;
		if (instance == null) {
			return;
		}
		registerAssembler(
				instance,
				"ass.leafia.advisor",
				20,
				50L,
				new ItemStack(advisor),
				new OreDictStack(OreDictManager.ANY_PLASTIC.ingot(), 2),
				new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BASIC),
				new ComparableStack(Blocks.stone_button, 1)
		);
	}

	private static void registerAssembler(AssemblyMachineRecipes instance, String id, int duration, long power, ItemStack output, AStack... inputs) {
		if (instance.recipeNameMap.containsKey(id)) {
			return;
		}
		instance.register(new GenericRecipe(id).setup(duration, power).outputItems(output).inputItems(inputs));
	}

	private static void registerCommandSubcommands() {
		CommandLeaf.registerSubcommand("wand", new Subcommand() {
			@Override
			public void execute(ICommandSender sender, String[] args) throws CommandException {
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf wand save|remove");
				}
				String action = args[0];
				args = CommandLeaf.shiftArgs(args, 1);
				if ("save".equals(action)) {
					if (args.length < 1) {
						throw new WrongUsageException("/hbmleaf wand save <name>");
					}
					int status = wand_leaf.trySave(CommandBase.getCommandSenderAsPlayer(sender), args[0]);
					switch (status) {
						case 0:
							CommandLeaf.notifyListener(sender, "Saving structure! This might lag af");
							break;
						case 1:
							throw new CommandException("You must have Saving Wand in your hand to use this command");
						case 2:
							throw new CommandException("You must have area selected with your Saving Wand");
						case 3:
							throw new CommandException("Server error");
						default:
							throw new CommandException("Unknown error!! myaw");
					}
				} else if ("remove".equals(action)) {
					if (wand_leaf.tryRemove(CommandBase.getCommandSenderAsPlayer(sender))) {
						CommandLeaf.notifyListener(sender, "Successfully removed selection area");
					} else {
						throw new CommandException("You must have Saving Wand in your hand to use this command");
					}
				} else {
					throw new WrongUsageException("/hbmleaf wand save|remove");
				}
			}

			@Override
			public List<String> tabComplete(ICommandSender sender, String[] args) {
				if (args.length <= 1) {
					return CommandBase.getListOfStringsMatchingLastWord(args, "save", "remove");
				}
				return Collections.emptyList();
			}
		});

		CommandLeaf.registerSubcommand("visualizer", new Subcommand() {
			@Override
			public void execute(ICommandSender sender, String[] args) throws CommandException {
				if (args.length < 1) {
					throw new WrongUsageException("/hbmleaf visualizer select|remove|rename|side|teleport|display|stepper|trailer|exclude [...]");
				}
				String sub = args[0];
				args = CommandLeaf.shiftArgs(args, 1);
				BlockPos selectPos = Tracker.selected;
				if ("select".equals(sub)) {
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
					if (args.length < 1) {
						throw new WrongUsageException("/hbmleaf visualizer rename <newName>");
					}
					if (args.length < 2) {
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
					EntityPlayer player = CommandBase.getCommandSenderAsPlayer(sender);
					if (args.length < 1) {
						if (!Tracker.getSubjects().containsKey(Tracker.selected)) {
							throw new WrongUsageException("/hbmleaf visualizer teleport [watchLabel]");
						}
						player.setPositionAndUpdate(Tracker.selected.getX() + 0.5D, Tracker.selected.getY() + 0.5D, Tracker.selected.getZ() + 0.5D);
					} else {
						if (!Tracker.getSubjects().containsValue(args[0])) {
							throw new CommandException("Watch " + args[0] + " does not exist");
						}
						BlockPos target = Tracker.getSubjects().getKeyFor(args[0]);
						player.setPositionAndUpdate(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
					}
				} else if ("side".equals(sub)) {
					if (args.length < 1) {
						throw new WrongUsageException("/hbmleaf visualizer side remote|server");
					}
					LeafiaDebug.flagDebug();
					boolean isRemote;
					if ("remote".equals(args[0])) {
						isRemote = true;
					} else if ("server".equals(args[0])) {
						isRemote = false;
					} else {
						throw new WrongUsageException("/hbmleaf visualizer side remote|server");
					}
					LeafiaDebug.debugLog(sender.getEntityWorld(), "New watches will be created on " + (isRemote ? "remote" : "server"));
					ItemWandV.remote = isRemote;
					Tracker.changeSide(isRemote);
				} else if ("display".equals(sub)) {
					if (args.length < 1) {
						throw new WrongUsageException("/hbmleaf visualizer display all|first|last|step|trailer");
					}
					Tracker.stepperEnabled = false;
					Tracker.trailerEnabled = false;
					Tracker.priorityMode = 0;
					if ("all".equals(args[0])) {
						CommandLeaf.notifyListener(sender, "Updated visualizer display mode");
					} else if ("first".equals(args[0])) {
						Tracker.priorityMode = 1;
						CommandLeaf.notifyListener(sender, "Updated visualizer display mode");
					} else if ("last".equals(args[0])) {
						Tracker.priorityMode = 2;
						CommandLeaf.notifyListener(sender, "Updated visualizer display mode");
					} else if ("step".equals(args[0])) {
						Tracker.stepperEnabled = true;
						sender.addChatMessage(new ChatComponentText("=== STEPPER MODE ===")
								.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE)));
						sender.addChatMessage(new ChatComponentText("  ")
								.appendSibling(new ChatComponentText("[CHANGE SPEED]").setChatStyle(new ChatStyle()
										.setColor(EnumChatFormatting.GRAY)
										.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
												new ChatComponentText("Change speed in ticks, or pause it. (Default 65, set 0 to pause)")))
										.setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/hbmleaf visualizer stepper delay 65")))));
						sender.addChatMessage(new ChatComponentText("  ")
								.appendSibling(new ChatComponentText("[<<]").setChatStyle(new ChatStyle()
										.setColor(EnumChatFormatting.DARK_GRAY)
										.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Previous step")))
										.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer stepper previous"))))
								.appendSibling(new ChatComponentText("  "))
								.appendSibling(new ChatComponentText("[>>]").setChatStyle(new ChatStyle()
										.setColor(EnumChatFormatting.DARK_GRAY)
										.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Next step")))
										.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer stepper next")))));
						sender.addChatMessage(new ChatComponentText(""));
						sender.addChatMessage(new ChatComponentText("  ")
								.appendSibling(new ChatComponentText("[RESTART]").setChatStyle(new ChatStyle()
										.setColor(EnumChatFormatting.DARK_RED)
										.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Record another tick")))
										.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer stepper reset")))));
					} else if ("trailer".equals(args[0])) {
						Tracker.trailerEnabled = true;
						sender.addChatMessage(new ChatComponentText("=== TRAILER MODE ===")
								.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
						sender.addChatMessage(new ChatComponentText("  ")
								.appendSibling(new ChatComponentText("[TOGGLE VISIBILITY]").setChatStyle(new ChatStyle()
										.setColor(EnumChatFormatting.GRAY)
										.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
												new ChatComponentText("Toggle visibility of trailing visualizers")))
										.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer trailer togglevis")))));
						sender.addChatMessage(new ChatComponentText(""));
						sender.addChatMessage(new ChatComponentText("  ")
								.appendSibling(new ChatComponentText("[CLEAR]").setChatStyle(new ChatStyle()
										.setColor(EnumChatFormatting.DARK_RED)
										.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Record another tick")))
										.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer trailer clear")))));
					} else {
						throw new WrongUsageException("/hbmleaf visualizer display all|first|last|step|trailer");
					}
				} else if ("stepper".equals(sub)) {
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
						Tracker.stepDelay = Integer.parseInt(args[0]);
						CommandLeaf.notifyListener(sender, "Visualizer will now advance step every " + Tracker.stepDelay + " ticks");
					} else if ("reset".equals(args[0])) {
						Tracker.resetStepper();
						Tracker.stepDelay = 65;
					}
				} else if ("trailer".equals(sub)) {
					if (args.length < 1) {
						return;
					}
					if ("clear".equals(args[0])) {
						Tracker.trailerEnabledCurrent = false;
					} else if ("togglevis".equals(args[0])) {
						Tracker.trailerOpaqueTrails = !Tracker.trailerOpaqueTrails;
					}
				} else if ("exclude".equals(sub)) {
					if (args.length < 1) {
						throw new WrongUsageException("/hbmleaf visualizer exclude add|remove|clear");
					}
					if (!Tracker.getSubjects().containsKey(Tracker.selected)) {
						throw new CommandException("Select watch by shift+right clicking a block with Debug Wand first!");
					}
					String exAction = args[0];
					args = CommandLeaf.shiftArgs(args, 1);
					LeafiaSet<String> profiles = null;
					if ("add".equals(exAction)) {
						if (args.length < 1) {
							profiles = Tracker.getShownProfiles(Tracker.selected);
							sender.addChatMessage(new ChatComponentText("Specify profiles to exclude from visualizer")
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
							sender.addChatMessage(new ChatComponentText("Currently visible:")
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GRAY)));
						} else {
							Tracker.getBlacklistedProfiles(Tracker.selected).add(args[0]);
						}
					} else if ("remove".equals(exAction)) {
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
							profiles = null;
						}
					} else if ("toggle".equals(exAction)) {
						if (args.length < 1) {
							return;
						}
						LeafiaSet<String> bl = Tracker.getBlacklistedProfiles(Tracker.selected);
						if (!bl.contains(args[0])) {
							bl.add(args[0]);
						} else {
							bl.remove(args[0]);
						}
					} else if ("clear".equals(exAction)) {
						Tracker.getBlacklistedProfiles(Tracker.selected).clear();
						CommandLeaf.notifyListener(sender, "Blacklist cleared");
					}
					if (profiles != null) {
						for (String profile : profiles) {
							sender.addChatMessage(new ChatComponentText("  ")
									.appendSibling(new ChatComponentText(profile).setChatStyle(new ChatStyle()
											.setColor(EnumChatFormatting.DARK_GRAY)
											.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Click to toggle")))
											.setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hbmleaf visualizer exclude toggle " + profile)))));
						}
					}
				} else {
					throw new WrongUsageException("/hbmleaf visualizer select|remove|rename|side|teleport|display|exclude [...]");
				}
			}

			@Override
			public List<String> tabComplete(ICommandSender sender, String[] args) {
				if (args.length <= 1) {
					return CommandBase.getListOfStringsMatchingLastWord(args, "select", "remove", "rename", "side", "teleport", "display", "exclude");
				}
				return Collections.emptyList();
			}
		});
	}
}
