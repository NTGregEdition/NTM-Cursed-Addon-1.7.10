package com.ntmcursed.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.hbm.blocks.ModBlocks;
import codechicken.nei.recipe.TemplateRecipeHandler;
import com.ntmcursed.client.nei.DfcCrateRecipeHandler;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodCraftingNEIHandler;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodDecayNEIHandler;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterNEIHandler;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorNEIHandler;
import com.ntmcursed.eventbuses.LeafiaClientListener;
import com.ntmcursed.hooks.wave4.Wave4ClientHooks;
import com.ntmcursed.init.Wave2PwrCoreRegistrar.PWR;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.passive.AddonRainRender;
import com.ntmcursed.transformer.LeafiaGeneralLocal;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.wiaj.cannery.Jars;
import com.ntmcursed.client.render.DfcModels;
import com.ntmcursed.controlpanel.ContainerControlEdit;
import com.ntmcursed.controlpanel.ContainerControlEdit.SlotDisableable;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.SubElement;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.ic10.IC10;
import com.ntmcursed.controlpanel.ic10.IC10GuiHook;
import com.ntmcursed.controlpanel.ic10.IC10GuiHook.IC10Screens;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.test.ScreenshotVerifier.VerificationResult;
import com.ntmcursed.test.headless.HeadlessTestErrors;
import com.ntmcursed.test.ipc.TestIpcProtocol;
import com.ntmcursed.test.ipc.TestIpcProtocol.IpcClient;
import com.ntmcursed.test.ipc.TestIpcProtocol.TestCommandHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings.GameType;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.ClientCommandHandler;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.HeadlessBridge;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector4f;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Client-side and integrated-SP self-test execution engine.
 * Only ever instantiated reflectively on {@link Side#CLIENT} when self-test mode is active.
 */
@SideOnly(Side.CLIENT)
public final class ClientSelfTestRuntime {

	private static final class QueuedRequest {
		final String id;
		final String command;
		final JsonObject args;

		QueuedRequest(String id, String command, JsonObject args) {
			this.id = id;
			this.command = command;
			this.args = args;
		}
	}

	private interface AsyncTask {
		boolean tick();
	}

	private final ConcurrentLinkedQueue<QueuedRequest> clientTickQueue = new ConcurrentLinkedQueue<QueuedRequest>();
	private final ConcurrentLinkedQueue<QueuedRequest> renderTickQueue = new ConcurrentLinkedQueue<QueuedRequest>();
	private final List<AsyncTask> clientPending = new LinkedList<AsyncTask>();
	private final List<AsyncTask> renderPending = new LinkedList<AsyncTask>();

	private boolean readySignalSent = false;
	private long tickCounter = 0L;
	private long frameCounter = 0L;
	private File screenshotBaseDir;

	public ClientSelfTestRuntime() {
	}

	public void onPreInit() {
		HeadlessTestErrors.attachLog4jWatcher();
		String baseDirProp = System.getProperty("ntmcursed.selftest.screenshotBaseDir", ".").trim();
		this.screenshotBaseDir = new File(baseDirProp);
		registerHandlers();
		FMLCommonHandler.instance().bus().register(this);
	}

	public void onInit() {
	}

	public void onPostInit() {
	}

	public void enqueueRequest(String requestId, String command, JsonObject args) {
		QueuedRequest req = new QueuedRequest(requestId, command, args);
		if (isRenderThreadCommand(command)) {
			renderTickQueue.add(req);
		} else {
			clientTickQueue.add(req);
		}
	}

	private static boolean isRenderThreadCommand(String command) {
		return "waitFrames".equals(command)
				|| "captureScreenshot".equals(command)
				|| "checkClientAssets".equals(command)
				|| "inspectPostFxAndShaders".equals(command)
				|| "checkNeiRecipeHandler".equals(command)
				|| "verifyMachineGuiScreen".equals(command)
				|| "verifyPostFxShaders".equals(command);
	}

	private void registerHandlers() {
		CursedSelfTestMod.registerClientHandler("ping", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				Minecraft mc = Minecraft.getMinecraft();
				JsonObject out = new JsonObject();
				out.addProperty("ok", true);
				out.addProperty("role", CursedSelfTestMod.getRole());
				out.addProperty("participant", CursedSelfTestMod.getParticipant());
				out.addProperty("tickCounter", tickCounter);
				out.addProperty("frameCounter", frameCounter);
				out.addProperty("inWorld", mc != null && mc.theWorld != null && mc.thePlayer != null);
				out.addProperty("screen", mc != null && mc.currentScreen != null ? mc.currentScreen.getClass().getName() : "none");
				Runtime rt = Runtime.getRuntime();
				out.addProperty("usedHeapMb", (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
				out.addProperty("maxHeapMb", rt.maxMemory() / (1024L * 1024L));
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("checkClientAssets", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) throws Exception {
				return handleCheckClientAssets();
			}
		});

		CursedSelfTestMod.registerClientHandler("setCamera", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleSetCamera(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("aimAtControl", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleAimAtControl(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("selectHotbarSlot", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				Minecraft mc = Minecraft.getMinecraft();
				int slot = TestIpcProtocol.getInt(args, "slot", 0);
				if (mc.thePlayer != null) {
					mc.thePlayer.inventory.currentItem = slot;
				}
				JsonObject out = new JsonObject();
				out.addProperty("slot", slot);
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("rightClickTarget", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleRightClickTarget(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("inspectClientControlPanel", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleInspectClientControlPanel(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("captureScreenshot", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleCaptureScreenshot(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("guiInspect", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGuiInspect();
			}
		});

		CursedSelfTestMod.registerClientHandler("guiPushSubElement", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGuiPushSubElement(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("guiPopSubElement", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				GuiControlEdit gui = requireGuiControlEdit();
				gui.popElement();
				return handleGuiInspect();
			}
		});

		CursedSelfTestMod.registerClientHandler("guiClickScaled", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGuiClickScaled(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("guiClickNamedButton", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGuiClickNamedButton(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("guiOpenIC10AndType", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleGuiOpenIC10AndType(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("guiClose", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				Minecraft mc = Minecraft.getMinecraft();
				boolean useEsc = TestIpcProtocol.getBoolean(args, "useEsc", true);
				if (useEsc) {
					HeadlessBridge.pushKeyEvent(Keyboard.KEY_ESCAPE, '\u001b', true);
					HeadlessBridge.pushKeyEvent(Keyboard.KEY_ESCAPE, '\u001b', false);
				} else if (mc.thePlayer != null) {
					mc.thePlayer.closeScreen();
				}
				JsonObject out = new JsonObject();
				out.addProperty("closedDispatched", true);
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("headlessBridgeInput", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleHeadlessBridgeInput(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("checkNeiRecipeHandler", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return handleCheckNeiRecipeHandler(args);
			}
		});

		CursedSelfTestMod.registerClientHandler("inspectPostFxAndShaders", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) throws Exception {
				return handleInspectPostFxAndShaders();
			}
		});

		CursedSelfTestMod.registerClientHandler("executeClientCommand", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				Minecraft mc = Minecraft.getMinecraft();
				String cmd = TestIpcProtocol.getString(args, "command", "");
				int res = ClientCommandHandler.instance.executeCommand(mc.thePlayer, cmd);
				JsonObject out = new JsonObject();
				out.addProperty("hasHbmLeafClientCommand", ClientCommandHandler.instance.getCommands().containsKey("hbmleaf"));
				out.addProperty("result", res);
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("useHeldItem", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				Minecraft mc = Minecraft.getMinecraft();
				if (mc.thePlayer == null || mc.theWorld == null) {
					throw new IllegalStateException("Client player/world not ready");
				}
				ItemStack held = mc.thePlayer.getHeldItem();
				if (held == null || held.getItem() == null) {
					throw new IllegalStateException("No held item in active hotbar slot " + mc.thePlayer.inventory.currentItem);
				}
				mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, held);
				JsonObject out = new JsonObject();
				out.addProperty("used", true);
				out.addProperty("item", held.getUnlocalizedName());
				out.addProperty("screen", mc.currentScreen != null ? mc.currentScreen.getClass().getName() : "none");
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("checkWave4ClientState", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				boolean hasTestJar = Jars.canneries.containsKey(new ComparableStack(Wave4GearRegistrar.test_ff_source));
				boolean hasPwrJar = Jars.canneries.containsKey(new ComparableStack(PWR.element));
				boolean hasLftrJar = Jars.canneries.containsKey(new ComparableStack(Wave3LftrRegistrar.element));
				boolean hasAcidRainPred = LeafiaGeneralLocal.acidicRainPredicate != null;
				boolean hasRainDigammaPred = AddonRainRender.digammaBiomePredicate != null;
				boolean hasDigammaPred = LeafiaClientListener.Digamma.isDigammaBiome != null;
				float laserAds = Wave4ClientHooks.getLaserDetonatorADS();
				int glErr = GL11.glGetError();

				JsonObject out = new JsonObject();
				out.addProperty("canneryCount", Jars.canneries.size());
				out.addProperty("hasTestJar", hasTestJar);
				out.addProperty("hasPwrJar", hasPwrJar);
				out.addProperty("hasLftrJar", hasLftrJar);
				out.addProperty("hasAcidRainPred", hasAcidRainPred);
				out.addProperty("hasRainDigammaPred", hasRainDigammaPred);
				out.addProperty("hasDigammaPred", hasDigammaPred);
				out.addProperty("laserAds", laserAds);
				out.addProperty("glError", glErr);
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("auditWave5LangSoundsTooltips", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) throws Exception {
				return Wave5ClientChecks.auditWave5LangSoundsTooltips();
			}
		});

		CursedSelfTestMod.registerClientHandler("verifyMachineGuiScreen", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return Wave5ClientChecks.verifyMachineGuiScreen(Minecraft.getMinecraft(), screenshotBaseDir, args);
			}
		});

		CursedSelfTestMod.registerClientHandler("verifyPostFxShaders", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) throws Exception {
				return Wave5ClientChecks.verifyPostFxShaders(Minecraft.getMinecraft(), screenshotBaseDir, args);
			}
		});

		CursedSelfTestMod.registerClientHandler("launchIntegratedWorld", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				Minecraft mc = Minecraft.getMinecraft();
				String folderName = TestIpcProtocol.getString(args, "folder", "sp_smoke");
				String worldName = TestIpcProtocol.getString(args, "name", "SP Smoke Test");
				WorldSettings settings = new WorldSettings(42L, GameType.CREATIVE, false, false, WorldType.FLAT);
				settings.enableCommands();
				mc.launchIntegratedServer(folderName, worldName, settings);
				JsonObject out = new JsonObject();
				out.addProperty("launched", true);
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("getErrors", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				boolean clear = TestIpcProtocol.getBoolean(args, "clear", false);
				List<String> errs = clear ? HeadlessTestErrors.getAndClearErrors() : HeadlessTestErrors.snapshotErrors();
				JsonArray arr = new JsonArray();
				for (String e : errs) {
					arr.add(new JsonPrimitive(e));
				}
				int glErr = GL11.glGetError();
				JsonObject out = new JsonObject();
				out.addProperty("errorCount", errs.size());
				out.add("errors", arr);
				out.addProperty("glError", glErr);
				return out;
			}
		});

		CursedSelfTestMod.registerClientHandler("shutdown", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				HeadlessBridge.clearInputs();
				HeadlessBridge.requestClose();
				Minecraft mc = Minecraft.getMinecraft();
				if (mc != null) {
					mc.shutdown();
				}
				JsonObject out = new JsonObject();
				out.addProperty("shuttingDown", true);
				return out;
			}
		});
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != Phase.END) {
			return;
		}
		tickCounter++;
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null) {
			return;
		}

		// Emit readiness event once when entering multiplayer world OR main menu for SP
		if (!readySignalSent) {
			String role = CursedSelfTestMod.getRole();
			IpcClient ipc = CursedSelfTestMod.getIpcClient();
			if ("client".equals(role)) {
				if (mc.theWorld != null && mc.thePlayer != null && mc.currentScreen == null) {
					readySignalSent = true;
					JsonObject data = new JsonObject();
					data.addProperty("username", mc.thePlayer.getCommandSenderName());
					data.addProperty("displayWidth", mc.displayWidth);
					data.addProperty("displayHeight", mc.displayHeight);
					ipc.sendEvent("CLIENT_IN_WORLD", data);
				}
			} else if ("integrated".equals(role)) {
				if (mc.currentScreen instanceof GuiMainMenu) {
					readySignalSent = true;
					JsonObject data = new JsonObject();
					data.addProperty("displayWidth", mc.displayWidth);
					data.addProperty("displayHeight", mc.displayHeight);
					ipc.sendEvent("CLIENT_READY_FOR_SP", data);
				}
			}
		}

		// Tick pending client tick tasks
		Iterator<AsyncTask> it = clientPending.iterator();
		while (it.hasNext()) {
			if (it.next().tick()) {
				it.remove();
			}
		}

		QueuedRequest req;
		while ((req = clientTickQueue.poll()) != null) {
			executeQueuedRequest(req, false);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase != Phase.END) {
			return;
		}
		frameCounter++;

		Iterator<AsyncTask> it = renderPending.iterator();
		while (it.hasNext()) {
			if (it.next().tick()) {
				it.remove();
			}
		}

		QueuedRequest req;
		while ((req = renderTickQueue.poll()) != null) {
			executeQueuedRequest(req, true);
		}
	}

	private void executeQueuedRequest(final QueuedRequest req, boolean isRenderTick) {
		final IpcClient ipc = CursedSelfTestMod.getIpcClient();
		if ("waitTicks".equals(req.command)) {
			final int ticks = Math.max(1, TestIpcProtocol.getInt(req.args, "ticks", 1));
			clientPending.add(new AsyncTask() {
				int left = ticks;

				@Override
				public boolean tick() {
					left--;
					if (left <= 0) {
						JsonObject res = new JsonObject();
						res.addProperty("waitedTicks", ticks);
						ipc.sendOk(req.id, res);
						return true;
					}
					return false;
				}
			});
			return;
		}

		if ("waitFrames".equals(req.command)) {
			final int frames = Math.max(1, TestIpcProtocol.getInt(req.args, "frames", 1));
			renderPending.add(new AsyncTask() {
				int left = frames;

				@Override
				public boolean tick() {
					left--;
					if (left <= 0) {
						JsonObject res = new JsonObject();
						res.addProperty("waitedFrames", frames);
						res.addProperty("glError", GL11.glGetError());
						ipc.sendOk(req.id, res);
						return true;
					}
					return false;
				}
			});
			return;
		}

		if ("waitForIntegratedInWorld".equals(req.command)) {
			clientPending.add(new AsyncTask() {
				int guardTicks = 1200;

				@Override
				public boolean tick() {
					guardTicks--;
					Minecraft mc = Minecraft.getMinecraft();
					if (mc != null && mc.theWorld != null && mc.thePlayer != null) {
						net.minecraft.server.MinecraftServer srv = FMLCommonHandler.instance().getMinecraftServerInstance();
						if (srv != null && srv.getConfigurationManager() != null
								&& !srv.getConfigurationManager().playerEntityList.isEmpty()) {
							JsonObject res = new JsonObject();
							res.addProperty("inWorld", true);
							res.addProperty("username", mc.thePlayer.getCommandSenderName());
							ipc.sendOk(req.id, res);
							return true;
						}
					}
					if (guardTicks <= 0) {
						ipc.sendError(req.id, new AssertionError("Timed out waiting for integrated world load"));
						return true;
					}
					return false;
				}
			});
			return;
		}

		TestCommandHandler handler = CursedSelfTestMod.getClientHandlersView().get(req.command);
		if (handler == null) {
			ipc.sendError(req.id, new IllegalArgumentException("Unknown client test command (" + (isRenderTick ? "render" : "tick") + "): " + req.command));
			return;
		}
		try {
			JsonObject out = handler.handle(req.args);
			ipc.sendOk(req.id, out);
		} catch (Throwable t) {
			ipc.sendError(req.id, t);
		}
	}

	private static JsonObject handleCheckClientAssets() throws Exception {
		Minecraft mc = Minecraft.getMinecraft();
		int preErr = GL11.glGetError();
		if (preErr != GL11.GL_NO_ERROR) {
			throw new AssertionError("Pre-existing GL error before asset check: 0x" + Integer.toHexString(preErr));
		}

		// Verify ControlPanelModels & AddonInstrumentModels & DfcModels initialized cleanly
		if (ControlPanelModels.control_panel_custom == null
				|| ControlPanelModels.ctrl_button_push == null
				|| ControlPanelModels.ctrl_knob_control == null
				|| ControlPanelModels.ctrl_dial_large == null) {
			throw new AssertionError("ControlPanelModels VBOs are not initialized");
		}
		if (AddonInstrumentModels.nixie == null
				|| AddonInstrumentModels.large_switch == null
				|| AddonInstrumentModels.large_button == null
				|| AddonInstrumentModels.text_indicator == null
				|| AddonInstrumentModels.meter_v == null
				|| AddonInstrumentModels.lever == null) {
			throw new AssertionError("AddonInstrumentModels VBOs are not initialized");
		}
		if (DfcModels.BOOSTER == null || DfcModels.ABSORBER == null || DfcModels.REINFORCED == null
				|| DfcModels.INJECTOR == null || DfcModels.STABILIZER == null || DfcModels.EXCHANGER == null
				|| DfcModels.PULSER == null || DfcModels.INSTABILITY_RING == null) {
			throw new AssertionError("DfcModels models are null");
		}
		for (int i = 0; i < DfcModels.DEFORMED_SPHERE.length; i++) {
			if (DfcModels.DEFORMED_SPHERE[i] == null) {
				throw new AssertionError("DfcModels.DEFORMED_SPHERE[" + i + "] is null");
			}
		}

		// Check TextureMap blocks & items atlases for missing ntmcursed sprites
		int blockSprites = checkAtlasSprites(mc, TextureMap.locationBlocksTexture, "blocks");
		int itemSprites = checkAtlasSprites(mc, TextureMap.locationItemsTexture, "items");

		int postErr = GL11.glGetError();
		if (postErr != GL11.GL_NO_ERROR) {
			throw new AssertionError("GL error during checkClientAssets: 0x" + Integer.toHexString(postErr));
		}

		JsonObject out = new JsonObject();
		out.addProperty("ntmcursedBlockSprites", blockSprites);
		out.addProperty("ntmcursedItemSprites", itemSprites);
		out.addProperty("glError", postErr);
		return out;
	}

	@SuppressWarnings("unchecked")
	private static int checkAtlasSprites(Minecraft mc, net.minecraft.util.ResourceLocation atlasLoc, String atlasName) throws Exception {
		ITextureObject texObj = mc.getTextureManager().getTexture(atlasLoc);
		if (!(texObj instanceof TextureMap)) {
			throw new AssertionError("Texture object for " + atlasName + " is not TextureMap: " + texObj);
		}
		TextureMap map = (TextureMap) texObj;
		Map<?, ?> registered = readTextureMapField(map, "mapRegisteredSprites", "field_110574_e", 0);
		Map<?, ?> uploaded = readTextureMapField(map, "mapUploadedSprites", "field_94252_e", 1);
		Field missingField = findField(TextureMap.class, "missingImage", "field_94249_f", TextureAtlasSprite.class);
		TextureAtlasSprite missing = (TextureAtlasSprite) missingField.get(map);

		int count = 0;
		List<String> missingSprites = new ArrayList<String>();
		for (Map.Entry<?, ?> entry : registered.entrySet()) {
			String name = String.valueOf(entry.getKey());
			if (name.startsWith("ntmcursed:")) {
				count++;
				Object val = uploaded != null ? uploaded.get(name) : entry.getValue();
				if (val == null || val == missing) {
					missingSprites.add(name);
				}
			} else if (name.contains("MISSING_ICON_BLOCK_") || name.contains("MISSING_ICON_ITEM_")) {
				// Flag any newly-registered Wave1/addon block/item without an icon
				if (name.contains("hp_boiler") || name.contains("sol_blaster") || name.contains("wind_turbine")
						|| name.contains("slop_") || name.contains("regex_") || name.contains("rbmk_")
						|| name.contains("ff_") || name.contains("amat_") || name.contains("leafia")) {
					missingSprites.add(name);
				}
			}
		}
		if (!missingSprites.isEmpty()) {
			throw new AssertionError("Missing sprites in " + atlasName + " atlas (" + missingSprites.size() + "): " + missingSprites);
		}
		return count;
	}

	private static Map<?, ?> readTextureMapField(TextureMap map, String primary, String srg, int mapOrdinal) throws Exception {
		Field exact = null;
		try {
			exact = TextureMap.class.getDeclaredField(primary);
		} catch (NoSuchFieldException ignored) {
			try {
				exact = TextureMap.class.getDeclaredField(srg);
			} catch (NoSuchFieldException ignored2) {
			}
		}
		if (exact != null) {
			exact.setAccessible(true);
			return (Map<?, ?>) exact.get(map);
		}
		int seen = 0;
		for (Field f : TextureMap.class.getDeclaredFields()) {
			if (Map.class.isAssignableFrom(f.getType())) {
				if (seen == mapOrdinal) {
					f.setAccessible(true);
					return (Map<?, ?>) f.get(map);
				}
				seen++;
			}
		}
		throw new NoSuchFieldException(primary);
	}

	private static Field findField(Class<?> cls, String primary, String srg, Class<?> expectedType) throws Exception {
		try {
			Field f = cls.getDeclaredField(primary);
			f.setAccessible(true);
			return f;
		} catch (NoSuchFieldException ignored) {
		}
		try {
			Field f = cls.getDeclaredField(srg);
			f.setAccessible(true);
			return f;
		} catch (NoSuchFieldException ignored) {
		}
		for (Field f : cls.getDeclaredFields()) {
			if (expectedType.isAssignableFrom(f.getType())) {
				f.setAccessible(true);
				return f;
			}
		}
		throw new NoSuchFieldException(cls.getName() + "." + primary);
	}

	private static JsonObject handleSetCamera(JsonObject args) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null) {
			throw new IllegalStateException("mc.thePlayer is null");
		}
		double eyeX = TestIpcProtocol.getDouble(args, "eyeX", mc.thePlayer.posX);
		double eyeY = TestIpcProtocol.getDouble(args, "eyeY", mc.thePlayer.posY);
		double eyeZ = TestIpcProtocol.getDouble(args, "eyeZ", mc.thePlayer.posZ);

		float yaw;
		float pitch;
		if (args.has("targetX") && args.has("targetY") && args.has("targetZ")) {
			double tx = TestIpcProtocol.getDouble(args, "targetX", 0.0);
			double ty = TestIpcProtocol.getDouble(args, "targetY", 0.0);
			double tz = TestIpcProtocol.getDouble(args, "targetZ", 0.0);
			double dx = tx - eyeX;
			double dy = ty - eyeY;
			double dz = tz - eyeZ;
			double horiz = Math.sqrt(dx * dx + dz * dz);
			yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			pitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));
		} else {
			yaw = (float) TestIpcProtocol.getDouble(args, "yaw", mc.thePlayer.rotationYaw);
			pitch = (float) TestIpcProtocol.getDouble(args, "pitch", mc.thePlayer.rotationPitch);
		}

		mc.thePlayer.capabilities.isFlying = true;
		mc.thePlayer.setPositionAndRotation(eyeX, eyeY, eyeZ, yaw, pitch);
		mc.thePlayer.prevPosX = eyeX;
		mc.thePlayer.prevPosY = eyeY;
		mc.thePlayer.prevPosZ = eyeZ;
		mc.thePlayer.prevRotationYaw = yaw;
		mc.thePlayer.prevRotationPitch = pitch;
		mc.thePlayer.rotationYawHead = yaw;
		mc.thePlayer.motionX = 0.0D;
		mc.thePlayer.motionY = 0.0D;
		mc.thePlayer.motionZ = 0.0D;
		mc.entityRenderer.getMouseOver(1.0F);

		MovingObjectPosition mop = mc.objectMouseOver;
		JsonObject out = new JsonObject();
		out.addProperty("eyeX", eyeX);
		out.addProperty("eyeY", eyeY);
		out.addProperty("eyeZ", eyeZ);
		out.addProperty("yaw", yaw);
		out.addProperty("pitch", pitch);
		if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
			out.addProperty("hitType", "BLOCK");
			out.addProperty("hitX", mop.blockX);
			out.addProperty("hitY", mop.blockY);
			out.addProperty("hitZ", mop.blockZ);
			out.addProperty("hitSide", mop.sideHit);
		} else {
			out.addProperty("hitType", mop != null ? mop.typeOfHit.name() : "NONE");
		}
		return out;
	}

	private static JsonObject handleAimAtControl(JsonObject args) {
		Minecraft mc = Minecraft.getMinecraft();
		int px = TestIpcProtocol.getInt(args, "x", 0);
		int py = TestIpcProtocol.getInt(args, "y", 5);
		int pz = TestIpcProtocol.getInt(args, "z", 0);
		int idx = TestIpcProtocol.getInt(args, "controlIndex", 0);

		TileEntity te = mc.theWorld.getTileEntity(px, py, pz);
		if (!(te instanceof TileEntityControlPanel)) {
			throw new AssertionError("No client TileEntityControlPanel at " + px + "," + py + "," + pz);
		}
		TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
		panelTe.updateTransform();
		Control target = panelTe.panel.controls.get(idx);
		AxisAlignedBB bb = target.getBoundingBox();
		float lx;
		float ly;
		float lz;
		if (bb != null) {
			lx = (float) ((bb.minX + bb.maxX) * 0.5D);
			ly = (float) ((bb.minY + bb.maxY) * 0.5D);
			lz = (float) ((bb.minZ + bb.maxZ) * 0.5D);
		} else {
			float[] box = target.getBox();
			lx = (box[0] + box[2]) * 0.5F - 0.5F;
			ly = 0.05F;
			lz = (box[1] + box[3]) * 0.5F - 0.5F;
		}
		Vector4f worldVec = new Vector4f(lx, ly, lz, 1.0F);
		Matrix4f.transform(panelTe.panel.transform, worldVec, worldVec);
		double tx = px + worldVec.x;
		double ty = py + worldVec.y;
		double tz = pz + worldVec.z;

		double eyeX = TestIpcProtocol.getDouble(args, "eyeX", tx);
		double eyeY = TestIpcProtocol.getDouble(args, "eyeY", ty + 1.5D);
		double eyeZ = TestIpcProtocol.getDouble(args, "eyeZ", tz + 1.4D);

		JsonObject camArgs = new JsonObject();
		camArgs.addProperty("eyeX", eyeX);
		camArgs.addProperty("eyeY", eyeY);
		camArgs.addProperty("eyeZ", eyeZ);
		camArgs.addProperty("targetX", tx);
		camArgs.addProperty("targetY", ty);
		camArgs.addProperty("targetZ", tz);
		JsonObject camOut = handleSetCamera(camArgs);

		Control selected = panelTe.panel.getSelectedControl(mc.thePlayer.getPosition(1.0F), mc.thePlayer.getLook(1.0F));
		camOut.addProperty("targetWorldX", tx);
		camOut.addProperty("targetWorldY", ty);
		camOut.addProperty("targetWorldZ", tz);
		camOut.addProperty("selectedControlIndex", selected != null ? panelTe.panel.controls.indexOf(selected) : -1);
		camOut.addProperty("selectedControlName", selected != null ? selected.registryName : "none");
		return camOut;
	}

	private static JsonObject handleRightClickTarget(JsonObject args) {
		Minecraft mc = Minecraft.getMinecraft();
		mc.entityRenderer.getMouseOver(1.0F);
		MovingObjectPosition mop = mc.objectMouseOver;

		int bx;
		int by;
		int bz;
		int side;
		Vec3 hitVec;
		if (args.has("x") && args.has("y") && args.has("z")) {
			bx = TestIpcProtocol.getInt(args, "x", 0);
			by = TestIpcProtocol.getInt(args, "y", 5);
			bz = TestIpcProtocol.getInt(args, "z", 0);
			side = TestIpcProtocol.getInt(args, "side", mop != null ? mop.sideHit : 1);
			hitVec = mop != null && mop.hitVec != null ? mop.hitVec : Vec3.createVectorHelper(bx + 0.5D, by + 0.5D, bz + 0.5D);
		} else {
			if (mop == null || mop.typeOfHit != MovingObjectType.BLOCK) {
				throw new AssertionError("No block under crosshair for rightClickTarget");
			}
			bx = mop.blockX;
			by = mop.blockY;
			bz = mop.blockZ;
			side = mop.sideHit;
			hitVec = mop.hitVec;
		}

		ItemStack held = mc.thePlayer.getHeldItem();
		boolean ok = mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, held, bx, by, bz, side, hitVec);
		JsonObject out = new JsonObject();
		out.addProperty("clicked", ok);
		out.addProperty("bx", bx);
		out.addProperty("by", by);
		out.addProperty("bz", bz);
		return out;
	}

	private static JsonObject handleInspectClientControlPanel(JsonObject args) {
		Minecraft mc = Minecraft.getMinecraft();
		int x = TestIpcProtocol.getInt(args, "x", 0);
		int y = TestIpcProtocol.getInt(args, "y", 5);
		int z = TestIpcProtocol.getInt(args, "z", 0);
		TileEntity te = mc.theWorld.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityControlPanel)) {
			throw new AssertionError("Client has no TileEntityControlPanel at " + x + "," + y + "," + z);
		}
		TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
		panelTe.updateTransform();
		JsonObject out = ServerTestCommands.buildControlPanelReport(panelTe);
		Control selected = panelTe.panel.getSelectedControl(mc.thePlayer.getPosition(1.0F), mc.thePlayer.getLook(1.0F));
		out.addProperty("selectedControlIndex", selected != null ? panelTe.panel.controls.indexOf(selected) : -1);
		out.addProperty("selectedControlName", selected != null ? selected.registryName : "none");
		return out;
	}

	private JsonObject handleCaptureScreenshot(JsonObject args) {
		String name = TestIpcProtocol.getString(args, "name", "frame");
		double minVariance = TestIpcProtocol.getDouble(args, "minVariance", ScreenshotVerifier.DEFAULT_MIN_VARIANCE);
		double minNonBlack = TestIpcProtocol.getDouble(args, "minNonBlackFraction", ScreenshotVerifier.DEFAULT_MIN_NON_BLACK_FRACTION);
		boolean failOnMissing = TestIpcProtocol.getBoolean(args, "failOnMissingTexture", true);

		File shotFile = ScreenshotVerifier.captureOnClientThread(screenshotBaseDir, name);
		VerificationResult res = ScreenshotVerifier.verify(shotFile, minVariance, minNonBlack, failOnMissing);

		JsonObject out = new JsonObject();
		out.addProperty("file", res.file.getAbsolutePath());
		out.addProperty("width", res.width);
		out.addProperty("height", res.height);
		out.addProperty("luminanceVariance", res.luminanceVariance);
		out.addProperty("nonBlackFraction", res.nonBlackFraction);
		out.addProperty("magentaCount", res.magentaCount);
		out.addProperty("magentaBlackPairs", res.magentaBlackPairs);
		out.addProperty("checksum", res.checksum);
		return out;
	}

	private static GuiControlEdit requireGuiControlEdit() {
		Minecraft mc = Minecraft.getMinecraft();
		if (!(mc.currentScreen instanceof GuiControlEdit)) {
			throw new AssertionError("Expected GuiControlEdit open, found " + (mc.currentScreen == null ? "null" : mc.currentScreen.getClass().getName()));
		}
		return (GuiControlEdit) mc.currentScreen;
	}

	private static JsonObject handleGuiInspect() {
		GuiControlEdit gui = requireGuiControlEdit();
		ContainerControlEdit c = gui.container;
		SubElement top = gui.subElementStack.peekFirst();

		int hiddenCount = 0;
		int visibleCount = 0;
		boolean allDisabledAtMinus10000 = true;
		for (SlotDisableable s : c.invSlots) {
			if (s.isEnabled) {
				visibleCount++;
				allDisabledAtMinus10000 = false;
			} else {
				hiddenCount++;
				if (s.xDisplayPosition != -10000 || s.yDisplayPosition != -10000 || s.func_111238_b()) {
					allDisabledAtMinus10000 = false;
				}
			}
		}

		JsonObject out = new JsonObject();
		out.addProperty("subElementClass", top != null ? top.getClass().getSimpleName() : "none");
		out.addProperty("stackDepth", gui.subElementStack.size());
		out.addProperty("inputSlotEnabled", c.input.isEnabled);
		out.addProperty("inputSlotX", c.input.xDisplayPosition);
		out.addProperty("inputSlotY", c.input.yDisplayPosition);
		out.addProperty("invHiddenCount", hiddenCount);
		out.addProperty("invVisibleCount", visibleCount);
		out.addProperty("allDisabledAtMinus10000", allDisabledAtMinus10000);
		out.addProperty("controlCount", gui.control.panel.controls.size());

		JsonObject gVars = new JsonObject();
		for (Map.Entry<String, DataValue> e : gui.control.panel.globalVars.entrySet()) {
			gVars.addProperty(e.getKey(), e.getValue().getNumber());
			gVars.addProperty(e.getKey() + "_str", e.getValue().toString());
		}
		out.add("globalVars", gVars);

		IC10Screens ic10 = IC10GuiHook.get(gui);
		if (ic10 != null && ic10.editor != null) {
			JsonArray lines = new JsonArray();
			for (ArrayList<Object> line : ic10.editor.instructions) {
				lines.add(new JsonPrimitive(IC10.lineToString(line)));
			}
			out.add("ic10EditorLines", lines);
		}
		return out;
	}

	private static JsonObject handleGuiPushSubElement(JsonObject args) {
		GuiControlEdit gui = requireGuiControlEdit();
		String name = TestIpcProtocol.getString(args, "subElement", "placement");

		if ("placement".equals(name)) {
			while (gui.subElementStack.size() > 1) {
				gui.popElement();
			}
		} else if ("choice".equals(name)) {
			gui.isEditMode = false;
			gui.pushElement(gui.choice);
		} else if ("itemConfig".equals(name)) {
			if (gui.currentEditControl == null && !gui.control.panel.controls.isEmpty()) {
				gui.currentEditControl = gui.control.panel.controls.get(0);
			}
			if (gui.currentEditControl != null) {
				gui.itemConfig.variants = com.ntmcursed.controlpanel.ControlRegistry.getAllControlsOfType(gui.currentEditControl.getControlType());
				gui.pushElement(gui.itemConfig);
			}
		} else if ("linker".equals(name)) {
			if (gui.currentEditControl == null && !gui.control.panel.controls.isEmpty()) {
				gui.currentEditControl = gui.control.panel.controls.get(0);
			}
			try {
				java.lang.reflect.Method m = com.ntmcursed.controlpanel.SubElementLinker.class.getDeclaredMethod("reloadLinkedFromCurrentEditControl");
				m.setAccessible(true);
				m.invoke(gui.linker);
			} catch (Exception e) {
				throw new AssertionError("Failed to invoke reloadLinkedFromCurrentEditControl: " + e, e);
			}
			gui.pushElement(gui.linker);
		} else if ("eventEditor".equals(name)) {
			if (gui.currentEditControl == null && !gui.control.panel.controls.isEmpty()) {
				gui.currentEditControl = gui.control.panel.controls.get(0);
			}
			gui.pushElement(gui.eventEditor);
		} else if ("nodeEditor".equals(name)) {
			if (gui.currentEditControl == null && !gui.control.panel.controls.isEmpty()) {
				gui.currentEditControl = gui.control.panel.controls.get(0);
			}
			gui.pushElement(gui.nodeEditor);
		} else if ("panelResize".equals(name)) {
			gui.pushElement(gui.panelResize);
		} else if ("variables".equals(name)) {
			try {
				java.lang.reflect.Field f = com.ntmcursed.controlpanel.SubElementVariables.class.getDeclaredField("isGlobalScope");
				f.setAccessible(true);
				f.setBoolean(gui.variables, true);
			} catch (Exception e) {
				throw new AssertionError("Failed to set SubElementVariables.isGlobalScope: " + e, e);
			}
			gui.pushElement(gui.variables);
		} else if ("IC10".equals(name)) {
			NodeIC10 node = findFirstIC10Node(gui);
			if (node == null) {
				node = new NodeIC10(340, 220, gui.currentEditControl);
			}
			IC10Screens screens = IC10GuiHook.get(gui);
			if (screens == null || screens.editor == null) {
				throw new AssertionError("IC10GuiHook not attached to GuiControlEdit");
			}
			screens.editor.openNode(node);
			gui.pushElement(screens.editor);
		} else {
			throw new IllegalArgumentException("Unknown GuiControlEdit subElement: " + name);
		}
		return handleGuiInspect();
	}

	private static NodeIC10 findFirstIC10Node(GuiControlEdit gui) {
		for (Control c : gui.control.panel.controls) {
			for (com.ntmcursed.controlpanel.NodeSystem sys : c.receiveNodeMap.values()) {
				for (com.ntmcursed.controlpanel.nodes.Node n : sys.nodes) {
					if (n instanceof NodeIC10) {
						return (NodeIC10) n;
					}
				}
			}
		}
		return null;
	}

	private static JsonObject handleGuiClickScaled(JsonObject args) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.currentScreen == null) {
			throw new AssertionError("No GuiScreen open for guiClickScaled");
		}
		double gx = TestIpcProtocol.getDouble(args, "gx", mc.currentScreen.width * 0.5);
		double gy = TestIpcProtocol.getDouble(args, "gy", mc.currentScreen.height * 0.5);
		int button = TestIpcProtocol.getInt(args, "button", 0);
		int lx = (int) Math.round((gx + 0.5D) * mc.displayWidth / (double) mc.currentScreen.width);
		int ly = (int) Math.round((mc.currentScreen.height - 1.0D - gy + 0.5D) * mc.displayHeight / (double) mc.currentScreen.height);
		HeadlessBridge.moveMouse(lx, ly);
		HeadlessBridge.clickMouse(button, lx, ly);

		JsonObject out = new JsonObject();
		out.addProperty("lx", lx);
		out.addProperty("ly", ly);
		return out;
	}

	private static JsonObject handleGuiClickNamedButton(JsonObject args) {
		GuiControlEdit gui = requireGuiControlEdit();
		String text = TestIpcProtocol.getString(args, "label", "");
		GuiButton match = null;
		for (GuiButton b : gui.getButtons()) {
			if (b.visible && b.enabled && text.equals(b.displayString)) {
				match = b;
				break;
			}
		}
		if (match == null) {
			throw new AssertionError("No visible/enabled GuiButton with label '" + text + "' on subElement " + gui.subElementStack.peekFirst());
		}
		Minecraft mc = Minecraft.getMinecraft();
		double gx = match.xPosition + match.width * 0.5D;
		double gy = match.yPosition + match.height * 0.5D;
		int lx = (int) Math.round((gx + 0.5D) * mc.displayWidth / (double) gui.width);
		int ly = (int) Math.round((gui.height - 1.0D - gy + 0.5D) * mc.displayHeight / (double) gui.height);
		HeadlessBridge.moveMouse(lx, ly);
		HeadlessBridge.clickMouse(0, lx, ly);

		JsonObject out = new JsonObject();
		out.addProperty("clickedLabel", match.displayString);
		out.addProperty("gx", gx);
		out.addProperty("gy", gy);
		return out;
	}

	private static JsonObject handleGuiOpenIC10AndType(JsonObject args) {
		GuiControlEdit gui = requireGuiControlEdit();
		NodeIC10 node = findFirstIC10Node(gui);
		if (node == null) {
			throw new AssertionError("No NodeIC10 found on control panel");
		}
		IC10Screens screens = IC10GuiHook.get(gui);
		if (screens == null || screens.editor == null) {
			throw new AssertionError("IC10GuiHook not initialized");
		}
		screens.editor.openNode(node);
		gui.pushElement(screens.editor);

		// Click editor text viewport (gLeft + 80, gTop + 50 -> line 0) via HeadlessBridge so cursor activates
		Minecraft mc = Minecraft.getMinecraft();
		double gx = gui.getGuiLeft() + 80.0D;
		double gy = gui.getGuiTop() + 50.0D;
		int lx = (int) Math.round((gx + 0.5D) * mc.displayWidth / (double) gui.width);
		int ly = (int) Math.round((gui.height - 1.0D - gy + 0.5D) * mc.displayHeight / (double) gui.height);
		HeadlessBridge.moveMouse(lx, ly);
		HeadlessBridge.clickMouse(0, lx, ly);

		if (args.has("lines") && args.get("lines").isJsonArray()) {
			JsonArray lines = args.getAsJsonArray("lines");
			for (int i = 0; i < lines.size(); i++) {
				if (i > 0) {
					HeadlessBridge.pushKeyEvent(Keyboard.KEY_RETURN, '\r', true);
					HeadlessBridge.pushKeyEvent(Keyboard.KEY_RETURN, '\r', false);
				}
				HeadlessBridge.typeString(lines.get(i).getAsString());
			}
		}

		JsonObject out = new JsonObject();
		out.addProperty("pushedIC10", true);
		out.addProperty("clickLx", lx);
		out.addProperty("clickLy", ly);
		return out;
	}

	private static JsonObject handleHeadlessBridgeInput(JsonObject args) {
		String action = TestIpcProtocol.getString(args, "action", "typeString");
		if ("typeString".equals(action)) {
			HeadlessBridge.typeString(TestIpcProtocol.getString(args, "text", ""));
		} else if ("pushKey".equals(action)) {
			int keyCode = TestIpcProtocol.getInt(args, "keyCode", Keyboard.KEY_RETURN);
			String chStr = TestIpcProtocol.getString(args, "char", "");
			char ch = chStr.isEmpty() ? '\0' : chStr.charAt(0);
			HeadlessBridge.pushKeyEvent(keyCode, ch, true);
			HeadlessBridge.pushKeyEvent(keyCode, ch, false);
		} else if ("click".equals(action)) {
			HeadlessBridge.clickMouse(
					TestIpcProtocol.getInt(args, "button", 0),
					TestIpcProtocol.getInt(args, "x", 0),
					TestIpcProtocol.getInt(args, "y", 0));
		} else if ("scroll".equals(action)) {
			HeadlessBridge.scrollMouse(
					TestIpcProtocol.getInt(args, "dwheel", 120),
					TestIpcProtocol.getInt(args, "x", 0),
					TestIpcProtocol.getInt(args, "y", 0));
		} else if ("clear".equals(action)) {
			HeadlessBridge.clearInputs();
		} else {
			throw new IllegalArgumentException("Unknown headlessBridgeInput action: " + action);
		}
		JsonObject out = new JsonObject();
		out.addProperty("dispatched", true);
		return out;
	}

	private static JsonObject handleCheckNeiRecipeHandler(JsonObject args) {
		String kind = TestIpcProtocol.getString(args, "handler", "dfc");
		TemplateRecipeHandler handler;
		String key;
		int minRecipes;
		if ("dfc".equals(kind)) {
			handler = new DfcCrateRecipeHandler();
			key = "ntmDfcCrate";
			minRecipes = 20;
		} else if ("solblaster".equals(kind)) {
			handler = new SolBlasterNEIHandler();
			key = SolBlasterNEIHandler.KEY;
			minRecipes = 5;
		} else if ("rodCrafting".equals(kind)) {
			handler = new LeafiaRodCraftingNEIHandler();
			key = LeafiaRodCraftingNEIHandler.KEY;
			minRecipes = 20;
		} else if ("rodDecay".equals(kind)) {
			handler = new LeafiaRodDecayNEIHandler();
			key = LeafiaRodDecayNEIHandler.KEY;
			minRecipes = 10;
		} else if ("saltSeparator".equals(kind)) {
			handler = new SaltSeparatorNEIHandler();
			key = SaltSeparatorNEIHandler.KEY;
			minRecipes = 1;
		} else if ("soldering".equals(kind)) {
			handler = new com.hbm.handler.nei.SolderingStationHandler();
			key = "ntmSoldering";
			minRecipes = 2;
		} else {
			throw new IllegalArgumentException("Unknown NEI handler kind: " + kind);
		}

		handler.loadCraftingRecipes(key);
		int numRecipes = handler.arecipes.size();
		if (numRecipes < minRecipes) {
			throw new AssertionError(kind + " NEI handler loaded too few recipes: " + numRecipes + " < " + minRecipes);
		}

		if ("dfc".equals(kind)) {
			DfcCrateRecipeHandler usageHandler = new DfcCrateRecipeHandler();
			usageHandler.loadUsageRecipes(new ItemStack(ModBlocks.crate_tungsten));
			int crateUsages = usageHandler.arecipes.size();
			if (crateUsages != numRecipes) {
				throw new AssertionError("DfcCrateRecipeHandler crate usage count mismatch: " + crateUsages + " != " + numRecipes);
			}
		}

		// Exercise real GL draw methods on recipe 0
		handler.drawBackground(0);
		handler.drawExtras(0);
		int glErr = GL11.glGetError();
		if (glErr != GL11.GL_NO_ERROR) {
			throw new AssertionError("GL error in " + kind + " NEI handler draw: 0x" + Integer.toHexString(glErr));
		}

		JsonObject out = new JsonObject();
		out.addProperty("handler", kind);
		out.addProperty("recipeName", handler.getRecipeName());
		out.addProperty("overlayIdentifier", handler.getOverlayIdentifier());
		out.addProperty("numRecipes", numRecipes);
		out.addProperty("glError", glErr);
		return out;
	}

	private static JsonObject handleInspectPostFxAndShaders() throws Exception {
		Class<?> postFxCls = Class.forName("com.ntmcursed.client.fx.PostFx");
		Field failedField = postFxCls.getDeclaredField("failed");
		Field bloomProgField = postFxCls.getDeclaredField("bloomProgram");
		Field blurProgField = postFxCls.getDeclaredField("blurProgram");
		failedField.setAccessible(true);
		bloomProgField.setAccessible(true);
		blurProgField.setAccessible(true);

		boolean failed = failedField.getBoolean(null);
		int bloomProgram = bloomProgField.getInt(null);
		int blurProgram = blurProgField.getInt(null);

		Class<?> shakeCls = Class.forName("com.ntmcursed.client.fx.Shakecam");
		Method activeMethod = shakeCls.getDeclaredMethod("active");
		activeMethod.setAccessible(true);
		boolean active = (Boolean) activeMethod.invoke(null);

		Field bloomField = shakeCls.getDeclaredField("bloom");
		Field blurField = shakeCls.getDeclaredField("blur");
		bloomField.setAccessible(true);
		blurField.setAccessible(true);
		float bloomVal = bloomField.getFloat(null);
		float blurVal = blurField.getFloat(null);

		int glErr = GL11.glGetError();
		JsonObject out = new JsonObject();
		out.addProperty("failed", failed);
		out.addProperty("bloomProgram", bloomProgram);
		out.addProperty("blurProgram", blurProgram);
		out.addProperty("shakeActive", active);
		out.addProperty("bloom", bloomVal);
		out.addProperty("blur", blurVal);
		out.addProperty("glError", glErr);
		return out;
	}
}
