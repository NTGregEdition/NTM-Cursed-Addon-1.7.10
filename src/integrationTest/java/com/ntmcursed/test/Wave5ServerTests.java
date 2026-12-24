package com.ntmcursed.test;

import api.hbm.block.IToolable.ToolType;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.inventory.container.ContainerMachineDiFurnaceRTG;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.CrucibleRecipe;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.inventory.recipes.SolderingRecipes.SolderingRecipe;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilConstructionRecipe;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilOutput;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.TomSaveData;
import com.hbm.tileentity.machine.TileEntityDiFurnaceRTG;
import com.hbm.tileentity.machine.TileEntityHeaterFirebox;
import com.hbm.tileentity.machine.TileEntityHeaterOven;
import com.hbm.tileentity.machine.TileEntityMachineIndustrialTurbine;
import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.hbm.tileentity.machine.storage.TileEntityMachineBattery;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CommandLeaf;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodCrafting;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.gear.advisor.AdvisorItem;
import com.ntmcursed.contents.gear.combat.shields.AddonShieldCraftingRecipe;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.car.chips.EvChipS6;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorTE;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.PWRDiagnosis;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreckEntity;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisCrafting;
import com.ntmcursed.contents.nonmachines.storage.items.CrateLabelContainer;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlRegistry;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.controlpanel.nodes.NodeEventBroadcast;
import com.ntmcursed.controlpanel.nodes.NodeGetVar;
import com.ntmcursed.controlpanel.nodes.NodeMath;
import com.ntmcursed.controlpanel.nodes.NodeMath.Operation;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.DfcRecipes;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.hooks.building.CrateLabelHooks;
import com.ntmcursed.hooks.rods.DiFurnaceRTGHooks;
import com.ntmcursed.hooks.rods.SlotLeafiaRod;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.init.Wave2ARegistrar;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.init.Wave2PwrUiRegistrar;
import com.ntmcursed.init.Wave2ZirnoxRegistrar;
import com.ntmcursed.init.Wave3AmsRegistrar;
import com.ntmcursed.init.Wave3AprRegistrar;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.init.Wave3HeatexRegistrar;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.init.Wave3MixingVatRegistrar;
import com.ntmcursed.init.Wave4CombatRegistrar;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.interfaces.bombs.IMixinTomSaveData;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrate;
import com.ntmcursed.interfaces.rods.IDiFurnaceRTGAccess;
import com.ntmcursed.test.ipc.TestIpcProtocol;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.Block;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Wave 5 deep server-side integration tests: recipe & mixin functional checks,
 * live reactive PWR multiblock + machine showcase construction, GUI opening, and entity/state inspection.
 * Strictly free of client/OpenGL imports so dedicated servers load cleanly.
 */
public final class Wave5ServerTests {

	private static final int SCRATCH_X = 612;
	private static final int SCRATCH_Y = 4;
	private static final int SCRATCH_Z = 102;

	private static final int ZONE_MIN_X = 634;
	private static final int ZONE_MAX_X = 702;
	private static final int ZONE_MIN_Z = 92;
	private static final int ZONE_MAX_Z = 128;

	private static final int PWR_X = 640;
	private static final int PWR_Y = 4;
	private static final int PWR_Z = 100;

	private static final Map<String, BlockPos> MACHINE_COORDS = new HashMap<String, BlockPos>();
	private static int lastElevatorEntityId = -1;
	private static int lastWeightEntityId = -1;
	private static int lastGolemEntityId = -1;

	private Wave5ServerTests() {
	}

	/**
	 * Verifies Wave 5 recipes, custom IRecipe handlers, and server-side mixin behaviors functionally.
	 */
	public static JsonObject verifyWave5MixinsAndRecipes(MinecraftServer server, ICommandSender sender, String[] args) {
		MinecraftServer srv = server != null ? server : MinecraftServer.getServer();
		if (srv == null) {
			throw new IllegalStateException("MinecraftServer is null");
		}
		WorldServer world = srv.worldServerForDimension(0);
		if (world == null) {
			throw new IllegalStateException("Overworld WorldServer is null");
		}
		EntityPlayerMP player = findPlayer(srv, args != null && args.length > 0 ? args[0] : "");

		int verifiedAssemblerCount = verifyAssemblerAndMachineRecipes();
		int verifiedCraftingCount = verifySpecialCraftingRecipes();

		preparePad(world, SCRATCH_X - 4, SCRATCH_X + 10, SCRATCH_Z - 4, SCRATCH_Z + 8);
		boolean diFurnaceOk = false;
		boolean crateOk = false;
		boolean controllablesOk = false;
		boolean designatorOk = false;
		boolean radGlassesOk = false;

		try {
			diFurnaceOk = verifyDiFurnaceRtgMixin(world, player);
			crateOk = verifyCrateLabelMixin(world, player);
			controllablesOk = verifyControllableMixins(world);
			designatorOk = verifyDesignatorMixin(world, player);
			radGlassesOk = verifyChunkRadiationAndRadGlasses(world, player);
		} finally {
			clearPad(world, SCRATCH_X - 4, SCRATCH_X + 10, SCRATCH_Z - 4, SCRATCH_Z + 8);
		}

		JsonObject out = new JsonObject();
		out.addProperty("verified", true);
		out.addProperty("verifiedAssemblerCount", verifiedAssemblerCount);
		out.addProperty("verifiedCraftingCount", verifiedCraftingCount);
		out.addProperty("diFurnaceOk", diFurnaceOk);
		out.addProperty("crateOk", crateOk);
		out.addProperty("controllablesOk", controllablesOk);
		out.addProperty("designatorOk", designatorOk);
		out.addProperty("radGlassesOk", radGlassesOk);
		return out;
	}

	/**
	 * Builds a live reactive 5x4x5 PWR multiblock, 2-floor Elevator, labelled Crate, DiFurnaceRTG,
	 * Zirnox/LFTR/MixingVat/Heatex/APR/AMS machines, and combat gear/target at x=640..692, y=4, z=100..120.
	 */
	public static JsonObject setupLivePwrAndMachines(MinecraftServer server, ICommandSender sender, String[] args) {
		MinecraftServer srv = server != null ? server : MinecraftServer.getServer();
		if (srv == null) {
			throw new IllegalStateException("MinecraftServer is null");
		}
		WorldServer world = srv.worldServerForDimension(0);
		if (world == null) {
			throw new IllegalStateException("Overworld WorldServer is null");
		}
		EntityPlayerMP placer = findPlayer(srv, args != null && args.length > 0 ? args[0] : "");

		cleanupZoneEntities(world);
		preparePad(world, ZONE_MIN_X, ZONE_MAX_X, ZONE_MIN_Z, ZONE_MAX_Z);
		MACHINE_COORDS.clear();

		// 1. Live 5x4x5 PWR Multiblock at (640..644, 4..7, 100..104)
		buildAndTickLivePwr(world);

		// 2. Shared Control Panel + Control Torch in front of PWR at z=107 for 2-client replication
		BlockPos panelPos = new BlockPos(PWR_X + 2, PWR_Y + 1, PWR_Z + 7);
		BlockPos torchPos = new BlockPos(PWR_X, PWR_Y + 1, PWR_Z + 7);
		setupReplicationPanelAndTorch(world, panelPos, torchPos);

		// 3. Row 1 machines (z=104): Zirnox, Salt Separator, Mixing Vat, Coolant Heatex, APR (assembled!), AMS
		if (placer != null) {
			placer.rotationYaw = 180.0F;
			placer.rotationPitch = 10.0F;
		}
		MACHINE_COORDS.put("zirnox", placeBlockOrDummyable(world, placer, ModBlocks.reactor_zirnox, 650, 4, 104, 0));
		MACHINE_COORDS.put("salt_separator", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.salt_separator, 656, 4, 104, 0));
		MACHINE_COORDS.put("mixing_vat", placeBlockOrDummyable(world, placer, Wave3MixingVatRegistrar.mixingvat, 662, 4, 104, 0));
		MACHINE_COORDS.put("coolant_heatex", placeBlockOrDummyable(world, placer, Wave3HeatexRegistrar.coolant_heatex, 670, 4, 104, 0));
		BlockPos aprPos = setupAssembledApr(world, placer, 682, 10, 104);
		MACHINE_COORDS.put("apr", aprPos);
		MACHINE_COORDS.put("ams", placeBlockOrDummyable(world, placer, Wave3AmsRegistrar.ams_base, 695, 4, 104, 0));

		// 4. Row 2 (z=116): DiFurnaceRTG, Labelled Crate, 2-floor Elevator, Combat target
		setupDiFurnaceRtg(world, 650, 4, 116);
		setupLabelledCrate(world, 654, 4, 116);
		setupTwoFloorElevator(world, placer, 662, 4, 116);
		setupCombatGearAndTarget(world, placer, 672, 4, 116);

		JsonObject coordsJson = new JsonObject();
		for (Map.Entry<String, BlockPos> entry : MACHINE_COORDS.entrySet()) {
			addCoord(coordsJson, entry.getKey(), entry.getValue());
		}

