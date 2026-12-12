package com.ntmcursed.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.FluidPump.TileEntityFluidPump;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.ArcWelderRecipes;
import com.hbm.inventory.recipes.ArcWelderRecipes.ArcWelderRecipe;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.CompressorRecipes;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.GasCentrifugeRecipes;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.inventory.recipes.PlasmaForgeRecipes;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes;
import com.hbm.inventory.recipes.PyroOvenRecipes.PyroOvenRecipe;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.tileentity.machine.TileEntityBlastDoor;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.tileentity.machine.TileEntityMachineSiren;
import com.hbm.tileentity.machine.storage.TileEntityBarrel;
import com.hbm.tileentity.machine.storage.TileEntityBatterySocket;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.BlockControlPanel;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.ControlPanel;
import com.ntmcursed.controlpanel.ControlRegistry;
import com.ntmcursed.controlpanel.ControlTorchBlock;
import com.ntmcursed.controlpanel.ControlTorchTE;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import com.ntmcursed.controlpanel.ic10.IC10;
import com.ntmcursed.controlpanel.modular.NTMControlPanelRegistry;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.nodes.NodeEventBroadcast;
import com.ntmcursed.controlpanel.nodes.NodeGetVar;
import com.ntmcursed.controlpanel.nodes.NodeMath;
import com.ntmcursed.controlpanel.nodes.NodeMath.Operation;
import com.ntmcursed.controlpanel.nodes.NodeRedstoneOutput;
import com.ntmcursed.controlpanel.nodes.NodeSetVar;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodCrafting;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes;
import com.ntmcursed.contents.potion.LeafiaPotion;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.DfcRecipes;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.IDfcReceiver;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.debris.AbsorberShrapnelEntity;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TileDfcBase;
import com.ntmcursed.dfc.tile.TileExchanger;
import com.ntmcursed.dfc.tile.TilePulser;
import com.ntmcursed.init.CursedMats;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.init.Wave1BRegistrar;
import com.ntmcursed.init.Wave1CRegistrar;
import com.ntmcursed.init.Wave1DRegistrar;
import com.ntmcursed.init.Wave1ERegistrar;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilConstructionRecipe;
import com.hbm.inventory.recipes.anvil.AnvilRecipes.AnvilOutput;
import com.ntmcursed.init.Wave2ARegistrar;
import com.ntmcursed.init.Wave2BombsRegistrar;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.init.Wave2PwrUiRegistrar;
import com.ntmcursed.init.Wave2ZirnoxRegistrar;
import com.ntmcursed.init.Wave3AmsRegistrar;
import com.ntmcursed.init.Wave3AprRegistrar;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.init.Wave3HeatexRegistrar;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.init.Wave3MixingVatRegistrar;
import com.ntmcursed.init.Wave3ModularTurbineRegistrar;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.contents.effects.nuke.NukeLCA;
import com.ntmcursed.contents.effects.torex.LCETorex;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.CommandLeaf;
import com.ntmcursed.contents.bomb.missile.customnuke.entity.CustomNukeMissileEntity;
import com.ntmcursed.contents.gear.combat.guns.GunInit;
import com.ntmcursed.contents.gear.combat.guns.am_rifle.AMRifleBeam;
import com.ntmcursed.contents.worldgen.AddonBiomes;
import com.ntmcursed.contents.worldgen.biomes.effects.HasAcidicRain;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater;
import com.ntmcursed.contents.worldgen.lib.SellacityRoadChunk;
import com.ntmcursed.database.AirbustMissiles;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.init.AddonAdvancements;
import com.ntmcursed.init.Wave4CanneryMiscRegistrar;
import com.ntmcursed.init.Wave4CombatRegistrar;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.misc.LeafiaBlockReplacer;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling.EnumGrenadeFilling;
import java.util.Random;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisCrafting;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import com.hbm.inventory.recipes.SolderingRecipes;
import com.hbm.inventory.recipes.SolderingRecipes.SolderingRecipe;
import com.ntmcursed.net.FxSender;
import com.ntmcursed.test.ipc.TestIpcProtocol;
import com.ntmcursed.test.ipc.TestIpcProtocol.TestCommandHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.EntityRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Server-thread IPC command implementations for {@link CursedSelfTestMod}.
 * Strictly contains zero client/OpenGL classes so dedicated servers load cleanly.
 */
public final class ServerTestCommands {

	private ServerTestCommands() {
	}

