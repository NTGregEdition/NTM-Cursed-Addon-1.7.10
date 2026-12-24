package com.ntmcursed.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.ntmcursed.test.HeadlessProcessRunner.ManagedProcess;
import com.ntmcursed.test.ScreenshotVerifier.DiffResult;
import com.ntmcursed.test.ipc.TestIpcBroker;
import com.ntmcursed.test.ipc.TestIpcProtocol;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * End-to-end real dedicated-server + multi-client + integrated-SP headless OpenGL integration suite.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class CursedIntegrationTestSuite {

	private static HeadlessProcessRunner runner;
	private static TestIpcBroker broker;

	private static final String BOT1 = "client-1";
	private static final String BOT2 = "client-2";
	private static final String BOT1_USER = "TestBot1";
	private static final String BOT2_USER = "TestBot2";

	@BeforeClass
	public static void setUpCluster() throws Exception {
		runner = new HeadlessProcessRunner("cursed-suite");
		broker = runner.getBroker();

		runner.startDedicatedServer();
		runner.startDedicatedClient(1, BOT1_USER);

		// Give server/client a moment to stabilize world chunks and player join
		waitServerTicks(10);
		waitClientTicks(BOT1, 10);
		waitClientFrames(BOT1, 5);

		JsonObject sPing = cmd("server", "ping");
		assertTrue("Server ping failed", TestIpcProtocol.getBoolean(sPing, "ok", false));
		JsonObject c1Ping = cmd(BOT1, "ping");
		assertTrue("Bot1 not in world", TestIpcProtocol.getBoolean(c1Ping, "inWorld", false));
	}

	@After
	public void checkClusterAliveAfterTest() {
		if (runner != null) {
			runner.checkAllAlive();
		}
	}

	@AfterClass
	public static void tearDownCluster() {
		AssertionError firstFailure = null;
		try {
			if (broker != null && broker.isParticipantConnected(BOT1)) {
				assertZeroClientErrors(BOT1);
			}
		} catch (AssertionError e) {
			firstFailure = e;
		}
		try {
			if (broker != null && broker.isParticipantConnected(BOT2)) {
				assertZeroClientErrors(BOT2);
			}
		} catch (AssertionError e) {
			if (firstFailure == null) firstFailure = e;
		}
		try {
			if (runner != null) {
				runner.shutdownAllAndAssertClean();
			}
		} catch (AssertionError e) {
			if (firstFailure == null) firstFailure = e;
		} finally {
			if (runner != null) {
				runner.close();
			}
		}
		if (firstFailure != null) {
			throw firstFailure;
		}
	}

	@Test
	public void test01_BootstrapMixinsRegistryAndAssets() {
		JsonObject reg = cmd("server", "getRegistries");
		assertTrue("Mod ntmcursed not loaded", TestIpcProtocol.getBoolean(reg, "modLoaded", false));
		assertTrue("Late mixin config not loaded", TestIpcProtocol.getBoolean(reg, "lateMixinLoaded", false));
		assertTrue("Late mixin config not visited/applied", TestIpcProtocol.getBoolean(reg, "lateMixinVisited", false));
		assertTrue("Expected >= 30 mixin target classes, got " + reg.get("lateMixinTargetCount"),
				TestIpcProtocol.getInt(reg, "lateMixinTargetCount", 0) >= 30);

		assertEquals("Expected all 17 CursedBlocks", 17, reg.getAsJsonArray("blocks").size());
		assertEquals("Expected all 38 CursedItems", 38, reg.getAsJsonArray("items").size());
		assertEquals("Expected all 14 NTM CursedFluids", 14, reg.getAsJsonArray("ntmFluids").size());
		assertTrue("AbsorberShrapnelEntity not registered", TestIpcProtocol.getBoolean(reg, "absorberShrapnelRegistered", false));
		assertTrue("Expected >= 25 registered controls", TestIpcProtocol.getInt(reg, "controlCount", 0) >= 25);
		assertTrue("Expected > 20 IC10 instructions", TestIpcProtocol.getInt(reg, "ic10InstructionCount", 0) > 20);
		assertTrue("Expected >= 2 controlpanel node loaders", TestIpcProtocol.getInt(reg, "nodeLoaderCount", 0) >= 2);

		JsonObject c1Assets = cmd(BOT1, "checkClientAssets");
		assertTrue("Expected ntmcursed block sprites > 0", TestIpcProtocol.getInt(c1Assets, "ntmcursedBlockSprites", 0) > 0);
		assertTrue("Expected ntmcursed item sprites > 0", TestIpcProtocol.getInt(c1Assets, "ntmcursedItemSprites", 0) > 0);
		assertEquals(0, TestIpcProtocol.getInt(c1Assets, "glError", -1));

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test02_WorldPlacementAndOpenGLRendering() {
		resetArena();

		// Standing lit & unlit control torches + all 4 wall facings
		placeTorch(-4, 5, -2, true, "UP");
		placeTorch(-3, 5, -2, false, "UP");
		placeTorch(-2, 5, -2, true, "NORTH");
		placeTorch(-1, 5, -2, false, "SOUTH");
		placeTorch(1, 5, -2, true, "EAST");
		placeTorch(3, 5, -2, false, "WEST");

		// Control panel on pedestal
		JsonObject panelSpec = new JsonObject();
		panelSpec.addProperty("x", 0);
		panelSpec.addProperty("y", 5);
		panelSpec.addProperty("z", 0);
		panelSpec.addProperty("skinBlock", "minecraft:iron_block");
		JsonArray ctrls = new JsonArray();
		ctrls.add(controlSpec("leafia_sbbutton", -5.0, -5.0));
		ctrls.add(controlSpec("knob_control", 2.0, 1.0));
		panelSpec.add("controls", ctrls);
		cmd("server", "placeControlPanel", panelSpec);

		// DFC assembly (core, CEmitter, Pulser, Exchanger, Reinforced Absorber, Diverters, SPK cables)
		JsonObject dfcArgs = new JsonObject();
		dfcArgs.addProperty("cx", 10);
		dfcArgs.addProperty("cy", 8);
		dfcArgs.addProperty("cz", 0);
		cmd("server", "placeDfcSetup", dfcArgs);

		waitServerTicks(12);
		waitClientTicks(BOT1, 8);

		// Render control panel + control torches
		setBotCamera(BOT1, BOT1_USER, 0.5, 7.2, 4.5, 0.0, 5.2, -1.0);
		waitClientFrames(BOT1, 10);
		JsonObject shotPanel = captureScreenshot(BOT1, "test02_panel_and_torches");
		assertTrue("Panel render variance too low", TestIpcProtocol.getDouble(shotPanel, "luminanceVariance", 0) > 15.0);

		// Toggle a standing torch off and back on, verifying rendered pixels change
		sendControlEvent(1, 5, -2, "torch_set_state", varFloat("isOn", 0.0f));
		waitServerTicks(4);
		waitClientTicks(BOT1, 4);
		waitClientFrames(BOT1, 6);
		JsonObject shotPanelToggled = captureScreenshot(BOT1, "test02_panel_and_torches_toggled");
		DiffResult torchDiff = ScreenshotVerifier.meanDiff(
				new File(shotPanel.get("file").getAsString()),
				new File(shotPanelToggled.get("file").getAsString()));
		assertTrue("Toggling visible control torch should alter rendered pixels (meanDiff=" + torchDiff.meanRgbDiff + ")",
				torchDiff.changedPixels > 0);

		// Render DFC components + Diverters + SPK cables
		setBotCamera(BOT1, BOT1_USER, 10.5, 9.5, 7.5, 10.5, 8.2, 0.5);
		waitClientFrames(BOT1, 10);
		JsonObject shotDfc = captureScreenshot(BOT1, "test02_dfc_cluster");
		assertTrue("DFC render variance too low", TestIpcProtocol.getDouble(shotDfc, "luminanceVariance", 0) > 15.0);

		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test03_ControlPanelHitboxesClickSoundAndAnimation() {
		resetArena();

		// Linked torch controlled by LargeSwitch on Panel B
		placeTorch(2, 4, -3, false, "UP");

		// Panel A at (0, 5, 0): LargeButton, LeverHorizontal, LeverVertical, KnobControl, MeterHorizontal, NixieDisplay, TextIndicator
		JsonObject panelA = new JsonObject();
		panelA.addProperty("x", 0);
		panelA.addProperty("y", 5);
		panelA.addProperty("z", 0);
		panelA.addProperty("angleDeg", 0.0);
		panelA.addProperty("height", 0.5);
		JsonArray ctrlsA = new JsonArray();
		ctrlsA.add(controlSpec("leafia_sbbutton", -5.0, -5.0));       // idx 0 (6x6 -> [-5..1, -5..1])
		ctrlsA.add(controlSpec("leafia_lever_h", 2.0, -4.0));         // idx 1 (2x1 -> [2..4, -4..-3])
		ctrlsA.add(controlSpec("leafia_lever_v", 2.0, -2.0));         // idx 2 (1x2 -> [2..3, -2..0])
		ctrlsA.add(controlSpec("knob_control", 2.0, 1.0));            // idx 3 (2x2 -> [2..4, 1..3])
		JsonObject meterCfg = controlSpec("leafia_meter_h", -5.0, 2.0); // idx 4 (5x1 -> [-5..0, 2..3])
		JsonObject mVars = new JsonObject();
		mVars.addProperty("value", 3.5);
		meterCfg.add("vars", mVars);
		ctrlsA.add(meterCfg);
		ctrlsA.add(controlSpec("leafia_nixie", -5.0, 3.5));           // idx 5
		ctrlsA.add(controlSpec("leafia_textindicator", -2.5, 3.3));   // idx 6
		panelA.add("controls", ctrlsA);
		cmd("server", "placeControlPanel", panelA);

		// Panel B at (2, 5, 0): LargeSwitch wired to torch + redstone EAST output, Graph, Drawing
		JsonObject panelB = new JsonObject();
		panelB.addProperty("x", 2);
		panelB.addProperty("y", 5);
		panelB.addProperty("z", 0);
		panelB.addProperty("angleDeg", 0.0);
		panelB.addProperty("height", 0.5);
		JsonArray ctrlsB = new JsonArray();
		JsonObject sw = controlSpec("leafia_sbswitch", -5.0, -5.0);
		JsonArray linksB = new JsonArray();
		JsonObject lnk = new JsonObject();
		lnk.addProperty("tag", "torch");
		lnk.addProperty("x", 2);
		lnk.addProperty("y", 4);
		lnk.addProperty("z", -3);
		linksB.add(lnk);
		sw.add("links", linksB);
		sw.addProperty("broadcastEvent", "torch_set_state");
		sw.addProperty("broadcastSourceVar", "position");
		sw.addProperty("broadcastTargetVar", "isOn");
		sw.addProperty("broadcastDivideBy100", true);
		sw.addProperty("redstoneOutFace", "EAST");
		sw.addProperty("redstoneSourceVar", "position");
		sw.addProperty("redstoneStrength", 0.15); // 100 * 0.15 = 15
		ctrlsB.add(sw);                                               // idx 0
		ctrlsB.add(controlSpec("leafia_graph", 1.5, -4.5));           // idx 1
		ctrlsB.add(controlSpec("leafia_drawing_box", 2.0, 2.0));      // idx 2
		panelB.add("controls", ctrlsB);
		cmd("server", "placeControlPanel", panelB);

		waitServerTicks(8);
		waitClientTicks(BOT1, 8);

		// Use empty slot 1 on Bot1 (not screwdriver)
		selectHotbarSlot(BOT1, 1);

		// Aim directly at LargeButton (Panel A idx 0) and verify hitbox selection + render highlight
		teleportPlayer(BOT1_USER, 0.25, 6.2, 1.4, 180.0, 45.0);
		JsonObject aimBtn = aimAtControl(BOT1, 0, 5, 0, 0, 0.25, 6.9, 1.4);
		assertEquals("LargeButton hitbox should be selected by look ray", 0, TestIpcProtocol.getInt(aimBtn, "selectedControlIndex", -1));
		assertEquals("leafia_sbbutton", TestIpcProtocol.getString(aimBtn, "selectedControlName", ""));
		waitClientFrames(BOT1, 6);
		captureScreenshot(BOT1, "test03_large_button_highlight");

		// Click LargeButton -> verify server state toggles isPushed=1 & isLit=1
		cmd(BOT1, "rightClickTarget", coordsObj(0, 5, 0));
		waitServerTicks(5);
		waitClientTicks(BOT1, 5);
		JsonObject afterBtn = inspectPanel(0, 5, 0);
		JsonObject btnVars = afterBtn.getAsJsonArray("controls").get(0).getAsJsonObject().getAsJsonObject("vars");
		assertEquals(1.0, btnVars.get("isPushed").getAsDouble(), 0.01);
		assertEquals(1.0, btnVars.get("isLit").getAsDouble(), 0.01);

		// Aim & click LeverHorizontal (idx 1) and KnobControl (idx 3)
		JsonObject aimLever = aimAtControl(BOT1, 0, 5, 0, 1, 0.8, 6.8, 1.3);
		assertEquals("LeverHorizontal hitbox should be selected", 1, TestIpcProtocol.getInt(aimLever, "selectedControlIndex", -1));
		cmd(BOT1, "rightClickTarget", coordsObj(0, 5, 0));
		waitServerTicks(4);

		JsonObject aimKnob = aimAtControl(BOT1, 0, 5, 0, 3, 0.8, 6.8, 1.4);
		assertEquals("KnobControl hitbox should be selected", 3, TestIpcProtocol.getInt(aimKnob, "selectedControlIndex", -1));
		cmd(BOT1, "rightClickTarget", coordsObj(0, 5, 0));
		waitServerTicks(4);

		JsonObject afterKnob = inspectPanel(0, 5, 0);
		double leverPos = afterKnob.getAsJsonArray("controls").get(1).getAsJsonObject().getAsJsonObject("vars").get("position").getAsDouble();
		double knobVal = afterKnob.getAsJsonArray("controls").get(3).getAsJsonObject().getAsJsonObject("vars").get("value").getAsDouble();
		assertEquals("LeverHorizontal should increment from 50 to 60", 60.0, leverPos, 0.01);
		assertEquals("KnobControl should increment from 0 to 1", 1.0, knobVal, 0.01);

		// Aim at LargeSwitch on Panel B (2, 5, 0 idx 0), capture before, right-click, verify animation + linked torch + redstone + visual pixel delta
		teleportPlayer(BOT1_USER, 2.25, 6.0, 1.4, 180.0, 45.0);
		JsonObject aimSw = aimAtControl(BOT1, 2, 5, 0, 0, 2.25, 6.8, 1.4);
		assertEquals("LargeSwitch hitbox should be selected", 0, TestIpcProtocol.getInt(aimSw, "selectedControlIndex", -1));
		waitClientFrames(BOT1, 8);
		JsonObject swBeforeShot = captureScreenshot(BOT1, "test03_switch_before");

		cmd(BOT1, "rightClickTarget", coordsObj(2, 5, 0));
		waitServerTicks(10);
		waitClientTicks(BOT1, 8);
		waitClientFrames(BOT1, 10);

		JsonObject swPanelServer = inspectPanel(2, 5, 0);
		double swPos = swPanelServer.getAsJsonArray("controls").get(0).getAsJsonObject().getAsJsonObject("vars").get("position").getAsDouble();
		assertEquals("LargeSwitch should toggle position to 100", 100.0, swPos, 0.01);
		assertEquals("Panel B should emit strong redstone 15 on EAST", 15,
				swPanelServer.getAsJsonArray("strongRedstone").get(net.minecraftforge.common.util.ForgeDirection.EAST.ordinal()).getAsInt());

		JsonObject linkedTorch = inspectTile(2, 4, -3);
		assertTrue("Linked ControlTorch should turn ON when switch toggles", TestIpcProtocol.getBoolean(linkedTorch, "torchOn", false));

		JsonObject swAfterShot = captureScreenshot(BOT1, "test03_switch_after");
		DiffResult swDiff = ScreenshotVerifier.meanDiff(
				new File(swBeforeShot.get("file").getAsString()),
				new File(swAfterShot.get("file").getAsString()));
		assertTrue("LargeSwitch toggle animation must change rendered pixels (changedPixels=" + swDiff.changedPixels + ")",
				swDiff.changedPixels > 0);

		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test04_GuiControlEditHiddenSlotsSubmenusAndInput() {
		resetArena();

		// Panel with a LargeButton + attached NodeIC10
		JsonObject panel = new JsonObject();
		panel.addProperty("x", 0);
		panel.addProperty("y", 5);
		panel.addProperty("z", 0);
		JsonArray ctrls = new JsonArray();
		JsonObject btn = controlSpec("leafia_sbbutton", -5.0, -5.0);
		btn.addProperty("attachIC10", true);
		ctrls.add(btn);
		panel.add("controls", ctrls);
		cmd("server", "placeControlPanel", panel);

		// Give Bot1 screwdriver in slot 0 and position looking at panel
		giveItem(BOT1_USER, "hbm:screwdriver", 1, 0, 0);
		teleportPlayer(BOT1_USER, 0.5, 5.2, 2.0, 180.0, 25.0);
		waitServerTicks(6);
		waitClientTicks(BOT1, 6);
		setBotCamera(BOT1, BOT1_USER, 0.5, 6.7, 2.0, 0.5, 5.25, 0.5);
		selectHotbarSlot(BOT1, 0);

		// Right-click with screwdriver -> opens GuiControlEdit
		cmd(BOT1, "rightClickTarget", coordsObj(0, 5, 0));
		waitClientTicks(BOT1, 6);
		waitClientFrames(BOT1, 4);

		// 1. Placement submenu: slots MUST be disabled at (-10000, -10000)
		JsonObject gPlacement = cmd(BOT1, "guiInspect");
		assertEquals("SubElementPlacement", TestIpcProtocol.getString(gPlacement, "subElementClass", ""));
		assertTrue("Inventory slots must be hidden at -10000 in Placement", TestIpcProtocol.getBoolean(gPlacement, "allDisabledAtMinus10000", false));
		assertEquals(36, TestIpcProtocol.getInt(gPlacement, "invHiddenCount", -1));
		assertFalse(TestIpcProtocol.getBoolean(gPlacement, "inputSlotEnabled", true));

		// 2. Verify hidden slots across choice, itemConfig, nodeEditor, eventEditor, panelResize, variables
		String[] hiddenSubs = new String[] { "choice", "itemConfig", "eventEditor", "nodeEditor", "panelResize", "variables" };
		for (String sub : hiddenSubs) {
			JsonObject st = pushGuiSub(sub);
			waitClientFrames(BOT1, 2);
			assertEquals("Expected 36 hidden inv slots in " + sub, 36, TestIpcProtocol.getInt(st, "invHiddenCount", -1));
			assertTrue("Slots must stay at (-10000,-10000) in " + sub, TestIpcProtocol.getBoolean(st, "allDisabledAtMinus10000", false));
			assertFalse("Input slot must stay disabled in " + sub, TestIpcProtocol.getBoolean(st, "inputSlotEnabled", true));
			cmd(BOT1, "guiPopSubElement");
		}

		// 3. Linker submenu: slots MUST become visible and enabled
		JsonObject gLinker = pushGuiSub("linker");
		waitClientFrames(BOT1, 2);
		assertEquals("SubElementLinker", TestIpcProtocol.getString(gLinker, "subElementClass", ""));
		assertTrue("Input slot must be enabled in SubElementLinker", TestIpcProtocol.getBoolean(gLinker, "inputSlotEnabled", false));
		assertEquals("All 36 inventory slots must be visible in SubElementLinker", 36, TestIpcProtocol.getInt(gLinker, "invVisibleCount", -1));
		cmd(BOT1, "guiPopSubElement");

		// 4. Click "Variables" button via HeadlessBridge -> click "Number" -> click "+" to create global var "name"=0
		clickGuiButton("Variables");
		waitClientTicks(BOT1, 2);
		waitClientFrames(BOT1, 2);
		JsonObject gVars = cmd(BOT1, "guiInspect");
		assertEquals("SubElementVariables", TestIpcProtocol.getString(gVars, "subElementClass", ""));

		clickGuiButton("Number");
		waitClientTicks(BOT1, 2);
		waitClientFrames(BOT1, 2);
		clickGuiButton("+");
		waitClientTicks(BOT1, 2);
		waitClientFrames(BOT1, 2);

		JsonObject afterVar = cmd(BOT1, "guiInspect");
		assertTrue("Global var 'name' should be added via GUI clicks",
				afterVar.getAsJsonObject("globalVars").has("name"));
		clickGuiButton("Back");
		waitClientTicks(BOT1, 2);

		// 5. Open SubElementIC10Editor and inject real mouse click + keyboard typing via HeadlessBridge
		JsonObject icArgs = new JsonObject();
		JsonArray icLines = new JsonArray();
		icLines.add(new com.google.gson.JsonPrimitive("define X 42"));
		icLines.add(new com.google.gson.JsonPrimitive("move r0 X"));
		icArgs.add("lines", icLines);
		cmd(BOT1, "guiOpenIC10AndType", icArgs);
		waitClientTicks(BOT1, 4);
		waitClientFrames(BOT1, 3);

		JsonObject gIc10 = cmd(BOT1, "guiInspect");
		assertEquals("SubElementIC10Editor", TestIpcProtocol.getString(gIc10, "subElementClass", ""));
		JsonArray typedLines = gIc10.getAsJsonArray("ic10EditorLines");
		assertNotNull("Expected ic10EditorLines", typedLines);
		String joined = typedLines.toString();
		assertTrue("IC10 editor should contain 'define X 42', got " + joined, joined.contains("define X 42"));
		assertTrue("IC10 editor should contain 'move r0 X', got " + joined, joined.contains("move r0 X"));
		captureScreenshot(BOT1, "test04_ic10_editor_gui");

		// Pop back to placement, then close GUI via Esc -> triggers NBTControlPacket("full_set") to Server
		clickGuiButton("Back");
		waitClientTicks(BOT1, 2);
		JsonObject closeArgs = new JsonObject();
		closeArgs.addProperty("useEsc", true);
		cmd(BOT1, "guiClose", closeArgs);
		waitClientTicks(BOT1, 6);
		waitServerTicks(10);

		// Verify Server persisted the global variable edit sent over NBTControlPacket
		JsonObject srvPanel = inspectPanel(0, 5, 0);
		assertTrue("Server ControlPanel must persist 'name' variable after GuiControlEdit closes",
				srvPanel.getAsJsonObject("globalVars").has("name"));
		captureScreenshot(BOT1, "test04_after_gui_close");

		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test05_MultiClientReplicationAndMachineControl() throws Exception {
		resetArena();

		// Place mixed-in HBM machines on Server
		JsonObject barrel = placeMachine("barrel", 2, 4, -3);
		assertTrue(TestIpcProtocol.getBoolean(barrel, "isControllable", false));

		JsonObject battery = placeMachine("battery_socket", -4, 4, -4);
		assertTrue(TestIpcProtocol.getBoolean(battery, "isControllable", false));
		int batX = TestIpcProtocol.getInt(battery, "coreX", -4);
		int batY = TestIpcProtocol.getInt(battery, "coreY", 4);
		int batZ = TestIpcProtocol.getInt(battery, "coreZ", -4);

		JsonObject pump = placeMachine("fluid_pump", 5, 4, -3);
		assertTrue(TestIpcProtocol.getBoolean(pump, "isControllable", false));

		JsonObject door = placeMachine("sliding_seal_door", 7, 4, -4);
		assertTrue(TestIpcProtocol.getBoolean(door, "isControllable", false));
		int doorX = TestIpcProtocol.getInt(door, "coreX", 7);
		int doorY = TestIpcProtocol.getInt(door, "coreY", 4);
		int doorZ = TestIpcProtocol.getInt(door, "coreZ", -4);

		JsonObject siren = placeMachine("siren", 0, 4, -3);
		assertTrue(TestIpcProtocol.getBoolean(siren, "isControllable", false));

		// Shared panel linked to Siren via LargeSwitch + linked to machines
		JsonObject panel = new JsonObject();
		panel.addProperty("x", 0);
		panel.addProperty("y", 5);
		panel.addProperty("z", 0);
		panel.addProperty("angleDeg", 0.0);
		panel.addProperty("height", 0.5);
		JsonArray ctrls = new JsonArray();
		JsonObject sw = controlSpec("leafia_sbswitch", -5.0, -5.0);
		JsonArray links = new JsonArray();
		JsonObject lnk = new JsonObject();
		lnk.addProperty("tag", "siren");
		lnk.addProperty("x", 0);
		lnk.addProperty("y", 4);
		lnk.addProperty("z", -3);
		links.add(lnk);
		sw.add("links", links);
		sw.addProperty("broadcastEvent", "siren_set_state");
		sw.addProperty("broadcastSourceVar", "position");
		sw.addProperty("broadcastTargetVar", "isOn");
		sw.addProperty("broadcastDivideBy100", true);
		ctrls.add(sw);
		panel.add("controls", ctrls);
		cmd("server", "placeControlPanel", panel);

		waitServerTicks(8);
		waitClientTicks(BOT1, 8);

		// Launch Bot2 transiently so we keep baseline cluster RAM low
		runner.startDedicatedClient(2, BOT2_USER);
		try {
			waitClientTicks(BOT2, 10);
			waitClientFrames(BOT2, 5);
			JsonObject c2Ping = cmd(BOT2, "ping");
			assertTrue("Bot2 not in world", TestIpcProtocol.getBoolean(c2Ping, "inWorld", false));
			assertZeroClientErrors(BOT2);

			// Position Bot2 watching the shared panel + siren + door, capture baseline
			teleportPlayer(BOT2_USER, 2.5, 5.5, 3.5, 180.0, 20.0);
			setBotCamera(BOT2, BOT2_USER, 2.5, 7.1, 3.5, 1.0, 4.8, -1.5);
			waitClientFrames(BOT2, 8);
			captureScreenshot(BOT2, "test05_bot2_before");

			// Position Bot1 with empty hand aiming at LargeSwitch on shared panel
			selectHotbarSlot(BOT1, 1);
			teleportPlayer(BOT1_USER, 0.25, 6.0, 1.4, 180.0, 45.0);
			JsonObject aim = aimAtControl(BOT1, 0, 5, 0, 0, 0.25, 6.8, 1.4);
			assertEquals(0, TestIpcProtocol.getInt(aim, "selectedControlIndex", -1));
			cmd(BOT1, "rightClickTarget", coordsObj(0, 5, 0));

			// Also dispatch control events to the remaining mixed-in HBM machines
			sendControlEvent(2, 4, -3, "setIOMode", varFloat("mode", 2.0f));
			sendControlEvent(batX, batY, batZ, "setIOMode", varFloat("mode", 1.0f));
			sendControlEvent(5, 4, -3, "set_pump_buffer", varFloat("size", 420.0f));
			sendControlEvent(doorX, doorY, doorZ, "door_toggle", varFloat("passcode", 0.0f));

			waitServerTicks(12);
			waitClientTicks(BOT1, 10);
			waitClientTicks(BOT2, 10);
			waitClientFrames(BOT2, 8);

			// Assert mixed-in server states mutated
			assertEquals(2, TestIpcProtocol.getInt(inspectTile(2, 4, -3), "barrelMode", -1));
			assertEquals(1, TestIpcProtocol.getInt(inspectTile(batX, batY, batZ), "batteryRedLow", -1));
			assertEquals(420, TestIpcProtocol.getInt(inspectTile(5, 4, -3), "pumpBufferSize", -1));
			assertNotEquals("Office door should leave closed state (0) after door_toggle",
					0, TestIpcProtocol.getInt(inspectTile(doorX, doorY, doorZ), "doorState", 0));
			assertTrue("Siren ntmcursed$ctrlActive must become true",
					TestIpcProtocol.getBoolean(inspectTile(0, 4, -3), "sirenCtrlActive", false));

			// Assert Bot2 received replicated panel state from Bot1's click and renders without errors
			JsonObject bot2Panel = cmd(BOT2, "inspectClientControlPanel", coordsObj(0, 5, 0));
			double bot2SwPos = bot2Panel.getAsJsonArray("controls").get(0).getAsJsonObject().getAsJsonObject("vars").get("position").getAsDouble();
			assertEquals("Bot2 must observe replicated LargeSwitch position=100 from Bot1", 100.0, bot2SwPos, 0.01);

			captureScreenshot(BOT2, "test05_bot2_after");
			assertZeroClientErrors(BOT1);
			assertZeroClientErrors(BOT2);
			int bot2Exit = runner.stopParticipantGracefully(BOT2, HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS);
			assertEquals("Bot2 exited non-zero", 0, bot2Exit);
		} finally {
			try {
				runner.stopParticipantGracefully(BOT2, HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS);
			} catch (Throwable ignored) {
			}
		}
	}

	@Test
	public void test06_RecipesAndNeiIntegration() {
		JsonObject srvRecipes = cmd("server", "verifyRecipes");
		assertTrue("Server recipe verification failed", TestIpcProtocol.getBoolean(srvRecipes, "verified", false));
		assertTrue("Expected >= 20 DfcRecipes", TestIpcProtocol.getInt(srvRecipes, "dfcRecipeCount", 0) >= 20);

		JsonObject nei = cmd(BOT1, "checkNeiRecipeHandler");
		assertEquals("ntmDfcCrate", TestIpcProtocol.getString(nei, "overlayIdentifier", ""));
		assertTrue("Expected >= 20 NEI DfcCrate recipes", TestIpcProtocol.getInt(nei, "numRecipes", 0) >= 20);
		assertEquals(0, TestIpcProtocol.getInt(nei, "glError", -1));

		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test07_DfcControlTorchCommandsAndPostFxShaders() {
		resetArena();

		// DFC simulation + beam propagation
		JsonObject dfcArgs = new JsonObject();
		dfcArgs.addProperty("cx", 0);
		dfcArgs.addProperty("cy", 8);
		dfcArgs.addProperty("cz", 0);
		cmd("server", "placeDfcSetup", dfcArgs);
		waitServerTicks(30);

		JsonObject dfc = cmd("server", "inspectDfc", dfcArgs);
		assertTrue("DFC core should report hasCore=true", TestIpcProtocol.getBoolean(dfc, "hasCore", false));
		assertTrue("DFC ticks should advance > 0", TestIpcProtocol.getInt(dfc, "ticks", 0) > 0);
		assertTrue("TileCEmitter beam must be active", TestIpcProtocol.getBoolean(dfc, "cemBeamActive", false));
		assertTrue("TilePulser must hit core", TestIpcProtocol.getBoolean(dfc, "pulBeamHitCore", false));
		assertTrue("TileExchanger must hit core", TestIpcProtocol.getBoolean(dfc, "exBeamHitCore", false));
		assertTrue("DFC absorberCount >= 1", TestIpcProtocol.getInt(dfc, "absorberCount", 0) >= 1);
		assertTrue("DFC core must accumulate containedEnergy > 0", TestIpcProtocol.getDouble(dfc, "containedEnergy", 0) > 0.0);

		// ControlTorch event & redstone power propagation
		placeTorch(-4, 5, -4, false, "UP");
		waitServerTicks(3);
		assertFalse(TestIpcProtocol.getBoolean(inspectTile(-4, 5, -4), "torchOn", true));
		sendControlEvent(-4, 5, -4, "torch_set_state", varFloat("isOn", 1.0f));
		waitServerTicks(4);
		assertTrue(TestIpcProtocol.getBoolean(inspectTile(-4, 5, -4), "torchOn", false));
		JsonObject rsNeighbor = cmd("server", "inspectRedstone", coordsObj(-3, 5, -4));
		assertTrue("Lit ControlTorch must power adjacent block", TestIpcProtocol.getBoolean(rsNeighbor, "indirectPowered", false));

		// Position Bot1 overlooking DFC cluster so bloom + circular blur shaders visibly post-process the scene
		teleportPlayer(BOT1_USER, 0.5, 8.5, 7.5, 180.0, 10.0);
		waitServerTicks(4);
		waitClientTicks(BOT1, 4);
		setBotCamera(BOT1, BOT1_USER, 0.5, 10.0, 7.5, 0.5, 8.5, 0.5);

		// Check if /hbmleaf command is registered (execute if present, otherwise drive via FxSender.shake)
		JsonObject reg = cmd("server", "getRegistries");
		boolean serverHbmLeaf = TestIpcProtocol.getBoolean(reg, "serverHasHbmLeafCommand", false);
		JsonObject clientCmdCheck = cmd(BOT1, "executeClientCommand", cmdArg("command", "/hbmleaf eases"));
		boolean clientHbmLeaf = TestIpcProtocol.getBoolean(clientCmdCheck, "hasHbmLeafClientCommand", false);

		if (serverHbmLeaf) {
			cmd("server", "executeCommand", cmdArg("command", "/hbmleaf eases"));
			cmd("server", "executeCommand", cmdArg("command", "/hbmleaf shake type=smooth preset=RUPTURE duration=3.0 bloom=3.5 blur=6.0 range=250"));
		} else if (clientHbmLeaf) {
			cmd(BOT1, "executeClientCommand", cmdArg("command", "/hbmleaf shake type=smooth preset=RUPTURE duration=3.0 bloom=3.5 blur=6.0 range=250"));
		}

		// Explicitly send FxPacket shake with bloom + circular blur so PostFx shaders always run regardless of command port state
		JsonObject fxArgs = new JsonObject();
		fxArgs.addProperty("x", 0.5);
		fxArgs.addProperty("y", 9.0);
		fxArgs.addProperty("z", 0.5);
		fxArgs.addProperty("range", 256.0);
		cmd("server", "triggerShakeFx", fxArgs);

		waitServerTicks(2);
		waitClientTicks(BOT1, 4);
		waitClientFrames(BOT1, 4);

		JsonObject postFx = cmd(BOT1, "inspectPostFxAndShaders");
		assertFalse("PostFx shader compilation/link failed", TestIpcProtocol.getBoolean(postFx, "failed", true));
		assertTrue("bloomProgram GL id must be > 0", TestIpcProtocol.getInt(postFx, "bloomProgram", 0) > 0);
		assertTrue("blurProgram GL id must be > 0", TestIpcProtocol.getInt(postFx, "blurProgram", 0) > 0);
		assertTrue("Shakecam must be active after FxPacket", TestIpcProtocol.getBoolean(postFx, "shakeActive", false));
		assertEquals("PostFx render produced GL error", 0, TestIpcProtocol.getInt(postFx, "glError", -1));

		captureScreenshot(BOT1, "test07_postfx_bloom_blur");
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test99_IntegratedServerSingleplayerSmoke() throws Exception {
		// Stop the shared dedicated server + Bot1 first so only one server runs at a time
		assertZeroClientErrors(BOT1);
		assertEquals("Bot1 exited non-zero before SP test", 0,
				runner.stopParticipantGracefully(BOT1, HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS));
		assertEquals("Server exited non-zero before SP test", 0,
				runner.stopParticipantGracefully("server", HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS));

		ManagedProcess sp = runner.startIntegratedClient("TestSP");
		assertNotNull(sp);
		try {
			cmd("integrated", "launchIntegratedWorld", new JsonObject());
			cmd("integrated", "waitForIntegratedInWorld", new JsonObject(), 90_000L);
			waitClientTicks("integrated", 10);
			waitClientFrames("integrated", 6);

			JsonObject srvPing = cmd("integrated", "server:ping");
			assertTrue("Integrated server ping failed", TestIpcProtocol.getBoolean(srvPing, "ok", false));

			JsonObject torchArgs = new JsonObject();
			torchArgs.addProperty("x", 0);
			torchArgs.addProperty("y", 5);
			torchArgs.addProperty("z", -2);
			torchArgs.addProperty("on", true);
			torchArgs.addProperty("facing", "UP");
			cmd("integrated", "server:placeControlTorch", torchArgs);

			JsonObject panelArgs = new JsonObject();
			panelArgs.addProperty("x", 0);
			panelArgs.addProperty("y", 5);
			panelArgs.addProperty("z", 0);
			JsonArray ctrls = new JsonArray();
			ctrls.add(controlSpec("leafia_sbbutton", -5.0, -5.0));
			panelArgs.add("controls", ctrls);
			cmd("integrated", "server:placeControlPanel", panelArgs);

			JsonObject tpArgs = new JsonObject();
			tpArgs.addProperty("username", "TestSP");
			tpArgs.addProperty("x", 0.5);
			tpArgs.addProperty("y", 5.5);
			tpArgs.addProperty("z", 3.5);
			tpArgs.addProperty("yaw", 180.0);
			tpArgs.addProperty("pitch", 20.0);
			cmd("integrated", "server:teleportPlayer", tpArgs);
			cmd("integrated", "server:waitTicks", ticksObj(8));
			waitClientTicks("integrated", 8);

			setBotCamera("integrated", "TestSP", 0.5, 7.1, 3.5, 0.5, 5.2, -0.5);
			waitClientFrames("integrated", 10);
			captureScreenshot("integrated", "test08_integrated_sp");

			assertZeroClientErrors("integrated");
			int exit = runner.stopParticipantGracefully("integrated", HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS);
			assertEquals("Integrated client exited non-zero", 0, exit);
		} finally {
			if (sp.process.isAlive()) {
				sp.process.destroyForcibly();
			}
		}
	}

	@Test
	public void test09_Wave1SystemsPotionsMachinesRbmkNetworksBuilding() {
		JsonObject wave1Reg = cmd("server", "verifyWave1Registries");
		assertEquals("Expected all 3 Wave1 potions", 3, TestIpcProtocol.getInt(wave1Reg, "potionCount", 0));
		assertTrue("Expected >= 38 Wave1 blocks", TestIpcProtocol.getInt(wave1Reg, "blockCount", 0) >= 38);
		assertTrue("Expected >= 29 Wave1 base items", TestIpcProtocol.getInt(wave1Reg, "itemCount", 0) >= 29);

		JsonObject c1Assets = cmd(BOT1, "checkClientAssets");
		assertTrue("Expected Wave1+ sprites in block atlas > 50, got " + c1Assets,
				TestIpcProtocol.getInt(c1Assets, "ntmcursedBlockSprites", 0) > 50);
		assertTrue("Expected Wave1+ sprites in item atlas > 50, got " + c1Assets,
				TestIpcProtocol.getInt(c1Assets, "ntmcursedItemSprites", 0) > 50);
		assertEquals(0, TestIpcProtocol.getInt(c1Assets, "glError", -1));

		// Place full Wave 1 showcase in world using TestBot1 as placer
		JsonObject placeArgs = new JsonObject();
		placeArgs.addProperty("username", BOT1_USER);
		JsonObject showcase = cmd("server", "placeWave1Showcase", placeArgs);
		assertTrue("Expected >= 20 verified Wave1 TileEntities",
				TestIpcProtocol.getInt(showcase, "verifiedTeCount", 0) >= 20);
		JsonObject coords = showcase.getAsJsonObject("coords");

		waitServerTicks(10);
		setBotCamera(BOT1, BOT1_USER, 0.5, 9.5, 9.0, 0.5, 5.0, -6.0);
		waitClientTicks(BOT1, 8);
		waitClientFrames(BOT1, 8);
		captureScreenshot(BOT1, "test09_wave1_showcase");

		// Close-up view of front row ducts/RBMK/Slop/building/sign/catwalk
		setBotCamera(BOT1, BOT1_USER, 2.5, 6.2, 5.2, 1.5, 4.5, -1.5);
		waitClientTicks(BOT1, 6);
		waitClientFrames(BOT1, 6);
		captureScreenshot(BOT1, "test09_wave1_frontrow");

		// Open and cleanly close Wave 1 machine & crate label GUIs
		giveItem(BOT1_USER, "minecraft:stone", 1, 0, 1);
		selectHotbarSlot(BOT1, 1);
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "regex_filter",
				"com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container.RegexFilterGUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "sol_blaster",
				"com.ntmcursed.contents.machines.processing.solblaster.container.SolBlasterGUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "hp_boiler",
				"com.ntmcursed.contents.machines.heat.hpboiler.container.HPBoilerGUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "broof",
				"com.ntmcursed.contents.building.storage.broof.container.BroofGUI");

		// Test screwdriver right-click on tungsten crate for CrateLabelGUI
		giveItem(BOT1_USER, "hbm:screwdriver", 1, 0, 0);
		selectHotbarSlot(BOT1, 0);
		waitClientTicks(BOT1, 2);
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "crate_tungsten",
				"com.ntmcursed.contents.nonmachines.storage.items.CrateLabelGUI");

		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test10_Wave1RodsAndNeiHandlers() {
		JsonObject wave1Reg = cmd("server", "verifyWave1Registries");
		assertTrue("Expected >= 59 registered LeafiaRods, got " + wave1Reg,
				TestIpcProtocol.getInt(wave1Reg, "rodCount", 0) >= 59);
		assertTrue("Expected SolBlaster recipes >= 9, got " + wave1Reg,
				TestIpcProtocol.getInt(wave1Reg, "solBlasterRecipeCount", 0) >= 9);
		assertTrue("Expected SolBlaster fallback recipes >= 5, got " + wave1Reg,
				TestIpcProtocol.getInt(wave1Reg, "solBlasterFallbackCount", 0) >= 5);

		for (String handler : new String[] { "solblaster", "rodCrafting", "rodDecay" }) {
			JsonObject args = new JsonObject();
			args.addProperty("handler", handler);
			JsonObject res = cmd(BOT1, "checkNeiRecipeHandler", args);
			assertTrue("NEI handler " + handler + " returned no recipes: " + res,
					TestIpcProtocol.getInt(res, "numRecipes", 0) > 0);
			assertEquals("GL error in NEI handler " + handler, 0, TestIpcProtocol.getInt(res, "glError", -1));
		}

		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test11_Wave2ZirnoxPwrAndLftr() {
		JsonObject wave2Reg = cmd("server", "verifyWave2Registries");
		assertTrue("Expected >= 44 Wave2 blocks, got " + wave2Reg,
				TestIpcProtocol.getInt(wave2Reg, "blockCount", 0) >= 44);
		assertEquals("Expected 3 Wave2 debris items", 3, TestIpcProtocol.getInt(wave2Reg, "itemCount", 0));
		assertEquals("Expected 4 Wave2 entity classes", 4, TestIpcProtocol.getInt(wave2Reg, "entityCount", 0));

		JsonObject c1Assets = cmd(BOT1, "checkClientAssets");
		assertEquals("checkClientAssets reported GL error after Wave2", 0, TestIpcProtocol.getInt(c1Assets, "glError", -1));

		JsonObject showcase = cmd("server", "placeWave2Showcase");
		assertTrue("Expected >= 14 verified Wave2 TEs, got " + showcase,
				TestIpcProtocol.getInt(showcase, "verifiedTeCount", 0) >= 14);
		JsonObject coords = showcase.getAsJsonObject("coords");

		waitServerTicks(8);
		waitClientTicks(BOT1, 8);

		teleportPlayer(BOT1_USER, 0.0, 7.0, 2.0, 180.0, 18.0);
		setBotCamera(BOT1, BOT1_USER, 0.0, 8.2, 2.5, 0.0, 5.2, -10.0);
		waitClientFrames(BOT1, 10);
		captureScreenshot(BOT1, "test11_wave2_reactors");

		// Open & close Wave 2 GUIs with empty hand (slot 2 is empty)
		selectHotbarSlot(BOT1, 2);
		waitClientTicks(BOT1, 2);

		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "heater_rt",
				"com.ntmcursed.contents.machines.heat.rtheater.container.HeaterRTGUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "lwr_terminal",
				"com.ntmcursed.contents.machines.reactors.pwr.container.PWRTerminalUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, coords, "salt_separator",
				"com.ntmcursed.contents.machines.reactors.lftr.processing.separator.container.SaltSeparatorGUI");

		// Verify Salt Separator NEI handler renders cleanly without GL error
		JsonObject neiArgs = new JsonObject();
		neiArgs.addProperty("handler", "saltSeparator");
		JsonObject neiRes = cmd(BOT1, "checkNeiRecipeHandler", neiArgs);
		assertTrue("SaltSeparator NEI handler returned no recipes: " + neiRes,
				TestIpcProtocol.getInt(neiRes, "numRecipes", 0) > 0);
		assertEquals("GL error in SaltSeparator NEI handler", 0, TestIpcProtocol.getInt(neiRes, "glError", -1));

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test12_Wave2BombsEffectsAndRecipes() {
		JsonObject wave2Reg = cmd("server", "verifyWave2Registries");
		assertTrue("AddonAnvilRecipes heater_rt missing", TestIpcProtocol.getBoolean(wave2Reg, "heaterRtAnvil", false));
		assertTrue("ass.pwrfuel override missing", TestIpcProtocol.getBoolean(wave2Reg, "pwrFuelReplaced", false));

		cmd("server", "spawnWave2Entities");
		waitServerTicks(4);
		waitClientTicks(BOT1, 4);

		teleportPlayer(BOT1_USER, 0.0, 6.0, 3.5, 180.0, 12.0);
		setBotCamera(BOT1, BOT1_USER, 0.0, 7.0, 3.8, 0.0, 4.5, -2.0);
		waitClientFrames(BOT1, 10);
		captureScreenshot(BOT1, "test12_wave2_bombs");

		cmd("server", "cleanupWave2Entities");
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	private static JsonObject wave3ShowcaseCoords;

	@Test
	public void test13_Wave3MixingVatHeatexApr() {
		JsonObject wave3Reg = cmd("server", "verifyWave3Registries");
		assertTrue("Expected >= 63 registered Wave3 blocks, got " + wave3Reg,
				TestIpcProtocol.getInt(wave3Reg, "blockCount", 0) >= 63);
		assertEquals("Expected 11 Wave3 elevator items", 11, TestIpcProtocol.getInt(wave3Reg, "itemCount", 0));
		assertEquals("Expected 2 Wave3 elevator entities", 2, TestIpcProtocol.getInt(wave3Reg, "entityCount", 0));
		assertTrue("Expected >= 6 MTCoreTE steam types, got " + wave3Reg,
				TestIpcProtocol.getInt(wave3Reg, "steamTypeCount", 0) >= 6);

		JsonObject c1Assets = cmd(BOT1, "checkClientAssets");
		assertEquals("checkClientAssets reported GL error after Wave3", 0, TestIpcProtocol.getInt(c1Assets, "glError", -1));

		JsonObject showcase = cmd("server", "placeWave3Showcase");
		assertTrue("Expected >= 19 verified Wave3 TEs, got " + showcase,
				TestIpcProtocol.getInt(showcase, "verifiedTeCount", 0) >= 19);
		wave3ShowcaseCoords = showcase.getAsJsonObject("coords");

		waitServerTicks(8);
		waitClientTicks(BOT1, 8);

		teleportPlayer(BOT1_USER, 0.0, 8.0, -5.0, 180.0, 15.0);
		setBotCamera(BOT1, BOT1_USER, 0.0, 9.0, -5.0, 0.0, 5.0, -15.0);
		waitClientFrames(BOT1, 10);
		captureScreenshot(BOT1, "test13_wave3_machines_apr");

		// Open & close MixingVat, CoolantHeatex, APR MB Builder GUIs with empty hand (slot 2)
		selectHotbarSlot(BOT1, 2);
		waitClientTicks(BOT1, 2);

		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "mixingvat",
				"com.ntmcursed.contents.machines.processing.mixingvat.container.MixingVatNclrGUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "coolant_heatex",
				"com.ntmcursed.contents.machines.misc.heatex.container.CoolantHeatexGUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "apr_core",
				"com.ntmcursed.contents.machines.reactors.apr.blocks.core.container.APRMBUI");

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test14_Wave3AmsTurbinesAndElevators() {
		assertNotNull("Expected Wave3 showcase coords from test13", wave3ShowcaseCoords);

		waitServerTicks(4);
		waitClientTicks(BOT1, 4);

		teleportPlayer(BOT1_USER, 0.0, 8.0, 10.0, 180.0, 14.0);
		setBotCamera(BOT1, BOT1_USER, 0.0, 9.5, 10.5, 0.0, 6.0, -2.0);
		waitClientFrames(BOT1, 10);
		captureScreenshot(BOT1, "test14_wave3_ams_turbines_elevators");

		// Empty-hand GUIs for AMS Base, Emitter, Stabilizer
		selectHotbarSlot(BOT1, 2);
		waitClientTicks(BOT1, 2);
		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "ams_base",
				"com.ntmcursed.contents.machines.powercores.ams.base.container.AMSBaseUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "ams_emitter",
				"com.ntmcursed.contents.machines.powercores.ams.emitter.container.AMSEmitterUI");
		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "ams_limiter",
				"com.ntmcursed.contents.machines.powercores.ams.stabilizer.container.AMSStabilizerUI");

		// Screwdriver GUI for EvFloor
		giveItem(BOT1_USER, "hbm:item.screwdriver", 1, 0, 3);
		selectHotbarSlot(BOT1, 3);
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);
		verifyOpenAndCloseGui(BOT1, BOT1_USER, wave3ShowcaseCoords, "elevator_s6floor",
				"com.ntmcursed.contents.machines.elevators.floors.EvFloorGUI");
		selectHotbarSlot(BOT1, 2);

		// Verify Soldering NEI recipes render without GL error
		JsonObject neiArgs = new JsonObject();
		neiArgs.addProperty("handler", "soldering");
		JsonObject neiRes = cmd(BOT1, "checkNeiRecipeHandler", neiArgs);
		assertTrue("Soldering NEI handler returned too few recipes: " + neiRes,
				TestIpcProtocol.getInt(neiRes, "numRecipes", 0) >= 2);
		assertEquals("GL error in Soldering NEI handler", 0, TestIpcProtocol.getInt(neiRes, "glError", -1));

		cmd("server", "cleanupWave3Entities");
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test15_Wave4CombatGearAndWorldgen() {
		resetArena();
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		JsonObject reg = cmd("server", "verifyWave4Registries");
		assertTrue("Expected >= 16 Wave 4 items", TestIpcProtocol.getInt(reg, "itemCount", 0) >= 16);
		assertTrue("Expected >= 10 Wave 4 blocks", TestIpcProtocol.getInt(reg, "blockCount", 0) >= 10);
		assertTrue("Expected >= 25 Wave 4 achievements", TestIpcProtocol.getInt(reg, "achievementCount", 0) >= 25);

		JsonObject assets = cmd(BOT1, "checkClientAssets");
		assertEquals("GL error after Wave 4 client init", 0, TestIpcProtocol.getInt(assets, "glError", -1));
		assertTrue("Expected ntmcursed block sprites > 0",
				TestIpcProtocol.getInt(assets, "ntmcursedBlockSprites", 0) > 0);
		assertTrue("Expected ntmcursed item sprites > 0",
				TestIpcProtocol.getInt(assets, "ntmcursedItemSprites", 0) > 0);

		JsonObject placed = cmd("server", "placeWave4Showcase");
		assertTrue("Expected >= 5 Wave 4 showcase TEs",
				TestIpcProtocol.getInt(placed, "verifiedTeCount", 0) >= 5);
		assertTrue("Expected SellacityRoadChunk > 0 road cells",
				TestIpcProtocol.getInt(placed, "roadCells", 0) > 0);
		waitServerTicks(3);
		waitClientTicks(BOT1, 4);

		setBotCamera(BOT1, BOT1_USER, 0.5D, 8.2D, 3.5D, 0.5D, 5.0D, -5.0D);
		waitClientFrames(BOT1, 3);
		captureScreenshot(BOT1, "test15_wave4_combat_gear_world");

		// Open & close item-triggered Wave 4 GUIs (CustomNukeMissileUI + AdvisorUI) via real client use
		giveItem(BOT1_USER, "ntmcursed:missile_customnuke", 1, 0, 4);
		selectHotbarSlot(BOT1, 4);
		waitServerTicks(2);
		waitClientTicks(BOT1, 3);
		cmd(BOT1, "useHeldItem");
		waitServerTicks(3);
		waitClientTicks(BOT1, 4);
		JsonObject nukeGuiPing = cmd(BOT1, "ping");
		assertEquals("Expected CustomNukeMissileUI",
				"com.ntmcursed.contents.bomb.missile.customnuke.container.CustomNukeMissileUI",
				TestIpcProtocol.getString(nukeGuiPing, "screen", "none"));
		cmd(BOT1, "guiClose");
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		giveItem(BOT1_USER, "ntmcursed:advisor", 1, 0, 5);
		selectHotbarSlot(BOT1, 5);
		waitServerTicks(2);
		waitClientTicks(BOT1, 3);
		cmd(BOT1, "useHeldItem");
		waitServerTicks(3);
		waitClientTicks(BOT1, 4);
		JsonObject advisorGuiPing = cmd(BOT1, "ping");
		assertEquals("Expected AdvisorUI",
				"com.ntmcursed.contents.gear.advisor.container.AdvisorUI",
				TestIpcProtocol.getString(advisorGuiPing, "screen", "none"));
		cmd(BOT1, "guiClose");
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);
		selectHotbarSlot(BOT1, 0);

		cmd("server", "cleanupWave4Entities");
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test16_Wave4CanneryRecipesAndFullAudit() {
		JsonObject w4Client = cmd(BOT1, "checkWave4ClientState");
		assertTrue("WIAJ test jar missing", w4Client.get("hasTestJar").getAsBoolean());
		assertTrue("WIAJ PWR jar missing", w4Client.get("hasPwrJar").getAsBoolean());
		assertTrue("WIAJ LFTR jar missing", w4Client.get("hasLftrJar").getAsBoolean());
		assertTrue("Acidic rain client predicate missing", w4Client.get("hasAcidRainPred").getAsBoolean());
		assertTrue("Rain digamma client predicate missing", w4Client.get("hasRainDigammaPred").getAsBoolean());
		assertTrue("Digamma music client predicate missing", w4Client.get("hasDigammaPred").getAsBoolean());
		assertEquals("GL error in Wave 4 client state check", 0, TestIpcProtocol.getInt(w4Client, "glError", -1));

		JsonObject cmdOut = cmd("server", "runWave4Commands");
		assertTrue("/hbmleaf torex command returned <= 0", TestIpcProtocol.getInt(cmdOut, "torexResult", 0) >= 1);
		setBotCamera(BOT1, BOT1_USER, -4.5D, 9.0D, 16.0D, 8.0D, 8.0D, -5.0D);
		waitServerTicks(6);
		waitClientTicks(BOT1, 6);
		waitClientFrames(BOT1, 3);

		captureScreenshot(BOT1, "test16_wave4_cannery_debug");

		cmd("server", "cleanupWave4Entities");
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test17_Wave5MixinsRecipesAndLocalizationAudit() {
		JsonObject srvArgs = new JsonObject();
		srvArgs.addProperty("username", BOT1_USER);
		JsonObject srvAudit = cmd("server", "verifyWave5MixinsAndRecipes", srvArgs);
		assertTrue("Wave 5 server audit failed", TestIpcProtocol.getBoolean(srvAudit, "verified", false));
		assertTrue("Expected >= 28 verified machine recipes",
				TestIpcProtocol.getInt(srvAudit, "verifiedAssemblerCount", 0) >= 28);
		assertTrue("Expected >= 11 special crafting checks",
				TestIpcProtocol.getInt(srvAudit, "verifiedCraftingCount", 0) >= 11);
		assertTrue("DiFurnaceRTG mixin check failed", TestIpcProtocol.getBoolean(srvAudit, "diFurnaceOk", false));
		assertTrue("CrateLabel mixin check failed", TestIpcProtocol.getBoolean(srvAudit, "crateOk", false));
		assertTrue("IControllable mixin check failed", TestIpcProtocol.getBoolean(srvAudit, "controllablesOk", false));
		assertTrue("ItemDesingator mixin check failed", TestIpcProtocol.getBoolean(srvAudit, "designatorOk", false));
		assertTrue("ChunkRadiation / RadGlasses check failed", TestIpcProtocol.getBoolean(srvAudit, "radGlassesOk", false));

		JsonObject clientAudit = cmd(BOT1, "auditWave5LangSoundsTooltips");
		assertTrue("Expected >= 900 en_US.lang entries", TestIpcProtocol.getInt(clientAudit, "enUsEntries", 0) >= 900);
		assertEquals(5, clientAudit.getAsJsonObject("extraLangEntries").entrySet().size());
		assertTrue("Expected >= 120 sound events", TestIpcProtocol.getInt(clientAudit, "soundEvents", 0) >= 120);
		assertTrue("Expected >= 150 sound files", TestIpcProtocol.getInt(clientAudit, "soundFiles", 0) >= 150);
		assertEquals(14, TestIpcProtocol.getInt(clientAudit, "auditedTooltips", 0));

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test18_DeepFunctionalReactorsMachinesAndGuis() throws Exception {
		// Ensure Wave5ClientChecks handlers (wave5_check_client_tile, etc.) are registered on client-1
		cmd(BOT1, "verifyPostFxShaders", cmdArg("mode", "status"));

		JsonObject setupArgs = new JsonObject();
		setupArgs.addProperty("username", BOT1_USER);
		JsonObject setup = cmd("server", "setupLivePwrAndMachines", setupArgs);
		JsonObject pwr = setup.getAsJsonObject("pwr");
		assertTrue("Live PWR missing", TestIpcProtocol.getBoolean(pwr, "present", false));
		assertEquals(2, TestIpcProtocol.getInt(pwr, "fuelCount", 0));
		assertEquals(1, TestIpcProtocol.getInt(pwr, "controlCount", 0));
		assertTrue("Live PWR fuelAHeat <= 400C", TestIpcProtocol.getDouble(pwr, "fuelAHeat", 0.0) > 400.0);
		assertTrue("Live PWR hotCoolantFill <= 0", TestIpcProtocol.getInt(pwr, "hotCoolantFill", 0) > 0);
		assertTrue("Live PWR steamFill <= 0", TestIpcProtocol.getInt(pwr, "steamFill", 0) > 0);

		// Teleport Bot1 into the Wave 5 showcase zone and let chunks + TileEntities stream to client-1
		cmd("server", "executeCommand", cmdArg("command", "/time set 6000"));
		setBotCamera(BOT1, BOT1_USER, 646.0D, 8.5D, 114.0D, 656.0D, 6.5D, 104.0D);
		waitServerTicks(12);
		waitClientTicks(BOT1, 12);
		waitClientFrames(BOT1, 6);
		JsonObject showcaseShot = captureScreenshot(BOT1, "wave5_live_pwr_showcase");
		assertTrue("Wave 5 live PWR showcase variance too low",
				TestIpcProtocol.getDouble(showcaseShot, "luminanceVariance", 0.0) > 10.0);

		JsonObject coords = setup.getAsJsonObject("coords");

		// Open & verify all 11 real server+client GUIs across subsystems, with screenshots verified by ScreenshotVerifier
		String[][] guis = new String[][] {
				{"pwr", "PWRTerminalUI"},
				{"zirnox", "ZirnoxGUI"},
				{"salt_separator", "SaltSeparatorGUI"},
				{"mixing_vat", "MixingVatNclrGUI"},
				{"coolant_heatex", "CoolantHeatexGUI"},
				{"apr", "APRMainUI"},
				{"ams", "AMSBaseUI"},
				{"advisor", "AdvisorUI"},
				{"missile", "CustomNukeMissileUI"},
				{"crate_label", "CrateLabelGUI"},
				{"difurnace_rtg", "GUIMachineDiFurnaceRTG"}
		};
		for (String[] g : guis) {
			String key = g[0];
			String expectedSimple = g[1];
			if ("advisor".equals(key)) {
				selectHotbarSlot(BOT1, 5);
				waitServerTicks(2);
				waitClientTicks(BOT1, 4);
				waitForClientHeldItem(BOT1, 5, "advisor");
			} else if ("missile".equals(key)) {
				selectHotbarSlot(BOT1, 4);
				waitServerTicks(2);
				waitClientTicks(BOT1, 4);
				waitForClientHeldItem(BOT1, 4, "missile_customnuke");
			} else {
				selectHotbarSlot(BOT1, 1);
				JsonObject mCoord = coords.has(key) ? coords.getAsJsonObject(key)
						: ("pwr".equals(key) ? coords.getAsJsonObject("pwr_terminal") : null);
				assertNotNull("Missing coordinates for Wave 5 machine '" + key + "'", mCoord);
				int mx = mCoord.get("x").getAsInt();
				int my = mCoord.get("y").getAsInt();
				int mz = mCoord.get("z").getAsInt();
				double standY = "coolant_heatex".equals(key) ? (my + 3.0D) : (my + 1.5D);
				teleportPlayer(BOT1_USER, mx + 0.5D, standY, mz + 2.5D, 180.0D, 15.0D);
				waitServerTicks(4);
				waitClientTicks(BOT1, 5);
				syncMachineToPlayer(key, BOT1_USER);
				waitServerTicks(3);
				waitClientTicks(BOT1, 4);
				waitForClientTileReady(BOT1, key, mx, my, mz);
			}

			JsonObject openArgs = new JsonObject();
			openArgs.addProperty("key", key);
			openArgs.addProperty("username", BOT1_USER);
			JsonObject opened = cmd("server", "openMachineGuiForPlayer", openArgs);
			assertTrue("Failed to open GUI for " + key, TestIpcProtocol.getBoolean(opened, "opened", false));
			waitServerTicks(3);
			waitClientTicks(BOT1, 4);
			waitClientFrames(BOT1, 3);

			JsonObject checkArgs = new JsonObject();
			checkArgs.addProperty("expectedClass", expectedSimple);
			checkArgs.addProperty("drawFrame", true);
			checkArgs.addProperty("screenshotName", "wave5_gui_" + key);
			checkArgs.addProperty("close", true);
			JsonObject guiRes = cmd(BOT1, "verifyMachineGuiScreen", checkArgs);
			assertTrue("GUI did not close cleanly: " + key, TestIpcProtocol.getBoolean(guiRes, "closed", false));
			assertEquals(0, TestIpcProtocol.getInt(guiRes, "glError", -1));
			String shotPath = TestIpcProtocol.getString(guiRes, "screenshotFile", "");
			assertTrue("Expected verified GUI screenshot for " + key + ", got '" + shotPath + "'",
					!shotPath.isEmpty() && new File(shotPath).isFile() && new File(shotPath).length() > 0L);
			waitServerTicks(2);
			waitClientTicks(BOT1, 2);
		}
		selectHotbarSlot(BOT1, 1);

		// Position Bot1 overlooking daytime zone + sky and verify Nuclear, Digamma, and Tom PostFx pipelines
		cmd("server", "executeCommand", cmdArg("command", "/time set 6000"));
		setBotCamera(BOT1, BOT1_USER, 646.0D, 8.5D, 114.0D, 656.0D, 6.5D, 104.0D);
		waitClientFrames(BOT1, 4);
		JsonObject postFxRes = cmd(BOT1, "verifyPostFxShaders", cmdArg("mode", "all"));
		assertTrue("PostFx digamma did not modify pixels", TestIpcProtocol.getInt(postFxRes, "digammaChangedPixels", 0) > 0);
		assertTrue("PostFx desat did not modify pixels", TestIpcProtocol.getInt(postFxRes, "desatChangedPixels", 0) > 0);
		assertEquals(0, TestIpcProtocol.getInt(postFxRes, "glError", -1));
		File shotsDir = new File(runner.getRunDir(), "screenshots");
		for (String postShot : new String[] {
				"wave5_postfx_baseline.png",
				"wave5_postfx_nuclear.png",
				"wave5_postfx_digamma.png",
				"wave5_postfx_desat.png"
		}) {
			File f = new File(shotsDir, postShot);
			assertTrue("Missing PostFx verified screenshot: " + f.getAbsolutePath(), f.isFile() && f.length() > 0L);
		}

		// Exercise 2-floor Elevator call & movement
		JsonObject elevBefore = setup.getAsJsonObject("elevator");
		double startY = TestIpcProtocol.getDouble(elevBefore, "posY", 0.0);
		JsonObject callArgs = new JsonObject();
		callArgs.addProperty("action", "callElevator");
		callArgs.addProperty("floor", 2);
		callArgs.addProperty("username", BOT1_USER);
		cmd("server", "triggerWave5ZoneAction", callArgs);
		// EvChipS6 closes outer/inner doors (~40t) + moveCooldown (10t) + accelerates upward (~15t)
		double endY = startY;
		JsonObject stateAfterElev = null;
		for (int step = 0; step < 14; step++) {
			waitServerTicks(10);
			stateAfterElev = cmd("server", "inspectLiveWave5State");
			endY = TestIpcProtocol.getDouble(stateAfterElev.getAsJsonObject("elevator"), "posY", 0.0);
			if (endY > startY + 0.5) {
				break;
			}
		}
		assertTrue("Elevator did not ascend toward floor 2 (startY=" + startY + ", endY=" + endY + ", state="
				+ (stateAfterElev != null ? stateAfterElev.getAsJsonObject("elevator") : "null") + ")",
				endY > startY + 0.5);

		// Two-client replication across live PWR control panel + torch + showcase
		JsonObject panelCoord = coords.getAsJsonObject("pwr_panel");
		JsonObject torchCoord = coords.getAsJsonObject("pwr_torch");
		int px = panelCoord.get("x").getAsInt();
		int py = panelCoord.get("y").getAsInt();
		int pz = panelCoord.get("z").getAsInt();
		int tx = torchCoord.get("x").getAsInt();
		int ty = torchCoord.get("y").getAsInt();
		int tz = torchCoord.get("z").getAsInt();

		runner.startDedicatedClient(2, BOT2_USER);
		try {
			waitClientTicks(BOT2, 10);
			waitClientFrames(BOT2, 5);
			setBotCamera(BOT2, BOT2_USER, px + 2.5D, py + 2.1D, pz + 4.5D, px, py + 0.2D, pz - 2.0D);
			waitServerTicks(6);
			waitClientTicks(BOT2, 8);
			waitClientFrames(BOT2, 6);

			selectHotbarSlot(BOT1, 1);
			teleportPlayer(BOT1_USER, px + 0.25D, py + 1.0D, pz + 1.4D, 180.0D, 45.0D);
			waitServerTicks(2);
			waitClientTicks(BOT1, 4);
			JsonObject aim = aimAtControl(BOT1, px, py, pz, 0, px + 0.25D, py + 1.8D, pz + 1.4D);
			assertEquals(0, TestIpcProtocol.getInt(aim, "selectedControlIndex", -1));
			cmd(BOT1, "rightClickTarget", coordsObj(px, py, pz));

			waitServerTicks(10);
			waitClientTicks(BOT1, 8);
			waitClientTicks(BOT2, 8);
			waitClientFrames(BOT2, 6);

			assertTrue("Wave 5 ControlTorch did not light on server",
					TestIpcProtocol.getBoolean(inspectTile(tx, ty, tz), "torchOn", false));
			JsonObject bot2Panel = cmd(BOT2, "inspectClientControlPanel", coordsObj(px, py, pz));
			double bot2Pos = bot2Panel.getAsJsonArray("controls").get(0).getAsJsonObject()
					.getAsJsonObject("vars").get("position").getAsDouble();
			assertEquals("Bot2 must observe replicated Wave5 switch position=100", 100.0, bot2Pos, 0.01);

			assertZeroClientErrors(BOT1);
			assertZeroClientErrors(BOT2);
			assertEquals(0, runner.stopParticipantGracefully(BOT2, HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS));
		} finally {
			try {
				runner.stopParticipantGracefully(BOT2, HeadlessProcessRunner.SHUTDOWN_TIMEOUT_MS);
			} catch (Throwable ignored) {
			}
		}

		cmd("server", "triggerWave5ZoneAction", cmdArg("action", "cleanup"));
		waitServerTicks(2);
		waitClientTicks(BOT1, 2);

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	@Test
	public void test19_Wave6FinalParityAndCleanLogs() throws Exception {
		// Ensure Wave5ClientChecks handlers (wave6_get_client_parity, wave6_send_ev_radio_save) are registered on client-1
		cmd(BOT1, "verifyPostFxShaders", cmdArg("mode", "status"));

		// 1. Client parity: verify LCERenderSpinnyLight (TESR binding when TileEntitySpinnyLight exists, plus 16 GL cone lists) and ImpactSeismic.seismic
		JsonObject clientParity = cmd(BOT1, "wave6_get_client_parity");
		assertEquals("GL error in wave6_get_client_parity", 0, TestIpcProtocol.getInt(clientParity, "glError", -1));
		if (TestIpcProtocol.getBoolean(clientParity, "spinnyLightTePresent", false)) {
			assertTrue("Expected LCERenderSpinnyLight bound for TileEntitySpinnyLight, got: " + clientParity,
					TestIpcProtocol.getBoolean(clientParity, "spinnyLightIsLce", false));
			assertEquals("com.ntmcursed.render.LCERenderSpinnyLight",
					TestIpcProtocol.getString(clientParity, "spinnyLightRenderer", ""));
		}
		assertEquals("Expected 16 compiled LCERenderSpinnyLight cone meshes",
				16, TestIpcProtocol.getInt(clientParity, "spinnyLightConeMeshCount", 0));
		assertTrue("LCERenderSpinnyLight cone display lists invalid: " + clientParity,
				TestIpcProtocol.getBoolean(clientParity, "spinnyLightConeMeshesValid", false));

		// 2. Server PWRMeshedWreck.rmCache per-tick cleanup check
		JsonObject rmSeeded = cmd("server", "triggerWave5ZoneAction", cmdArg("action", "wave6_rmcache_seed"));
		assertTrue("Failed to seed PWRMeshedWreck.rmCache: " + rmSeeded,
				TestIpcProtocol.getInt(rmSeeded, "sizeAfterPut", 0) >= 1);
		waitServerTicks(2);
		JsonObject rmCleared = cmd("server", "triggerWave5ZoneAction", cmdArg("action", "wave6_rmcache_check"));
		assertTrue("PWRMeshedWreck.rmCache was not cleared after 2 server ticks: " + rmCleared,
				TestIpcProtocol.getBoolean(rmCleared, "empty", false));
		assertEquals(0, TestIpcProtocol.getInt(rmCleared, "size", -1));

		// 3. TomSaveData seismic server -> client ImpactSeismic.seismic sync round-trip
		try {
			cmd("server", "triggerWave5ZoneAction", wave6SeismicArgs(42.0D));
			waitServerTicks(3);
			waitClientTicks(BOT1, 3);
			JsonObject highSeismic = cmd(BOT1, "wave6_get_client_parity");
			double syncedHigh = TestIpcProtocol.getDouble(highSeismic, "impactSeismic", 0.0D);
			assertTrue("Expected client ImpactSeismic.seismic > 1.0 after server set 42.0, got " + syncedHigh,
					syncedHigh > 1.0D);

			cmd("server", "triggerWave5ZoneAction", wave6SeismicArgs(0.0D));
			waitServerTicks(3);
			waitClientTicks(BOT1, 3);
			JsonObject zeroSeismic = cmd(BOT1, "wave6_get_client_parity");
			double syncedZero = TestIpcProtocol.getDouble(zeroSeismic, "impactSeismic", -1.0D);
			assertEquals("Expected client ImpactSeismic.seismic == 0.0 after server reset", 0.0D, syncedZero, 1.0e-5D);
		} finally {
			cmd("server", "triggerWave5ZoneAction", wave6SeismicArgs(0.0D));
		}

		// 4. CommandLeaf subcommands (eases, visualizer, shake ?) run cleanly without exceptions
		JsonObject leafCmdArgs = cmdArg("action", "wave6_run_commandleaf");
		leafCmdArgs.addProperty("username", BOT1_USER);
		JsonObject leafCmdRes = cmd("server", "triggerWave5ZoneAction", leafCmdArgs);
		assertTrue("CommandLeaf subcommand verification failed: " + leafCmdRes,
				TestIpcProtocol.getBoolean(leafCmdRes, "ok", false));
		assertTrue("Expected >= 2 CommandLeaf subcommands executed",
				TestIpcProtocol.getInt(leafCmdRes, "subcommandsExecuted", 0) >= 2);

		// 5. EvRadioItem NBT persistence via real EvRadioServerPacket.save client -> server round-trip
		JsonObject giveRadioArgs = cmdArg("action", "wave6_give_ev_radio");
		giveRadioArgs.addProperty("username", BOT1_USER);
		giveRadioArgs.addProperty("slot", 3);
		cmd("server", "triggerWave5ZoneAction", giveRadioArgs);
		selectHotbarSlot(BOT1, 3);
		waitServerTicks(2);
		waitClientTicks(BOT1, 3);
		waitForClientHeldItem(BOT1, 3, "ev_radio");

		JsonObject radioSaveArgs = new JsonObject();
		radioSaveArgs.addProperty("up", 0);
		radioSaveArgs.addProperty("down", 1);
		radioSaveArgs.addProperty("idle", 0);
		JsonObject radioSent = cmd(BOT1, "wave6_send_ev_radio_save", radioSaveArgs);
		assertTrue("Failed to send EvRadioServerPacket.save from client-1",
				TestIpcProtocol.getBoolean(radioSent, "sent", false));
		waitServerTicks(4);
		waitClientTicks(BOT1, 4);

		JsonObject inspectRadioArgs = cmdArg("action", "wave6_inspect_ev_radio");
		inspectRadioArgs.addProperty("username", BOT1_USER);
		inspectRadioArgs.addProperty("slot", 3);
		JsonObject radioState = cmd("server", "triggerWave5ZoneAction", inspectRadioArgs);
		assertTrue("Server player not holding EvRadioItem: " + radioState,
				TestIpcProtocol.getBoolean(radioState, "isEvRadio", false));
		assertTrue("EvRadioItem missing persisted NBT on server: " + radioState,
				TestIpcProtocol.getBoolean(radioState, "hasNbt", false));
		assertEquals("LOCAL_FORECAST", TestIpcProtocol.getString(radioState, "up", ""));
		assertEquals("ELEVATOR_JAM", TestIpcProtocol.getString(radioState, "down", ""));
		assertEquals("LOCAL_FORECAST", TestIpcProtocol.getString(radioState, "idle", ""));
		selectHotbarSlot(BOT1, 0);

		// 5b. HazardTypeToxic parity: verify PB/BE/CD/AS toxic hazard registration and potion effect application
		JsonObject toxicRes = cmd("server", "triggerWave5ZoneAction", cmdArg("action", "wave6_verify_toxic_hazard"));
		assertTrue("Lead ingot missing HazardTypeToxic: " + toxicRes, TestIpcProtocol.getDouble(toxicRes, "pb", 0.0) > 1.0);
		assertTrue("Beryllium ingot missing HazardTypeToxic: " + toxicRes, TestIpcProtocol.getDouble(toxicRes, "be", 0.0) > 1.0);
		assertTrue("Cadmium ingot missing HazardTypeToxic: " + toxicRes, TestIpcProtocol.getDouble(toxicRes, "cd", 0.0) >= 4.0);
		assertTrue("Arsenic ingot missing HazardTypeToxic: " + toxicRes, TestIpcProtocol.getDouble(toxicRes, "as", 0.0) >= 8.0);
		assertTrue("HazardTypeToxic did not apply Weakness: " + toxicRes, TestIpcProtocol.getBoolean(toxicRes, "hasWeakness", false));
		assertTrue("HazardTypeToxic did not apply Slowness: " + toxicRes, TestIpcProtocol.getBoolean(toxicRes, "hasSlowness", false));
		assertTrue("HazardTypeToxic did not apply Hunger: " + toxicRes, TestIpcProtocol.getBoolean(toxicRes, "hasHunger", false));

		// 6. Clean mixin logs audit: assert ZERO "@Redirect conflict" lines in server.log and client-1.log
		File runDir = runner.getRunDir();
		assertNoRedirectConflictsInLog(new File(runDir, "server.log"));
		assertNoRedirectConflictsInLog(new File(runDir, "client-1.log"));

		assertHeapWithinBudget("server", 768);
		assertHeapWithinBudget(BOT1, 1024);
		assertZeroClientErrors(BOT1);
	}

	private static void syncMachineToPlayer(String key, String username) {
		JsonObject args = cmdArg("action", "syncMachineToPlayer");
		args.addProperty("key", key);
		args.addProperty("username", username);
		cmd("server", "triggerWave5ZoneAction", args);
	}

	private static void waitForClientTileReady(String bot, String key, int x, int y, int z) {
		JsonObject last = null;
		for (int attempt = 0; attempt < 10; attempt++) {
			last = cmd(bot, "wave5_check_client_tile", coordsObj(x, y, z));
			boolean present = TestIpcProtocol.getBoolean(last, "present", false);
			boolean ready = present;
			if (ready && "pwr".equals(key)) {
				ready = TestIpcProtocol.getBoolean(last, "pwrHasCore", false);
			} else if (ready && "apr".equals(key)) {
				ready = TestIpcProtocol.getBoolean(last, "aprAssembled", false)
						&& TestIpcProtocol.getInt(last, "aprChamberDataCount", 0) >= 1;
			}
			if (ready) {
				return;
			}
			if ("pwr".equals(key) || "apr".equals(key)) {
				syncMachineToPlayer(key, BOT1_USER);
			}
			waitServerTicks(2);
			waitClientTicks(bot, 3);
		}
		fail("Client '" + bot + "' did not receive ready TileEntity for '" + key
				+ "' at (" + x + "," + y + "," + z + "); lastState=" + last);
	}

	private static void waitForClientHeldItem(String bot, int expectedSlot, String expectedNameSub) {
		JsonObject last = null;
		for (int attempt = 0; attempt < 8; attempt++) {
			last = cmd(bot, "wave5_check_client_tile", new JsonObject());
			int curSlot = TestIpcProtocol.getInt(last, "currentSlot", -1);
			String heldName = TestIpcProtocol.getString(last, "heldItemName", "");
			if (curSlot == expectedSlot && heldName.contains(expectedNameSub)) {
				return;
			}
			selectHotbarSlot(bot, expectedSlot);
			waitServerTicks(2);
			waitClientTicks(bot, 3);
		}
		fail("Client '" + bot + "' did not sync held item matching '" + expectedNameSub
				+ "' in slot " + expectedSlot + "; lastState=" + last);
	}

	private static JsonObject wave6SeismicArgs(double value) {
		JsonObject args = cmdArg("action", "wave6_set_seismic");
		args.addProperty("value", value);
		return args;
	}

	private static void assertNoRedirectConflictsInLog(File logFile) throws IOException {
		assertTrue("Expected log file to exist: " + logFile.getAbsolutePath(), logFile.isFile());
		List<String> conflicts = new ArrayList<String>();
		BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(logFile), StandardCharsets.UTF_8));
		try {
			String line;
			int lineNo = 0;
			while ((line = reader.readLine()) != null) {
				lineNo++;
				if (line.contains("@Redirect conflict")) {
					conflicts.add(logFile.getName() + ":" + lineNo + ": " + line);
				}
			}
		} finally {
			reader.close();
		}
		if (!conflicts.isEmpty()) {
			StringBuilder sb = new StringBuilder();
			sb.append("Found ").append(conflicts.size()).append(" '@Redirect conflict' lines in ")
					.append(logFile.getName()).append(":\n");
			int limit = Math.min(10, conflicts.size());
			for (int i = 0; i < limit; i++) {
				sb.append("  ").append(conflicts.get(i)).append('\n');
			}
			fail(sb.toString());
		}
	}

	private static void verifyOpenAndCloseGui(String bot, String username, JsonObject coords, String key, String expectedGuiClass) {
		JsonObject c = coords.getAsJsonObject(key);
		int x = c.get("x").getAsInt();
		int y = c.get("y").getAsInt();
		int z = c.get("z").getAsInt();

		setBotCamera(bot, username, x + 0.5D, y + 1.82D, z + 2.5D, x + 0.5D, y + 0.5D, z + 0.5D);
		waitServerTicks(2);
		waitClientTicks(bot, 3);

		JsonObject rc = coordsObj(x, y, z);
		rc.addProperty("side", 3);
		cmd(bot, "rightClickTarget", rc);
		waitServerTicks(3);
		waitClientTicks(bot, 4);

		JsonObject ping = cmd(bot, "ping");
		assertEquals("Expected GUI for " + key, expectedGuiClass, TestIpcProtocol.getString(ping, "screen", "none"));

		cmd(bot, "guiClose");
		waitServerTicks(2);
		waitClientTicks(bot, 2);
		JsonObject afterClose = cmd(bot, "ping");
		assertEquals("GUI did not close for " + key, "none", TestIpcProtocol.getString(afterClose, "screen", "none"));
	}

	// ---------------------------------------------------------------------
	// Helpers
	// ---------------------------------------------------------------------

	private static JsonObject cmd(String participant, String command) {
		return broker.sendCommand(participant, command, new JsonObject());
	}

	private static JsonObject cmd(String participant, String command, JsonObject args) {
		return broker.sendCommand(participant, command, args);
	}

	private static JsonObject cmd(String participant, String command, JsonObject args, long timeoutMs) {
		return broker.sendCommand(participant, command, args, timeoutMs);
	}

	private static void waitServerTicks(int ticks) {
		cmd("server", "waitTicks", ticksObj(ticks));
	}

	private static void waitClientTicks(String bot, int ticks) {
		cmd(bot, "waitTicks", ticksObj(ticks));
	}

	private static void waitClientFrames(String bot, int frames) {
		JsonObject o = new JsonObject();
		o.addProperty("frames", frames);
		cmd(bot, "waitFrames", o);
	}

	private static JsonObject ticksObj(int ticks) {
		JsonObject o = new JsonObject();
		o.addProperty("ticks", ticks);
		return o;
	}

	private static JsonObject coordsObj(int x, int y, int z) {
		JsonObject o = new JsonObject();
		o.addProperty("x", x);
		o.addProperty("y", y);
		o.addProperty("z", z);
		return o;
	}

	private static JsonObject cmdArg(String key, String value) {
		JsonObject o = new JsonObject();
		o.addProperty(key, value);
		return o;
	}

	private static JsonObject varFloat(String name, float value) {
		JsonObject o = new JsonObject();
		o.addProperty(name, value);
		return o;
	}

	private static JsonObject controlSpec(String registryName, double posX, double posY) {
		JsonObject o = new JsonObject();
		o.addProperty("registryName", registryName);
		o.addProperty("posX", posX);
		o.addProperty("posY", posY);
		return o;
	}

	private static void resetArena() {
		cmd("server", "resetArena", new JsonObject());
	}

	private static void placeTorch(int x, int y, int z, boolean on, String facing) {
		JsonObject o = coordsObj(x, y, z);
		o.addProperty("on", on);
		o.addProperty("facing", facing);
		cmd("server", "placeControlTorch", o);
	}

	private static JsonObject placeMachine(String type, int x, int y, int z) {
		JsonObject o = coordsObj(x, y, z);
		o.addProperty("type", type);
		o.addProperty("username", BOT1_USER);
		return cmd("server", "placeControllableMachine", o);
	}

	private static JsonObject inspectTile(int x, int y, int z) {
		return cmd("server", "inspectTileEntity", coordsObj(x, y, z));
	}

	private static JsonObject inspectPanel(int x, int y, int z) {
		return cmd("server", "inspectControlPanel", coordsObj(x, y, z));
	}

	private static void sendControlEvent(int tx, int ty, int tz, String event, JsonObject vars) {
		JsonObject o = new JsonObject();
		o.addProperty("targetX", tx);
		o.addProperty("targetY", ty);
		o.addProperty("targetZ", tz);
		o.addProperty("event", event);
		if (vars != null) {
			o.add("vars", vars);
		}
		cmd("server", "sendControlEvent", o);
	}

	private static void teleportPlayer(String username, double x, double y, double z, double yaw, double pitch) {
		JsonObject o = new JsonObject();
		o.addProperty("username", username);
		o.addProperty("x", x);
		o.addProperty("y", y);
		o.addProperty("z", z);
		o.addProperty("yaw", yaw);
		o.addProperty("pitch", pitch);
		cmd("server", "teleportPlayer", o);
		waitServerTicks(2);
		if (BOT1_USER.equals(username)) {
			waitClientTicks(BOT1, 4);
		} else if (BOT2_USER.equals(username)) {
			waitClientTicks(BOT2, 4);
		}
	}

	private static void giveItem(String username, String item, int count, int meta, int slot) {
		JsonObject o = new JsonObject();
		o.addProperty("username", username);
		o.addProperty("item", item);
		o.addProperty("count", count);
		o.addProperty("meta", meta);
		o.addProperty("slot", slot);
		cmd("server", "giveItem", o);
	}

	private static void selectHotbarSlot(String bot, int slot) {
		JsonObject o = new JsonObject();
		o.addProperty("slot", slot);
		cmd(bot, "selectHotbarSlot", o);
	}

	private static void setBotCamera(String bot, String username, double eyeX, double eyeY, double eyeZ,
			double targetX, double targetY, double targetZ) {
		JsonObject cam = new JsonObject();
		cam.addProperty("eyeX", eyeX);
		cam.addProperty("eyeY", eyeY);
		cam.addProperty("eyeZ", eyeZ);
		cam.addProperty("targetX", targetX);
		cam.addProperty("targetY", targetY);
		cam.addProperty("targetZ", targetZ);
		JsonObject camOut = cmd(bot, "setCamera", cam);
		double yaw = TestIpcProtocol.getDouble(camOut, "yaw", 0.0);
		double pitch = TestIpcProtocol.getDouble(camOut, "pitch", 0.0);
		if ("integrated".equals(bot)) {
			JsonObject tp = new JsonObject();
			tp.addProperty("username", username);
			tp.addProperty("x", eyeX);
			tp.addProperty("y", eyeY - 1.62D);
			tp.addProperty("z", eyeZ);
			tp.addProperty("yaw", yaw);
			tp.addProperty("pitch", pitch);
			cmd("integrated", "server:teleportPlayer", tp);
			cmd("integrated", "server:waitTicks", ticksObj(3));
			waitClientTicks("integrated", 5);
		} else {
			teleportPlayer(username, eyeX, eyeY - 1.62D, eyeZ, yaw, pitch);
			waitServerTicks(3);
			waitClientTicks(bot, 5);
		}
		cmd(bot, "setCamera", cam);
	}

	private static JsonObject aimAtControl(String bot, int x, int y, int z, int idx, double eyeX, double eyeY, double eyeZ) {
		JsonObject o = coordsObj(x, y, z);
		o.addProperty("controlIndex", idx);
		o.addProperty("eyeX", eyeX);
		o.addProperty("eyeY", eyeY);
		o.addProperty("eyeZ", eyeZ);
		return cmd(bot, "aimAtControl", o);
	}

	private static JsonObject captureScreenshot(String bot, String name) {
		JsonObject o = new JsonObject();
		o.addProperty("name", name);
		return cmd(bot, "captureScreenshot", o);
	}

	private static JsonObject pushGuiSub(String subElement) {
		JsonObject o = new JsonObject();
		o.addProperty("subElement", subElement);
		return cmd(BOT1, "guiPushSubElement", o);
	}

	private static void clickGuiButton(String label) {
		JsonObject o = new JsonObject();
		o.addProperty("label", label);
		cmd(BOT1, "guiClickNamedButton", o);
	}

	private static void assertHeapWithinBudget(String participant, int budgetMb) {
		JsonObject ping = cmd(participant, "ping");
		int maxHeapMb = TestIpcProtocol.getInt(ping, "maxHeapMb", Integer.MAX_VALUE);
		int usedHeapMb = TestIpcProtocol.getInt(ping, "usedHeapMb", Integer.MAX_VALUE);
		assertTrue("Participant '" + participant + "' maxHeapMb (" + maxHeapMb + ") exceeds budget " + budgetMb + "MB",
				maxHeapMb <= budgetMb);
		assertTrue("Participant '" + participant + "' usedHeapMb (" + usedHeapMb + ") exceeds budget " + budgetMb + "MB",
				usedHeapMb <= budgetMb);
	}

	private static void assertZeroClientErrors(String bot) {
		JsonObject errs = cmd(bot, "getErrors", new JsonObject());
		int count = TestIpcProtocol.getInt(errs, "errorCount", -1);
		int glErr = TestIpcProtocol.getInt(errs, "glError", -1);
		if (count != 0 || glErr != 0) {
			StringBuilder msg = new StringBuilder();
			msg.append("Client '").append(bot).append("' recorded errors (count=").append(count)
					.append(", glError=0x").append(Integer.toHexString(glErr)).append("):\n");
			JsonArray arr = errs.getAsJsonArray("errors");
			if (arr != null) {
				for (JsonElement e : arr) {
					msg.append("  ").append(e.getAsString()).append('\n');
				}
			}
			fail(msg.toString());
		}
	}
}