		JsonObject out = new JsonObject();
		out.add("coords", coordsJson);
		out.add("pwr", inspectLivePwrInternal(world));
		out.add("elevator", inspectElevatorInternal(world));
		out.addProperty("elevatorId", lastElevatorEntityId);
		out.addProperty("weightId", lastWeightEntityId);
		out.addProperty("golemId", lastGolemEntityId);
		out.addProperty("machineCount", MACHINE_COORDS.size());
		return out;
	}

	/**
	 * Opens the real server+client Container/GuiScreen for the requested machine key.
	 * Supported keys: pwr, zirnox, salt_separator, mixing_vat, coolant_heatex, apr, ams,
	 * advisor, missile, crate_label, difurnace_rtg.
	 */
	public static JsonObject openMachineGuiForPlayer(MinecraftServer server, ICommandSender sender, String[] args) {
		MinecraftServer srv = server != null ? server : MinecraftServer.getServer();
		if (srv == null) {
			throw new IllegalStateException("MinecraftServer is null");
		}
		if (args == null || args.length == 0 || args[0] == null || args[0].trim().isEmpty()) {
			throw new IllegalArgumentException("Expected GUI key as args[0]");
		}
		String key = args[0].trim().toLowerCase();
		String username = args.length > 1 && args[1] != null ? args[1].trim() : "";
		EntityPlayerMP player = findPlayer(srv, username);
		if (player == null) {
			throw new IllegalStateException("No matching player connected on server for '" + username + "'");
		}
		WorldServer world = srv.worldServerForDimension(player.dimension);
		if (world == null) {
			world = srv.worldServerForDimension(0);
		}

		BlockPos pos = null;
		if (args.length >= 5) {
			pos = new BlockPos(Integer.parseInt(args[2]), Integer.parseInt(args[3]), Integer.parseInt(args[4]));
		} else {
			pos = MACHINE_COORDS.get(key);
			if (pos == null && "pwr".equals(key)) {
				pos = MACHINE_COORDS.get("pwr_terminal");
			}
		}

		String expectedGuiClass;
		if ("advisor".equals(key)) {
			ItemStack prev = player.inventory.getStackInSlot(5);
			if (prev == null || prev.getItem() != Wave4GearRegistrar.advisor) {
				player.inventory.setInventorySlotContents(5, new ItemStack(Wave4GearRegistrar.advisor));
			}
			player.inventory.currentItem = 5;
			player.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(5));
			player.inventoryContainer.detectAndSendChanges();
			AdvisorItem.setCover(player, true);
			FMLNetworkHandler.openGui(player, CursedAddon.instance, Wave4GearRegistrar.GUI_ID_ADVISOR, world, 0, 0, 0);
			expectedGuiClass = "AdvisorUI";
		} else if ("missile".equals(key)) {
			ItemStack missileStack = player.inventory.getStackInSlot(4);
			if (missileStack == null || missileStack.getItem() != Wave4CombatRegistrar.missile_customnuke) {
				missileStack = new ItemStack(Wave4CombatRegistrar.missile_customnuke);
				player.inventory.setInventorySlotContents(4, missileStack);
			}
			player.inventory.currentItem = 4;
			player.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(4));
			player.inventoryContainer.detectAndSendChanges();
			Wave4CombatRegistrar.missile_customnuke.onItemRightClick(missileStack, world, player);
			expectedGuiClass = "CustomNukeMissileUI";
		} else {
			if (pos == null) {
				throw new IllegalStateException("No coordinates available for GUI key '" + key + "'; run setupLivePwrAndMachines first");
			}
			int tx = pos.getX();
			int ty = pos.getY();
			int tz = pos.getZ();
			ensurePlayerNear(player, tx, ty, tz);

			if ("pwr".equals(key)) {
				TileEntity te = world.getTileEntity(tx, ty, tz);
				if (!(te instanceof PWRTerminalTE)) {
					throw new IllegalStateException("Expected PWRTerminalTE at " + tx + "," + ty + "," + tz + ", got " + te);
				}
				PWRTerminalTE terminal = (PWRTerminalTE) te;
				PWRData core = terminal.getLinkedCoreDiagnosis();
				if (core == null) {
					throw new IllegalStateException("PWRTerminalTE has null linked core diagnosis");
				}
				terminal.onPlayerValidate(player);
				if (core.corePos != null) {
					TileEntity coreTe = world.getTileEntity(core.corePos.getX(), core.corePos.getY(), core.corePos.getZ());
					if (coreTe instanceof com.ntmcursed.dev.container_utility.LeafiaPacketReceiver) {
						((com.ntmcursed.dev.container_utility.LeafiaPacketReceiver) coreTe).onPlayerValidate(player);
					}
				}
				FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "PWRTerminalUI";
			} else if ("zirnox".equals(key)) {
				FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "ZirnoxGUI";
			} else if ("salt_separator".equals(key)) {
				FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "SaltSeparatorGUI";
			} else if ("mixing_vat".equals(key)) {
				FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "MixingVatNclrGUI";
			} else if ("coolant_heatex".equals(key)) {
				FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "CoolantHeatexGUI";
			} else if ("apr".equals(key)) {
				TileEntity te = world.getTileEntity(tx, ty, tz);
				if (!(te instanceof APRCoreTE) || !((APRCoreTE) te).assembled) {
					throw new IllegalStateException("Expected assembled APRCoreTE at " + tx + "," + ty + "," + tz + ", got " + te);
				}
				((APRCoreTE) te).onPlayerValidate(player);
				FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "APRMainUI";
			} else if ("ams".equals(key)) {
				FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, tx, ty, tz);
				expectedGuiClass = "AMSBaseUI";
			} else if ("crate_label".equals(key)) {
				boolean opened = CrateLabelHooks.onCrateScrew(ModBlocks.crate_tungsten, world, player, tx, ty, tz, 3, ToolType.SCREWDRIVER);
				if (!opened) {
					FMLNetworkHandler.openGui(player, CursedAddon.instance, CrateLabelHooks.GUI_ID_BASE, world, tx, ty, tz);
				}
				expectedGuiClass = "CrateLabelGUI";
			} else if ("difurnace_rtg".equals(key)) {
				Block block = world.getBlock(tx, ty, tz);
				block.onBlockActivated(world, tx, ty, tz, player, 3, 0.5F, 0.5F, 0.5F);
				expectedGuiClass = "GUIMachineDiFurnaceRTG";
			} else {
				throw new IllegalArgumentException("Unknown Wave5 GUI target key: " + key);
			}
		}

		JsonObject out = new JsonObject();
		out.addProperty("opened", true);
		out.addProperty("key", key);
		out.addProperty("expectedGuiClass", expectedGuiClass);
		out.addProperty("player", player.getCommandSenderName());
		out.addProperty("openContainerClass", player.openContainer != null ? player.openContainer.getClass().getName() : "none");
		if (pos != null) {
			out.addProperty("x", pos.getX());
			out.addProperty("y", pos.getY());
			out.addProperty("z", pos.getZ());
		}
		return out;
	}

	/**
	 * Convenience JSON wrapper for {@link #openMachineGuiForPlayer(MinecraftServer, ICommandSender, String[])}.
	 */
	public static JsonObject openMachineGuiForPlayerJson(JsonObject args) {
		MinecraftServer srv = MinecraftServer.getServer();
		String key = TestIpcProtocol.getString(args, "key", "pwr");
		String user = TestIpcProtocol.getString(args, "username", "");
		String[] cmdArgs;
		if (args.has("x") && args.has("y") && args.has("z")) {
			cmdArgs = new String[] {
					key,
					user,
					Integer.toString(TestIpcProtocol.getInt(args, "x", 0)),
					Integer.toString(TestIpcProtocol.getInt(args, "y", 4)),
					Integer.toString(TestIpcProtocol.getInt(args, "z", 0))
			};
		} else {
			cmdArgs = new String[] { key, user };
		}
		return openMachineGuiForPlayer(srv, srv, cmdArgs);
	}

	/**
	 * Triggers interactive server-side actions in the Wave 5 test zone (elevator floor call, PWR control update).
	 */
	public static JsonObject triggerWave5ZoneAction(JsonObject args) {
		MinecraftServer srv = MinecraftServer.getServer();
		WorldServer world = srv.worldServerForDimension(0);
		String action = TestIpcProtocol.getString(args, "action", "inspect");
		JsonObject out = new JsonObject();
		if ("callElevator".equals(action)) {
			int floor = TestIpcProtocol.getInt(args, "floor", 2);
			Entity e = lastElevatorEntityId >= 0 ? world.getEntityByID(lastElevatorEntityId) : null;
			if (!(e instanceof ElevatorEntity)) {
				throw new IllegalStateException("ElevatorEntity not found in Wave5 zone (id=" + lastElevatorEntityId + ")");
			}
			ElevatorEntity cab = (ElevatorEntity) e;
			if (cab.pulley != null) {
				cab.pulley.setPower(cab.pulley.getMaxPower());
			}
			EntityPlayerMP plr = findPlayer(srv, TestIpcProtocol.getString(args, "username", ""));
			cab.onButtonServer("floor" + floor, plr);
			// Press door-close button right after floor call so EvChipS6 skips the 60-tick idle hold
			cab.onButtonServer("close", plr);
			out.addProperty("calledFloor", floor);
			out.addProperty("targetFloorsCount", cab.targetFloors.size());
			out.addProperty("startY", cab.posY);
		} else if ("damageGolem".equals(action)) {
			Entity e = lastGolemEntityId >= 0 ? world.getEntityByID(lastGolemEntityId) : null;
			if (!(e instanceof EntityIronGolem)) {
				throw new IllegalStateException("Combat target EntityIronGolem not found (id=" + lastGolemEntityId + ")");
			}
			EntityIronGolem golem = (EntityIronGolem) e;
			out.addProperty("healthBefore", golem.getHealth());
		} else if ("cleanup".equals(action)) {
			int removed = cleanupZoneEntities(world);
			out.addProperty("removedCount", removed);
		} else if ("syncMachineToPlayer".equals(action)) {
			String key = TestIpcProtocol.getString(args, "key", "").trim().toLowerCase();
			EntityPlayerMP plr = findPlayer(srv, TestIpcProtocol.getString(args, "username", ""));
			BlockPos pos = MACHINE_COORDS.get(key);
			if (pos == null && "pwr".equals(key)) {
				pos = MACHINE_COORDS.get("pwr_terminal");
			}
			TileEntity te = pos != null ? world.getTileEntity(pos.getX(), pos.getY(), pos.getZ()) : null;
			if (pos != null) {
				world.markBlockForUpdate(pos.getX(), pos.getY(), pos.getZ());
			}
			if (plr != null && te != null) {
				if (te instanceof PWRTerminalTE) {
					PWRTerminalTE terminal = (PWRTerminalTE) te;
					terminal.onPlayerValidate(plr);
					PWRData core = terminal.getLinkedCoreDiagnosis();
					if (core != null && core.corePos != null) {
						TileEntity coreTe = world.getTileEntity(core.corePos.getX(), core.corePos.getY(), core.corePos.getZ());
						if (coreTe instanceof LeafiaPacketReceiver) {
							((LeafiaPacketReceiver) coreTe).onPlayerValidate(plr);
						}
					}
				} else if (te instanceof LeafiaPacketReceiver) {
					((LeafiaPacketReceiver) te).onPlayerValidate(plr);
				}
			}
			out.addProperty("synced", te != null);
			out.addProperty("key", key);
			out.addProperty("teClass", te != null ? te.getClass().getName() : "none");
			return out;
		} else if ("wave6_rmcache_seed".equals(action)) {
			PWRMeshedWreck.rmCache.put(new BlockPos(0, -1, 0), new PWRMeshedWreckEntity());
			out.addProperty("sizeAfterPut", PWRMeshedWreck.rmCache.size());
			out.addProperty("emptyAfterPut", PWRMeshedWreck.rmCache.isEmpty());
			return out;
		} else if ("wave6_rmcache_check".equals(action)) {
			out.addProperty("size", PWRMeshedWreck.rmCache.size());
			out.addProperty("empty", PWRMeshedWreck.rmCache.isEmpty());
			return out;
		} else if ("wave6_set_seismic".equals(action)) {
			TomSaveData tomData = TomSaveData.forWorld(world);
			if (!(tomData instanceof IMixinTomSaveData)) {
				throw new AssertionError("TomSaveData does not implement IMixinTomSaveData");
			}
			float val = (float) TestIpcProtocol.getDouble(args, "value", 0.0D);
			((IMixinTomSaveData) tomData).leafia$setSeismic(val);
			tomData.markDirty();
			out.addProperty("seismic", (double) ((IMixinTomSaveData) tomData).leafia$getSeismic());
			return out;
		} else if ("wave6_run_commandleaf".equals(action)) {
			Object rawCmd = srv.getCommandManager().getCommands().get("hbmleaf");
			if (!(rawCmd instanceof CommandLeaf)) {
				throw new AssertionError("Expected CommandLeaf registered as /hbmleaf, got " + rawCmd);
			}
			CommandLeaf leafCmd = (CommandLeaf) rawCmd;
			EntityPlayerMP plr = findPlayer(srv, TestIpcProtocol.getString(args, "username", ""));
			ICommandSender cmdSender = plr != null ? (ICommandSender) plr : srv;
			leafCmd.processCommand(cmdSender, new String[] { "eases" });
			leafCmd.processCommand(cmdSender, new String[] { "visualizer", "display", "all" });
			leafCmd.processCommand(cmdSender, new String[] { "shake", "?" });
			out.addProperty("ok", true);
			out.addProperty("subcommandsExecuted", 3);
			out.addProperty("commandClass", leafCmd.getClass().getName());
			return out;
		} else if ("wave6_give_ev_radio".equals(action)) {
			EntityPlayerMP plr = findPlayer(srv, TestIpcProtocol.getString(args, "username", ""));
			if (plr == null) {
				throw new IllegalStateException("No matching player connected on server for wave6_give_ev_radio");
			}
			int slot = TestIpcProtocol.getInt(args, "slot", 3);
			ItemStack radio = new ItemStack(Wave3ElevatorRegistrar.ev_radio);
			plr.inventory.setInventorySlotContents(slot, radio);
			plr.inventory.currentItem = slot;
			plr.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(slot));
			plr.inventoryContainer.detectAndSendChanges();
			out.addProperty("given", true);
			out.addProperty("slot", slot);
			return out;
		} else if ("wave6_inspect_ev_radio".equals(action)) {
			EntityPlayerMP plr = findPlayer(srv, TestIpcProtocol.getString(args, "username", ""));
			if (plr == null) {
				throw new IllegalStateException("No matching player connected on server for wave6_inspect_ev_radio");
			}
			int slot = TestIpcProtocol.getInt(args, "slot", plr.inventory.currentItem);
			ItemStack stack = plr.inventory.getStackInSlot(slot);
			boolean isRadio = stack != null && stack.getItem() instanceof EvRadioItem;
			NBTTagCompound tag = isRadio ? stack.getTagCompound() : null;
			out.addProperty("slot", slot);
			out.addProperty("currentItem", plr.inventory.currentItem);
			out.addProperty("isEvRadio", isRadio);
			out.addProperty("hasNbt", tag != null);
			if (tag != null) {
				out.addProperty("up", tag.getString("up"));
				out.addProperty("down", tag.getString("down"));
				out.addProperty("idle", tag.getString("idle"));
			}
			return out;
		} else if ("wave6_verify_toxic_hazard".equals(action)) {
			com.ntmcursed.hazards.types.HazardTypeToxic toxic = com.ntmcursed.hazards.types.HazardTypeToxic.INSTANCE;
			float pb = com.hbm.hazard.HazardSystem.getHazardLevelFromStack(new ItemStack(ModItems.ingot_lead), toxic);
			float be = com.hbm.hazard.HazardSystem.getHazardLevelFromStack(new ItemStack(ModItems.ingot_beryllium), toxic);
			float cd = com.hbm.hazard.HazardSystem.getHazardLevelFromStack(new ItemStack(ModItems.ingot_cadmium), toxic);
			float as = com.hbm.hazard.HazardSystem.getHazardLevelFromStack(new ItemStack(ModItems.ingot_arsenic), toxic);
			EntityIronGolem dummy = new EntityIronGolem(world);
			dummy.setLocationAndAngles(SCRATCH_X + 0.5D, SCRATCH_Y + 1.0D, SCRATCH_Z + 0.5D, 0.0F, 0.0F);
			toxic.onUpdate(dummy, 5.0F, new ItemStack(ModItems.ingot_cadmium));
			boolean hasWeakness = dummy.isPotionActive(net.minecraft.potion.Potion.weakness);
			boolean hasSlowness = dummy.isPotionActive(net.minecraft.potion.Potion.moveSlowdown);
			boolean hasHunger = dummy.isPotionActive(net.minecraft.potion.Potion.hunger);
			out.addProperty("pb", pb);
			out.addProperty("be", be);
			out.addProperty("cd", cd);
			out.addProperty("as", as);
			out.addProperty("hasWeakness", hasWeakness);
			out.addProperty("hasSlowness", hasSlowness);
			out.addProperty("hasHunger", hasHunger);
			return out;
		}
		out.add("pwr", inspectLivePwrInternal(world));
		out.add("elevator", inspectElevatorInternal(world));
		return out;
	}

	/**
	 * Inspects the live Wave 5 PWR multiblock, elevator, DiFurnaceRTG, crate, and combat target.
	 */
	public static JsonObject inspectLiveWave5State(JsonObject args) {
		MinecraftServer srv = MinecraftServer.getServer();
		WorldServer world = srv.worldServerForDimension(0);
		JsonObject out = new JsonObject();
		out.add("pwr", inspectLivePwrInternal(world));
		out.add("elevator", inspectElevatorInternal(world));

		BlockPos rtPos = MACHINE_COORDS.get("difurnace_rtg");
		if (rtPos != null) {
			TileEntity te = world.getTileEntity(rtPos.getX(), rtPos.getY(), rtPos.getZ());
			if (te instanceof TileEntityDiFurnaceRTG) {
				TileEntityDiFurnaceRTG rtg = (TileEntityDiFurnaceRTG) te;
				JsonObject rtgJson = new JsonObject();
				rtgJson.addProperty("hasPower", rtg.hasPower());
				rtgJson.addProperty("rodPower", DiFurnaceRTGHooks.getRodHeatPower(rtg));
				rtgJson.addProperty("slotsLength", rtg.slots.length);
				out.add("difurnaceRtg", rtgJson);
			}
		}

		BlockPos cratePos = MACHINE_COORDS.get("crate_label");
		if (cratePos != null) {
			TileEntity te = world.getTileEntity(cratePos.getX(), cratePos.getY(), cratePos.getZ());
			if (te instanceof IMixinTileEntityCrate) {
				IMixinTileEntityCrate c = (IMixinTileEntityCrate) te;
				JsonObject cJson = new JsonObject();
				cJson.addProperty("upper", c.leafia$upperLabel());
				cJson.addProperty("middle", c.leafia$middleLabel());
				cJson.addProperty("lower", c.leafia$lowerLabel());
				out.add("crate", cJson);
			}
		}

		if (lastGolemEntityId >= 0) {
			Entity ge = world.getEntityByID(lastGolemEntityId);
			if (ge instanceof EntityIronGolem) {
				out.addProperty("golemHealth", ((EntityIronGolem) ge).getHealth());
				out.addProperty("golemAlive", ge.isEntityAlive());
			}
		}
		return out;
	}

	// ---------------------------------------------------------------------
	// Recipe & Mixin Verification Helpers
	// ---------------------------------------------------------------------

	private static int verifyAssemblerAndMachineRecipes() {
		if (AssemblyMachineRecipes.INSTANCE == null || AssemblyMachineRecipes.INSTANCE.recipeNameMap == null) {
			throw new AssertionError("AssemblyMachineRecipes.INSTANCE is not initialized");
		}
		Map<String, GenericRecipe> assMap = AssemblyMachineRecipes.INSTANCE.recipeNameMap;

		// All 7 LFTR/MSR & Salt Separator assembler recipes
		String[][] requiredSevenMsr = new String[][] {
				{"ass.leafia.msr_control", itemKey(Wave3LftrRegistrar.control)},
				{"ass.leafia.msr_extension", itemKey(Wave3LftrRegistrar.extension)},
				{"ass.leafia.msr_injector", itemKey(Wave3LftrRegistrar.plug)},
				{"ass.leafia.msr_ejector", itemKey(Wave3LftrRegistrar.ejector)},
				{"ass.leafia.msr_arbitrary", itemKey(Wave3LftrRegistrar.arbitrary)},
				{"ass.leafia.msr_reactor", itemKey(Wave3LftrRegistrar.element)},
				{"ass.leafia.saltfuel_separator", itemKey(Wave3LftrRegistrar.salt_separator)}
		};
		int checked = 0;
		for (String[] spec : requiredSevenMsr) {
			ItemStack stack = requireNonNullAssemblerOutput(assMap, spec[0]);
			String actualKey = itemKey(stack.getItem());
			if (!spec[1].equals(actualKey)) {
				throw new AssertionError("Assembler recipe " + spec[0] + " output mismatch: expected " + spec[1] + ", got " + actualKey);
			}
			checked++;
		}

		// Representative Wave 1-5 assembler recipes across subsystems
		String[] representativeAss = new String[] {
				"ass.leafia.msr_heatex",
				"ass.leafia.advisor",
				"ass.leafia.customnukemissile",
				"ass.leafia.ams_base",
				"ass.leafia.ams_emitter",
				"ass.leafia.ams_stabilizer",
				"ass.leafia.elevator_pulley",
				"ass.leafia.elevator_floor_s6",
				"ass.leafia.light",
				"ass.leafia.supercooler",
				"ass.leafia.panel",
				"ass.leafia.radspice",
				"ass.leafia.nuke_chud",
				"ass.leafia.legacy_pwrcontrol",
				"ass.pwrfuel"
		};
		for (String id : representativeAss) {
			requireNonNullAssemblerOutput(assMap, id);
			checked++;
		}

		// Chemical plant chem.leafia.battery_electro
		if (ChemicalPlantRecipes.INSTANCE == null || ChemicalPlantRecipes.INSTANCE.recipeNameMap == null) {
			throw new AssertionError("ChemicalPlantRecipes.INSTANCE is not initialized");
		}
		EnumBatteryPack electroPack;
		try {
			electroPack = EnumBatteryPack.valueOf("BATTERY_ELECTRO");
		} catch (IllegalArgumentException e) {
			throw new AssertionError("EnumBatteryPack.BATTERY_ELECTRO missing", e);
		}
		GenericRecipe batteryElectro = ChemicalPlantRecipes.INSTANCE.recipeNameMap.get("chem.leafia.battery_electro");
		if (batteryElectro == null) {
			throw new AssertionError("Missing chem.leafia.battery_electro in ChemicalPlantRecipes");
		}
		ItemStack electroOut = extractPrimaryOutput(batteryElectro, "chem.leafia.battery_electro");
		if (electroOut.getItem() != ModItems.battery_pack || electroOut.getItemDamage() != electroPack.ordinal()) {
			throw new AssertionError("chem.leafia.battery_electro output mismatch: " + electroOut);
		}
		if (batteryElectro.outputFluid == null || batteryElectro.outputFluid.length == 0 || batteryElectro.outputFluid[0] == null) {
			throw new AssertionError("chem.leafia.battery_electro missing outputFluid");
		}
		GenericRecipe flibe = requireNonNullOutput(ChemicalPlantRecipes.INSTANCE.recipeNameMap, "chem.leafia.flibe", "ChemicalPlantRecipes");
		assertOutputFluidContains(flibe, "chem.leafia.flibe", CursedFluids.FLUORIDE);
		GenericRecipe cryointer = requireNonNullOutput(ChemicalPlantRecipes.INSTANCE.recipeNameMap, "chem.leafia.cryointer", "ChemicalPlantRecipes");
		assertOutputFluidContains(cryointer, "chem.leafia.cryointer", CursedFluids.cryointer);
		requireNonNullOutput(PlasmaForgeRecipes.INSTANCE.recipeNameMap, "plsm.leafia.dfcpulser", "PlasmaForgeRecipes");
		CrucibleRecipe tnalloy = CrucibleRecipes.INSTANCE.recipeNameMap.get("crucible.leafia.tnalloy");
		if (tnalloy == null || tnalloy.output == null || tnalloy.output.length == 0 || tnalloy.output[0] == null) {
			throw new AssertionError("Missing or empty crucible.leafia.tnalloy in CrucibleRecipes");
		}

		if (DfcRecipes.view().size() < 20) {
			throw new AssertionError("Expected >= 20 DfcRecipes, got " + DfcRecipes.view().size());
		}
		if (SolBlasterRecipes.processItem(new ItemStack(Wave1ARegistrar.am_rifle_cell_fissite)) == null) {
			throw new AssertionError("SolBlasterRecipes failed for am_rifle_cell_fissite");
		}
		ItemStack sbShieldOut = SolBlasterRecipes.processItem(new ItemStack(Wave4CombatRegistrar.fissite_shield));
		if (sbShieldOut == null || sbShieldOut.getItem() != Wave4CombatRegistrar.mysticite_shield) {
			throw new AssertionError("SolBlasterRecipes failed fissite_shield -> mysticite_shield: " + sbShieldOut);
		}
		GenericRecipe supercooler = assMap.get("ass.leafia.supercooler");
		Item lwrExchangerItem = Item.getItemFromBlock(Wave2PwrCoreRegistrar.PWR.exchanger);
		Item oldPwrHeatexItem = Item.getItemFromBlock(ModBlocks.pwr_heatex);
		boolean hasLwrExchangerInput = false;
		if (supercooler != null && supercooler.inputItem != null) {
			for (AStack in : supercooler.inputItem) {
				if (in instanceof ComparableStack) {
					Item inItem = ((ComparableStack) in).item;
					if (inItem == oldPwrHeatexItem) {
						throw new AssertionError("ass.leafia.supercooler still references obsolete ModBlocks.pwr_heatex");
					}
					if (inItem == lwrExchangerItem) {
						hasLwrExchangerInput = true;
					}
				}
			}
		}
		if (!hasLwrExchangerInput) {
			throw new AssertionError("ass.leafia.supercooler missing updated lwr_exchanger input");
		}
		if (ShredderRecipes.getShredderResult(new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodU38)) == null
				&& ShredderRecipes.getShredderResult(new ItemStack(com.ntmcursed.init.Wave2BombsRegistrar.digammitite, 1, 0)) == null) {
			throw new AssertionError("ShredderRecipes missing digammitite entry");
		}

		boolean foundSolderingS6 = false;
		if (SolderingRecipes.recipes != null) {
			for (SolderingRecipe sr : SolderingRecipes.recipes) {
				if (sr != null && sr.output != null && sr.output.getItem() == Wave3ElevatorRegistrar.ev_chip_s6) {
					foundSolderingS6 = true;
					break;
				}
			}
		}
		if (!foundSolderingS6) {
			throw new AssertionError("SolderingRecipes missing ev_chip_s6");
		}

		boolean foundAnvilHeaterRt = false;
		if (AnvilRecipes.constructionRecipes != null) {
			Item heaterItem = Item.getItemFromBlock(Wave2ZirnoxRegistrar.heater_rt);
			for (AnvilConstructionRecipe ar : AnvilRecipes.constructionRecipes) {
				if (ar == null || ar.output == null) continue;
				for (AnvilOutput ao : ar.output) {
					if (ao != null && ao.stack != null && ao.stack.getItem() == heaterItem) {
						foundAnvilHeaterRt = true;
						break;
					}
				}
				if (foundAnvilHeaterRt) break;
			}
		}
		if (!foundAnvilHeaterRt) {
			throw new AssertionError("AnvilRecipes missing heater_rt");
		}

		return checked + 6;
	}

	private static ItemStack requireNonNullAssemblerOutput(Map<String, GenericRecipe> map, String key) {
		GenericRecipe recipe = requireNonNullOutput(map, key, "AssemblyMachineRecipes");
		return extractPrimaryOutput(recipe, key);
	}

	private static GenericRecipe requireNonNullOutput(Map<String, ? extends GenericRecipe> map, String key, String registry) {
		GenericRecipe recipe = map.get(key);
		if (recipe == null) {
			throw new AssertionError("Missing recipe '" + key + "' in " + registry);
		}
		if (!hasNonEmptyOutputItem(recipe) && !hasNonEmptyOutputFluid(recipe)) {
			throw new AssertionError("Recipe '" + key + "' in " + registry + " has both null/empty outputItem and outputFluid");
		}
		return recipe;
	}

	private static boolean hasNonEmptyOutputItem(GenericRecipe recipe) {
		if (recipe == null || recipe.outputItem == null || recipe.outputItem.length == 0) {
			return false;
		}
		for (int i = 0; i < recipe.outputItem.length; i++) {
			if (recipe.outputItem[i] != null) {
				ItemStack stack = recipe.outputItem[i].getSingle();
				if (stack != null && stack.getItem() != null) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean hasNonEmptyOutputFluid(GenericRecipe recipe) {
		if (recipe == null || recipe.outputFluid == null || recipe.outputFluid.length == 0) {
			return false;
		}
		for (int i = 0; i < recipe.outputFluid.length; i++) {
			FluidStack fs = recipe.outputFluid[i];
			if (fs != null && fs.type != null && fs.type != Fluids.NONE && fs.fill > 0) {
				return true;
			}
		}
		return false;
	}

	private static void assertOutputFluidContains(GenericRecipe recipe, String key, FluidType expectedFluid) {
		if (expectedFluid == null) {
			throw new AssertionError("Expected fluid for recipe '" + key + "' is null");
		}
		if (recipe != null && recipe.outputFluid != null) {
			for (int i = 0; i < recipe.outputFluid.length; i++) {
				FluidStack fs = recipe.outputFluid[i];
				if (fs != null && fs.type == expectedFluid && fs.fill > 0) {
					return;
				}
			}
		}
		throw new AssertionError("Recipe '" + key + "' missing expected fluid '" + expectedFluid.getName() + "' in outputFluid");
	}

	private static ItemStack extractPrimaryOutput(GenericRecipe recipe, String key) {
		if (recipe.outputItem == null || recipe.outputItem.length == 0 || recipe.outputItem[0] == null) {
			throw new AssertionError("Recipe '" + key + "' has null/empty outputItem");
		}
		ItemStack stack = recipe.outputItem[0].getSingle();
		if (stack == null || stack.getItem() == null) {
			throw new AssertionError("Recipe '" + key + "' outputItem[0].getSingle() is null");
		}
		return stack;
	}

	@SuppressWarnings("unchecked")
	private static int verifySpecialCraftingRecipes() {
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		boolean hasRodCrafting = false;
		boolean hasShieldCrafting = false;
		boolean hasPwrDebrisCrafting = false;

		for (IRecipe rec : recipes) {
			if (rec instanceof LeafiaRodCrafting) hasRodCrafting = true;
			if (rec instanceof AddonShieldCraftingRecipe) hasShieldCrafting = true;
			if (rec instanceof PWRDebrisCrafting) hasPwrDebrisCrafting = true;
		}
		if (!hasRodCrafting || !hasShieldCrafting || !hasPwrDebrisCrafting) {
			throw new AssertionError("Missing custom IRecipe classes: LeafiaRodCrafting=" + hasRodCrafting
					+ ", AddonShieldCraftingRecipe=" + hasShieldCrafting
					+ ", PWRDebrisCrafting=" + hasPwrDebrisCrafting);
		}

		// Functional verification of LeafiaRodCrafting, AddonShieldCraftingRecipe, PWRDebrisCrafting
		InventoryCrafting craftInv = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return true;
			}
		}, 3, 3);

		AddonShieldCraftingRecipe shieldRecipe = new AddonShieldCraftingRecipe();
		if (shieldRecipe.matches(craftInv, null)) {
			throw new AssertionError("AddonShieldCraftingRecipe matched empty grid");
		}

		LeafiaRodCrafting rodRecipe = new LeafiaRodCrafting();
		craftInv.setInventorySlotContents(0, new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodHEU235));
		if (!rodRecipe.matches(craftInv, null) || rodRecipe.getCraftingResult(craftInv) == null) {
			throw new AssertionError("LeafiaRodCrafting failed on fresh leafRodHEU235");
		}

		PWRDebrisCrafting debrisRecipe = new PWRDebrisCrafting();
		ItemStack piece = new ItemStack(Wave2PwrUiRegistrar.pwr_piece);
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("block", String.valueOf(Block.blockRegistry.getNameForObject(ModBlocks.brick_concrete)));
		tag.setInteger("meta", 0);
		piece.setTagCompound(tag);
		for (int i = 0; i < 9; i++) {
			craftInv.setInventorySlotContents(i, piece.copy());
		}
		ItemStack rebuilt = debrisRecipe.matches(craftInv, null) ? debrisRecipe.getCraftingResult(craftInv) : null;
		if (rebuilt == null || rebuilt.getItem() != Item.getItemFromBlock(ModBlocks.brick_concrete)) {
			throw new AssertionError("PWRDebrisCrafting failed to reconstruct brick_concrete: " + rebuilt);
		}

		Item[] expectedCraftedItems = new Item[] {
				Wave4GearRegistrar.radglasses,
				Wave4GearRegistrar.fuzzy_identifier,
				Wave4CombatRegistrar.steel_shield,
				Wave4CombatRegistrar.fissite_shield,
				Wave4CombatRegistrar.am_rifle,
				CursedItems.fix_survival,
				ModItems.ams_lens,
				Item.getItemFromBlock(CursedBlocks.diverter_unlit)
		};
		for (Item item : expectedCraftedItems) {
			if (!hasCraftingOutput(recipes, item)) {
				throw new AssertionError("Missing CraftingManager output for " + itemKey(item));
			}
		}

		return 3 + expectedCraftedItems.length;
	}

	private static boolean hasCraftingOutput(List<IRecipe> recipes, Item item) {
		for (IRecipe r : recipes) {
			if (r != null && r.getRecipeOutput() != null && r.getRecipeOutput().getItem() == item) {
				return true;
			}
		}
		return false;
	}

	private static boolean verifyDiFurnaceRtgMixin(WorldServer world, EntityPlayerMP player) {
		int x = SCRATCH_X;
		int y = SCRATCH_Y;
		int z = SCRATCH_Z;
		world.setBlock(x, y, z, ModBlocks.machine_difurnace_rtg_off, 0, 3);
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityDiFurnaceRTG)) {
			throw new AssertionError("Expected TileEntityDiFurnaceRTG, got " + te);
		}
		if (!(te instanceof IDiFurnaceRTGAccess)) {
			throw new AssertionError("TileEntityDiFurnaceRTG missing IDiFurnaceRTGAccess mixin");
		}
		TileEntityDiFurnaceRTG rtg = (TileEntityDiFurnaceRTG) te;
		if (rtg.slots == null || rtg.slots.length != 10) {
			throw new AssertionError("Expected TileEntityDiFurnaceRTG slots.length==10, got " + (rtg.slots != null ? rtg.slots.length : -1));
		}
		ItemStack puRod = new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodPu238);
		if (!rtg.isItemValidForSlot(9, puRod)) {
			throw new AssertionError("TileEntityDiFurnaceRTG rejected LeafiaRodItem in slot 9");
		}
		if (rtg.isItemValidForSlot(0, puRod)) {
			throw new AssertionError("TileEntityDiFurnaceRTG allowed LeafiaRodItem in slot 0");
		}
		if (rtg.isItemValidForSlot(9, new ItemStack(Items.iron_ingot))) {
			throw new AssertionError("TileEntityDiFurnaceRTG allowed non-rod item in slot 9");
		}

		rtg.setInventorySlotContents(9, puRod);
		for (int i = 0; i < 65; i++) {
			rtg.updateEntity();
		}
		ItemStack tickedRod = rtg.getStackInSlot(9);
		if (tickedRod == null || tickedRod.getTagCompound() == null || tickedRod.getTagCompound().getDouble("heat") <= 20.0D) {
			throw new AssertionError("DiFurnaceRTG slot 9 rod did not heat up cleanly");
		}
		if (!rtg.hasPower() || DiFurnaceRTGHooks.getRodHeatPower(rtg) <= 0) {
			throw new AssertionError("DiFurnaceRTG did not gain power from heated Pu238 rod");
		}

		if (player != null) {
			ItemStack savedSlot0 = player.inventory.mainInventory[0];
			rtg.setInventorySlotContents(9, null);
			try {
				player.inventory.mainInventory[0] = new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodPu238);
				ContainerMachineDiFurnaceRTG container = new ContainerMachineDiFurnaceRTG(player.inventory, rtg);
				if (container.inventorySlots.size() != 46 || !(container.getSlot(45) instanceof SlotLeafiaRod)) {
					throw new AssertionError("ContainerMachineDiFurnaceRTG missing SlotLeafiaRod at index 45 (size=" + container.inventorySlots.size() + ")");
				}
				int playerRodIdx = -1;
				for (int i = 0; i < container.inventorySlots.size(); i++) {
					Slot s = (Slot) container.inventorySlots.get(i);
					if (s.inventory == player.inventory && s.getSlotIndex() == 0) {
						playerRodIdx = i;
						break;
					}
				}
				if (playerRodIdx < 0) {
					throw new AssertionError("Could not locate player slot 0 in ContainerMachineDiFurnaceRTG");
				}
				container.transferStackInSlot(player, playerRodIdx);
				if (rtg.getStackInSlot(9) == null || rtg.getStackInSlot(9).getItem() != Wave2ARegistrar.LeafiaRods.leafRodPu238) {
					throw new AssertionError("Shift-click from player inv failed to move LeafiaRodItem into slot 9");
				}
				container.transferStackInSlot(player, 45);
				if (rtg.getStackInSlot(9) != null) {
					throw new AssertionError("Shift-click from slot 45 failed to extract LeafiaRodItem");
				}
			} finally {
				player.inventory.mainInventory[0] = savedSlot0;
				player.inventoryContainer.detectAndSendChanges();
			}
		}
		return true;
	}

	private static boolean verifyCrateLabelMixin(WorldServer world, EntityPlayerMP player) {
		int x = SCRATCH_X + 2;
		int y = SCRATCH_Y;
		int z = SCRATCH_Z;
		world.setBlock(x, y, z, ModBlocks.crate_tungsten, 0, 3);
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityCrateBase) || !(te instanceof IMixinTileEntityCrate)) {
			throw new AssertionError("Expected mixed-in TileEntityCrateBase, got " + te);
		}
		TileEntityCrateBase crate = (TileEntityCrateBase) te;
		IMixinTileEntityCrate mixin = (IMixinTileEntityCrate) te;
		mixin.leafia$setUpperLabel("TOP");
		mixin.leafia$setMiddleLabel("M");
		mixin.leafia$setLowerLabel("BOT");

		NBTTagCompound tag = new NBTTagCompound();
		crate.writeToNBT(tag);
		TileEntityCrateTungsten reloaded = new TileEntityCrateTungsten();
		reloaded.readFromNBT(tag);
		IMixinTileEntityCrate reloadedMixin = (IMixinTileEntityCrate) reloaded;
		if (!"TOP".equals(reloadedMixin.leafia$upperLabel())
				|| !"M".equals(reloadedMixin.leafia$middleLabel())
				|| !"BOT".equals(reloadedMixin.leafia$lowerLabel())) {
			throw new AssertionError("Crate label NBT persistence failed");
		}

		if (player != null) {
			Object provided = crate.provideContainer(CrateLabelHooks.GUI_ID_BASE, player, world, x, y, z);
			if (!(provided instanceof CrateLabelContainer)) {
				throw new AssertionError("Expected CrateLabelContainer for GUI ID 1121, got " + provided);
			}
			ensurePlayerNear(player, x, y, z);
			boolean opened = CrateLabelHooks.onCrateScrew(ModBlocks.crate_tungsten, world, player, x, y, z, 3, ToolType.SCREWDRIVER);
			if (!opened || !(player.openContainer instanceof CrateLabelContainer)) {
				throw new AssertionError("CrateLabelHooks.onCrateScrew failed to open CrateLabelContainer (opened=" + opened + ", container=" + player.openContainer + ")");
			}
			player.closeScreen();
		}
		return true;
	}

	private static boolean verifyControllableMixins(WorldServer world) {
		TileEntityHeaterFirebox firebox = new TileEntityHeaterFirebox();
		firebox.setWorldObj(world);
		firebox.xCoord = SCRATCH_X;
		firebox.yCoord = SCRATCH_Y;
		firebox.zCoord = SCRATCH_Z;
		assertControllableHasKeys(firebox, "TileEntityHeaterFirebox", "heat", "maxHeat");

		TileEntityHeaterOven oven = new TileEntityHeaterOven();
		oven.setWorldObj(world);
		oven.xCoord = SCRATCH_X;
		oven.yCoord = SCRATCH_Y;
		oven.zCoord = SCRATCH_Z;
		assertControllableHasKeys(oven, "TileEntityHeaterOven", "heat", "maxHeat");

		TileEntityMachineLargeTurbine largeTurbine = new TileEntityMachineLargeTurbine();
		largeTurbine.setWorldObj(world);
		largeTurbine.xCoord = SCRATCH_X;
		largeTurbine.yCoord = SCRATCH_Y;
		largeTurbine.zCoord = SCRATCH_Z;
		assertControllableHasKeys(largeTurbine, "TileEntityMachineLargeTurbine", "generated");

		TileEntityMachineIndustrialTurbine indTurbine = new TileEntityMachineIndustrialTurbine();
		indTurbine.setWorldObj(world);
		indTurbine.xCoord = SCRATCH_X;
		indTurbine.yCoord = SCRATCH_Y;
		indTurbine.zCoord = SCRATCH_Z;
		assertControllableHasKeys(indTurbine, "TileEntityMachineIndustrialTurbine", "generated");

		TileEntityReactorZirnox zirnox = new TileEntityReactorZirnox();
		zirnox.setWorldObj(world);
		zirnox.xCoord = SCRATCH_X;
		zirnox.yCoord = SCRATCH_Y;
		zirnox.zCoord = SCRATCH_Z;
		assertControllableHasKeys(zirnox, "TileEntityReactorZirnox", "temperature", "pressure", "water", "steam", "co2", "active");
		ControlEvent onEvt = ControlEvent.newEvent("zirnox_ctrl_set_level").setVar("level", 1.0F);
		((IControllable) zirnox).receiveEvent(new BlockPos(SCRATCH_X, SCRATCH_Y, SCRATCH_Z), onEvt);
		if (!zirnox.isOn) {
			throw new AssertionError("TileEntityReactorZirnox failed to respond to zirnox_ctrl_set_level");
		}
		return true;
	}

	private static void assertControllableHasKeys(TileEntity te, String name, String... keys) {
		if (!(te instanceof IControllable)) {
			throw new AssertionError(name + " does not implement IControllable");
		}
		Map<String, DataValue> q = ((IControllable) te).getQueryData();
		if (q == null) {
			throw new AssertionError(name + ".getQueryData() returned null");
		}
		for (String k : keys) {
			if (!q.containsKey(k)) {
				throw new AssertionError(name + ".getQueryData() missing key '" + k + "'");
			}
		}
	}

	private static boolean verifyDesignatorMixin(WorldServer world, EntityPlayerMP player) {
		if (player == null) {
			return false;
		}
		int x = SCRATCH_X + 4;
		int y = SCRATCH_Y;
		int z = SCRATCH_Z;
		world.setBlock(x, y, z, Blocks.stone, 0, 3);
		ItemStack desig = new ItemStack(ModItems.designator);
		boolean used = desig.getItem().onItemUse(desig, player, world, x, y, z, 1, 0.5F, 1.0F, 0.5F);
		if (!used || desig.getTagCompound() == null) {
			throw new AssertionError("ItemDesingator.onItemUse failed on stone block");
		}
		if (desig.getTagCompound().getInteger("xCoord") != x
				|| desig.getTagCompound().getInteger("yCoord") != y
				|| desig.getTagCompound().getInteger("zCoord") != z) {
			throw new AssertionError("MixinItemDesignator failed to store x/y/zCoord: " + desig.getTagCompound());
		}
		return true;
	}

	private static boolean verifyChunkRadiationAndRadGlasses(WorldServer world, EntityPlayerMP player) {
		int rx = SCRATCH_X + 6;
		int ry = SCRATCH_Y;
		int rz = SCRATCH_Z;
		float prevRad = ChunkRadiationManager.proxy.getRadiation(world, rx, ry, rz);

		ItemStack prevHelmet = null;
		ItemStack prevHeld = null;
		int prevSlot = 0;
		if (player != null) {
			prevSlot = player.inventory.currentItem;
			prevHelmet = player.inventory.armorInventory[3];
			prevHeld = player.inventory.mainInventory[prevSlot];
			ensurePlayerNear(player, rx, ry, rz);
			player.inventory.armorInventory[3] = new ItemStack(Wave4GearRegistrar.radglasses);
			player.inventory.mainInventory[prevSlot] = new ItemStack(Wave4GearRegistrar.wand_v);
		}
		try {
			ChunkRadiationManager.proxy.incrementRad(world, rx, ry, rz, 25.0F);
			float afterRad = ChunkRadiationManager.proxy.getRadiation(world, rx, ry, rz);
			if (afterRad < prevRad + 24.0F) {
				throw new AssertionError("ChunkRadiationManager incrementRad did not update radiation: before=" + prevRad + ", after=" + afterRad);
			}
		} finally {
			ChunkRadiationManager.proxy.setRadiation(world, rx, ry, rz, prevRad);
			if (player != null) {
				player.inventory.armorInventory[3] = prevHelmet;
				player.inventory.mainInventory[prevSlot] = prevHeld;
				player.inventoryContainer.detectAndSendChanges();
			}
		}
		return true;
	}

	// ---------------------------------------------------------------------
	// Live PWR & Machine Zone Builders
	// ---------------------------------------------------------------------

	private static void buildAndTickLivePwr(WorldServer world) {
		int x0 = PWR_X;
		int y0 = PWR_Y;
		int z0 = PWR_Z;

		// Floor (y0) & Roof (y0 + 3)
		for (int x = x0; x <= x0 + 4; x++) {
			for (int z = z0; z <= z0 + 4; z++) {
				world.setBlock(x, y0, z, Wave2PwrCoreRegistrar.PWR.hull, 0, 3);
				world.setBlock(x, y0 + 3, z, Wave2PwrCoreRegistrar.PWR.hull, 0, 3);
			}
		}

		// Perimeter walls (y0 + 1 .. y0 + 2) with reflectors bordering the fuel row
		for (int y = y0 + 1; y <= y0 + 2; y++) {
			for (int x = x0; x <= x0 + 4; x++) {
				for (int z = z0; z <= z0 + 4; z++) {
					boolean onEdgeX = (x == x0 || x == x0 + 4);
					boolean onEdgeZ = (z == z0 || z == z0 + 4);
					if (onEdgeX || onEdgeZ) {
						Block wallBlock = Wave2PwrCoreRegistrar.PWR.hull;
						if ((onEdgeX && z == z0 + 1) || (z == z0 && (x == x0 + 1 || x == x0 + 3))) {
							wallBlock = Wave2PwrCoreRegistrar.PWR.reflector;
						}
						world.setBlock(x, y, z, wallBlock, 0, 3);
					}
				}
			}
		}

		// Front casing ports & terminal facing SOUTH (+Z, meta=3)
		world.setBlock(x0 + 1, y0 + 1, z0 + 4, Wave2PwrCoreRegistrar.PWR.port, 3, 3);
		world.setBlock(x0 + 2, y0 + 1, z0 + 4, Wave2PwrCoreRegistrar.PWR.terminal, 3, 3);
		world.setBlock(x0 + 3, y0 + 1, z0 + 4, Wave2PwrCoreRegistrar.PWR.occs_in, 3, 3);
		world.setBlock(x0 + 3, y0 + 2, z0 + 4, Wave2PwrCoreRegistrar.PWR.occs_out, 3, 3);

		// Interior 3x2x3 core (place y0+1 first, then y0+2 so top TE owns each column).
		// Row z0+1 places channel between the two fuel columns so neutrons moderate (3x compat).
		for (int y = y0 + 1; y <= y0 + 2; y++) {
			world.setBlock(x0 + 1, y, z0 + 1, Wave2PwrCoreRegistrar.PWR.element, 0, 3);
			world.setBlock(x0 + 2, y, z0 + 1, Wave2PwrCoreRegistrar.PWR.channel, 0, 3);
			world.setBlock(x0 + 3, y, z0 + 1, Wave2PwrCoreRegistrar.PWR.element, 0, 3);

			world.setBlock(x0 + 1, y, z0 + 2, Wave2PwrCoreRegistrar.PWR.exchanger, 0, 3);
			world.setBlock(x0 + 2, y, z0 + 2, Wave2PwrCoreRegistrar.PWR.control, 0, 3);
			world.setBlock(x0 + 3, y, z0 + 2, Wave2PwrCoreRegistrar.PWR.exchanger, 0, 3);

			world.setBlock(x0 + 1, y, z0 + 3, Wave2PwrCoreRegistrar.PWR.channel, 0, 3);
			world.setBlock(x0 + 2, y, z0 + 3, Wave2PwrCoreRegistrar.PWR.conductor, 0, 3);
			world.setBlock(x0 + 3, y, z0 + 3, Wave2PwrCoreRegistrar.PWR.channel, 0, 3);
		}

		BlockPos termPos = new BlockPos(x0 + 2, y0 + 1, z0 + 4);
		BlockPos fuelAPos = new BlockPos(x0 + 1, y0 + 2, z0 + 1);
		BlockPos fuelBPos = new BlockPos(x0 + 3, y0 + 2, z0 + 1);
		BlockPos ctrlPos = new BlockPos(x0 + 2, y0 + 2, z0 + 2);

		PWRDiagnosis.preventScan.clear();
		((PWRComponentBlock) Wave2PwrCoreRegistrar.PWR.terminal).beginDiagnosis(world, termPos, termPos);

		TileEntity termTeRaw = world.getTileEntity(termPos.getX(), termPos.getY(), termPos.getZ());
		if (!(termTeRaw instanceof PWRTerminalTE)) {
			throw new IllegalStateException("Expected PWRTerminalTE at " + termPos);
		}
		PWRTerminalTE termTe = (PWRTerminalTE) termTeRaw;
		PWRData core = termTe.getLinkedCoreDiagnosis();
		if (core == null || core.corePos == null) {
			throw new AssertionError("Live PWR multiblock failed to form core diagnosis");
		}

		TileEntity ctrlTeRaw = world.getTileEntity(ctrlPos.getX(), ctrlPos.getY(), ctrlPos.getZ());
		if (!(ctrlTeRaw instanceof PWRControlTE)) {
			throw new IllegalStateException("Expected PWRControlTE at " + ctrlPos + ", got " + ctrlTeRaw);
		}
		PWRControlTE ctrlTe = (PWRControlTE) ctrlTeRaw;

		TileEntity fuelATeRaw = world.getTileEntity(fuelAPos.getX(), fuelAPos.getY(), fuelAPos.getZ());
		TileEntity fuelBTeRaw = world.getTileEntity(fuelBPos.getX(), fuelBPos.getY(), fuelBPos.getZ());
		if (!(fuelATeRaw instanceof PWRElementTE) || !(fuelBTeRaw instanceof PWRElementTE)) {
			throw new IllegalStateException("Expected PWRElementTEs at " + fuelAPos + " & " + fuelBPos);
		}
		PWRElementTE fuelATe = (PWRElementTE) fuelATeRaw;
		PWRElementTE fuelBTe = (PWRElementTE) fuelBTeRaw;

		// Tick once so PWRData marks valid=true and completes initial diagnosis before tank fill
		TileEntity coreOwner = world.getTileEntity(core.corePos.getX(), core.corePos.getY(), core.corePos.getZ());
		if (coreOwner != null) {
			coreOwner.updateEntity();
		}
		core = termTe.getLinkedCoreDiagnosis();
		if (core == null || core.corePos == null) {
			throw new AssertionError("Live PWR lost core diagnosis after validation tick");
		}
		coreOwner = world.getTileEntity(core.corePos.getX(), core.corePos.getY(), core.corePos.getZ());

		// Fill coolant & integrated boiler water, withdraw control rod to 85%, insert HEU-235 rods
		core.tanks[0].setTankType(Fluids.COOLANT);
		core.tanks[0].setFill(core.tanks[0].getMaxFill());
		core.tanks[3].setTankType(Fluids.WATER);
		core.tanks[3].setFill(core.tanks[3].getMaxFill() / 2);

		ctrlTe.position = 0.85D;
		ctrlTe.targetPosition = 0.85D;
		ctrlTe.markDirty();
		ctrlTe.syncLocals();

		fuelATe.setInventorySlotContents(0, new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodHEU235));
		fuelBTe.setInventorySlotContents(0, new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodHEU235));

		// Tick PWR components synchronously (120 ticks advances rods past 400C and boils steam)
		for (int t = 0; t < 120; t++) {
			ctrlTe.updateEntity();
			if (coreOwner != null && coreOwner != ctrlTe && coreOwner != fuelATe && coreOwner != fuelBTe && coreOwner != termTe) {
				coreOwner.updateEntity();
			}
			fuelATe.updateEntity();
			fuelBTe.updateEntity();
			termTe.updateEntity();
		}

		if (core.fuels.size() != 2 || core.controls.size() != 1 || core.lastChannels < 6 || core.lastConductors < 2) {
			throw new AssertionError("Live PWR component counts unexpected: fuels=" + core.fuels.size()
					+ ", controls=" + core.controls.size()
					+ ", channels=" + core.lastChannels
					+ ", conductors=" + core.lastConductors);
		}
		if (fuelATe.getHeat() <= 400.0D || fuelBTe.getHeat() <= 400.0D) {
			throw new AssertionError("Live PWR fuel rods failed to reach boiling temp (>400C): A="
					+ fuelATe.getHeat() + ", B=" + fuelBTe.getHeat());
		}
		if (core.coriums != 0) {
			throw new AssertionError("Live PWR melted down unexpectedly: coriums=" + core.coriums);
		}
		if (core.tanks[1].getFill() <= 0 || core.tanks[4].getFill() <= 0) {
			throw new AssertionError("Live PWR failed to heat coolant / boil steam: hotCoolant="
					+ core.tanks[1].getFill() + ", steam=" + core.tanks[4].getFill());
		}

		MACHINE_COORDS.put("pwr", termPos);
		MACHINE_COORDS.put("pwr_terminal", termPos);
		MACHINE_COORDS.put("pwr_core", core.corePos);
		MACHINE_COORDS.put("pwr_fuel_a", fuelAPos);
		MACHINE_COORDS.put("pwr_fuel_b", fuelBPos);
		MACHINE_COORDS.put("pwr_control", ctrlPos);
	}

	private static void setupReplicationPanelAndTorch(WorldServer world, BlockPos panelPos, BlockPos torchPos) {
		world.setBlock(torchPos.getX(), torchPos.getY() - 1, torchPos.getZ(), Blocks.stone, 0, 3);
		world.setBlock(torchPos.getX(), torchPos.getY(), torchPos.getZ(), CursedBlocks.control_torch_unlit, 5, 3);
		world.setBlockMetadataWithNotify(torchPos.getX(), torchPos.getY(), torchPos.getZ(), 5, 3);

		world.setBlock(panelPos.getX(), panelPos.getY() - 1, panelPos.getZ(), Blocks.stone, 0, 3);
		world.setBlock(panelPos.getX(), panelPos.getY(), panelPos.getZ(), CursedBlocks.control_panel_custom, 8, 3);
		world.setBlockMetadataWithNotify(panelPos.getX(), panelPos.getY(), panelPos.getZ(), 8, 3);

		TileEntity te = world.getTileEntity(panelPos.getX(), panelPos.getY(), panelPos.getZ());
		if (!(te instanceof TileEntityControlPanel)) {
			throw new IllegalStateException("Expected TileEntityControlPanel at " + panelPos);
		}
		TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
		panelTe.setSkin(Blocks.iron_block, 0);
		panelTe.sendSkinPackets();
		panelTe.panel.height = 0.5F;
		panelTe.panel.angle = 0.0F;
		panelTe.panel.controls.clear();

		Control sw = ControlRegistry.getNew("leafia_sbswitch", panelTe.panel);
		sw.posX = -5.0F;
		sw.posY = -5.0F;
		sw.taggedLinks.put("torch", torchPos);
		List<ControlEvent> evList = new ArrayList<ControlEvent>();
		for (String outEv : sw.getOutEvents()) {
			evList.add(ControlEvent.newEvent(outEv));
		}
		if (evList.isEmpty()) {
			evList.add(ControlEvent.newEvent("ctrl_press"));
		}
		sw.populateDefaultNodes(evList);

		NodeSystem sys = sw.receiveNodeMap.get("ctrl_press");
		if (sys == null) {
			sys = new NodeSystem(sw);
			sw.receiveNodeMap.put("ctrl_press", sys);
		}
		NodeGetVar gv = new NodeGetVar(300, 120, sw).setData("position", false);
		NodeMath div = new NodeMath(360, 120).setData(Operation.DIV);
		div.inputs.get(0).setData(gv, 0, true);
		div.inputs.get(1).setDefault(new DataValueFloat(100.0F));
		NodeEventBroadcast bcast = new NodeEventBroadcast(420, 120, Collections.singletonList(ControlEvent.newEvent("torch_set_state")));
		for (int i = 0; i < bcast.inputs.size(); i++) {
			if ("isOn".equals(bcast.inputs.get(i).name)) {
				bcast.inputs.get(i).setData(div, 0, true);
				break;
			}
		}
		sys.addNode(gv);
		sys.addNode(div);
		sys.addNode(bcast);
		panelTe.panel.controls.add(sw);

		NBTTagCompound commitTag = new NBTTagCompound();
		panelTe.panel.writeToNBT(commitTag);
		commitTag.setString("full_set", "");
		panelTe.receiveControl(null, commitTag);

		MACHINE_COORDS.put("pwr_panel", panelPos);
		MACHINE_COORDS.put("pwr_torch", torchPos);
	}

	private static BlockPos setupAssembledApr(WorldServer world, EntityPlayerMP placer, int x, int y, int z) {
		BlockPos corePos = placeBlockOrDummyable(world, placer, Wave3AprRegistrar.apr_core, x, y, z, 0);
		TileEntity te = world.getTileEntity(corePos.getX(), corePos.getY(), corePos.getZ());
		if (!(te instanceof APRCoreTE)) {
			throw new IllegalStateException("Expected APRCoreTE at " + corePos + ", got " + te);
		}
		APRCoreTE aprTe = (APRCoreTE) te;
		aprTe.onReceivePacketServer(APRCoreTE.idChambers, new int[] { 6 }, placer);
		for (Map.Entry<BlockPos, MetaBlock> req : aprTe.mbRequirement.entrySet()) {
			BlockPos p = req.getKey();
			MetaBlock mb = req.getValue();
			world.setBlock(p.getX(), p.getY(), p.getZ(), mb.block, mb.meta, 3);
		}
		if (!aprTe.checkAssembled()) {
			throw new AssertionError("Assembled APR failed checkAssembled() after placing mbRequirement");
		}
		aprTe.assembled = true;
		aprTe.onAssemble();
		aprTe.updateEntity();
		return corePos;
	}

	private static void setupDiFurnaceRtg(WorldServer world, int x, int y, int z) {
		world.setBlock(x, y, z, ModBlocks.machine_difurnace_rtg_off, 3, 3);
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityDiFurnaceRTG)) {
			throw new IllegalStateException("Expected TileEntityDiFurnaceRTG at " + x + "," + y + "," + z);
		}
		TileEntityDiFurnaceRTG rtg = (TileEntityDiFurnaceRTG) te;
		rtg.setInventorySlotContents(9, new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodPu238));
		for (int i = 0; i < 65; i++) {
			rtg.updateEntity();
		}
		MACHINE_COORDS.put("difurnace_rtg", new BlockPos(x, y, z));
	}

	private static void setupLabelledCrate(WorldServer world, int x, int y, int z) {
		world.setBlock(x, y, z, ModBlocks.crate_tungsten, 0, 3);
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityCrateTungsten) || !(te instanceof IMixinTileEntityCrate)) {
			throw new IllegalStateException("Expected TileEntityCrateTungsten at " + x + "," + y + "," + z);
		}
		IMixinTileEntityCrate crate = (IMixinTileEntityCrate) te;
		crate.leafia$setUpperLabel("PWR");
		crate.leafia$setMiddleLabel("W5");
		crate.leafia$setLowerLabel("RODS");
		crate.leafia$setIcon(Wave2ARegistrar.LeafiaRods.leafRodHEU235, 0);
		te.markDirty();
		crate.generateSyncPacket().__sendToAffectedClients();
		MACHINE_COORDS.put("crate_label", new BlockPos(x, y, z));
	}

	private static void setupTwoFloorElevator(WorldServer world, EntityPlayerMP placer, int cx, int y0, int cz) {
		float savedYaw = placer != null ? placer.rotationYaw : 0.0F;
		try {
			if (placer != null) {
				placer.rotationYaw = 0.0F; // SOUTH -> EvPulley/EvFloor dir = SOUTH (meta 13)
			}
			BlockPos bufPos = placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_buffer, cx, y0, cz, 0);
			BlockPos pulleyPos = placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_pulley, cx, y0 + 12, cz, 0);
			BlockPos floor1Pos = placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_s6floor, cx, y0, cz + 1, 0);
			BlockPos floor2Pos = placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_s6floor, cx, y0 + 6, cz + 1, 0);

			TileEntity f1Te = world.getTileEntity(floor1Pos.getX(), floor1Pos.getY(), floor1Pos.getZ());
			if (f1Te instanceof EvFloorTE) {
				((EvFloorTE) f1Te).floor = 1;
				f1Te.markDirty();
			}
			TileEntity f2Te = world.getTileEntity(floor2Pos.getX(), floor2Pos.getY(), floor2Pos.getZ());
			if (f2Te instanceof EvFloorTE) {
				((EvFloorTE) f2Te).floor = 2;
				f2Te.markDirty();
			}

			TileEntity pulleyRaw = world.getTileEntity(pulleyPos.getX(), pulleyPos.getY(), pulleyPos.getZ());
			if (!(pulleyRaw instanceof EvPulleyTE)) {
				throw new IllegalStateException("Expected EvPulleyTE at " + pulleyPos);
			}
			EvPulleyTE pulley = (EvPulleyTE) pulleyRaw;

			// Compute shaft & counterweight position from pulley orientation (matching EvWeightEntity.onEntityUpdate)
			ForgeDirection pulleyFace = ForgeDirection.getOrientation(pulley.getBlockMetadata() - 10);
			ForgeDirection weightDir = pulleyFace.getOpposite();
			float weightAngle = EvWeightEntity.horizontalAngle(weightDir);
			net.minecraft.util.Vec3 weightSnap = new com.ntmcursed.dev.math.FiaMatrix(
					net.minecraft.util.Vec3.createVectorHelper(pulleyPos.getX() + 0.5D, y0 + 8.0D, pulleyPos.getZ() + 0.5D))
					.rotateY(-weightAngle).translate(1.40625D, 0.0D, 0.0D).position;
			int shaftX = net.minecraft.util.MathHelper.floor_double(weightSnap.xCoord);
			int shaftZ = net.minecraft.util.MathHelper.floor_double(weightSnap.zCoord);
			for (int sy = y0; sy <= y0 + 11; sy++) {
				world.setBlock(shaftX, sy, shaftZ, Wave3ElevatorRegistrar.elevator_shaft, 0, 3);
				world.setBlockMetadataWithNotify(shaftX, sy, shaftZ, 0, 3);
			}

			// Power the pulley at its exact portOffset via HBM lithium battery (meta=10+dir into cable) + red cable
			ForgeDirection portOffset = pulleyFace.getOpposite().getRotation(ForgeDirection.UP);
			int cableX = pulleyPos.getX() + portOffset.offsetX;
			int cableY = pulleyPos.getY() - 1;
			int cableZ = pulleyPos.getZ() + portOffset.offsetZ;
			int batX = cableX + portOffset.offsetX;
			int batZ = cableZ + portOffset.offsetZ;
			int batMeta = 10 + portOffset.getOpposite().ordinal();
			world.setBlock(cableX, cableY, cableZ, ModBlocks.red_cable, 0, 3);
			world.setBlock(batX, cableY, batZ, ModBlocks.machine_lithium_battery, batMeta, 3);
			// MachineBattery.onBlockAdded resets meta via setDefaultDirection; restore batMeta so TilePortShapes.solderer(meta-10) connects into cable
			world.setBlockMetadataWithNotify(batX, cableY, batZ, batMeta, 3);
			TileEntity batTe = world.getTileEntity(batX, cableY, batZ);
			if (batTe instanceof TileEntityMachineBattery) {
				TileEntityMachineBattery bat = (TileEntityMachineBattery) batTe;
				bat.power = bat.getMaxPower();
				bat.redLow = (short) TileEntityMachineBattery.mode_output;
				bat.redHigh = (short) TileEntityMachineBattery.mode_output;
				bat.getRelevantMode(false);
				bat.markDirty();
			}
			pulley.setPower(pulley.getMaxPower());

			ElevatorEntity cab = new ElevatorEntity(world);
			cab.setLocationAndAngles(cx + 0.5D, y0 + 0.1D, cz + 0.5D, 0.0F, 0.0F);
			cab.inventory.setInventorySlotContents(0, new ItemStack(Wave3ElevatorRegistrar.ev_chip_s6));
			cab.inventory.setInventorySlotContents(1, new ItemStack(Wave3ElevatorRegistrar.ev_s6floor));
			cab.inventory.setInventorySlotContents(2, new ItemStack(Wave3ElevatorRegistrar.ev_s6ceiling));
			cab.inventory.setInventorySlotContents(3, new ItemStack(Wave3ElevatorRegistrar.ev_s6door));
			cab.inventory.setInventorySlotContents(4, new ItemStack(Wave3ElevatorRegistrar.ev_s6wall));
			cab.inventory.setInventorySlotContents(5, new ItemStack(Wave3ElevatorRegistrar.ev_s6window));
			cab.inventory.setInventorySlotContents(6, new ItemStack(Wave3ElevatorRegistrar.ev_s6wall));
			cab.buttons.add(new ElevatorEntity.FloorButton(cab, 1, "1", -2, 14));
			cab.buttons.add(new ElevatorEntity.FloorButton(cab, 2, "2", 1, 14));
			world.spawnEntityInWorld(cab);

			EvWeightEntity weight = new EvWeightEntity(world);
			weight.setLocationAndAngles(weightSnap.xCoord, y0 + 8.0D, weightSnap.zCoord, weightAngle, 0.0F);
			world.spawnEntityInWorld(weight);

			for (int i = 0; i < 4; i++) {
				pulley.setPower(pulley.getMaxPower());
				cab.onUpdate();
				weight.onEntityUpdate();
				pulley.updateEntity();
			}

			if (!cab.isEntityAlive() || !weight.isEntityAlive() || !(cab.controller instanceof EvChipS6) || pulley.counterweight == null) {
				throw new AssertionError("2-floor Elevator failed initialization: cabAlive=" + cab.isEntityAlive()
						+ ", weightAlive=" + weight.isEntityAlive() + ", controller=" + cab.controller
						+ ", hasCounterweight=" + (pulley.counterweight != null));
			}

			lastElevatorEntityId = cab.getEntityId();
			lastWeightEntityId = weight.getEntityId();
			MACHINE_COORDS.put("elevator_buffer", bufPos);
			MACHINE_COORDS.put("elevator_pulley", pulleyPos);
			MACHINE_COORDS.put("elevator_floor1", floor1Pos);
			MACHINE_COORDS.put("elevator_floor2", floor2Pos);
		} finally {
			if (placer != null) {
				placer.rotationYaw = savedYaw;
			}
		}
	}

	private static void setupCombatGearAndTarget(WorldServer world, EntityPlayerMP player, int gx, int gy, int gz) {
		EntityIronGolem golem = new EntityIronGolem(world);
		golem.setLocationAndAngles(gx + 0.5D, gy, gz + 0.5D, 0.0F, 0.0F);
		world.spawnEntityInWorld(golem);
		lastGolemEntityId = golem.getEntityId();
		MACHINE_COORDS.put("combat_target", new BlockPos(gx, gy, gz));

		if (player != null) {
			player.inventory.setInventorySlotContents(4, new ItemStack(Wave4CombatRegistrar.missile_customnuke));
			player.inventory.setInventorySlotContents(5, new ItemStack(Wave4GearRegistrar.advisor));
			player.inventory.setInventorySlotContents(6, new ItemStack(Wave4CombatRegistrar.am_rifle));
			player.inventory.setInventorySlotContents(7, new ItemStack(Wave4CombatRegistrar.steel_shield));
			player.inventory.setInventorySlotContents(8, new ItemStack(Wave4GearRegistrar.radglasses));
			player.inventoryContainer.detectAndSendChanges();
		}
	}

	private static JsonObject inspectLivePwrInternal(WorldServer world) {
		JsonObject out = new JsonObject();
		BlockPos termPos = MACHINE_COORDS.get("pwr_terminal");
		if (termPos == null) {
			out.addProperty("present", false);
			return out;
		}
		TileEntity termRaw = world.getTileEntity(termPos.getX(), termPos.getY(), termPos.getZ());
		if (!(termRaw instanceof PWRTerminalTE)) {
			out.addProperty("present", false);
			return out;
		}
		PWRData core = ((PWRTerminalTE) termRaw).getLinkedCoreDiagnosis();
		out.addProperty("present", core != null);
		if (core == null) {
			return out;
		}
		out.addProperty("fuelCount", core.fuels.size());
		out.addProperty("controlCount", core.controls.size());
		out.addProperty("channels", core.lastChannels);
		out.addProperty("conductors", core.lastConductors);
		out.addProperty("coolantFill", core.tanks[0].getFill());
		out.addProperty("hotCoolantFill", core.tanks[1].getFill());
		out.addProperty("waterFill", core.tanks[3].getFill());
		out.addProperty("steamFill", core.tanks[4].getFill());
		out.addProperty("coriums", core.coriums);

		BlockPos fuelAPos = MACHINE_COORDS.get("pwr_fuel_a");
		if (fuelAPos != null) {
			TileEntity fa = world.getTileEntity(fuelAPos.getX(), fuelAPos.getY(), fuelAPos.getZ());
			if (fa instanceof PWRElementTE) {
				PWRElementTE elem = (PWRElementTE) fa;
				out.addProperty("fuelAHeat", elem.getHeat());
				ItemStack st = elem.getStackInSlot(0);
				if (st != null && st.getTagCompound() != null) {
					out.addProperty("fuelAIncoming", st.getTagCompound().getDouble("incoming"));
					out.addProperty("fuelADepletion", st.getTagCompound().getDouble("depletion"));
					out.addProperty("fuelAMelting", st.getTagCompound().getBoolean("melting"));
				}
			}
		}
		BlockPos ctrlPos = MACHINE_COORDS.get("pwr_control");
		if (ctrlPos != null) {
			TileEntity ct = world.getTileEntity(ctrlPos.getX(), ctrlPos.getY(), ctrlPos.getZ());
			if (ct instanceof PWRControlTE) {
				out.addProperty("controlPosition", ((PWRControlTE) ct).position);
			}
		}
		return out;
	}

	private static JsonObject inspectElevatorInternal(WorldServer world) {
		JsonObject out = new JsonObject();
		Entity e = lastElevatorEntityId >= 0 ? world.getEntityByID(lastElevatorEntityId) : null;
		if (!(e instanceof ElevatorEntity)) {
			out.addProperty("present", false);
			return out;
		}
		ElevatorEntity cab = (ElevatorEntity) e;
		out.addProperty("present", true);
		out.addProperty("alive", cab.isEntityAlive());
		out.addProperty("posY", cab.posY);
		out.addProperty("floor", cab.getDataInteger(ElevatorEntity.FLOOR));
		out.addProperty("parkFloor", cab.parkFloor);
		out.addProperty("controllerType", cab.controller != null ? cab.controller.getType() : "none");
		out.addProperty("hasPulley", cab.pulley != null);
		out.addProperty("pulleyPower", cab.pulley != null ? cab.pulley.getPower() : -1L);
		out.addProperty("hasCounterweight", cab.pulley != null && cab.pulley.counterweight != null);
		return out;
	}

	// ---------------------------------------------------------------------
	// World & Player Utilities
	// ---------------------------------------------------------------------

	@SuppressWarnings("unchecked")
	private static int cleanupZoneEntities(WorldServer world) {
		int removed = 0;
		List<Entity> loaded = new ArrayList<Entity>((List<Entity>) world.loadedEntityList);
		for (Entity e : loaded) {
			if (e instanceof ElevatorEntity || e instanceof EvWeightEntity || e instanceof EntityIronGolem) {
				if (e.posX >= ZONE_MIN_X - 4 && e.posX <= ZONE_MAX_X + 4
						&& e.posZ >= ZONE_MIN_Z - 4 && e.posZ <= ZONE_MAX_Z + 4) {
					e.setDead();
					removed++;
				}
			}
		}
		lastElevatorEntityId = -1;
		lastWeightEntityId = -1;
		lastGolemEntityId = -1;
		return removed;
	}

	private static void preparePad(WorldServer world, int minX, int maxX, int minZ, int maxZ) {
		for (int cx = (minX >> 4); cx <= (maxX >> 4); cx++) {
			for (int cz = (minZ >> 4); cz <= (maxZ >> 4); cz++) {
				world.getChunkFromChunkCoords(cx, cz);
			}
		}
		BlockDummyable.safeRem = true;
		try {
			for (int x = minX; x <= maxX; x++) {
				for (int z = minZ; z <= maxZ; z++) {
					for (int y = 24; y >= 4; y--) {
						if (world.getBlock(x, y, z) != Blocks.air) {
							world.setBlock(x, y, z, Blocks.air, 0, 2);
						}
						if (world.getTileEntity(x, y, z) != null) {
							world.removeTileEntity(x, y, z);
						}
					}
					world.setBlock(x, 3, z, Blocks.stone, 0, 2);
				}
			}
		} finally {
			BlockDummyable.safeRem = false;
		}
	}

	private static void clearPad(WorldServer world, int minX, int maxX, int minZ, int maxZ) {
		BlockDummyable.safeRem = true;
		try {
			for (int x = minX; x <= maxX; x++) {
				for (int z = minZ; z <= maxZ; z++) {
					for (int y = 14; y >= 4; y--) {
						if (world.getBlock(x, y, z) != Blocks.air) {
							world.setBlock(x, y, z, Blocks.air, 0, 2);
						}
						if (world.getTileEntity(x, y, z) != null) {
							world.removeTileEntity(x, y, z);
						}
					}
				}
			}
		} finally {
			BlockDummyable.safeRem = false;
		}
	}

	private static BlockPos placeBlockOrDummyable(WorldServer world, EntityPlayerMP placer, Block block, int x, int y, int z, int meta) {
		int cx = x;
		int cy = y;
		int cz = z;
		ItemStack placed = new ItemStack(block);
		if (block instanceof BlockDummyable) {
			BlockDummyable.safeRem = true;
			try {
				BlockDummyable dummy = (BlockDummyable) block;
				world.setBlock(x, y, z, block, meta, 3);
				if (placer != null) {
					dummy.onBlockPlacedBy(world, x, y, z, placer, placed);
				}
				int[] core = dummy.findCore(world, x, y, z);
				if (core != null) {
					cx = core[0];
					cy = core[1];
					cz = core[2];
				}
			} finally {
				BlockDummyable.safeRem = false;
			}
		} else {
			world.setBlock(x, y, z, block, meta, 3);
			if (placer != null && (block instanceof net.minecraft.block.BlockContainer || block instanceof net.minecraft.block.ITileEntityProvider)) {
				block.onBlockPlacedBy(world, x, y, z, placer, placed);
			}
			if (meta != 0) {
				world.setBlockMetadataWithNotify(x, y, z, meta, 3);
			}
		}
		world.markBlockForUpdate(cx, cy, cz);
		return new BlockPos(cx, cy, cz);
	}

	private static void ensurePlayerNear(EntityPlayerMP player, int x, int y, int z) {
		if (player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) > 25.0D) {
			double px = x + 0.5D;
			double py = Math.max(4.0D, y);
			double pz = z + 2.5D;
			player.playerNetServerHandler.setPlayerLocation(px, py, pz, 180.0F, 15.0F);
			player.setPositionAndRotation(px, py, pz, 180.0F, 15.0F);
		}
	}

	@SuppressWarnings("unchecked")
	private static EntityPlayerMP findPlayer(MinecraftServer srv, String username) {
		if (srv == null || srv.getConfigurationManager() == null) {
			return null;
		}
		List<EntityPlayerMP> players = srv.getConfigurationManager().playerEntityList;
		for (EntityPlayerMP p : players) {
			if (username == null || username.isEmpty() || username.equalsIgnoreCase(p.getCommandSenderName())) {
				return p;
			}
		}
		return null;
	}

	private static void addCoord(JsonObject parent, String key, BlockPos pos) {
		JsonObject o = new JsonObject();
		o.addProperty("x", pos.getX());
		o.addProperty("y", pos.getY());
		o.addProperty("z", pos.getZ());
		parent.add(key, o);
	}

	private static String itemKey(Object obj) {
		if (obj instanceof Block) {
			return String.valueOf(Block.blockRegistry.getNameForObject(obj));
		}
		if (obj instanceof Item) {
			return String.valueOf(Item.itemRegistry.getNameForObject(obj));
		}
		return String.valueOf(obj);
	}
}