	public static void registerAll() {
		CursedSelfTestMod.registerServerHandler("ping", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				JsonObject out = new JsonObject();
				out.addProperty("ok", true);
				out.addProperty("role", CursedSelfTestMod.getRole());
				out.addProperty("participant", CursedSelfTestMod.getParticipant());
				MinecraftServer srv = MinecraftServer.getServer();
				out.addProperty("tickCounter", srv != null ? srv.getTickCounter() : -1);
				Runtime rt = Runtime.getRuntime();
				out.addProperty("usedHeapMb", (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
				out.addProperty("maxHeapMb", rt.maxMemory() / (1024L * 1024L));
				return out;
			}
		});

		CursedSelfTestMod.registerServerHandler("getRegistries", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGetRegistries();
			}
		});

		CursedSelfTestMod.registerServerHandler("resetArena", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleResetArena(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("setBlock", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleSetBlock(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("placeControlTorch", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceControlTorch(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("placeControlPanel", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceControlPanel(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("inspectControlPanel", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleInspectControlPanel(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("placeDfcSetup", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceDfcSetup(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("inspectDfc", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleInspectDfc(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("placeControllableMachine", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceControllableMachine(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("inspectTileEntity", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleInspectTileEntity(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("sendControlEvent", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleSendControlEvent(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("inspectRedstone", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleInspectRedstone(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("teleportPlayer", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleTeleportPlayer(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("giveItem", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGiveItem(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("executeCommand", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleExecuteCommand(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("triggerShakeFx", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleTriggerShakeFx(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("verifyRecipes", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleVerifyRecipes();
			}
		});

		CursedSelfTestMod.registerServerHandler("verifyWave1Registries", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleVerifyWave1Registries();
			}
		});

		CursedSelfTestMod.registerServerHandler("placeWave1Showcase", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceWave1Showcase(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("verifyWave2Registries", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleVerifyWave2Registries();
			}
		});

		CursedSelfTestMod.registerServerHandler("placeWave2Showcase", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceWave2Showcase(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("spawnWave2Entities", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleSpawnWave2Entities(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("cleanupWave2Entities", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleCleanupWave2Entities(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("verifyWave3Registries", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleVerifyWave3Registries();
			}
		});

		CursedSelfTestMod.registerServerHandler("placeWave3Showcase", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceWave3Showcase(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("cleanupWave3Entities", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleCleanupWave3Entities(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("verifyWave4Registries", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleVerifyWave4Registries();
			}
		});

		CursedSelfTestMod.registerServerHandler("placeWave4Showcase", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handlePlaceWave4Showcase(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("runWave4Commands", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleRunWave4Commands(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("cleanupWave4Entities", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleCleanupWave4Entities(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("verifyWave5MixinsAndRecipes", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				String playerName = TestIpcProtocol.getString(args, "username", "");
				String[] cmdArgs = playerName.isEmpty() ? new String[0] : new String[] { playerName };
				return Wave5ServerTests.verifyWave5MixinsAndRecipes(MinecraftServer.getServer(), MinecraftServer.getServer(), cmdArgs);
			}
		});

		CursedSelfTestMod.registerServerHandler("setupLivePwrAndMachines", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				String playerName = TestIpcProtocol.getString(args, "username", "");
				String[] cmdArgs = playerName.isEmpty() ? new String[0] : new String[] { playerName };
				return Wave5ServerTests.setupLivePwrAndMachines(MinecraftServer.getServer(), MinecraftServer.getServer(), cmdArgs);
			}
		});

		CursedSelfTestMod.registerServerHandler("openMachineGuiForPlayer", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return Wave5ServerTests.openMachineGuiForPlayerJson(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("triggerWave5ZoneAction", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return Wave5ServerTests.triggerWave5ZoneAction(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("inspectLiveWave5State", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return Wave5ServerTests.inspectLiveWave5State(args);
			}
		});

		CursedSelfTestMod.registerServerHandler("shutdown", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				MinecraftServer srv = MinecraftServer.getServer();
				if (srv != null) {
					srv.initiateShutdown();
				}
				JsonObject out = new JsonObject();
				out.addProperty("shuttingDown", srv != null);
				return out;
			}
		});
	}

	private static WorldServer requireWorld(JsonObject args) {
		int dim = TestIpcProtocol.getInt(args, "dim", 0);
		MinecraftServer srv = MinecraftServer.getServer();
		if (srv == null) {
			throw new IllegalStateException("MinecraftServer is null");
		}
		WorldServer world = srv.worldServerForDimension(dim);
		if (world == null) {
			throw new IllegalStateException("WorldServer is null for dimension " + dim);
		}
		return world;
	}

	@SuppressWarnings("unchecked")
	private static EntityPlayerMP findPlayer(JsonObject args) {
		String username = TestIpcProtocol.getString(args, "username", "");
		MinecraftServer srv = MinecraftServer.getServer();
		if (srv == null || srv.getConfigurationManager() == null) {
			return null;
		}
		List<EntityPlayerMP> players = srv.getConfigurationManager().playerEntityList;
		for (EntityPlayerMP p : players) {
			if (username.isEmpty() || username.equalsIgnoreCase(p.getCommandSenderName())) {
				return p;
			}
		}
		return null;
	}

	private static JsonObject handleGetRegistries() {
		JsonObject out = new JsonObject();
		out.addProperty("modLoaded", Loader.isModLoaded("ntmcursed"));

		JsonArray mixinConfigs = new JsonArray();
		boolean lateLoaded = false;
		boolean lateVisited = false;
		int totalTargetClasses = 0;
		java.util.Collection<Config> allCfgs = new java.util.LinkedHashSet<Config>(Mixins.getConfigs());
		try {
			Field allCfgsField = Config.class.getDeclaredField("allConfigs");
			allCfgsField.setAccessible(true);
			@SuppressWarnings("unchecked")
			Map<String, Config> allMap = (Map<String, Config>) allCfgsField.get(null);
			if (allMap != null) {
				allCfgs.addAll(allMap.values());
			}
		} catch (Throwable ignored) {
		}
		for (Config cfg : allCfgs) {
			if (cfg != null) {
				mixinConfigs.add(new com.google.gson.JsonPrimitive(cfg.getName()));
				if ("mixins.ntmcursed.late.json".equals(cfg.getName())) {
					lateLoaded = true;
					lateVisited = cfg.isVisited();
					if (cfg.getConfig() != null && cfg.getConfig().getTargets() != null) {
						totalTargetClasses = Math.max(totalTargetClasses, cfg.getConfig().getTargets().size());
					}
				}
			}
		}
		if (!lateLoaded) {
			for (String clsName : new String[] {
					"com/hbm/tileentity/machine/TileEntityCore",
					"com.hbm.tileentity.machine.TileEntityCore"
			}) {
				for (org.spongepowered.asm.mixin.extensibility.IMixinInfo mi : Mixins.getMixinsForClass(clsName)) {
					if (mi != null && mi.getConfig() != null && "mixins.ntmcursed.late.json".equals(mi.getConfig().getName())) {
						lateLoaded = true;
						lateVisited = true;
						if (mi.getConfig().getTargets() != null) {
							totalTargetClasses = Math.max(totalTargetClasses, mi.getConfig().getTargets().size());
						}
					}
				}
			}
		}
		if (!lateLoaded && IDfcCore.class.isAssignableFrom(TileEntityCore.class)
				&& IControllable.class.isAssignableFrom(TileEntityDoorGeneric.class)) {
			lateLoaded = true;
			lateVisited = true;
			totalTargetClasses = Math.max(totalTargetClasses,
					new com.ntmcursed.CursedLateMixins().getMixins(Collections.<String>emptySet()).size());
		}
		out.add("mixinConfigs", mixinConfigs);
		out.addProperty("lateMixinLoaded", lateLoaded);
		out.addProperty("lateMixinVisited", lateVisited);
		out.addProperty("lateMixinTargetCount", totalTargetClasses);

		Block[] blocks = new Block[] {
				CursedBlocks.dfc_pulser, CursedBlocks.dfc_exchanger, CursedBlocks.dfc_cemitter,
				CursedBlocks.dfc_reinforced, CursedBlocks.block_welded_osmiridium, CursedBlocks.block_xanaxium,
				CursedBlocks.spk_cable, CursedBlocks.fluid_osmiridium, CursedBlocks.fluid_fluoride,
				CursedBlocks.fluid_balecorium, CursedBlocks.fluid_concrete, CursedBlocks.fluid_lox,
				CursedBlocks.diverter, CursedBlocks.diverter_unlit, CursedBlocks.control_panel_custom,
				CursedBlocks.control_torch, CursedBlocks.control_torch_unlit
		};
		JsonArray blockNames = new JsonArray();
		for (int i = 0; i < blocks.length; i++) {
			Block b = blocks[i];
			if (b == null) {
				throw new AssertionError("CursedBlocks entry #" + i + " is null");
			}
			Object reg = Block.blockRegistry.getNameForObject(b);
			if (reg == null) {
				throw new AssertionError("Unregistered CursedBlock: " + b.getUnlocalizedName());
			}
			blockNames.add(new com.google.gson.JsonPrimitive(reg.toString()));
		}
		out.add("blocks", blockNames);

		Item[] items = new Item[] {
				CursedItems.ams_focus_blank, CursedItems.ams_focus_limiter, CursedItems.ams_focus_booster,
				CursedItems.ams_focus_omega, CursedItems.ams_focus_safe, CursedItems.fix_tool,
				CursedItems.fix_survival, CursedItems.dfcsh_cable, CursedItems.dfcsh_core,
				CursedItems.dfcsh_corner, CursedItems.dfcsh_front, CursedItems.dfcsh_beam,
				CursedItems.supercooler, CursedItems.ingot_xanaxium, CursedItems.powder_xanaxium,
				CursedItems.powder_osmiridium, CursedItems.ingot_potassium, CursedItems.ingot_rubidium,
				CursedItems.ingot_francium, CursedItems.nugget_schraranium, CursedItems.billet_kys,
				CursedItems.powder_digammitite, CursedItems.powder_digammitite_tiny, CursedItems.ingot_nc279,
				CursedItems.powder_nc279, CursedItems.billet_nc279, CursedItems.ingot_taintium,
				CursedItems.powder_taintium, CursedItems.ingot_fissium, CursedItems.billet_fissium,
				CursedItems.ingot_chydalium, CursedItems.powder_chydalium, CursedItems.billet_chydalium,
				CursedItems.ingot_fissite, CursedItems.plate_fissite, CursedItems.ingot_mysticite,
				CursedItems.plate_mysticite, CursedItems.ingot_tnalloy
		};
		JsonArray itemNames = new JsonArray();
		for (int i = 0; i < items.length; i++) {
			Item item = items[i];
			if (item == null) {
				throw new AssertionError("CursedItems entry #" + i + " is null");
			}
			Object reg = Item.itemRegistry.getNameForObject(item);
			if (reg == null) {
				throw new AssertionError("Unregistered CursedItem: " + item.getUnlocalizedName());
			}
			itemNames.add(new com.google.gson.JsonPrimitive(reg.toString()));
		}
		out.add("items", itemNames);

		String[] forgeFluidNames = new String[] { "osmiridium", "fluoride", "balecorium", "leafia_concrete", "leafia_lox" };
		for (String fn : forgeFluidNames) {
			if (!FluidRegistry.isFluidRegistered(fn)) {
				throw new AssertionError("Forge fluid not registered: " + fn);
			}
		}

		FluidType[] ntmFluids = new FluidType[] {
				CursedFluids.pyrogel, CursedFluids.cryointer, CursedFluids.FLUORIDE,
				CursedFluids.UF6_233, CursedFluids.UF6_235, CursedFluids.HOT_WATER,
				CursedFluids.HOT_AIR, CursedFluids.RADSPICE_SLOP, CursedFluids.COOLANT_MAL,
				CursedFluids.DEATHSTEAM, CursedFluids.HF, CursedFluids.N2O,
				CursedFluids.FLUORINE, CursedFluids.OXYGEN_GAS
		};
		JsonArray ntmFluidNames = new JsonArray();
		for (int i = 0; i < ntmFluids.length; i++) {
			FluidType ft = ntmFluids[i];
			if (ft == null || Fluids.fromName(ft.getName()) != ft) {
				throw new AssertionError("NTM FluidType missing or unregistered at index " + i + ": " + ft);
			}
			ntmFluidNames.add(new com.google.gson.JsonPrimitive(ft.getName()));
		}
		out.add("ntmFluids", ntmFluidNames);

		out.addProperty("absorberShrapnelRegistered", EntityRegistry.instance().lookupModSpawn(AbsorberShrapnelEntity.class, false) != null);
		out.addProperty("controlCount", ControlRegistry.registry.size());

		String[] requiredControls = new String[] {
				"button_push", "switch_toggle", "knob_control", "dial_square", "indicator_lamp",
				"leafia_nixie", "leafia_sbswitch", "leafia_sbbutton", "leafia_textindicator",
				"leafia_rbmk", "leafia_graph", "leafia_meter_h", "leafia_meter_v",
				"leafia_drawing_box", "leafia_lever_h", "leafia_lever_v"
		};
		for (String key : requiredControls) {
			if (!ControlRegistry.isRegistered(key)) {
				throw new AssertionError("Missing registered control: " + key);
			}
		}

		String[] requiredEvents = new String[] {
				"tick", "initialize", "ctrl_press", "redstone_input", "door_toggle",
				"siren_set_state", "setIOMode", "set_pump_buffer", "torch_set_state",
				"set_booster_level", "set_absorber_level", "set_stabilizer_level"
		};
		for (String ev : requiredEvents) {
			if (ControlEvent.getRegisteredEvent(ev) == null) {
				throw new AssertionError("Missing control event: " + ev);
			}
		}

		out.addProperty("ic10InstructionCount", IC10.instructions.size());
		out.addProperty("nodeLoaderCount", NTMControlPanelRegistry.nbtNodeLoaders.size());

		MinecraftServer srv = MinecraftServer.getServer();
		boolean hasHbmLeafCmd = srv != null && srv.getCommandManager().getCommands().containsKey("hbmleaf");
		out.addProperty("serverHasHbmLeafCommand", hasHbmLeafCmd);
		return out;
	}

	@SuppressWarnings("unchecked")
	private static JsonObject handleResetArena(JsonObject args) {
		WorldServer world = requireWorld(args);
		int minX = TestIpcProtocol.getInt(args, "minX", -24);
		int maxX = TestIpcProtocol.getInt(args, "maxX", 24);
		int minY = TestIpcProtocol.getInt(args, "minY", 4);
		int maxY = TestIpcProtocol.getInt(args, "maxY", 22);
		int minZ = TestIpcProtocol.getInt(args, "minZ", -24);
		int maxZ = TestIpcProtocol.getInt(args, "maxZ", 24);
		int floorY = TestIpcProtocol.getInt(args, "floorY", minY - 1);

		// Pre-load chunks cleanly before block manipulation
		for (int cx = (minX >> 4); cx <= (maxX >> 4); cx++) {
			for (int cz = (minZ >> 4); cz <= (maxZ >> 4); cz++) {
				world.getChunkFromChunkCoords(cx, cz);
			}
		}

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				for (int y = maxY; y >= minY; y--) {
					if (world.getBlock(x, y, z) != Blocks.air) {
						world.setBlock(x, y, z, Blocks.air, 0, 2);
					}
					if (world.getTileEntity(x, y, z) != null) {
						world.removeTileEntity(x, y, z);
					}
				}
				world.setBlock(x, floorY, z, Blocks.stone, 0, 2);
			}
		}
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				world.markBlockForUpdate(x, floorY, z);
				world.notifyBlocksOfNeighborChange(x, floorY, z, Blocks.stone);
			}
		}

		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
		List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, box);
		for (Entity e : entities) {
			if (!(e instanceof EntityPlayerMP)) {
				e.setDead();
			}
		}

		JsonObject out = new JsonObject();
		out.addProperty("cleared", true);
		return out;
	}

	private static Block resolveBlock(String name) {
		Block b = Block.getBlockFromName(name);
		if (b != null) {
			return b;
		}
		if (!name.contains(":")) {
			b = Block.getBlockFromName("ntmcursed:" + name);
			if (b != null) return b;
			b = Block.getBlockFromName("hbm:" + name);
			if (b != null) return b;
			b = Block.getBlockFromName("minecraft:" + name);
			if (b != null) return b;
		}
		throw new IllegalArgumentException("Unknown block: " + name);
	}

	private static Item resolveItem(String name) {
		Object item = Item.itemRegistry.getObject(name);
		if (item instanceof Item) {
			return (Item) item;
		}
		if (name.startsWith("hbm:") && !name.startsWith("hbm:item.")) {
			item = Item.itemRegistry.getObject("hbm:item." + name.substring("hbm:".length()));
			if (item instanceof Item) {
				return (Item) item;
			}
		}
		if (!name.contains(":")) {
			String[] domains = new String[] { "ntmcursed:", "hbm:", "hbm:item.", "minecraft:" };
			for (String d : domains) {
				item = Item.itemRegistry.getObject(d + name);
				if (item instanceof Item) {
					return (Item) item;
				}
			}
		}
		throw new IllegalArgumentException("Unknown item: " + name);
	}

	private static JsonObject handleSetBlock(JsonObject args) {
		WorldServer world = requireWorld(args);
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 4);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		String blockName = TestIpcProtocol.getString(args, "block", "minecraft:stone");
		int meta = TestIpcProtocol.getInt(args, "meta", 0);
		Block block = resolveBlock(blockName);
		boolean placed = world.setBlock(x, y, z, block, meta, 3);
		world.setBlockMetadataWithNotify(x, y, z, meta, 3);
		world.markBlockForUpdate(x, y, z);

		JsonObject out = new JsonObject();
		out.addProperty("placed", placed);
		out.addProperty("x", x);
		out.addProperty("y", y);
		out.addProperty("z", z);
		out.addProperty("actualBlock", String.valueOf(Block.blockRegistry.getNameForObject(world.getBlock(x, y, z))));
		out.addProperty("actualMeta", world.getBlockMetadata(x, y, z));
		return out;
	}

	private static JsonObject handlePlaceControlTorch(JsonObject args) {
		WorldServer world = requireWorld(args);
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 4);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		boolean on = TestIpcProtocol.getBoolean(args, "on", true);
		String facing = TestIpcProtocol.getString(args, "facing", "UP").toUpperCase();

		int meta = 5;
		if ("EAST".equals(facing)) {
			meta = 1;
			world.setBlock(x - 1, y, z, Blocks.stone, 0, 3);
		} else if ("WEST".equals(facing)) {
			meta = 2;
			world.setBlock(x + 1, y, z, Blocks.stone, 0, 3);
		} else if ("SOUTH".equals(facing)) {
			meta = 3;
			world.setBlock(x, y, z - 1, Blocks.stone, 0, 3);
		} else if ("NORTH".equals(facing)) {
			meta = 4;
			world.setBlock(x, y, z + 1, Blocks.stone, 0, 3);
		} else {
			meta = 5;
			world.setBlock(x, y - 1, z, Blocks.stone, 0, 3);
		}

		ControlTorchBlock block = (ControlTorchBlock) (on ? CursedBlocks.control_torch : CursedBlocks.control_torch_unlit);
		world.setBlock(x, y, z, block, meta, 3);
		world.setBlockMetadataWithNotify(x, y, z, meta, 3);
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof ControlTorchTE) {
			((ControlTorchTE) te).updateEntity();
		}
		world.markBlockForUpdate(x, y, z);

		JsonObject out = new JsonObject();
		out.addProperty("x", x);
		out.addProperty("y", y);
		out.addProperty("z", z);
		out.addProperty("meta", world.getBlockMetadata(x, y, z));
		out.addProperty("isOn", world.getBlock(x, y, z) == CursedBlocks.control_torch);
		return out;
	}

	private static JsonObject handlePlaceControlPanel(JsonObject args) {
		WorldServer world = requireWorld(args);
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 5);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		int meta = TestIpcProtocol.getInt(args, "meta", 8);

		if (TestIpcProtocol.getBoolean(args, "placeBase", true)) {
			world.setBlock(x, y - 1, z, Blocks.stone, 0, 3);
		}
		world.setBlock(x, y, z, CursedBlocks.control_panel_custom, meta, 3);
		world.setBlockMetadataWithNotify(x, y, z, meta, 3);

		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityControlPanel)) {
			throw new IllegalStateException("Expected TileEntityControlPanel at " + x + "," + y + "," + z + ", got " + te);
		}
		TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
		if (args.has("skinBlock")) {
			Block skin = resolveBlock(TestIpcProtocol.getString(args, "skinBlock", "minecraft:iron_block"));
			panelTe.setSkin(skin, TestIpcProtocol.getInt(args, "skinMeta", 0));
			panelTe.sendSkinPackets();
		}

		ControlPanel panel = panelTe.panel;
		if (args.has("height")) panel.height = (float) TestIpcProtocol.getDouble(args, "height", panel.height);
		if (args.has("angleDeg")) panel.angle = (float) Math.toRadians(TestIpcProtocol.getDouble(args, "angleDeg", 20.0));
		panel.controls.clear();
		panel.globalVars.clear();

		if (args.has("globalVars") && args.get("globalVars").isJsonObject()) {
			JsonObject gvars = args.getAsJsonObject("globalVars");
			for (Map.Entry<String, JsonElement> e : gvars.entrySet()) {
				if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber()) {
					panel.globalVars.put(e.getKey(), new DataValueFloat(e.getValue().getAsFloat()));
				} else {
					panel.globalVars.put(e.getKey(), new DataValueString(e.getValue().getAsString()));
				}
			}
		}

		if (args.has("controls") && args.get("controls").isJsonArray()) {
			JsonArray ctrls = args.getAsJsonArray("controls");
			for (JsonElement elem : ctrls) {
				JsonObject spec = elem.getAsJsonObject();
				String regName = TestIpcProtocol.getString(spec, "registryName", "leafia_sbbutton");
				Control ctrl = ControlRegistry.getNew(regName, panel);
				if (ctrl == null) {
					throw new IllegalArgumentException("Unknown control registryName: " + regName);
				}
				ctrl.posX = (float) TestIpcProtocol.getDouble(spec, "posX", -5.0);
				ctrl.posY = (float) TestIpcProtocol.getDouble(spec, "posY", -5.0);

				if (spec.has("configs") && spec.get("configs").isJsonObject()) {
					Map<String, DataValue> cfgMap = new HashMap<String, DataValue>(ctrl.getConfigs());
					for (Map.Entry<String, JsonElement> ce : spec.getAsJsonObject("configs").entrySet()) {
						if (ce.getValue().isJsonPrimitive() && ce.getValue().getAsJsonPrimitive().isNumber()) {
							cfgMap.put(ce.getKey(), new DataValueFloat(ce.getValue().getAsFloat()));
						} else {
							cfgMap.put(ce.getKey(), new DataValueString(ce.getValue().getAsString()));
						}
					}
					ctrl.applyConfigs(cfgMap);
				}

				if (spec.has("vars") && spec.get("vars").isJsonObject()) {
					for (Map.Entry<String, JsonElement> ve : spec.getAsJsonObject("vars").entrySet()) {
						if (ve.getValue().isJsonPrimitive() && ve.getValue().getAsJsonPrimitive().isNumber()) {
							ctrl.vars.put(ve.getKey(), new DataValueFloat(ve.getValue().getAsFloat()));
						} else {
							ctrl.vars.put(ve.getKey(), new DataValueString(ve.getValue().getAsString()));
						}
					}
				}

				if (spec.has("links") && spec.get("links").isJsonArray()) {
					for (JsonElement le : spec.getAsJsonArray("links")) {
						JsonObject lo = le.getAsJsonObject();
						int lx = TestIpcProtocol.getInt(lo, "x", 0);
						int ly = TestIpcProtocol.getInt(lo, "y", 4);
						int lz = TestIpcProtocol.getInt(lo, "z", 0);
						String tag = TestIpcProtocol.getString(lo, "tag", lx + ", " + ly + ", " + lz);
						ctrl.taggedLinks.put(tag, new BlockPos(lx, ly, lz));
					}
				}

				if (TestIpcProtocol.getBoolean(spec, "populateDefaultNodes", true)) {
					List<ControlEvent> evList = new ArrayList<ControlEvent>();
					for (String outEv : ctrl.getOutEvents()) {
						evList.add(ControlEvent.newEvent(outEv));
					}
					if (evList.isEmpty()) {
						evList.add(ControlEvent.newEvent("ctrl_press"));
					}
					ctrl.populateDefaultNodes(evList);
				}

				if (spec.has("broadcastEvent")) {
					String evName = TestIpcProtocol.getString(spec, "broadcastEvent", "torch_set_state");
					String sourceVar = TestIpcProtocol.getString(spec, "broadcastSourceVar", "");
					String targetField = TestIpcProtocol.getString(spec, "broadcastTargetVar", "");
					boolean invert = TestIpcProtocol.getBoolean(spec, "broadcastDivideBy100", false);

					NodeSystem sys = ctrl.receiveNodeMap.get("ctrl_press");
					if (sys == null) {
						sys = new NodeSystem(ctrl);
						ctrl.receiveNodeMap.put("ctrl_press", sys);
					}
					ControlEvent targetEvt = ControlEvent.newEvent(evName);
					NodeEventBroadcast broadcast = new NodeEventBroadcast(420, 120, Collections.singletonList(targetEvt));
					if (!sourceVar.isEmpty() && !targetField.isEmpty()) {
						NodeGetVar getVar = new NodeGetVar(300, 120, ctrl).setData(sourceVar, false);
						sys.addNode(getVar);
						Node srcNode = getVar;
						int srcOutIdx = 0;
						if (invert) {
							NodeMath div = new NodeMath(360, 120).setData(Operation.DIV);
							div.inputs.get(0).setData(getVar, 0, true);
							div.inputs.get(1).setDefault(new DataValueFloat(100.0F));
							sys.addNode(div);
							srcNode = div;
						}
						if (spec.has("broadcastMultiply")) {
							float mult = (float) TestIpcProtocol.getDouble(spec, "broadcastMultiply", 1.0);
							NodeMath mul = new NodeMath(375, 145).setData(Operation.MULT);
							mul.inputs.get(0).setData(srcNode, srcOutIdx, true);
							mul.inputs.get(1).setDefault(new DataValueFloat(mult));
							sys.addNode(mul);
							srcNode = mul;
						}
						for (int ni = 0; ni < broadcast.inputs.size(); ni++) {
							if (targetField.equals(broadcast.inputs.get(ni).name)) {
								broadcast.inputs.get(ni).setData(srcNode, srcOutIdx, true);
								break;
							}
						}
					} else if (spec.has("broadcastConstName")) {
						String cName = TestIpcProtocol.getString(spec, "broadcastConstName", "mode");
						float cVal = (float) TestIpcProtocol.getDouble(spec, "broadcastConstValue", 1.0);
						for (int ni = 0; ni < broadcast.inputs.size(); ni++) {
							if (cName.equals(broadcast.inputs.get(ni).name)) {
								broadcast.inputs.get(ni).setDefault(new DataValueFloat(cVal));
								break;
							}
						}
					}
					sys.addNode(broadcast);
				}

				if (spec.has("redstoneOutFace")) {
					String rsFace = TestIpcProtocol.getString(spec, "redstoneOutFace", "EAST").toUpperCase();
					float rsStrength = (float) TestIpcProtocol.getDouble(spec, "redstoneStrength", 15.0);
					NodeSystem sys = ctrl.receiveNodeMap.get("ctrl_press");
					if (sys == null) {
						sys = new NodeSystem(ctrl);
						ctrl.receiveNodeMap.put("ctrl_press", sys);
					}
					NBTTagCompound rsTag = new NBTTagCompound();
					NodeRedstoneOutput rsNode = new NodeRedstoneOutput(450, 180);
					sys.addNode(rsNode);
					rsNode.writeToNBT(rsTag, sys);
					rsTag.setString("nodeType", "redstoneOutput");
					ForgeDirection dir = ForgeDirection.valueOf(rsFace);
					rsTag.setInteger("facing", dir.ordinal());
					rsTag.setInteger("mode", 1); // STRONG
					rsNode.readFromNBT(rsTag, sys);
					String srcVar = TestIpcProtocol.getString(spec, "redstoneSourceVar", "");
					if (!srcVar.isEmpty()) {
						NodeGetVar gv = new NodeGetVar(360, 180, ctrl).setData(srcVar, false);
						sys.addNode(gv);
						NodeMath mul = new NodeMath(405, 180).setData(Operation.MULT);
						mul.inputs.get(0).setData(gv, 0, true);
						mul.inputs.get(1).setDefault(new DataValueFloat(rsStrength));
						sys.addNode(mul);
						rsNode.inputs.get(0).setData(mul, 0, true);
					} else {
						rsNode.inputs.get(0).setDefault(new DataValueFloat(rsStrength));
					}
				}

				if (TestIpcProtocol.getBoolean(spec, "attachIC10", false)) {
					NodeSystem sys = ctrl.receiveNodeMap.get("ctrl_press");
					if (sys == null) {
						sys = new NodeSystem(ctrl);
						ctrl.receiveNodeMap.put("ctrl_press", sys);
					}
					NodeIC10 ic10Node = new NodeIC10(340, 220, ctrl);
					sys.addNode(ic10Node);
				}

				panel.controls.add(ctrl);
			}
		}

		// Commit via real receiveControl("full_set") path so subscriptions + client sync packets fire identically to GuiControlEdit
		NBTTagCompound commitTag = new NBTTagCompound();
		panel.writeToNBT(commitTag);
		commitTag.setString("full_set", "");
		panelTe.receiveControl(null, commitTag);

		return buildControlPanelReport(panelTe);
	}

	private static JsonObject handleInspectControlPanel(JsonObject args) {
		WorldServer world = requireWorld(args);
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 5);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityControlPanel)) {
			throw new AssertionError("No TileEntityControlPanel at " + x + "," + y + "," + z + " (found " + te + ")");
		}
		return buildControlPanelReport((TileEntityControlPanel) te);
	}

	public static JsonObject buildControlPanelReport(TileEntityControlPanel panelTe) {
		JsonObject out = new JsonObject();
		out.addProperty("x", panelTe.xCoord);
		out.addProperty("y", panelTe.yCoord);
		out.addProperty("z", panelTe.zCoord);
		out.addProperty("meta", panelTe.getBlockMetadata());
		out.addProperty("height", panelTe.panel.height);
		out.addProperty("angle", panelTe.panel.angle);
		out.addProperty("controlCount", panelTe.panel.controls.size());

		JsonObject gVars = new JsonObject();
		for (Map.Entry<String, DataValue> e : panelTe.panel.globalVars.entrySet()) {
			gVars.addProperty(e.getKey(), e.getValue().getNumber());
			gVars.addProperty(e.getKey() + "_str", e.getValue().toString());
		}
		out.add("globalVars", gVars);

		JsonArray ctrls = new JsonArray();
		for (int i = 0; i < panelTe.panel.controls.size(); i++) {
			Control c = panelTe.panel.controls.get(i);
			JsonObject cj = new JsonObject();
			cj.addProperty("index", i);
			cj.addProperty("registryName", c.registryName);
			cj.addProperty("posX", c.posX);
			cj.addProperty("posY", c.posY);
			JsonObject cvars = new JsonObject();
			for (Map.Entry<String, DataValue> e : c.vars.entrySet()) {
				cvars.addProperty(e.getKey(), e.getValue().getNumber());
				cvars.addProperty(e.getKey() + "_str", e.getValue().toString());
			}
			cj.add("vars", cvars);
			cj.addProperty("linkCount", c.taggedLinks.size());
			ctrls.add(cj);
		}
		out.add("controls", ctrls);

		JsonArray weakArr = new JsonArray();
		JsonArray strongArr = new JsonArray();
		for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
			weakArr.add(new com.google.gson.JsonPrimitive(panelTe.getWeakRedstoneOutput(d)));
			strongArr.add(new com.google.gson.JsonPrimitive(panelTe.getStrongRedstoneOutput(d)));
		}
		out.add("weakRedstone", weakArr);
		out.add("strongRedstone", strongArr);
		return out;
	}

	private static JsonObject handlePlaceDfcSetup(JsonObject args) {
		WorldServer world = requireWorld(args);
		int cx = TestIpcProtocol.getInt(args, "cx", 0);
		int cy = TestIpcProtocol.getInt(args, "cy", 8);
		int cz = TestIpcProtocol.getInt(args, "cz", 0);

		world.setBlock(cx, cy, cz, ModBlocks.dfc_core, 0, 3);
		TileEntity coreTe = world.getTileEntity(cx, cy, cz);
		if (!(coreTe instanceof TileEntityCore)) {
			throw new IllegalStateException("Expected TileEntityCore at " + cx + "," + cy + "," + cz);
		}
		TileEntityCore core = (TileEntityCore) coreTe;
		core.setInventorySlotContents(0, new ItemStack(ModItems.ams_catalyst_euphemium));
		core.setInventorySlotContents(1, new ItemStack(ModItems.ams_core_sing));
		core.setInventorySlotContents(2, new ItemStack(ModItems.ams_catalyst_euphemium));
		core.tanks[0].setTankType(Fluids.DEUTERIUM);
		core.tanks[0].setFill(core.tanks[0].getMaxFill());
		core.tanks[1].setTankType(Fluids.TRITIUM);
		core.tanks[1].setFill(core.tanks[1].getMaxFill());
		core.markDirty();

		// Creative Emitter at (cx - 4, cy, cz) -> aimed +X (meta 5 = EAST)
		world.setBlock(cx - 4, cy, cz, CursedBlocks.dfc_cemitter, ForgeDirection.EAST.ordinal(), 3);
		TileEntity cemTe = world.getTileEntity(cx - 4, cy, cz);
		if (cemTe instanceof TileCEmitter) {
			TileCEmitter cem = (TileCEmitter) cemTe;
			cem.dfcAim().aimAt(cem, cx, cy, cz);
			cem.isOn = true;
			cem.selected = 0;
			cem.markDirty();
		}

		// Exchanger at (cx + 4, cy, cz) -> aimed -X (meta 4 = WEST)
		world.setBlock(cx + 4, cy, cz, CursedBlocks.dfc_exchanger, ForgeDirection.WEST.ordinal(), 3);
		TileEntity exTe = world.getTileEntity(cx + 4, cy, cz);
		if (exTe instanceof TileExchanger) {
			TileExchanger ex = (TileExchanger) exTe;
			ex.dfcAim().aimAt(ex, cx, cy, cz);
			ex.markDirty();
		}

		// Pulser at (cx, cy, cz - 4) -> aimed +Z (meta 3 = SOUTH)
		world.setBlock(cx, cy, cz - 4, CursedBlocks.dfc_pulser, ForgeDirection.SOUTH.ordinal(), 3);
		TileEntity pulTe = world.getTileEntity(cx, cy, cz - 4);
		if (pulTe instanceof TilePulser) {
			TilePulser pul = (TilePulser) pulTe;
			pul.dfcAim().aimAt(pul, cx, cy, cz);
			pul.isOn = true;
			pul.power = TilePulser.CONSUMPTION * 10L;
			pul.markDirty();
		}

		// Reinforced Absorber at (cx, cy, cz + 4) -> aimed -Z (meta 2 = NORTH)
		world.setBlock(cx, cy, cz + 4, CursedBlocks.dfc_reinforced, ForgeDirection.NORTH.ordinal(), 3);
		TileEntity rTe = world.getTileEntity(cx, cy, cz + 4);
		if (rTe instanceof IDfcReceiver) {
			((IDfcReceiver) rTe).dfcAim().aimAt(rTe, cx, cy, cz);
			if (rTe instanceof TileEntityCoreReceiver) {
				TileEntityCoreReceiver rec = (TileEntityCoreReceiver) rTe;
				rec.tank.setTankType(Fluids.CRYOGEL);
				rec.tank.setFill(rec.tank.getMaxFill());
			}
			rTe.markDirty();
		}

		// Also place Diverter (lit & unlit) and SPK cable nearby for render coverage
		world.setBlock(cx - 2, cy - 3, cz + 3, CursedBlocks.diverter, 0, 3);
		world.setBlock(cx - 1, cy - 3, cz + 3, CursedBlocks.diverter_unlit, 0, 3);
		world.setBlock(cx, cy - 3, cz + 3, CursedBlocks.spk_cable, 0, 3);
		world.setBlock(cx + 1, cy - 3, cz + 3, CursedBlocks.spk_cable, 0, 3);

		JsonObject out = new JsonObject();
		out.addProperty("cx", cx);
		out.addProperty("cy", cy);
		out.addProperty("cz", cz);
		out.addProperty("cemX", cx - 4);
		out.addProperty("exX", cx + 4);
		out.addProperty("pulZ", cz - 4);
		out.addProperty("reinfZ", cz + 4);
		return out;
	}

	private static JsonObject handleInspectDfc(JsonObject args) {
		WorldServer world = requireWorld(args);
		int cx = TestIpcProtocol.getInt(args, "cx", 0);
		int cy = TestIpcProtocol.getInt(args, "cy", 8);
		int cz = TestIpcProtocol.getInt(args, "cz", 0);
		TileEntity te = world.getTileEntity(cx, cy, cz);
		if (!(te instanceof TileEntityCore)) {
			throw new AssertionError("Expected TileEntityCore at " + cx + "," + cy + "," + cz + ", found " + te);
		}
		TileEntityCore core = (TileEntityCore) te;
		DfcCoreState state = ((IDfcCore) core).dfcState();
		JsonObject out = new JsonObject();
		out.addProperty("hasCore", state.hasCore);
		out.addProperty("coreType", state.coreType);
		out.addProperty("temperature", state.temperature);
		out.addProperty("containedEnergy", state.containedEnergy);
		out.addProperty("incomingSpk", state.incomingSpk);
		out.addProperty("expellingSpk", state.expellingSpk);
		out.addProperty("wasActive", state.wasActive);
		out.addProperty("absorberCount", state.absorberCount);
		out.addProperty("ticks", state.ticks);
		out.addProperty("color", core.color);
		out.addProperty("componentCount", state.prevComponents.count);

		TileEntity cemTe = world.getTileEntity(cx - 4, cy, cz);
		if (cemTe instanceof TileCEmitter) {
			TileCEmitter cem = (TileCEmitter) cemTe;
			out.addProperty("cemBeamActive", cem.dfcAim().beamActive);
			out.addProperty("cemBeamLength", cem.dfcAim().beamLength);
			out.addProperty("cemOutput", cem.output());
		}
		TileEntity pulTe = world.getTileEntity(cx, cy, cz - 4);
		if (pulTe instanceof TilePulser) {
			TilePulser pul = (TilePulser) pulTe;
			out.addProperty("pulBeamActive", pul.dfcAim().beamActive);
			out.addProperty("pulBeamHitCore", pul.dfcAim().beamHitCore);
		}
		TileEntity exTe = world.getTileEntity(cx + 4, cy, cz);
		if (exTe instanceof TileExchanger) {
			TileExchanger ex = (TileExchanger) exTe;
			out.addProperty("exBeamActive", ex.dfcAim().beamActive);
			out.addProperty("exBeamHitCore", ex.dfcAim().beamHitCore);
		}
		return out;
	}

	private static JsonObject handlePlaceControllableMachine(JsonObject args) {
		WorldServer world = requireWorld(args);
		String type = TestIpcProtocol.getString(args, "type", "barrel");
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 4);
		int z = TestIpcProtocol.getInt(args, "z", 0);

		Block block;
		if ("barrel".equals(type)) {
			block = ModBlocks.barrel_steel;
		} else if ("battery_socket".equals(type)) {
			block = ModBlocks.machine_battery_socket;
		} else if ("fluid_pump".equals(type)) {
			block = ModBlocks.fluid_pump;
		} else if ("sliding_seal_door".equals(type) || "door_generic".equals(type)) {
			block = ModBlocks.sliding_seal_door;
		} else if ("water_door".equals(type)) {
			block = ModBlocks.water_door;
		} else if ("door_office".equals(type)) {
			block = ModBlocks.door_office;
		} else if ("blast_door".equals(type)) {
			block = ModBlocks.blast_door;
		} else if ("siren".equals(type)) {
			block = ModBlocks.machine_siren;
		} else {
			throw new IllegalArgumentException("Unknown controllable machine type: " + type);
		}

		BlockPos corePos = placeBlockOrDummyable(world, findPlayer(args), block, x, y, z, 0);
		int cx = corePos.getX();
		int cy = corePos.getY();
		int cz = corePos.getZ();

		TileEntity te = world.getTileEntity(cx, cy, cz);
		if (te != null) {
			te.updateEntity();
		}

		JsonObject out = buildTileEntityReport(world, cx, cy, cz);
		out.addProperty("coreX", cx);
		out.addProperty("coreY", cy);
		out.addProperty("coreZ", cz);
		return out;
	}

	private static BlockPos placeBlockOrDummyable(WorldServer world, EntityPlayerMP placer, Block block, int x, int y, int z, int meta) {
		return placeBlockOrDummyable(world, placer, block, x, y, z, meta, new ItemStack(block));
	}

	private static BlockPos placeBlockOrDummyable(WorldServer world, EntityPlayerMP placer, Block block, int x, int y, int z, int meta, ItemStack stack) {
		int cx = x;
		int cy = y;
		int cz = z;
		ItemStack placed = stack != null ? stack : new ItemStack(block);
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

	private static JsonObject handleInspectTileEntity(JsonObject args) {
		WorldServer world = requireWorld(args);
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 4);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		return buildTileEntityReport(world, x, y, z);
	}

	private static JsonObject buildTileEntityReport(WorldServer world, int x, int y, int z) {
		JsonObject out = new JsonObject();
		Block b = world.getBlock(x, y, z);
		TileEntity te = world.getTileEntity(x, y, z);
		out.addProperty("block", String.valueOf(Block.blockRegistry.getNameForObject(b)));
		out.addProperty("meta", world.getBlockMetadata(x, y, z));
		out.addProperty("tileEntityClass", te != null ? te.getClass().getName() : "null");
		out.addProperty("isControllable", te instanceof IControllable);

		if (te instanceof IControllable) {
			IControllable ctrl = (IControllable) te;
			JsonArray inEv = new JsonArray();
			for (String s : ctrl.getInEvents()) inEv.add(new com.google.gson.JsonPrimitive(s));
			out.add("inEvents", inEv);

			JsonArray outEv = new JsonArray();
			for (String s : ctrl.getOutEvents()) outEv.add(new com.google.gson.JsonPrimitive(s));
			out.add("outEvents", outEv);

			JsonObject qObj = new JsonObject();
			Map<String, DataValue> q = ctrl.getQueryData();
			if (q != null) {
				for (Map.Entry<String, DataValue> e : q.entrySet()) {
					qObj.addProperty(e.getKey(), e.getValue().getNumber());
					qObj.addProperty(e.getKey() + "_str", e.getValue().toString());
				}
			}
			out.add("queryData", qObj);
		}

		if (te instanceof TileEntityBarrel) {
			out.addProperty("barrelMode", ((TileEntityBarrel) te).mode);
		} else if (te instanceof TileEntityBatterySocket) {
			TileEntityBatterySocket bat = (TileEntityBatterySocket) te;
			out.addProperty("batteryRedLow", bat.redLow);
			out.addProperty("batteryMode", bat.getRelevantMode(true));
		} else if (te instanceof TileEntityFluidPump) {
			out.addProperty("pumpBufferSize", ((TileEntityFluidPump) te).bufferSize);
		} else if (te instanceof TileEntityDoorGeneric) {
			TileEntityDoorGeneric door = (TileEntityDoorGeneric) te;
			out.addProperty("doorState", door.state);
			out.addProperty("doorOpenTicks", door.openTicks);
		} else if (te instanceof TileEntityBlastDoor) {
			TileEntityBlastDoor bd = (TileEntityBlastDoor) te;
			out.addProperty("blastDoorState", bd.state);
			out.addProperty("blastDoorOpening", bd.isOpening);
		} else if (te instanceof TileEntityMachineSiren) {
			TileEntityMachineSiren siren = (TileEntityMachineSiren) te;
			out.addProperty("sirenLock", siren.lock);
			NBTTagCompound nbt = new NBTTagCompound();
			siren.writeToNBT(nbt);
			if (nbt.hasKey("ntmcursed_ctrlActive")) {
				out.addProperty("sirenCtrlActive", nbt.getBoolean("ntmcursed_ctrlActive"));
			}
			try {
				Field f = TileEntityMachineSiren.class.getDeclaredField("ntmcursed$ctrlActive");
				f.setAccessible(true);
				out.addProperty("sirenCtrlActive", f.getBoolean(siren));
			} catch (Throwable ignored) {
			}
		} else if (te instanceof ControlTorchTE) {
			out.addProperty("torchOn", b == CursedBlocks.control_torch);
		}
		return out;
	}

	private static JsonObject handleSendControlEvent(JsonObject args) {
		WorldServer world = requireWorld(args);
		int tx = TestIpcProtocol.getInt(args, "targetX", 0);
		int ty = TestIpcProtocol.getInt(args, "targetY", 4);
		int tz = TestIpcProtocol.getInt(args, "targetZ", 0);
		String evName = TestIpcProtocol.getString(args, "event", "ctrl_press");
		ControlEvent evt = ControlEvent.newEvent(evName);

		if (args.has("vars") && args.get("vars").isJsonObject()) {
			for (Map.Entry<String, JsonElement> e : args.getAsJsonObject("vars").entrySet()) {
				if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber()) {
					evt.setVar(e.getKey(), e.getValue().getAsFloat());
				} else if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isBoolean()) {
					evt.setVar(e.getKey(), e.getValue().getAsBoolean());
				} else {
					evt.setVar(e.getKey(), e.getValue().getAsString());
				}
			}
		}

		TileEntity te = world.getTileEntity(tx, ty, tz);
		if (te instanceof TileEntityControlPanel && args.has("controlIndex")) {
			TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
			int idx = TestIpcProtocol.getInt(args, "controlIndex", 0);
			panelTe.panel.receiveDirectEvent(panelTe.panel.controls.get(idx), evt);
		} else {
			int fx = TestIpcProtocol.getInt(args, "fromX", tx);
			int fy = TestIpcProtocol.getInt(args, "fromY", ty);
			int fz = TestIpcProtocol.getInt(args, "fromZ", tz);
			ControlEventSystem.get(world).broadcastEvent(new BlockPos(fx, fy, fz), evt, new BlockPos(tx, ty, tz));
		}

		JsonObject out = new JsonObject();
		out.addProperty("sent", true);
		return out;
	}

	private static JsonObject handleInspectRedstone(JsonObject args) {
		WorldServer world = requireWorld(args);
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 4);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		Block b = world.getBlock(x, y, z);

		JsonObject out = new JsonObject();
		out.addProperty("block", String.valueOf(Block.blockRegistry.getNameForObject(b)));
		out.addProperty("meta", world.getBlockMetadata(x, y, z));
		out.addProperty("indirectPowered", world.isBlockIndirectlyGettingPowered(x, y, z));
		out.addProperty("indirectPowerLevel", world.getBlockPowerInput(x, y, z));
		out.addProperty("strongestPower", world.getStrongestIndirectPower(x, y, z));
		return out;
	}

	private static JsonObject handleTeleportPlayer(JsonObject args) {
		EntityPlayerMP player = findPlayer(args);
		if (player == null) {
			throw new IllegalStateException("No matching player connected on server");
		}
		double x = TestIpcProtocol.getDouble(args, "x", 0.5);
		double y = TestIpcProtocol.getDouble(args, "y", 5.0);
		double z = TestIpcProtocol.getDouble(args, "z", 0.5);
		float yaw = (float) TestIpcProtocol.getDouble(args, "yaw", 0.0);
		float pitch = (float) TestIpcProtocol.getDouble(args, "pitch", 0.0);
		player.playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
		player.setPositionAndRotation(x, y, z, yaw, pitch);
		JsonObject out = new JsonObject();
		out.addProperty("username", player.getCommandSenderName());
		out.addProperty("x", x);
		out.addProperty("y", y);
		out.addProperty("z", z);
		return out;
	}

	private static JsonObject handleGiveItem(JsonObject args) {
		EntityPlayerMP player = findPlayer(args);
		if (player == null) {
			throw new IllegalStateException("No matching player connected on server");
		}
		String itemName = TestIpcProtocol.getString(args, "item", "minecraft:stick");
		int count = TestIpcProtocol.getInt(args, "count", 1);
		int meta = TestIpcProtocol.getInt(args, "meta", 0);
		int slot = TestIpcProtocol.getInt(args, "slot", 0);
		Item item = resolveItem(itemName);
		ItemStack stack = new ItemStack(item, count, meta);
		if (args.has("links") && args.get("links").isJsonArray()) {
			NBTTagCompound nbt = new NBTTagCompound();
			JsonArray links = args.getAsJsonArray("links");
			int[] xs = new int[links.size()];
			int[] ys = new int[links.size()];
			int[] zs = new int[links.size()];
			for (int i = 0; i < links.size(); i++) {
				JsonObject l = links.get(i).getAsJsonObject();
				xs[i] = TestIpcProtocol.getInt(l, "x", 0);
				ys[i] = TestIpcProtocol.getInt(l, "y", 4);
				zs[i] = TestIpcProtocol.getInt(l, "z", 0);
			}
			nbt.setIntArray("xValues", xs);
			nbt.setIntArray("yValues", ys);
			nbt.setIntArray("zValues", zs);
			stack.setTagCompound(nbt);
		}
		player.inventory.setInventorySlotContents(slot, stack);
		player.inventory.currentItem = slot;
		player.inventoryContainer.detectAndSendChanges();
		JsonObject out = new JsonObject();
		out.addProperty("given", true);
		out.addProperty("slot", slot);
		return out;
	}

	private static JsonObject handleExecuteCommand(JsonObject args) {
		MinecraftServer srv = MinecraftServer.getServer();
		if (srv == null) {
			throw new IllegalStateException("MinecraftServer is null");
		}
		String command = TestIpcProtocol.getString(args, "command", "");
		int result = srv.getCommandManager().executeCommand(srv, command);
		JsonObject out = new JsonObject();
		out.addProperty("command", command);
		out.addProperty("result", result);
		return out;
	}

	private static JsonObject handleTriggerShakeFx(JsonObject args) {
		WorldServer world = requireWorld(args);
		double x = TestIpcProtocol.getDouble(args, "x", 0.5);
		double y = TestIpcProtocol.getDouble(args, "y", 6.0);
		double z = TestIpcProtocol.getDouble(args, "z", 0.5);
		double range = TestIpcProtocol.getDouble(args, "range", 256.0);

		String[] fxArgs = null;
		if (args.has("fxArgs") && args.get("fxArgs").isJsonArray()) {
			JsonArray arr = args.getAsJsonArray("fxArgs");
			fxArgs = new String[arr.size()];
			for (int i = 0; i < arr.size(); i++) {
				fxArgs[i] = arr.get(i).getAsString();
			}
		} else {
			fxArgs = new String[] { "type=smooth", "preset=RUPTURE", "duration=2.0", "bloom=3.0", "blur=6.0", "range=250" };
		}
		FxSender.shake(world, x, y, z, range, fxArgs);

		JsonObject out = new JsonObject();
		out.addProperty("triggered", true);
		return out;
	}

	@SuppressWarnings("unchecked")
	private static JsonObject handleVerifyRecipes() {
		// 1. Crucible
		requireKey(CrucibleRecipes.INSTANCE.recipeNameMap, "crucible.leafia.tnalloy", "CrucibleRecipes");
		requireKey(CrucibleRecipes.INSTANCE.recipeNameMap, "crucible.leafia.fsalloy", "CrucibleRecipes");

		// 2. Assembly Machine
		requireKey(AssemblyMachineRecipes.INSTANCE.recipeNameMap, "ass.leafia.supercooler", "AssemblyMachineRecipes");
		requireKey(AssemblyMachineRecipes.INSTANCE.recipeNameMap, "ass.leafia.panel", "AssemblyMachineRecipes");
		requireKey(AssemblyMachineRecipes.INSTANCE.recipeNameMap, "ass.leafia.radspice", "AssemblyMachineRecipes");

		// 3. Plasma Forge
		requireKey(PlasmaForgeRecipes.INSTANCE.recipeNameMap, "plsm.leafia.dfcreinabsorber", "PlasmaForgeRecipes");
		requireKey(PlasmaForgeRecipes.INSTANCE.recipeNameMap, "plsm.leafia.dfcexchanger", "PlasmaForgeRecipes");
		requireKey(PlasmaForgeRecipes.INSTANCE.recipeNameMap, "plsm.leafia.dfcpulser", "PlasmaForgeRecipes");

		// 4. Chemical Plant
		String[] chemKeys = new String[] {
				"chem.leafia.battery_desh", "chem.leafia.battery_saturnite", "chem.leafia.battery_euphemium",
				"chem.leafia.battery_slop", "chem.leafia.battery_spk", "chem.leafia.cryointer", "chem.leafia.flibe"
		};
		for (String k : chemKeys) {
			requireKey(ChemicalPlantRecipes.INSTANCE.recipeNameMap, k, "ChemicalPlantRecipes");
		}
		for (GenericRecipe r : AssemblyMachineRecipes.INSTANCE.recipeNameMap.values()) {
			if (r != null && "ass.leafia.panel".equals(r.autoSwitchGroup)) {
				// ok
			}
		}

		// 5. Press
		ItemStack pressOut = PressRecipes.getOutput(new ItemStack(CursedItems.ingot_fissite), new ItemStack(ModItems.stamp_stone_plate));
		if (pressOut == null || pressOut.getItem() != CursedItems.plate_fissite) {
			throw new AssertionError("Missing PressRecipes entry for ingot_fissite -> plate_fissite, got " + pressOut);
		}

		// 6. Arc Welder
		boolean foundWeldXn = false;
		boolean foundWeldTn = false;
		for (ArcWelderRecipe aw : ArcWelderRecipes.recipes) {
			if (aw != null && aw.output != null && aw.output.getItem() == ModItems.plate_welded) {
				if (aw.output.getItemDamage() == CursedMats.MAT_XANAXIUM.id) foundWeldXn = true;
				if (aw.output.getItemDamage() == CursedMats.MAT_TNALLOY.id) foundWeldTn = true;
			}
		}
		if (!foundWeldXn || !foundWeldTn) {
			throw new AssertionError("Missing ArcWelderRecipes welded plates: xn=" + foundWeldXn + ", tn=" + foundWeldTn);
		}

		// 7. SILEX
		if (SILEXRecipes.getOutput(new ItemStack(ModBlocks.mush_block)) == null
				|| SILEXRecipes.getOutput(new ItemStack(ModBlocks.ancient_scrap)) == null
				|| SILEXRecipes.getOutput(new ItemStack(ModItems.egg_balefire)) == null) {
			throw new AssertionError("Missing expected SILEXRecipes addon entries");
		}

		// 8. Gas Centrifuge
		if (!GasCentrifugeRecipes.fluidConversions.containsKey(CursedFluids.UF6_233)
				|| !GasCentrifugeRecipes.fluidConversions.containsKey(CursedFluids.UF6_235)) {
			throw new AssertionError("Missing GasCentrifugeRecipes.fluidConversions for UF6_233/UF6_235");
		}
		Map<Object, Object[]> gasCentMap = GasCentrifugeRecipes.getGasCentrifugeRecipes();
		boolean foundGc233 = false;
		boolean foundGc235 = false;
		for (Object k : gasCentMap.keySet()) {
			if (k instanceof FluidStack) {
				FluidType ft = ((FluidStack) k).type;
				if (ft == CursedFluids.UF6_233) foundGc233 = true;
				if (ft == CursedFluids.UF6_235) foundGc235 = true;
			} else if (k instanceof ItemStack && ((ItemStack) k).getItem() == ModItems.fluid_icon) {
				int meta = ((ItemStack) k).getItemDamage();
				if (meta == CursedFluids.UF6_233.getID()) foundGc233 = true;
				if (meta == CursedFluids.UF6_235.getID()) foundGc235 = true;
			}
		}
		if (!foundGc233 || !foundGc235) {
			throw new AssertionError("Missing GasCentrifugeRecipes table entries: uf6_233=" + foundGc233 + ", uf6_235=" + foundGc235);
		}

		// 9. Centrifuge
		ItemStack[] centOut = CentrifugeRecipes.getOutput(new ItemStack(CursedBlocks.block_xanaxium));
		if (centOut == null || centOut.length < 4) {
			throw new AssertionError("Missing CentrifugeRecipes entry for block_xanaxium");
		}

		// 10. Compressor
		if (!CompressorRecipes.recipes.containsKey(new Pair<FluidType, Integer>(CursedFluids.cryointer, 0))
				|| !CompressorRecipes.recipes.containsKey(new Pair<FluidType, Integer>(CursedFluids.cryointer, 1))) {
			throw new AssertionError("Missing CompressorRecipes entries for cryointer");
		}

		// 11. PyroOven
		boolean foundPyroHf = false;
		for (PyroOvenRecipe pr : PyroOvenRecipes.recipes) {
			if (pr != null && pr.outputFluid != null && pr.outputFluid.type == CursedFluids.HF) {
				foundPyroHf = true;
				break;
			}
		}
		if (!foundPyroHf) {
			throw new AssertionError("Missing PyroOvenRecipes entry producing HF");
		}

		// 12. Electrolyzer
		if (ElectrolyserFluidRecipes.getRecipe(CursedFluids.HF) == null) {
			throw new AssertionError("Missing ElectrolyserFluidRecipes entry for HF");
		}

		// 13. Mixer CRYOGEL removal
		if (!CursedConfig.disableAddonDFC && MixerRecipes.getOutput(Fluids.CRYOGEL) != null) {
			throw new AssertionError("Expected MixerRecipes.CRYOGEL to be removed when disableAddonDFC=false");
		}

		// 14. Furnace Smelting
		Item[] smeltInputs = new Item[] {
				CursedItems.powder_nc279, CursedItems.powder_taintium, CursedItems.powder_chydalium
		};
		for (Item in : smeltInputs) {
			if (FurnaceRecipes.smelting().getSmeltingResult(new ItemStack(in)) == null) {
				throw new AssertionError("Missing smelting recipe for " + in.getUnlocalizedName());
			}
		}

		// 15. CraftingManager recipes
		List<IRecipe> craftingList = CraftingManager.getInstance().getRecipeList();
		boolean foundAmsLens = false;
		boolean foundDiverter = false;
		boolean foundSpkCable = false;
		boolean foundWeldedOsm = false;
		boolean foundFocusBlank = false;
		boolean foundFocusOmega = false;
		boolean foundFixSurv = false;
		for (IRecipe r : craftingList) {
			if (r == null) continue;
			ItemStack res = r.getRecipeOutput();
			if (res == null) continue;
			Item it = res.getItem();
			if (it == ModItems.ams_lens) foundAmsLens = true;
			if (it == Item.getItemFromBlock(CursedBlocks.diverter_unlit)) foundDiverter = true;
			if (it == Item.getItemFromBlock(CursedBlocks.spk_cable)) foundSpkCable = true;
			if (it == Item.getItemFromBlock(CursedBlocks.block_welded_osmiridium)) foundWeldedOsm = true;
			if (it == CursedItems.ams_focus_blank) foundFocusBlank = true;
			if (it == CursedItems.ams_focus_omega) foundFocusOmega = true;
			if (it == CursedItems.fix_survival) foundFixSurv = true;
		}
		if (!foundAmsLens || !foundDiverter || !foundFixSurv || (!CursedConfig.disableAddonDFC && (!foundSpkCable || !foundFocusBlank || !foundFocusOmega)) || !foundWeldedOsm) {
			throw new AssertionError("Missing crafting recipes: lens=" + foundAmsLens
					+ " diverter=" + foundDiverter + " spk=" + foundSpkCable
					+ " weldedOsm=" + foundWeldedOsm + " blank=" + foundFocusBlank
					+ " omega=" + foundFocusOmega + " fixSurv=" + foundFixSurv);
		}

		// 16. DfcRecipes
		List<DfcRecipes.View> dfcViews = DfcRecipes.view();
		if (dfcViews.size() < 20) {
			throw new AssertionError("Expected >= 20 DfcRecipes views, got " + dfcViews.size());
		}
		if (DfcRecipes.getRequiredFlux(new ItemStack(ModItems.marshmallow)) != 10_000L) {
			throw new AssertionError("DfcRecipes marshmallow flux mismatch");
		}
		ItemStack dfcXanOut = DfcRecipes.getOutput(new ItemStack(CursedBlocks.block_welded_osmiridium));
		if (dfcXanOut == null || dfcXanOut.getItem() != Item.getItemFromBlock(CursedBlocks.block_xanaxium)) {
			throw new AssertionError("DfcRecipes welded_osmiridium -> block_xanaxium mismatch: " + dfcXanOut);
		}

		JsonObject out = new JsonObject();
		out.addProperty("verified", true);
		out.addProperty("dfcRecipeCount", dfcViews.size());
		out.addProperty("craftingRecipeCount", craftingList.size());
		return out;
	}

	private static void requireKey(Map<String, ?> map, String key, String registryName) {
		if (!map.containsKey(key)) {
			throw new AssertionError("Missing key '" + key + "' in " + registryName);
		}
	}

	private static JsonObject handleVerifyWave1Registries() {
		Potion[] potions = new Potion[] { LeafiaPotion.skindamage, LeafiaPotion.frigid, LeafiaPotion.overdose };
		for (int i = 0; i < potions.length; i++) {
			Potion p = potions[i];
			if (p == null || p.id <= 0 || p.id >= Potion.potionTypes.length || Potion.potionTypes[p.id] != p) {
				throw new AssertionError("LeafiaPotion #" + i + " not registered properly: " + p);
			}
		}

		Block[] blocks = new Block[] {
				Wave1ARegistrar.ore_corium_chernobylite, Wave1ARegistrar.ore_corium_zetalite,
				Wave1BRegistrar.hp_boiler, Wave1BRegistrar.sol_blaster, Wave1BRegistrar.wind_turbine_medium,
				Wave1BRegistrar.slop_reactor, Wave1BRegistrar.slop_reactor_casing, Wave1BRegistrar.slop_reactor_glass,
				Wave1BRegistrar.regex_filter,
				Wave1CRegistrar.rbmk_rod_realersim, Wave1CRegistrar.rbmk_rod_realersim_mod, Wave1CRegistrar.pribris_smoke,
				Wave1DRegistrar.fluid_duct_gauge_mdl, Wave1DRegistrar.fluid_duct_valve_mdl, Wave1DRegistrar.fluid_duct_valve_mdl_rs,
				Wave1DRegistrar.amat_duct, Wave1DRegistrar.amat_charger, Wave1DRegistrar.ff_duct, Wave1DRegistrar.ff_pump,
				Wave1DRegistrar.ff_converter, Wave1DRegistrar.ff_filter, Wave1DRegistrar.ff_duct_solid_shielded, Wave1DRegistrar.ff_tank,
				Wave1ERegistrar.brick_concrete_dark, Wave1ERegistrar.asphalt_lined, Wave1ERegistrar.mixed_concrete,
				Wave1ERegistrar.lightUnlit, Wave1ERegistrar.lightLit, Wave1ERegistrar.lightEmitter,
				Wave1ERegistrar.letter_sign, Wave1ERegistrar.poster_slize, Wave1ERegistrar.catwalk_railing_curved,
				Wave1ERegistrar.broof, Wave1ERegistrar.sellacity_rack, Wave1ERegistrar.door_fuckoff_block,
				Wave1ERegistrar.reactor_door, Wave1ERegistrar.crimson_door_small, Wave1ERegistrar.crimson_door_large
		};
		for (int i = 0; i < blocks.length; i++) {
			if (blocks[i] == null || Block.blockRegistry.getNameForObject(blocks[i]) == null) {
				throw new AssertionError("Wave1 Block #" + i + " null or unregistered: " + blocks[i]);
			}
		}

		Item[] items = new Item[] {
				Wave1ARegistrar.DepletedFuels.waste_u238, Wave1ARegistrar.DepletedFuels.waste_mes,
				Wave1ARegistrar.DepletedFuels.waste_hes, Wave1ARegistrar.DepletedFuels.waste_sch,
				Wave1ARegistrar.DepletedFuels.waste_sol,
				Wave1ARegistrar.dna_felid, Wave1ARegistrar.dna_canid, Wave1ARegistrar.dna_eevee,
				Wave1ARegistrar.particle_dineutron, Wave1ARegistrar.component_limiter, Wave1ARegistrar.component_emitter,
				Wave1ARegistrar.pellet_rtg_fissium, Wave1ARegistrar.pellet_rtg_nc279,
				Wave1ARegistrar.am_rifle_cell_fissite, Wave1ARegistrar.am_rifle_cell_mysticite,
				Wave1ARegistrar.am_rifle_cell_mysticite_filled,
				Wave1ARegistrar.particle_taint, Wave1ARegistrar.particle_cloud,
				Wave1ARegistrar.particle_chydalium, Wave1ARegistrar.particle_absorption,
				Wave1ARegistrar.grenade_cloud, Wave1ARegistrar.grenade_pink_cloud,
				Wave1ARegistrar.pill_meltdown,
				Wave1ARegistrar.blanket_fissite, Wave1ARegistrar.blanket_mysticite,
				Wave1ARegistrar.blanket_fissite_bundle, Wave1ARegistrar.blanket_mysticite_bundle,
				Wave1BRegistrar.upgrade_control,
				Wave1ERegistrar.door_fuckoff,
				LeafiaRodItem.emptyRodItem
		};
		for (int i = 0; i < items.length; i++) {
			if (items[i] == null || Item.itemRegistry.getNameForObject(items[i]) == null) {
				throw new AssertionError("Wave1 Item #" + i + " null or unregistered: " + items[i]);
			}
		}

		int rodCount = 0;
		for (Field f : Wave2ARegistrar.LeafiaRods.class.getFields()) {
			if (Item.class.isAssignableFrom(f.getType())) {
				Object val;
				try {
					val = f.get(null);
				} catch (IllegalAccessException e) {
					throw new AssertionError(e);
				}
				if (!(val instanceof Item) || Item.itemRegistry.getNameForObject(val) == null) {
					throw new AssertionError("LeafiaRods." + f.getName() + " missing or unregistered: " + val);
				}
				rodCount++;
			}
		}
		if (rodCount < 59 || LeafiaRodItem.fromResourceMap.size() < 59) {
			throw new AssertionError("Expected >= 59 LeafiaRods, got " + rodCount + " / map=" + LeafiaRodItem.fromResourceMap.size());
		}

		// Verify SolBlasterRecipes processing (Wave1A items, LeafiaRod decay, radioactive fallback)
		ItemStack mysticCell = SolBlasterRecipes.processItem(new ItemStack(Wave1ARegistrar.am_rifle_cell_fissite));
		if (mysticCell == null || mysticCell.getItem() != Wave1ARegistrar.am_rifle_cell_mysticite) {
			throw new AssertionError("SolBlaster am_rifle_cell_fissite failed: " + mysticCell);
		}
		ItemStack mysticBlanket = SolBlasterRecipes.processItem(new ItemStack(Wave1ARegistrar.blanket_fissite));
		if (mysticBlanket == null || mysticBlanket.getItem() != Wave1ARegistrar.blanket_mysticite) {
			throw new AssertionError("SolBlaster blanket_fissite failed: " + mysticBlanket);
		}
		ItemStack decayedRod = SolBlasterRecipes.processItem(new ItemStack(Wave2ARegistrar.LeafiaRods.leafRodU38));
		if (decayedRod == null || decayedRod.getItem() == Wave2ARegistrar.LeafiaRods.leafRodU38) {
			throw new AssertionError("SolBlaster LeafiaRod decay failed: " + decayedRod);
		}
		ItemStack radFallback = SolBlasterRecipes.processItem(new ItemStack(Wave1ARegistrar.DepletedFuels.waste_u238));
		if (radFallback == null || radFallback.getItem() != Item.getItemFromBlock(ModBlocks.sellafield_slaked)) {
			throw new AssertionError("SolBlaster radioactive fallback failed: " + radFallback);
		}

		// Verify LeafiaRodCrafting uncrafting rule (< 5% depletion only)
		boolean foundRodRecipe = false;
		@SuppressWarnings("unchecked")
		List<IRecipe> craftingList = CraftingManager.getInstance().getRecipeList();
		for (IRecipe rec : craftingList) {
			if (rec instanceof LeafiaRodCrafting) {
				foundRodRecipe = true;
				break;
			}
		}
		if (!foundRodRecipe) {
			throw new AssertionError("LeafiaRodCrafting recipe missing from CraftingManager");
		}
		LeafiaRodCrafting rodCrafting = new LeafiaRodCrafting();
		InventoryCrafting craftInv = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return true;
			}
		}, 3, 3);
		LeafiaRodItem u235 = (LeafiaRodItem) Wave2ARegistrar.LeafiaRods.leafRodHEU235;
		ItemStack freshRod = new ItemStack(u235);
		craftInv.setInventorySlotContents(0, freshRod);
		if (!rodCrafting.matches(craftInv, null) || rodCrafting.getCraftingResult(craftInv) == null) {
			throw new AssertionError("LeafiaRodCrafting failed to uncraft fresh rod");
		}
		ItemStack spentRod = new ItemStack(u235);
		NBTTagCompound spentTag = new NBTTagCompound();
		spentTag.setDouble("depletion", u235.life * 0.5);
		spentRod.setTagCompound(spentTag);
		craftInv.setInventorySlotContents(0, spentRod);
		if (rodCrafting.matches(craftInv, null) || rodCrafting.getCraftingResult(craftInv) != null) {
			throw new AssertionError("LeafiaRodCrafting allowed uncrafting depleted rod");
		}

		JsonObject out = new JsonObject();
		out.addProperty("potionCount", potions.length);
		out.addProperty("blockCount", blocks.length);
		out.addProperty("itemCount", items.length);
		out.addProperty("rodCount", rodCount);
		out.addProperty("solBlasterRecipeCount", SolBlasterRecipes.recipes.size());
		out.addProperty("solBlasterFallbackCount", SolBlasterRecipes.fallback.size());
		return out;
	}

	private static JsonObject handlePlaceWave1Showcase(JsonObject args) {
		JsonObject resetArgs = new JsonObject();
		resetArgs.addProperty("minX", -28);
		resetArgs.addProperty("maxX", 28);
		resetArgs.addProperty("minY", 4);
		resetArgs.addProperty("maxY", 24);
		resetArgs.addProperty("floorY", 3);
		handleResetArena(resetArgs);

		WorldServer world = requireWorld(args);
		EntityPlayerMP placer = findPlayer(args);
		if (placer != null) {
			placer.rotationYaw = 180.0F;
			placer.rotationPitch = 10.0F;
		}

		JsonObject coords = new JsonObject();
		// Multiblocks & doors along z = -10 (spaced by 6 blocks)
		addCoreCoord(coords, "reactor_door", placeBlockOrDummyable(world, placer, Wave1ERegistrar.reactor_door, -20, 4, -10, 0));
		addCoreCoord(coords, "sol_blaster", placeBlockOrDummyable(world, placer, Wave1BRegistrar.sol_blaster, -14, 4, -10, 0));
		addCoreCoord(coords, "hp_boiler", placeBlockOrDummyable(world, placer, Wave1BRegistrar.hp_boiler, -8, 4, -10, 0));
		addCoreCoord(coords, "wind_turbine_medium", placeBlockOrDummyable(world, placer, Wave1BRegistrar.wind_turbine_medium, -3, 4, -10, 0));
		addCoreCoord(coords, "ff_tank", placeBlockOrDummyable(world, placer, Wave1DRegistrar.ff_tank, 2, 4, -10, 0));
		addCoreCoord(coords, "broof", placeBlockOrDummyable(world, placer, Wave1ERegistrar.broof, 8, 4, -10, 0));
		addCoreCoord(coords, "sellacity_rack", placeBlockOrDummyable(world, placer, Wave1ERegistrar.sellacity_rack, 14, 4, -10, 0));
		world.setBlock(20, 8, -10, ModBlocks.concrete_smooth, 0, 3);
		addCoreCoord(coords, "light", placeBlockOrDummyable(world, placer, Wave1ERegistrar.lightUnlit, 20, 7, -10, 0));

		// Machines, RBMK, and fluid/energy networks along z = -2
		addCoreCoord(coords, "regex_filter", placeBlockOrDummyable(world, placer, Wave1BRegistrar.regex_filter, -6, 4, -2, 0));
		addCoreCoord(coords, "slop_reactor", placeBlockOrDummyable(world, placer, Wave1BRegistrar.slop_reactor, -4, 4, -2, 0));
		addCoreCoord(coords, "rbmk_realersim", placeBlockOrDummyable(world, placer, Wave1CRegistrar.rbmk_rod_realersim, -2, 4, -2, 0));
		addCoreCoord(coords, "rbmk_realersim_mod", placeBlockOrDummyable(world, placer, Wave1CRegistrar.rbmk_rod_realersim_mod, -1, 4, -2, 0));
		addCoreCoord(coords, "fluid_duct_gauge", placeBlockOrDummyable(world, placer, Wave1DRegistrar.fluid_duct_gauge_mdl, 1, 4, -2, 0));
		addCoreCoord(coords, "fluid_duct_valve", placeBlockOrDummyable(world, placer, Wave1DRegistrar.fluid_duct_valve_mdl, 2, 4, -2, 0));
		addCoreCoord(coords, "fluid_duct_valve_rs", placeBlockOrDummyable(world, placer, Wave1DRegistrar.fluid_duct_valve_mdl_rs, 3, 4, -2, 0));
		addCoreCoord(coords, "amat_duct", placeBlockOrDummyable(world, placer, Wave1DRegistrar.amat_duct, 5, 4, -2, 0));
		addCoreCoord(coords, "amat_charger", placeBlockOrDummyable(world, placer, Wave1DRegistrar.amat_charger, 6, 4, -2, 0));
		addCoreCoord(coords, "ff_duct", placeBlockOrDummyable(world, placer, Wave1DRegistrar.ff_duct, 8, 4, -2, 0));
		addCoreCoord(coords, "ff_pump", placeBlockOrDummyable(world, placer, Wave1DRegistrar.ff_pump, 9, 4, -2, 0));
		addCoreCoord(coords, "ff_converter", placeBlockOrDummyable(world, placer, Wave1DRegistrar.ff_converter, 10, 4, -2, 0));
		ItemStack filterStack = new ItemStack(Wave1DRegistrar.ff_filter);
		NBTTagCompound filterTag = new NBTTagCompound();
		filterTag.setString("filter", MSRFuel.values()[0].name());
		filterStack.setTagCompound(filterTag);
		addCoreCoord(coords, "ff_filter", placeBlockOrDummyable(world, placer, Wave1DRegistrar.ff_filter, 11, 4, -2, 0, filterStack));

		// Building blocks, ores, sign, catwalk, and labelable tungsten crate along z = 2
		addCoreCoord(coords, "asphalt_lined", placeBlockOrDummyable(world, placer, Wave1ERegistrar.asphalt_lined, -6, 4, 2, 0));
		addCoreCoord(coords, "mixed_concrete", placeBlockOrDummyable(world, placer, Wave1ERegistrar.mixed_concrete, -4, 4, 2, 0));
		addCoreCoord(coords, "brick_concrete_dark", placeBlockOrDummyable(world, placer, Wave1ERegistrar.brick_concrete_dark, -2, 4, 2, 0));
		addCoreCoord(coords, "ore_corium_chernobylite", placeBlockOrDummyable(world, placer, Wave1ARegistrar.ore_corium_chernobylite, 0, 4, 2, 0));
		addCoreCoord(coords, "ore_corium_zetalite", placeBlockOrDummyable(world, placer, Wave1ARegistrar.ore_corium_zetalite, 1, 4, 2, 0));
		addCoreCoord(coords, "letter_sign", placeBlockOrDummyable(world, placer, Wave1ERegistrar.letter_sign, 3, 4, 2, 3));
		addCoreCoord(coords, "catwalk_railing_curved", placeBlockOrDummyable(world, placer, Wave1ERegistrar.catwalk_railing_curved, 5, 4, 2, 0));
		addCoreCoord(coords, "crate_tungsten", placeBlockOrDummyable(world, placer, ModBlocks.crate_tungsten, 7, 4, 2, 0));

		String[][] expectedTEs = new String[][] {
				{"reactor_door", "com.ntmcursed.contents.building.doors.special.reactor_door.ReactorDoorTE"},
				{"sol_blaster", "com.ntmcursed.contents.machines.processing.solblaster.SolBlasterTE"},
				{"hp_boiler", "com.ntmcursed.contents.machines.heat.hpboiler.HPBoilerTE"},
				{"wind_turbine_medium", "com.ntmcursed.contents.machines.misc.wind_turbines.medium.WindTurbineMediumTE"},
				{"ff_tank", "com.ntmcursed.contents.nonmachines.storage.fluid.fftank.FFTankTE"},
				{"broof", "com.ntmcursed.contents.building.storage.broof.BroofTE"},
				{"sellacity_rack", "com.ntmcursed.contents.building.storage.rack.RackTE"},
				{"light", "com.ntmcursed.contents.building.light.LightTE"},
				{"regex_filter", "com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE"},
				{"slop_reactor", "com.ntmcursed.contents.miscellanous.slop.SlopTE"},
				{"rbmk_realersim", "com.ntmcursed.contents.machines.reactors.rbmk.columns.realersim.RBMKRealerSimTE"},
				{"fluid_duct_gauge", "com.ntmcursed.contents.network.fluid.gauges.FluidDuctGaugeTE"},
				{"fluid_duct_valve", "com.ntmcursed.contents.network.fluid.valves.FluidDuctValveTE"},
				{"amat_duct", "com.ntmcursed.contents.network.pipe_amat.AmatDuctTE"},
				{"amat_charger", "com.ntmcursed.contents.network.pipe_amat.charger.AmatDuctChargerTE"},
				{"ff_duct", "com.ntmcursed.contents.network.ff_duct.FFDuctTE"},
				{"ff_pump", "com.ntmcursed.contents.network.ff_duct.utility.pump.FFPumpTE"},
				{"ff_converter", "com.ntmcursed.contents.network.ff_duct.utility.converter.FFConverterTE"},
				{"ff_filter", "com.ntmcursed.contents.network.ff_duct.utility.filter.FFFilterTE2"},
				{"asphalt_lined", "com.ntmcursed.contents.building.generic.lined_asphalt.LinedAsphaltTE"},
				{"mixed_concrete", "com.ntmcursed.contents.building.generic.mixed.MixedConcreteTE"},
				{"letter_sign", "com.ntmcursed.contents.building.sign.SignTE"}
		};
		for (String[] spec : expectedTEs) {
			JsonObject pos = coords.getAsJsonObject(spec[0]);
			TileEntity te = world.getTileEntity(pos.get("x").getAsInt(), pos.get("y").getAsInt(), pos.get("z").getAsInt());
			if (te == null || !spec[1].equals(te.getClass().getName())) {
				throw new AssertionError("Wave1 showcase TE mismatch for " + spec[0] + ": expected " + spec[1] + " got " + (te != null ? te.getClass().getName() : "null"));
			}
			te.updateEntity();
		}

		JsonObject out = new JsonObject();
		out.add("coords", coords);
		out.addProperty("verifiedTeCount", expectedTEs.length);
		return out;
	}

	private static JsonObject handleVerifyWave2Registries() {
		Block[] wave2Blocks = new Block[] {
				Wave2ZirnoxRegistrar.heater_rt,
				Wave2PwrCoreRegistrar.PWR.hull,
				Wave2PwrCoreRegistrar.PWR.reflector,
				Wave2PwrCoreRegistrar.PWR.element,
				Wave2PwrCoreRegistrar.PWR.element_old,
				Wave2PwrCoreRegistrar.PWR.element_old_blank,
				Wave2PwrCoreRegistrar.PWR.control,
				Wave2PwrCoreRegistrar.PWR.reactor_control,
				Wave2PwrCoreRegistrar.PWR.channel,
				Wave2PwrCoreRegistrar.PWR.conductor,
				Wave2PwrCoreRegistrar.PWR.exchanger,
				Wave2PwrCoreRegistrar.PWR.terminal,
				Wave2PwrCoreRegistrar.PWR.hatch,
				Wave2PwrCoreRegistrar.PWR.hatch_alt,
				Wave2PwrCoreRegistrar.PWR.port,
				Wave2PwrCoreRegistrar.PWR.computer,
				Wave2PwrCoreRegistrar.PWR.occs_in,
				Wave2PwrCoreRegistrar.PWR.occs_out,
				Wave2PwrUiRegistrar.wreck_stone,
				Wave2PwrUiRegistrar.wreck_metal,
				Wave3LftrRegistrar.element,
				Wave3LftrRegistrar.plug,
				Wave3LftrRegistrar.control,
				Wave3LftrRegistrar.extension,
				Wave3LftrRegistrar.arbitrary,
				Wave3LftrRegistrar.ejector,
				Wave3LftrRegistrar.salt_separator,
				Wave2BombsRegistrar.baleonitite,
				Wave2BombsRegistrar.ash_balefire,
				Wave2BombsRegistrar.digammitite,
				Wave2BombsRegistrar.nuke_chud,
				Wave2BombsRegistrar.LegacyBlocks.ore_coal_oil,
				Wave2BombsRegistrar.LegacyBlocks.ore_coal_oil_burning,
				Wave2BombsRegistrar.LegacyBlocks.waste_terracotta,
				Wave2BombsRegistrar.LegacyBlocks.waste_sand_red,
				Wave2BombsRegistrar.LegacyBlocks.waste_red_sandstone,
				Wave2BombsRegistrar.LegacyBlocks.waste_sand,
				Wave2BombsRegistrar.LegacyBlocks.waste_sandstone,
				Wave2BombsRegistrar.LegacyBlocks.waste_gravel,
				Wave2BombsRegistrar.LegacyBlocks.waste_dirt,
				Wave2BombsRegistrar.LegacyBlocks.waste_snow,
				Wave2BombsRegistrar.LegacyBlocks.waste_snow_block,
				Wave2BombsRegistrar.LegacyBlocks.waste_ice,
				Wave2BombsRegistrar.LegacyBlocks.scorched_earth
		};
		for (int i = 0; i < wave2Blocks.length; i++) {
			if (wave2Blocks[i] == null || Block.blockRegistry.getNameForObject(wave2Blocks[i]) == null) {
				throw new AssertionError("Wave2 Block #" + i + " missing or unregistered: " + wave2Blocks[i]);
			}
		}

		Item[] wave2Items = new Item[] {
				Wave2PwrUiRegistrar.pwr_piece,
				Wave2PwrUiRegistrar.pwr_shrapnel,
				Wave2PwrUiRegistrar.pwr_shard
		};
		for (int i = 0; i < wave2Items.length; i++) {
			if (wave2Items[i] == null || Item.itemRegistry.getNameForObject(wave2Items[i]) == null) {
				throw new AssertionError("Wave2 Item #" + i + " missing or unregistered: " + wave2Items[i]);
			}
		}

		List<Class<? extends Entity>> entities = Arrays.<Class<? extends Entity>>asList(
				PWRDebrisEntity.class,
				EntityNukeFolkvangr.class,
				LCETorex.class,
				NukeLCA.class
		);
		for (Class<? extends Entity> ec : entities) {
			if (EntityRegistry.instance().lookupModSpawn(ec, false) == null) {
				throw new AssertionError("Wave2 Entity not registered: " + ec.getName());
			}
		}

		// Verify AnvilRecipes contains heater_rt
		boolean foundHeaterRtAnvil = false;
		if (AnvilRecipes.constructionRecipes != null) {
			Item heaterItem = Item.getItemFromBlock(Wave2ZirnoxRegistrar.heater_rt);
			for (AnvilConstructionRecipe rec : AnvilRecipes.constructionRecipes) {
				if (rec == null || rec.output == null) continue;
				for (AnvilOutput ao : rec.output) {
					if (ao != null && ao.stack != null && ao.stack.getItem() == heaterItem) {
						foundHeaterRtAnvil = true;
						break;
					}
				}
				if (foundHeaterRtAnvil) break;
			}
		}
		if (!foundHeaterRtAnvil) {
			throw new AssertionError("AddonAnvilRecipes missing heater_rt construction recipe");
		}

		// Verify AssemblyMachineRecipes overrides and additions
		if (AssemblyMachineRecipes.INSTANCE == null) {
			throw new AssertionError("AssemblyMachineRecipes.INSTANCE is null");
		}
		if (!AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey("ass.leafia.legacy_pwrcontrol")
				|| !AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey("ass.leafia.nuke_chud")
				|| !AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey("ass.leafia.cp")) {
			throw new AssertionError("Wave2RecipesRegistrar missing expected AssemblyMachine recipes");
		}
		GenericRecipe pwrFuel = AssemblyMachineRecipes.INSTANCE.recipeNameMap.get("ass.pwrfuel");
		if (pwrFuel == null || pwrFuel.outputItem == null || pwrFuel.outputItem.length == 0
				|| pwrFuel.outputItem[0].getSingle() == null
				|| pwrFuel.outputItem[0].getSingle().getItem() != Item.getItemFromBlock(Wave2PwrCoreRegistrar.PWR.element)) {
			throw new AssertionError("ass.pwrfuel was not replaced with lwr_element");
		}

		// Verify ShredderRecipes digammitite metas 0..5
		for (int meta = 0; meta < 6; meta++) {
			ItemStack shredded = ShredderRecipes.getShredderResult(new ItemStack(Wave2BombsRegistrar.digammitite, 1, meta));
			if (shredded == null || shredded.getItem() != CursedItems.powder_digammitite_tiny
					|| shredded.stackSize != 1 + meta * 3) {
				throw new AssertionError("Shredder digammitite meta " + meta + " mismatch: " + shredded);
			}
		}

		// Verify PWRDebrisCrafting 3x3 NBT reconstruction
		PWRDebrisCrafting debrisCrafting = new PWRDebrisCrafting();
		InventoryCrafting craftInv = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return true;
			}
		}, 3, 3);
		ItemStack piece = new ItemStack(Wave2PwrUiRegistrar.pwr_piece);
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("block", String.valueOf(Block.blockRegistry.getNameForObject(ModBlocks.brick_concrete)));
		tag.setInteger("meta", 0);
		piece.setTagCompound(tag);
		for (int i = 0; i < 9; i++) {
			craftInv.setInventorySlotContents(i, piece.copy());
		}
		ItemStack rebuilt = debrisCrafting.matches(craftInv, null) ? debrisCrafting.getCraftingResult(craftInv) : null;
		if (rebuilt == null || rebuilt.getItem() != Item.getItemFromBlock(ModBlocks.brick_concrete)) {
			throw new AssertionError("PWRDebrisCrafting failed to rebuild brick_concrete: " + rebuilt);
		}

		// Verify LeafiaPacket NBT round-trip for PWRData (tanks + projectionMap + controlDemand)
		com.ntmcursed.contents.machines.reactors.pwr.blocks.components.port.PWRPortTE dummyComp =
				new com.ntmcursed.contents.machines.reactors.pwr.blocks.components.port.PWRPortTE();
		dummyComp.xCoord = 1;
		dummyComp.yCoord = 4;
		dummyComp.zCoord = -9;
		com.ntmcursed.contents.machines.reactors.pwr.PWRData sampleData =
				new com.ntmcursed.contents.machines.reactors.pwr.PWRData(dummyComp);
		sampleData.projection.add(new BlockPos(1, 4, -9));
		sampleData.projection.add(new BlockPos(2, 4, -10));
		sampleData.controlDemand.put("00.Unsorted", 0.5D);
		NBTTagCompound encodedTag = sampleData.writeToNBT(new NBTTagCompound());
		com.ntmcursed.dev.container_utility.LeafiaPacket outPkt =
				new com.ntmcursed.dev.container_utility.LeafiaPacket(new BlockPos(1, 4, -9), "PWR_PORT");
		outPkt.__write(31, encodedTag);
		io.netty.buffer.ByteBuf wireBuf = io.netty.buffer.Unpooled.buffer();
		try {
			outPkt.toBytes(wireBuf);
			com.ntmcursed.dev.container_utility.LeafiaPacket inPkt = new com.ntmcursed.dev.container_utility.LeafiaPacket();
			inPkt.fromBytes(wireBuf);
			Object decodedObj = null;
			for (java.util.Map.Entry<Byte, com.hbm.util.Tuple.Pair<Byte, Object>> entry : inPkt.signal.entrySet()) {
				if (com.ntmcursed.dev.container_utility.LeafiaPacket.getKey(entry.getKey()) == 31) {
					decodedObj = entry.getValue().getValue();
				}
			}
			com.ntmcursed.contents.machines.reactors.pwr.PWRData decodedData =
					com.ntmcursed.contents.machines.reactors.pwr.PWRData.tryLoadFromPacket(dummyComp, decodedObj);
			if (decodedData == null || decodedData.projection.size() != 2) {
				throw new AssertionError("LeafiaPacket PWRData round-trip failed: decodedObj=" + decodedObj
						+ ", projectionSize=" + (decodedData != null ? decodedData.projection.size() : -1));
			}
		} finally {
			wireBuf.release();
		}

		// Also verify PWRElementTE.generateSyncPacket() + PWRData.addDataToPacket(...) dual-NBT LeafiaPacket round-trip
		WorldServer pktWorld = requireWorld(new JsonObject());
		com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE dummyElem =
				new com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE();
		dummyElem.setWorldObj(pktWorld);
		dummyElem.xCoord = -5;
		dummyElem.yCoord = 4;
		dummyElem.zCoord = -10;
		dummyElem.setCoreLink(new BlockPos(-5, 4, -10));
		com.ntmcursed.contents.machines.reactors.pwr.PWRData elemData =
				new com.ntmcursed.contents.machines.reactors.pwr.PWRData(dummyElem);
		elemData.projection.add(new BlockPos(-5, 4, -10));
		com.ntmcursed.dev.container_utility.LeafiaPacket elemOut = dummyElem.generateSyncPacket();
		com.ntmcursed.contents.machines.reactors.pwr.PWRData.addDataToPacket(elemOut, elemData);
		io.netty.buffer.ByteBuf elemBuf = io.netty.buffer.Unpooled.buffer();
		try {
			elemOut.toBytes(elemBuf);
			com.ntmcursed.dev.container_utility.LeafiaPacket elemIn = new com.ntmcursed.dev.container_utility.LeafiaPacket();
			elemIn.fromBytes(elemBuf);
			Object val0 = null;
			Object val31 = null;
			for (java.util.Map.Entry<Byte, com.hbm.util.Tuple.Pair<Byte, Object>> entry : elemIn.signal.entrySet()) {
				byte k = com.ntmcursed.dev.container_utility.LeafiaPacket.getKey(entry.getKey());
				if (k == 0) val0 = entry.getValue().getValue();
				if (k == 31) val31 = entry.getValue().getValue();
			}
			com.ntmcursed.contents.machines.reactors.pwr.PWRData elemDecoded =
					com.ntmcursed.contents.machines.reactors.pwr.PWRData.tryLoadFromPacket(dummyElem, val31);
			if (!(val0 instanceof NBTTagCompound) || elemDecoded == null || elemDecoded.projection.size() != 1) {
				throw new AssertionError("PWRElementTE LeafiaPacket dual-NBT round-trip failed: val0=" + val0
						+ ", val31=" + val31 + ", elemDecoded=" + elemDecoded);
			}
		} finally {
			elemBuf.release();
		}

		JsonObject out = new JsonObject();
		out.addProperty("blockCount", wave2Blocks.length);
		out.addProperty("itemCount", wave2Items.length);
		out.addProperty("entityCount", entities.size());
		out.addProperty("heaterRtAnvil", true);
		out.addProperty("pwrFuelReplaced", true);
		return out;
	}

	private static JsonObject handlePlaceWave2Showcase(JsonObject args) {
		JsonObject resetArgs = new JsonObject();
		resetArgs.addProperty("minX", -28);
		resetArgs.addProperty("maxX", 28);
		resetArgs.addProperty("minY", 4);
		resetArgs.addProperty("maxY", 14);
		resetArgs.addProperty("minZ", -20);
		resetArgs.addProperty("maxZ", 16);
		handleResetArena(resetArgs);

		WorldServer world = requireWorld(args);
		EntityPlayerMP placer = findPlayer(args);
		if (placer != null) {
			placer.rotationYaw = 180.0F;
			placer.rotationPitch = 10.0F;
		}

		JsonObject coords = new JsonObject();

		// HeaterRTG
		addCoreCoord(coords, "heater_rt", placeBlockOrDummyable(world, placer, Wave2ZirnoxRegistrar.heater_rt, -14, 4, -10, 0));

		// Mini connected PWR cluster + terminal
		addCoreCoord(coords, "lwr_casing", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.hull, -7, 4, -10, 0));
		addCoreCoord(coords, "lwr_reflector", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.reflector, -7, 4, -9, 0));
		addCoreCoord(coords, "lwr_channel", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.channel, -6, 4, -10, 0));
		addCoreCoord(coords, "lwr_exchanger", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.exchanger, -6, 4, -9, 0));
		addCoreCoord(coords, "lwr_element", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.element, -5, 4, -10, 0));
		addCoreCoord(coords, "lwr_conductor", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.conductor, -5, 4, -9, 0));
		addCoreCoord(coords, "lwr_control", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.control, -4, 4, -10, 0));
		addCoreCoord(coords, "lwr_port", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.port, -4, 4, -9, 0));
		addCoreCoord(coords, "lwr_terminal", placeBlockOrDummyable(world, placer, Wave2PwrCoreRegistrar.PWR.terminal, -5, 4, -8, 3));

		// PWR wreckage blocks
		Wave2PwrUiRegistrar.placeWreckStone(world, -1, 4, -10, net.minecraftforge.common.util.ForgeDirection.SOUTH, ModBlocks.brick_concrete, 0, 1, 2);
		addCoreCoord(coords, "lwrwreck_stone", new BlockPos(-1, 4, -10));
		Wave2PwrUiRegistrar.placeWreckMetal(world, 1, 4, -10, net.minecraftforge.common.util.ForgeDirection.SOUTH, ModBlocks.block_steel, 0, 1, 1);
		addCoreCoord(coords, "lwrwreck_metal", new BlockPos(1, 4, -10));

		// LFTR / MSR cluster + Salt Separator
		addCoreCoord(coords, "msr_plug", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.plug, 4, 4, -10, 0));
		addCoreCoord(coords, "msr_element", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.element, 5, 4, -10, 0));
		addCoreCoord(coords, "msr_control", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.control, 6, 4, -10, 5));
		addCoreCoord(coords, "msr_extension", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.extension, 7, 4, -10, 4));
		addCoreCoord(coords, "msr_ejector", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.ejector, 8, 4, -10, 0));
		addCoreCoord(coords, "msr_arbitrary", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.arbitrary, 5, 5, -10, 0));
		addCoreCoord(coords, "salt_separator", placeBlockOrDummyable(world, placer, Wave3LftrRegistrar.salt_separator, 14, 4, -10, 0));

		// Front row (z = -2): NukeChud, Baleonite, Digammitite, AshBalefire & Legacy Hazards
		addCoreCoord(coords, "nuke_chud", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.nuke_chud, -6, 4, -2, 3));
		addCoreCoord(coords, "baleonite", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.baleonitite, -4, 4, -2, 0));
		world.setBlock(-3, 4, -2, Wave2BombsRegistrar.baleonitite, 5, 3);
		addCoreCoord(coords, "digammitite", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.digammitite, -2, 4, -2, 0));
		world.setBlock(-1, 4, -2, Wave2BombsRegistrar.digammitite, 5, 3);
		addCoreCoord(coords, "ash_balefire", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.ash_balefire, 0, 4, -2, 0));
		addCoreCoord(coords, "ore_coal_oil", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.LegacyBlocks.ore_coal_oil, 1, 4, -2, 0));
		addCoreCoord(coords, "ore_coal_oil_burning", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.LegacyBlocks.ore_coal_oil_burning, 2, 4, -2, 0));
		addCoreCoord(coords, "waste_dirt", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.LegacyBlocks.waste_dirt, 3, 4, -2, 2));
		addCoreCoord(coords, "waste_sand", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.LegacyBlocks.waste_sand, 4, 4, -2, 2));
		addCoreCoord(coords, "waste_ice", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.LegacyBlocks.waste_ice, 5, 4, -2, 0));
		addCoreCoord(coords, "scorched_earth", placeBlockOrDummyable(world, placer, Wave2BombsRegistrar.LegacyBlocks.scorched_earth, 6, 4, -2, 0));

		String[][] expectedTEs = new String[][] {
				{"heater_rt", "com.ntmcursed.contents.machines.heat.rtheater.HeaterRTGTE"},
				{"lwr_element", "com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE"},
				{"lwr_control", "com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE"},
				{"lwr_port", "com.ntmcursed.contents.machines.reactors.pwr.blocks.components.port.PWRPortTE"},
				{"lwr_terminal", "com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE"},
				{"lwrwreck_stone", "com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreckEntity"},
				{"lwrwreck_metal", "com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreckEntity"},
				{"msr_plug", "com.ntmcursed.contents.machines.reactors.lftr.components.plug.MSRPlugTE"},
				{"msr_element", "com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementTE"},
				{"msr_control", "com.ntmcursed.contents.machines.reactors.lftr.components.control.MSRControlTE"},
				{"msr_ejector", "com.ntmcursed.contents.machines.reactors.lftr.components.ejector.MSREjectorTE"},
				{"msr_arbitrary", "com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary.MSRArbitraryTE"},
				{"salt_separator", "com.ntmcursed.contents.machines.reactors.lftr.processing.separator.SaltSeparatorTE"},
				{"nuke_chud", "com.ntmcursed.contents.bomb.chud.NukeChudTE"}
		};
		for (String[] spec : expectedTEs) {
			JsonObject pos = coords.getAsJsonObject(spec[0]);
			TileEntity te = world.getTileEntity(pos.get("x").getAsInt(), pos.get("y").getAsInt(), pos.get("z").getAsInt());
			if (te == null || !spec[1].equals(te.getClass().getName())) {
				throw new AssertionError("Wave2 showcase TE mismatch for " + spec[0] + ": expected " + spec[1] + " got " + (te != null ? te.getClass().getName() : "null"));
			}
			te.updateEntity();
		}

		// Force PWR diagnosis link on lwr_terminal so PWRTerminalUI opens cleanly
		JsonObject termCoord = coords.getAsJsonObject("lwr_terminal");
		TileEntity termTe = world.getTileEntity(termCoord.get("x").getAsInt(), termCoord.get("y").getAsInt(), termCoord.get("z").getAsInt());
		if (!(termTe instanceof PWRTerminalTE) || ((PWRTerminalTE) termTe).getLinkedCoreDiagnosis() == null) {
			throw new AssertionError("PWR terminal failed to diagnose/link mini PWR core");
		}

		JsonObject out = new JsonObject();
		out.add("coords", coords);
		out.addProperty("verifiedTeCount", expectedTEs.length);
		return out;
	}

	private static JsonObject handleSpawnWave2Entities(JsonObject args) {
		WorldServer world = requireWorld(args);
		PWRDebrisEntity debris = Wave2PwrUiRegistrar.spawnDebris(world, -1.0D, 6.0D, -10.0D, ModBlocks.brick_concrete, 0, 0.0D, 0.05D, 0.0D);
		EntityNukeFolkvangr folkvangr = new EntityNukeFolkvangr(world);
		folkvangr.setPosition(200.0D, 16.0D, 200.0D);
		world.spawnEntityInWorld(folkvangr);
		LCETorex.statFac(world, 12.0D, 10.0D, -2.0D, 25.0F, false);

		JsonObject out = new JsonObject();
		out.addProperty("debrisId", debris != null ? debris.getEntityId() : -1);
		out.addProperty("folkvangrId", folkvangr.getEntityId());
		return out;
	}

	@SuppressWarnings("unchecked")
	private static JsonObject handleCleanupWave2Entities(JsonObject args) {
		WorldServer world = requireWorld(args);
		int removed = 0;
		List<Entity> loaded = new ArrayList<Entity>((List<Entity>) world.loadedEntityList);
		for (Entity e : loaded) {
			if (e instanceof PWRDebrisEntity || e instanceof EntityNukeFolkvangr || e instanceof LCETorex || e instanceof NukeLCA) {
				e.setDead();
				removed++;
			}
		}
		JsonObject out = new JsonObject();
		out.addProperty("removedCount", removed);
		return out;
	}

	private static JsonObject handleVerifyWave3Registries() {
		Block[] wave3Blocks = new Block[] {
				Wave3MixingVatRegistrar.mixingvat,
				Wave3HeatexRegistrar.coolant_heatex,
				Wave3AprRegistrar.apr_core,
				Wave3AprRegistrar.apr_component,
				Wave3AprRegistrar.apr_port,
				Wave3AprRegistrar.apr_outlet,
				Wave3AmsRegistrar.ams_base,
				Wave3AmsRegistrar.ams_emitter,
				Wave3AmsRegistrar.ams_limiter,
				Wave3AmsRegistrar.amsp_analyzer,
				Wave3AmsRegistrar.amsp_receiver,
				Wave3ModularTurbineRegistrar.deco_turbine,
				Wave3ModularTurbineRegistrar.power_port,
				Wave3ModularTurbineRegistrar.core,
				Wave3ModularTurbineRegistrar.shaft,
				Wave3ModularTurbineRegistrar.blades2x2,
				Wave3ModularTurbineRegistrar.blades3x3,
				Wave3ModularTurbineRegistrar.blades5x5,
				Wave3ModularTurbineRegistrar.blades7x7,
				Wave3ModularTurbineRegistrar.blades9x9,
				Wave3ModularTurbineRegistrar.blades2x2_glass,
				Wave3ModularTurbineRegistrar.blades3x3_glass,
				Wave3ModularTurbineRegistrar.blades5x5_glass,
				Wave3ModularTurbineRegistrar.blades7x7_glass,
				Wave3ModularTurbineRegistrar.blades9x9_glass,
				Wave3ModularTurbineRegistrar.blades2x2_smooth,
				Wave3ModularTurbineRegistrar.blades3x3_smooth,
				Wave3ModularTurbineRegistrar.blades5x5_smooth,
				Wave3ModularTurbineRegistrar.blades7x7_smooth,
				Wave3ModularTurbineRegistrar.blades9x9_smooth,
				Wave3ModularTurbineRegistrar.blades2x2_glass_smooth,
				Wave3ModularTurbineRegistrar.blades3x3_glass_smooth,
				Wave3ModularTurbineRegistrar.blades5x5_glass_smooth,
				Wave3ModularTurbineRegistrar.blades7x7_glass_smooth,
				Wave3ModularTurbineRegistrar.blades9x9_glass_smooth,
				Wave3ModularTurbineRegistrar.separator3x3,
				Wave3ModularTurbineRegistrar.separator5x5,
				Wave3ModularTurbineRegistrar.separator7x7,
				Wave3ModularTurbineRegistrar.separator9x9,
				Wave3ModularTurbineRegistrar.port3x3_top,
				Wave3ModularTurbineRegistrar.port5x5_top,
				Wave3ModularTurbineRegistrar.port7x7_top,
				Wave3ModularTurbineRegistrar.port9x9_top,
				Wave3ModularTurbineRegistrar.port3x3_side,
				Wave3ModularTurbineRegistrar.port5x5_side,
				Wave3ModularTurbineRegistrar.port7x7_side,
				Wave3ModularTurbineRegistrar.port9x9_side,
				Wave3ModularTurbineRegistrar.port3x3_inline,
				Wave3ModularTurbineRegistrar.port5x5_inline,
				Wave3ModularTurbineRegistrar.port7x7_inline,
				Wave3ModularTurbineRegistrar.port9x9_inline,
				Wave3ModularTurbineRegistrar.flywheel2x2,
				Wave3ModularTurbineRegistrar.flywheel3x3,
				Wave3ModularTurbineRegistrar.flywheel5x5,
				Wave3ModularTurbineRegistrar.flywheel7x7,
				Wave3ModularTurbineRegistrar.flywheel9x9,
				Wave3ModularTurbineRegistrar.generator3x3,
				Wave3ElevatorRegistrar.elevator_pulley,
				Wave3ElevatorRegistrar.elevator_shaft,
				Wave3ElevatorRegistrar.elevator_buffer,
				Wave3ElevatorRegistrar.elevator_s6floor,
				Wave3ElevatorRegistrar.elevator_skyliftfloor,
				Wave3ElevatorRegistrar.elevator_light
		};
		for (int i = 0; i < wave3Blocks.length; i++) {
			Block b = wave3Blocks[i];
			if (b == null || Block.blockRegistry.getNameForObject(b) == null) {
				throw new AssertionError("Wave3 block index " + i + " not registered: " + b);
			}
		}

		Item[] wave3Items = new Item[] {
				Wave3ElevatorRegistrar.ev_chip_s6,
				Wave3ElevatorRegistrar.ev_chip_skylift,
				Wave3ElevatorRegistrar.ev_s6floor,
				Wave3ElevatorRegistrar.ev_s6ceiling,
				Wave3ElevatorRegistrar.ev_s6door,
				Wave3ElevatorRegistrar.ev_s6wall,
				Wave3ElevatorRegistrar.ev_s6window,
				Wave3ElevatorRegistrar.ev_skyliftdoor,
				Wave3ElevatorRegistrar.ev_spawn,
				Wave3ElevatorRegistrar.weight_spawn,
				Wave3ElevatorRegistrar.ev_radio
		};
		for (int i = 0; i < wave3Items.length; i++) {
			Item item = wave3Items[i];
			if (item == null || Item.itemRegistry.getNameForObject(item) == null) {
				throw new AssertionError("Wave3 item index " + i + " not registered: " + item);
			}
		}

		List<Class<? extends Entity>> wave3Entities = Arrays.<Class<? extends Entity>>asList(
				ElevatorEntity.class,
				EvWeightEntity.class
		);
		for (Class<? extends Entity> cls : wave3Entities) {
			if (EntityRegistry.instance().lookupModSpawn(cls, false) == null) {
				throw new AssertionError("Wave3 entity not registered: " + cls.getName());
			}
		}

		if (MTCoreTE.steamTypes.size() < 6) {
			throw new AssertionError("Expected >= 6 MTCoreTE.steamTypes, got " + MTCoreTE.steamTypes.size());
		}

		boolean hasS6Soldering = false;
		boolean hasSkyliftSoldering = false;
		if (SolderingRecipes.recipes != null) {
			for (SolderingRecipe r : SolderingRecipes.recipes) {
				if (r != null && r.output != null) {
					if (r.output.getItem() == Wave3ElevatorRegistrar.ev_chip_s6) hasS6Soldering = true;
					if (r.output.getItem() == Wave3ElevatorRegistrar.ev_chip_skylift) hasSkyliftSoldering = true;
				}
			}
		}
		if (!hasS6Soldering || !hasSkyliftSoldering) {
			throw new AssertionError("Missing AddonSolderingRecipes: s6=" + hasS6Soldering + ", skylift=" + hasSkyliftSoldering);
		}

		String[] expectedAssembler = new String[] {
				"ass.leafia.msr_heatex",
				"ass.leafia.apr_core",
				"ass.leafia.apr_component.support",
				"ass.leafia.apr_port",
				"ass.leafia.apr_outlet",
				"ass.leafia.ams_base",
				"ass.leafia.ams_emitter",
				"ass.leafia.ams_stabilizer",
				"ass.leafia.elevator_pulley",
				"ass.leafia.elevator_floor_s6",
				"ass.leafia.ev_s6wall"
		};
		for (String id : expectedAssembler) {
			if (!AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey(id)) {
				throw new AssertionError("Missing Wave3 assembler recipe: " + id);
			}
		}

		JsonObject out = new JsonObject();
		out.addProperty("blockCount", wave3Blocks.length);
		out.addProperty("itemCount", wave3Items.length);
		out.addProperty("entityCount", wave3Entities.size());
		out.addProperty("steamTypeCount", MTCoreTE.steamTypes.size());
		out.addProperty("solderingCount", SolderingRecipes.recipes != null ? SolderingRecipes.recipes.size() : 0);
		out.addProperty("assemblerOk", true);
		return out;
	}

	private static JsonObject handlePlaceWave3Showcase(JsonObject args) {
		JsonObject resetArgs = new JsonObject();
		resetArgs.addProperty("minX", -28);
		resetArgs.addProperty("maxX", 28);
		resetArgs.addProperty("minY", 4);
		resetArgs.addProperty("maxY", 20);
		resetArgs.addProperty("minZ", -24);
		resetArgs.addProperty("maxZ", 16);
		handleResetArena(resetArgs);

		WorldServer world = requireWorld(args);
		EntityPlayerMP placer = findPlayer(args);
		if (placer != null) {
			placer.rotationYaw = 180.0F;
			placer.rotationPitch = 10.0F;
		}

		JsonObject coords = new JsonObject();

		// Row 1 (z = -15): MixingVat, CoolantHeatex, APR Core + Port + Outlet + Component metas 0..7
		addCoreCoord(coords, "mixingvat", placeBlockOrDummyable(world, placer, Wave3MixingVatRegistrar.mixingvat, -16, 4, -15, 0));
		addCoreCoord(coords, "coolant_heatex", placeBlockOrDummyable(world, placer, Wave3HeatexRegistrar.coolant_heatex, -8, 4, -15, 0));
		addCoreCoord(coords, "apr_core", placeBlockOrDummyable(world, placer, Wave3AprRegistrar.apr_core, 2, 4, -15, 0));
		addCoreCoord(coords, "apr_port", placeBlockOrDummyable(world, placer, Wave3AprRegistrar.apr_port, 7, 4, -15, 0));
		addCoreCoord(coords, "apr_outlet", placeBlockOrDummyable(world, placer, Wave3AprRegistrar.apr_outlet, 9, 4, -15, 0));
		for (int meta = 0; meta < 8; meta++) {
			world.setBlock(11 + meta, 4, -15, Wave3AprRegistrar.apr_component, meta, 3);
		}

		// Row 2 (z = -2): AMS Base, Emitter, Stabilizer, AMSP Receiver + Analyzer, Modular Turbine line, Elevators
		addCoreCoord(coords, "ams_base", placeBlockOrDummyable(world, placer, Wave3AmsRegistrar.ams_base, -20, 4, -2, 0));
		addCoreCoord(coords, "ams_emitter", placeBlockOrDummyable(world, placer, Wave3AmsRegistrar.ams_emitter, -14, 4, -2, 0));
		addCoreCoord(coords, "ams_limiter", placeBlockOrDummyable(world, placer, Wave3AmsRegistrar.ams_limiter, -8, 4, -2, 0));
		addCoreCoord(coords, "amsp_receiver", placeBlockOrDummyable(world, placer, Wave3AmsRegistrar.amsp_receiver, 0, 4, -2, 0));
		addCoreCoord(coords, "amsp_analyzer", placeBlockOrDummyable(world, placer, Wave3AmsRegistrar.amsp_analyzer, 0, 14, -2, 0));

		addCoreCoord(coords, "deco_turbine", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.deco_turbine, 6, 4, -2, 0));
		addCoreCoord(coords, "mt_core", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.core, 10, 5, 0, 0));
		addCoreCoord(coords, "mt_power_port", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.power_port, 10, 4, 0, 0));
		addCoreCoord(coords, "mt_port_top", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.port3x3_top, 10, 4, -1, 0));
		addCoreCoord(coords, "mt_blades", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.blades3x3, 10, 4, -2, 0));
		addCoreCoord(coords, "mt_separator", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.separator3x3, 10, 4, -3, 0));
		addCoreCoord(coords, "mt_flywheel", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.flywheel3x3, 10, 4, -4, 0));
		addCoreCoord(coords, "mt_generator", placeBlockOrDummyable(world, placer, Wave3ModularTurbineRegistrar.generator3x3, 10, 4, -5, 0));

		// Elevators: Buffer + Pulley + Shaft column + S6 Floor + Skylift Floor + Cab + Counterweight
		addCoreCoord(coords, "elevator_buffer", placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_buffer, 18, 4, -2, 0));
		if (placer != null) {
			placer.rotationYaw = 0.0F;
		}
		addCoreCoord(coords, "elevator_pulley", placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_pulley, 18, 12, -2, 0));
		for (int sy = 4; sy <= 11; sy++) {
			world.setBlock(19, sy, -2, Wave3ElevatorRegistrar.elevator_shaft, 1, 3);
		}
		if (placer != null) {
			placer.rotationYaw = 180.0F;
		}
		addCoreCoord(coords, "elevator_s6floor", placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_s6floor, 18, 4, 0, 0));
		addCoreCoord(coords, "elevator_skyliftfloor", placeBlockOrDummyable(world, placer, Wave3ElevatorRegistrar.elevator_skyliftfloor, 23, 4, -2, 0));

		ElevatorEntity cab = new ElevatorEntity(world);
		cab.setLocationAndAngles(18.5D, 7.5D, -1.5D, 0.0F, 0.0F);
		world.spawnEntityInWorld(cab);
		cab.onUpdate();

		EvWeightEntity weight = new EvWeightEntity(world);
		weight.setLocationAndAngles(19.5D, 8.0D, -1.5D, 0.0F, 0.0F);
		world.spawnEntityInWorld(weight);
		weight.onEntityUpdate();

		if (!cab.isEntityAlive() || !weight.isEntityAlive()) {
			throw new AssertionError("Wave3 elevator entities failed to stay alive: cab=" + cab.isEntityAlive() + ", weight=" + weight.isEntityAlive());
		}

		String[][] expectedTEs = new String[][] {
				{"mixingvat", "com.ntmcursed.contents.machines.processing.mixingvat.MixingVatTE"},
				{"coolant_heatex", "com.ntmcursed.contents.machines.misc.heatex.CoolantHeatexTE"},
				{"apr_core", "com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE"},
				{"apr_port", "com.ntmcursed.contents.machines.reactors.apr.blocks.port.APRFluidIOTE"},
				{"apr_outlet", "com.ntmcursed.contents.machines.reactors.apr.blocks.outlet.APRPowerOutletTE"},
				{"ams_base", "com.ntmcursed.contents.machines.powercores.ams.base.AMSBaseTE"},
				{"ams_emitter", "com.ntmcursed.contents.machines.powercores.ams.emitter.AMSEmitterTE"},
				{"ams_limiter", "com.ntmcursed.contents.machines.powercores.ams.stabilizer.AMSStabilizerTE"},
				{"amsp_receiver", "com.ntmcursed.contents.machines.research.amsp.receiver.AMSPReceiverTE"},
				{"amsp_analyzer", "com.ntmcursed.contents.machines.research.amsp.analyzer.AMSPAnalyzerTE"},
				{"mt_core", "com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE"},
				{"mt_power_port", "com.ntmcursed.contents.machines.misc.modular_turbine.power_port.MTPowerPortTE"},
				{"mt_port_top", "com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTComponentPortTE"},
				{"mt_blades", "com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE"},
				{"mt_flywheel", "com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheelTE"},
				{"elevator_buffer", "com.ntmcursed.contents.machines.elevators.EvBufferTE"},
				{"elevator_pulley", "com.ntmcursed.contents.machines.elevators.EvPulleyTE"},
				{"elevator_s6floor", "com.ntmcursed.contents.machines.elevators.floors.EvFloorTE"},
				{"elevator_skyliftfloor", "com.ntmcursed.contents.machines.elevators.floors.EvFloorTE"}
		};
		for (String[] spec : expectedTEs) {
			JsonObject pos = coords.getAsJsonObject(spec[0]);
			TileEntity te = world.getTileEntity(pos.get("x").getAsInt(), pos.get("y").getAsInt(), pos.get("z").getAsInt());
			if (te == null || !spec[1].equals(te.getClass().getName())) {
				throw new AssertionError("Wave3 showcase TE mismatch for " + spec[0] + ": expected " + spec[1] + " got " + (te != null ? te.getClass().getName() : "null"));
			}
			te.updateEntity();
		}

		JsonObject out = new JsonObject();
		out.add("coords", coords);
		out.addProperty("verifiedTeCount", expectedTEs.length);
		out.addProperty("elevatorId", cab.getEntityId());
		out.addProperty("weightId", weight.getEntityId());
		return out;
	}

	@SuppressWarnings("unchecked")
	private static JsonObject handleCleanupWave3Entities(JsonObject args) {
		WorldServer world = requireWorld(args);
		int removed = 0;
		List<Entity> loaded = new ArrayList<Entity>((List<Entity>) world.loadedEntityList);
		for (Entity e : loaded) {
			if (e instanceof ElevatorEntity || e instanceof EvWeightEntity) {
				e.setDead();
				removed++;
			}
		}
		JsonObject out = new JsonObject();
		out.addProperty("removedCount", removed);
		return out;
	}

	private static void addCoreCoord(JsonObject parent, String key, BlockPos pos) {
		JsonObject c = new JsonObject();
		c.addProperty("x", pos.getX());
		c.addProperty("y", pos.getY());
		c.addProperty("z", pos.getZ());
		parent.add(key, c);
	}

	@SuppressWarnings("unchecked")
	private static boolean hasCraftingOutput(Item item, int meta) {
		if (item == null) {
			return false;
		}
		List<IRecipe> list = CraftingManager.getInstance().getRecipeList();
		for (IRecipe recipe : list) {
			if (recipe != null && recipe.getRecipeOutput() != null) {
				ItemStack out = recipe.getRecipeOutput();
				if (out.getItem() == item && (meta < 0 || out.getItemDamage() == meta)) {
					return true;
				}
			}
		}
		return false;
	}

	private static JsonObject handleVerifyWave4Registries() {
		Item[] expectedItems = new Item[] {
				Wave4CombatRegistrar.missile_customnuke,
				Wave4CombatRegistrar.am_rifle,
				Wave4CombatRegistrar.steel_shield,
				Wave4CombatRegistrar.titanium_shield,
				Wave4CombatRegistrar.elec_shield,
				Wave4CombatRegistrar.pu238_shield,
				Wave4CombatRegistrar.fissite_shield,
				Wave4CombatRegistrar.mysticite_shield,
				Wave4GearRegistrar.advisor,
				Wave4GearRegistrar.fuzzy_identifier,
				Wave4GearRegistrar.radglasses,
				Wave4GearRegistrar.ntmfbottle,
				Wave4GearRegistrar.wand_v,
				Wave4GearRegistrar.wand_leaf,
				Wave4GearRegistrar.wand_l,
				Wave4GearRegistrar.record_digamma
		};
		for (Item item : expectedItems) {
			if (item == null || Item.getIdFromItem(item) <= 0) {
				throw new AssertionError("Missing Wave 4 registered item: " + item);
			}
		}

		Block[] expectedBlocks = new Block[] {
				Wave4GearRegistrar.test_ff_source,
				Wave4GearRegistrar.test_ff_tank,
				Wave4GearRegistrar.test_boom,
				Wave4GearRegistrar.test_rbmk_jet,
				Wave4GearRegistrar.test_blackhole_render,
				Wave4GearRegistrar.test_fluid_voider,
				Wave4GearRegistrar.test_render,
				Wave4GearRegistrar.test_tom,
				Wave4GearRegistrar.test_circle,
				Wave4CanneryMiscRegistrar.meta_air
		};
		for (Block block : expectedBlocks) {
			if (block == null || Block.getIdFromBlock(block) <= 0) {
				throw new AssertionError("Missing Wave 4 registered block: " + block);
			}
		}

		if (AddonBiomes.barrens == null || AddonBiomes.desolation == null
				|| AddonBiomes.ruins == null || AddonBiomes.digamma == null) {
			throw new AssertionError("Missing Wave 4 custom biomes in AddonBiomes");
		}
		if (!EarlyMixinHooks.isDigammaBiome(AddonBiomes.digamma)) {
			throw new AssertionError("EarlyMixinHooks.isDigammaBiome failed for AddonBiomes.digamma");
		}
		if (!(AddonBiomes.ruins instanceof HasAcidicRain)) {
			throw new AssertionError("AddonBiomes.ruins does not implement HasAcidicRain");
		}

		if (AddonAdvancements.page == null || AddonAdvancements.page.getAchievements().size() < 25) {
			throw new AssertionError("AddonAdvancements not properly registered: "
					+ (AddonAdvancements.page != null ? AddonAdvancements.page.getAchievements().size() : -1));
		}

		if (AirbustMissiles.defaultAirDetonationMissiles.size() < 5) {
			throw new AssertionError("AirbustMissiles too small: " + AirbustMissiles.defaultAirDetonationMissiles.size());
		}

		if (AssemblyMachineRecipes.INSTANCE == null
				|| !AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey("ass.leafia.advisor")
				|| !AssemblyMachineRecipes.INSTANCE.recipeNameMap.containsKey("ass.leafia.customnukemissile")) {
			throw new AssertionError("Missing Wave 4 AssemblyMachineRecipes entries (advisor / customnukemissile)");
		}

		boolean hasBatteryElectroEnum = false;
		try {
			EnumBatteryPack.valueOf("BATTERY_ELECTRO");
			hasBatteryElectroEnum = true;
		} catch (IllegalArgumentException ignored) {
		}
		if (hasBatteryElectroEnum && (ChemicalPlantRecipes.INSTANCE == null
				|| !ChemicalPlantRecipes.INSTANCE.recipeNameMap.containsKey("chem.leafia.battery_electro"))) {
			throw new AssertionError("Missing chem.leafia.battery_electro despite BATTERY_ELECTRO existing");
		}

		ItemStack mysticShieldOut = SolBlasterRecipes.processItem(new ItemStack(Wave4CombatRegistrar.fissite_shield));
		if (mysticShieldOut == null || mysticShieldOut.getItem() != Wave4CombatRegistrar.mysticite_shield) {
			throw new AssertionError("SolBlasterRecipes fissite_shield -> mysticite_shield failed: " + mysticShieldOut);
		}

		if (!hasCraftingOutput(Wave4GearRegistrar.fuzzy_identifier, 0)
				|| !hasCraftingOutput(Wave4GearRegistrar.radglasses, 0)
				|| !hasCraftingOutput(Wave4CombatRegistrar.steel_shield, 0)
				|| !hasCraftingOutput(Wave4CombatRegistrar.am_rifle, 0)) {
			throw new AssertionError("Missing expected Wave 4 crafting recipes");
		}

		try {
			int nullMeta = EnumGrenadeFilling.valueOf("NULL").ordinal();
			int solMeta = EnumGrenadeFilling.valueOf("SOL").ordinal();
			if (!hasCraftingOutput(ModItems.grenade_filling, nullMeta)
					|| !hasCraftingOutput(ModItems.grenade_filling, solMeta)) {
				throw new AssertionError("Missing grenade_filling NULL/SOL crafting recipes");
			}
		} catch (IllegalArgumentException ignored) {
		}

		JsonObject out = new JsonObject();
		out.addProperty("itemCount", expectedItems.length);
		out.addProperty("blockCount", expectedBlocks.length);
		out.addProperty("achievementCount", AddonAdvancements.page.getAchievements().size());
		out.addProperty("airburstCount", AirbustMissiles.defaultAirDetonationMissiles.size());
		out.addProperty("digammaBiomeId", AddonBiomes.digamma.biomeID);
		out.addProperty("hasBatteryElectroEnum", hasBatteryElectroEnum);
		return out;
	}

	private static JsonObject handlePlaceWave4Showcase(JsonObject args) {
		WorldServer world = requireWorld(args);
		EntityPlayerMP placer = findPlayer(args);
		JsonObject coords = new JsonObject();

		addCoreCoord(coords, "test_ff_source", placeBlockOrDummyable(world, placer, Wave4GearRegistrar.test_ff_source, -5, 4, -5, 0));
		addCoreCoord(coords, "test_ff_tank", placeBlockOrDummyable(world, placer, Wave4GearRegistrar.test_ff_tank, -3, 4, -5, 0));
		addCoreCoord(coords, "test_blackhole_render", placeBlockOrDummyable(world, placer, Wave4GearRegistrar.test_blackhole_render, -1, 5, -5, 0));
		addCoreCoord(coords, "test_fluid_voider", placeBlockOrDummyable(world, placer, Wave4GearRegistrar.test_fluid_voider, 1, 4, -5, 0));
		addCoreCoord(coords, "test_render", placeBlockOrDummyable(world, placer, Wave4GearRegistrar.test_render, 3, 4, -5, 0));
		addCoreCoord(coords, "test_circle", placeBlockOrDummyable(world, placer, Wave4GearRegistrar.test_circle, 5, 4, -5, 0));

		String[][] expectedTEs = new String[][] {
				{"test_ff_source", "com.ntmcursed.contents.debug.ff_test.source.DebugSourceTE"},
				{"test_ff_tank", "com.ntmcursed.contents.debug.ff_test.tank.DebugTankTE"},
				{"test_blackhole_render", "com.ntmcursed.contents.debug.blackhole_test.DebugBHTE"},
				{"test_fluid_voider", "com.ntmcursed.contents.debug.fluid_voider.VoiderTE"},
				{"test_render", "com.ntmcursed.contents.debug.render_test.DebugRenderTestTE"}
		};
		for (String[] spec : expectedTEs) {
			JsonObject pos = coords.getAsJsonObject(spec[0]);
			TileEntity te = world.getTileEntity(pos.get("x").getAsInt(), pos.get("y").getAsInt(), pos.get("z").getAsInt());
			if (te == null || !spec[1].equals(te.getClass().getName())) {
				throw new AssertionError("Wave4 showcase TE mismatch for " + spec[0] + ": expected " + spec[1]
						+ " got " + (te != null ? te.getClass().getName() : "null"));
			}
			te.updateEntity();
		}

		// Spawn stationary/high-altitude missile, AM beam, and Digamma NullEntity for entity registration/tick check
		CustomNukeMissileEntity missile = new CustomNukeMissileEntity(world, 6.5F, 24.0F, -6.5F, 6, -6, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
		missile.motionX = 0.0D;
		missile.motionY = 0.0D;
		missile.motionZ = 0.0D;
		world.spawnEntityInWorld(missile);

		AMRifleBeam beam = new AMRifleBeam(world);
		beam.setBulletConfig(GunInit.am_beam);
		beam.setPosition(-2.0D, 6.0D, -5.0D);
		beam.headingX = 4.0D;
		beam.headingY = 0.0D;
		beam.headingZ = 0.0D;
		world.spawnEntityInWorld(beam);

		DigammaCrater.NullEntity nullEntity = new DigammaCrater.NullEntity(world);
		nullEntity.setPosition(0.5D, 5.0D, -3.5D);
		boolean nullSpawned = world.spawnEntityInWorld(nullEntity);

		// Exercise SellacityRoadChunk, StructuralIntegrityHandler, and LeafiaBlockReplacer
		SellacityRoadChunk roadChunk = new SellacityRoadChunk(new Random(42L));
		int roadCells = 0;
		for (int v : roadChunk.data) {
			if (v != 0) {
				roadCells++;
			}
		}
		if (roadCells <= 0) {
			throw new AssertionError("SellacityRoadChunk generated 0 road cells");
		}
		StructuralIntegrityHandler.handleBlockSimulate(world, new BlockPos(3, 4, -5), Blocks.cobblestone);
		int replacerSize = LeafiaBlockReplacer.specialReplacer.size();

		JsonObject out = new JsonObject();
		out.add("coords", coords);
		out.addProperty("verifiedTeCount", expectedTEs.length);
		out.addProperty("missileId", missile.getEntityId());
		out.addProperty("beamId", beam.getEntityId());
		out.addProperty("nullSpawned", nullSpawned);
		out.addProperty("roadCells", roadCells);
		out.addProperty("replacerSize", replacerSize);
		return out;
	}

	private static JsonObject handleRunWave4Commands(JsonObject args) {
		MinecraftServer srv = MinecraftServer.getServer();
		if (srv == null) {
			throw new IllegalStateException("MinecraftServer is null");
		}
		CommandLeaf cmdLeaf = new CommandLeaf();
		List tabTop = cmdLeaf.addTabCompletionOptions(srv, new String[] { "" });
		if (tabTop == null || !tabTop.contains("torex") || !tabTop.contains("visualizer") || !tabTop.contains("wand")) {
			throw new AssertionError("/hbmleaf missing Wave 4 subcommands in tab completion: " + tabTop);
		}
		List visSub = cmdLeaf.addTabCompletionOptions(srv, new String[] { "visualizer", "" });
		if (visSub == null || !visSub.contains("exclude")) {
			throw new AssertionError("/hbmleaf visualizer missing full Wave 4 tab completion: " + visSub);
		}
		int torexResult = srv.getCommandManager().executeCommand(srv, "hbmleaf torex statFac 10 8 -5 10 false");
		JsonObject out = new JsonObject();
		out.addProperty("torexResult", torexResult);
		out.addProperty("tabTopCount", tabTop.size());
		out.addProperty("visSubCount", visSub.size());
		return out;
	}

	@SuppressWarnings("unchecked")
	private static JsonObject handleCleanupWave4Entities(JsonObject args) {
		WorldServer world = requireWorld(args);
		int removed = 0;
		List<Entity> loaded = new ArrayList<Entity>((List<Entity>) world.loadedEntityList);
		for (Entity e : loaded) {
			if (e instanceof CustomNukeMissileEntity || e instanceof AMRifleBeam
					|| e instanceof DigammaCrater.NullEntity || e instanceof LCETorex) {
				e.setDead();
				removed++;
			}
		}
		JsonObject out = new JsonObject();
		out.addProperty("removedCount", removed);
		return out;
	}
}
