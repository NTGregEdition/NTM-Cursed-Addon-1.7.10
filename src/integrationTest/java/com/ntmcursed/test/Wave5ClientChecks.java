package com.ntmcursed.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.hbm.blocks.ModBlocks;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.EvRadioServerPacket;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem.ElevatorMusic;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE;
import com.ntmcursed.database.ImpactSeismic;
import com.ntmcursed.init.Wave1BRegistrar;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.init.Wave3AmsRegistrar;
import com.ntmcursed.init.Wave3AprRegistrar;
import com.ntmcursed.init.Wave3HeatexRegistrar;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.render.LCERenderSpinnyLight;
import com.ntmcursed.test.ScreenshotVerifier.DiffResult;
import com.ntmcursed.test.ScreenshotVerifier.VerificationResult;
import com.ntmcursed.test.ipc.TestIpcProtocol;
import com.ntmcursed.test.ipc.TestIpcProtocol.TestCommandHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Wave 5 client-side verification checks: localization/sounds/tooltip audits,
 * real GUI screen inspection & closing, and PostFx shader pipeline verification.
 */
@SideOnly(Side.CLIENT)
public final class Wave5ClientChecks {

	private static final String[] EXTRA_LANG_FILES = new String[] {
			"ja_JP.lang", "ru_RU.lang", "tr_TR.lang", "uk_UA.lang", "zh_CN.lang"
	};

	private static final String[] REQUIRED_WAVE5_LANG_KEYS = new String[] {
			"trait._machine.multiblock",
			"trait._machine.modular",
			"trait._machine.nuclear",
			"trait._machine.power",
			"trait._machine.steam",
			"trait._machine.condenser",
			"trait._machine.multiblock.core",
			"tile.lwr_terminal.name",
			"tile.lwr_element.name",
			"tile.lwr_control.name",
			"tile.msr_element.name",
			"tile.msr_control.name",
			"tile.salt_separator.name",
			"tile.mixingvat.name",
			"tile.coolant_heatex.name",
			"tile.apr_core.name",
			"tile.ams_base.name",
			"tile.ams_emitter.name",
			"tile.ams_limiter.name",
			"tile.elevator_pulley.name",
			"item.ev_chip_s6.name",
			"item.ev_spawn.name",
			"item.advisor.name",
			"item.missile_customnuke.name",
			"item.radglasses.name",
			"item.steel_shield.name",
			"item.fuzzy_identifier.name",
			"desc.leafia.apr_mb.autobuild",
			"gui.coolant_heatex.ntmfswitch.title",
			"desc.ntmcursed.crate_labelling"
	};

	static {
		registerWave6ClientHandlers();
	}

	private Wave5ClientChecks() {
	}

	/**
	 * Registers Wave 5/6 client IPC handlers dynamically on {@link CursedSelfTestMod}.
	 */
	public static void registerWave6ClientHandlers() {
		CursedSelfTestMod.registerClientHandler("wave6_get_client_parity", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return getWave6ClientParity();
			}
		});
		CursedSelfTestMod.registerClientHandler("wave5_check_client_tile", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return checkClientTileState(Minecraft.getMinecraft(), args);
			}
		});
		CursedSelfTestMod.registerClientHandler("wave6_send_ev_radio_save", new TestCommandHandler() {
			@Override
			public JsonObject handle(JsonObject args) {
				return sendEvRadioSave(Minecraft.getMinecraft(), args);
			}
		});
	}

	/**
	 * Reports Wave 6 client parity state: optional {@link LCERenderSpinnyLight} TESR binding
	 * (when {@code TileEntitySpinnyLight} exists at runtime), compiled GL cone display lists,
	 * and live {@link ImpactSeismic#seismic} value.
	 */
	@SuppressWarnings("unchecked")
	public static JsonObject getWave6ClientParity() {
		JsonObject out = new JsonObject();
		boolean spinnyTePresent = false;
		String spinnyTeClass = "none";
		String spinnyRendererClass = "none";
		boolean spinnyIsLce = false;

		Map<?, ?> map = TileEntityRendererDispatcher.instance != null
				? TileEntityRendererDispatcher.instance.mapSpecialRenderers
				: null;
		if (map != null) {
			String[] candidateTeNames = new String[] {
					"com.hbm.tileentity.deco.TileEntitySpinnyLight",
					"com.ntmcursed.contents.building.light.TileEntitySpinnyLight",
					"com.ntmcursed.contents.building.spinny.TileEntitySpinnyLight",
					"com.ntmcursed.contents.building.TileEntitySpinnyLight",
					"com.ntmcursed.contents.machines.misc.TileEntitySpinnyLight",
					"com.ntmcursed.tileentity.TileEntitySpinnyLight"
			};
			for (String clsName : candidateTeNames) {
				try {
					Class<?> teCls = Class.forName(clsName);
					spinnyTePresent = true;
					spinnyTeClass = teCls.getName();
					Object renderer = map.get(teCls);
					if (renderer != null) {
						spinnyRendererClass = renderer.getClass().getName();
						spinnyIsLce = renderer instanceof LCERenderSpinnyLight;
					}
					break;
				} catch (ClassNotFoundException ignored) {
				}
			}
			if (!spinnyIsLce) {
				for (Map.Entry<?, ?> entry : map.entrySet()) {
					Object key = entry.getKey();
					Object val = entry.getValue();
					if (val instanceof LCERenderSpinnyLight) {
						spinnyTePresent = true;
						spinnyTeClass = key instanceof Class ? ((Class<?>) key).getName() : String.valueOf(key);
						spinnyRendererClass = val.getClass().getName();
						spinnyIsLce = true;
						break;
					}
					if ("none".equals(spinnyRendererClass) && key instanceof Class
							&& ((Class<?>) key).getSimpleName().contains("SpinnyLight") && val != null) {
						spinnyTePresent = true;
						spinnyTeClass = ((Class<?>) key).getName();
						spinnyRendererClass = val.getClass().getName();
						spinnyIsLce = val instanceof LCERenderSpinnyLight;
					}
				}
			}
		}

		// Verify LCERenderSpinnyLight cone display lists compile cleanly on the active GL context
		LCERenderSpinnyLight.ensureConeMeshes();
		int coneMeshCount = LCERenderSpinnyLight.coneMeshes != null ? LCERenderSpinnyLight.coneMeshes.length : 0;
		boolean coneMeshesValid = coneMeshCount > 0;
		if (LCERenderSpinnyLight.coneMeshes != null) {
			for (int i = 0; i < LCERenderSpinnyLight.coneMeshes.length; i++) {
				if (LCERenderSpinnyLight.coneMeshes[i] <= 0) {
					coneMeshesValid = false;
					break;
				}
			}
		}

		out.addProperty("spinnyLightTePresent", spinnyTePresent);
		out.addProperty("spinnyLightTeClass", spinnyTeClass);
		out.addProperty("spinnyLightRenderer", spinnyRendererClass);
		out.addProperty("spinnyLightIsLce", spinnyIsLce);
		out.addProperty("spinnyLightConeMeshCount", coneMeshCount);
		out.addProperty("spinnyLightConeMeshesValid", coneMeshesValid);
		out.addProperty("impactSeismic", (double) ImpactSeismic.seismic);
		out.addProperty("glError", GL11.glGetError());
		return out;
	}

	/**
	 * Checks whether the client world has loaded a TileEntity (and synced PWR/APR state)
	 * and reports the client player's current hotbar slot and held item.
	 */
	public static JsonObject checkClientTileState(Minecraft mc, JsonObject params) {
		if (mc == null || mc.theWorld == null || mc.thePlayer == null) {
			throw new IllegalStateException("Client world/player not initialized");
		}
		JsonObject out = new JsonObject();
		if (params != null && params.has("x") && params.has("y") && params.has("z")) {
			int x = TestIpcProtocol.getInt(params, "x", 0);
			int y = TestIpcProtocol.getInt(params, "y", 4);
			int z = TestIpcProtocol.getInt(params, "z", 0);
			boolean chunkLoaded = mc.theWorld.blockExists(x, y, z);
			TileEntity te = chunkLoaded ? mc.theWorld.getTileEntity(x, y, z) : null;
			out.addProperty("chunkLoaded", chunkLoaded);
			out.addProperty("present", te != null);
			out.addProperty("teClass", te != null ? te.getClass().getName() : "none");
			if (te instanceof PWRTerminalTE) {
				boolean hasCore = ((PWRTerminalTE) te).getLinkedCoreDiagnosis() != null;
				out.addProperty("pwrHasCore", hasCore);
			}
			if (te instanceof APRCoreTE) {
				APRCoreTE apr = (APRCoreTE) te;
				out.addProperty("aprAssembled", apr.assembled);
				out.addProperty("aprChamberCount", apr.chambers.size());
				out.addProperty("aprChamberDataCount", apr.chamberDatas.size());
			}
		}

		int slot = mc.thePlayer.inventory.currentItem;
		ItemStack held = mc.thePlayer.getHeldItem();
		out.addProperty("currentSlot", slot);
		out.addProperty("heldItemClass", held != null && held.getItem() != null ? held.getItem().getClass().getName() : "none");
		out.addProperty("heldItemName", held != null && held.getItem() != null
				? String.valueOf(Item.itemRegistry.getNameForObject(held.getItem()))
				: "none");
		if (held != null && held.getTagCompound() != null) {
			NBTTagCompound tag = held.getTagCompound();
			if (tag.hasKey("up")) out.addProperty("heldNbtUp", tag.getString("up"));
			if (tag.hasKey("down")) out.addProperty("heldNbtDown", tag.getString("down"));
			if (tag.hasKey("idle")) out.addProperty("heldNbtIdle", tag.getString("idle"));
		}
		return out;
	}

	/**
	 * Sends a real {@link EvRadioServerPacket#save(int, int, int)} packet from the client
	 * while holding an {@link EvRadioItem} to verify server-side NBT persistence over the network.
	 */
	public static JsonObject sendEvRadioSave(Minecraft mc, JsonObject params) {
		if (mc == null || mc.thePlayer == null) {
			throw new IllegalStateException("Client player not initialized");
		}
		ItemStack held = mc.thePlayer.getHeldItem();
		if (held == null || !(held.getItem() instanceof EvRadioItem)) {
			throw new AssertionError("Client must hold EvRadioItem before sending EvRadioServerPacket.save, got "
					+ (held != null && held.getItem() != null ? held.getItem().getClass().getName() : "null")
					+ " in slot " + mc.thePlayer.inventory.currentItem);
		}
		int up = params != null ? TestIpcProtocol.getInt(params, "up", ElevatorMusic.LOCAL_FORECAST.ordinal()) : ElevatorMusic.LOCAL_FORECAST.ordinal();
		int down = params != null ? TestIpcProtocol.getInt(params, "down", ElevatorMusic.ELEVATOR_JAM.ordinal()) : ElevatorMusic.ELEVATOR_JAM.ordinal();
		int idle = params != null ? TestIpcProtocol.getInt(params, "idle", ElevatorMusic.LOCAL_FORECAST.ordinal()) : ElevatorMusic.LOCAL_FORECAST.ordinal();
		CursedNet.wrapper.sendToServer(EvRadioServerPacket.save(up, down, idle));
		JsonObject out = new JsonObject();
		out.addProperty("sent", true);
		out.addProperty("up", up);
		out.addProperty("down", down);
		out.addProperty("idle", idle);
		return out;
	}

	/**
	 * Audits en_US.lang translations, extra locale resources (ja_JP/ru_RU/tr_TR/uk_UA/zh_CN),
	 * all sounds.json -> .ogg files, and MachineTooltip integration on Wave 1-3 + HBM machines.
	 */
	public static JsonObject auditWave5LangSoundsTooltips() throws Exception {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.getResourceManager() == null) {
			throw new IllegalStateException("Minecraft ResourceManager not initialized");
		}
		IResourceManager rm = mc.getResourceManager();

		// 1. Parse and verify all en_US.lang entries via StatCollector + I18n
		Map<String, String> enUs = parseLangResource(rm, "lang/en_US.lang");
		if (enUs.size() < 700) {
			throw new AssertionError("Expected >= 700 en_US.lang entries, found " + enUs.size());
		}

		List<String> failedTranslations = new ArrayList<String>();
		Object[] dummyFmtArgs = new Object[] { "1", "2", "3", "4" };
		for (Map.Entry<String, String> entry : enUs.entrySet()) {
			String key = entry.getKey();
			String rawVal = entry.getValue();
			String statVal = StatCollector.translateToLocal(key);
			if (statVal == null || (!rawVal.equals(key) && statVal.equals(key))) {
				failedTranslations.add("StatCollector:" + key);
			}
			// Prose percentage literals like "80% minus 10%" are valid with StatCollector/I18nUtil
			// (non-formatting strings), whereas Java String.format throws UnknownFormatConversionException on "% ".
			if (!rawVal.contains("% ")) {
				String i18nVal = rawVal.indexOf('%') >= 0 ? I18n.format(key, dummyFmtArgs) : I18n.format(key);
				if (i18nVal == null || i18nVal.startsWith("Format error:") || (!rawVal.equals(key) && i18nVal.equals(key))) {
					failedTranslations.add("I18n:" + key + "->" + i18nVal);
				}
			}
		}
		for (String requiredKey : REQUIRED_WAVE5_LANG_KEYS) {
			String translated = StatCollector.translateToLocal(requiredKey);
			if (translated == null || translated.isEmpty() || translated.equals(requiredKey)) {
				failedTranslations.add("MissingRequired:" + requiredKey);
			}
		}
		if (!failedTranslations.isEmpty()) {
			throw new AssertionError("Localization audit failed (" + failedTranslations.size() + " keys): "
					+ failedTranslations.subList(0, Math.min(20, failedTranslations.size())));
		}

		// 2. Verify all 5 extra locale files exist and parse via ResourceManager
		JsonObject extraLangCounts = new JsonObject();
		for (String langFile : EXTRA_LANG_FILES) {
			Map<String, String> entries = parseLangResource(rm, "lang/" + langFile);
			if (entries.size() < 100) {
				throw new AssertionError("Extra lang file " + langFile + " had too few entries: " + entries.size());
			}
			extraLangCounts.addProperty(langFile, entries.size());
		}

		// 3. Parse assets/ntmcursed/sounds.json and verify every referenced .ogg resource exists
		IResource soundsRes = rm.getResource(new ResourceLocation("ntmcursed", "sounds.json"));
		JsonObject soundsJson;
		InputStream soundsIn = soundsRes.getInputStream();
		try {
			BufferedReader reader = new BufferedReader(new InputStreamReader(soundsIn, StandardCharsets.UTF_8));
			soundsJson = new JsonParser().parse(reader).getAsJsonObject();
		} finally {
			if (soundsIn != null) {
				try {
					soundsIn.close();
				} catch (IOException ignored) {
				}
			}
		}

		int soundEventCount = 0;
		int soundFileCount = 0;
		List<String> missingSounds = new ArrayList<String>();
		for (Map.Entry<String, JsonElement> entry : soundsJson.entrySet()) {
			soundEventCount++;
			JsonObject eventObj = entry.getValue().getAsJsonObject();
			if (!eventObj.has("sounds") || !eventObj.get("sounds").isJsonArray()) {
				missingSounds.add(entry.getKey() + "(no-sounds-array)");
				continue;
			}
			JsonArray arr = eventObj.getAsJsonArray("sounds");
			for (JsonElement elem : arr) {
				String rawName;
				if (elem.isJsonPrimitive()) {
					rawName = elem.getAsString();
				} else if (elem.isJsonObject() && elem.getAsJsonObject().has("name")) {
					rawName = elem.getAsJsonObject().get("name").getAsString();
				} else {
					missingSounds.add(entry.getKey() + "(invalid-entry)");
					continue;
				}
				soundFileCount++;
				String domain = "ntmcursed";
				String path = rawName;
				int colon = rawName.indexOf(':');
				if (colon >= 0) {
					domain = rawName.substring(0, colon);
					path = rawName.substring(colon + 1);
				}
				ResourceLocation oggLoc = new ResourceLocation(domain, "sounds/" + path + ".ogg");
				if (!resourceExists(rm, oggLoc)) {
					missingSounds.add(entry.getKey() + "->" + oggLoc);
				}
			}
		}
		if (soundEventCount == 0 || soundFileCount == 0) {
			throw new AssertionError("sounds.json appeared empty: events=" + soundEventCount + ", files=" + soundFileCount);
		}
		if (!missingSounds.isEmpty()) {
			throw new AssertionError("Missing .ogg resources referenced in sounds.json (" + missingSounds.size() + "): " + missingSounds);
		}

		// 4. Verify ItemStack.getTooltip(...) includes localized MachineTooltip lines on Wave 1-3 & HBM machines
		int auditedTooltips = auditMachineTooltips(mc);

		JsonObject out = new JsonObject();
		out.addProperty("enUsEntries", enUs.size());
		out.add("extraLangEntries", extraLangCounts);
		out.addProperty("soundEvents", soundEventCount);
		out.addProperty("soundFiles", soundFileCount);
		out.addProperty("auditedTooltips", auditedTooltips);
		return out;
	}

	/**
	 * Verifies the currently open GuiScreen matches expected class substring and has zero GL errors,
	 * optionally renders/screenshots, and closes the screen cleanly.
	 */
	public static JsonObject verifyMachineGuiScreen(Minecraft mc, JsonObject params) {
		return verifyMachineGuiScreen(mc, null, params);
	}

	/**
	 * Overload supporting optional screenshot capture into {@code screenshotBaseDir}.
	 */
	public static JsonObject verifyMachineGuiScreen(Minecraft mc, File screenshotBaseDir, JsonObject params) {
		if (mc == null || mc.thePlayer == null) {
			throw new IllegalStateException("Client player not initialized");
		}
		if (mc.currentScreen == null) {
			throw new AssertionError("Expected an open GuiScreen, got null");
		}

		String actualClass = mc.currentScreen.getClass().getName();
		String simpleName = mc.currentScreen.getClass().getSimpleName();
		if (params != null && params.has("expectedClass")) {
			String expectedSub = TestIpcProtocol.getString(params, "expectedClass", "");
			if (!expectedSub.isEmpty() && !actualClass.contains(expectedSub)) {
				throw new AssertionError("Expected GUI class containing '" + expectedSub + "', got '" + actualClass + "'");
			}
		}

		int preErr = GL11.glGetError();
		if (preErr != GL11.GL_NO_ERROR) {
			throw new AssertionError("Pre-existing GL error on GUI " + actualClass + ": 0x" + Integer.toHexString(preErr));
		}

		if (params != null && TestIpcProtocol.getBoolean(params, "drawFrame", false)) {
			mc.currentScreen.drawScreen(mc.currentScreen.width / 2, mc.currentScreen.height / 2, 0.0F);
		}

		boolean isContainer = mc.currentScreen instanceof GuiContainer;
		int slotCount = isContainer ? ((GuiContainer) mc.currentScreen).inventorySlots.inventorySlots.size() : 0;

		JsonObject out = new JsonObject();
		out.addProperty("screenClass", actualClass);
		out.addProperty("simpleName", simpleName);
		out.addProperty("isGuiContainer", isContainer);
		out.addProperty("slotCount", slotCount);

		if (params != null && params.has("screenshotName") && screenshotBaseDir != null) {
			String shotName = TestIpcProtocol.getString(params, "screenshotName", simpleName);
			File shotFile = ScreenshotVerifier.captureOnClientThread(screenshotBaseDir, shotName);
			VerificationResult res = ScreenshotVerifier.verify(shotFile, 4.0D, 0.01D, true);
			out.addProperty("screenshotFile", res.file.getAbsolutePath());
			out.addProperty("luminanceVariance", res.luminanceVariance);
			out.addProperty("checksum", res.checksum);
		}

		boolean shouldClose = params == null || TestIpcProtocol.getBoolean(params, "close", true);
		if (shouldClose) {
			mc.thePlayer.closeScreen();
			if (mc.currentScreen != null) {
				mc.displayGuiScreen(null);
			}
		}
		out.addProperty("closed", shouldClose && mc.currentScreen == null);

		int postErr = GL11.glGetError();
		if (postErr != GL11.GL_NO_ERROR) {
			throw new AssertionError("OpenGL error after verifying GUI " + actualClass + ": 0x" + Integer.toHexString(postErr));
		}
		out.addProperty("glError", postErr);
		return out;
	}

	/**
	 * Exercises PostFx shader pipelines (nuclear, digamma/leaf_drx, tom/leaf_desat) on real GL frames.
	 * Supports step-by-step {@code mode} ("status", "clear", "nuclear", "digamma", "desat") as well
	 * as single-call {@code "all"} mode (default) that snapshots the baseline framebuffer, runs each
	 * shader against the unmodified baseline, captures screenshots, clears overrides, checks GL errors,
	 * and verifies Digamma and Tom shader outputs visibly differ from the baseline frame.
	 */
	public static JsonObject verifyPostFxShaders(Minecraft mc, File screenshotBaseDir, JsonObject params) throws Exception {
		if (mc == null) {
			throw new IllegalStateException("Minecraft instance is null");
		}
		Class<?> postFxCls = Class.forName("com.ntmcursed.client.fx.PostFx");
		String mode = params != null ? TestIpcProtocol.getString(params, "mode", "all").toLowerCase() : "all";
		float intensity = params != null ? (float) TestIpcProtocol.getDouble(params, "intensity", -1.0D) : -1.0F;

		if ("status".equals(mode)) {
			JsonObject status = readPostFxStatus(postFxCls);
			int glErr = GL11.glGetError();
			if (glErr != GL11.GL_NO_ERROR) {
				throw new AssertionError("GL error checking PostFx status: 0x" + Integer.toHexString(glErr));
			}
			status.addProperty("glError", glErr);
			return status;
		}
		if ("clear".equals(mode)) {
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			JsonObject out = readPostFxStatus(postFxCls);
			int glErr = GL11.glGetError();
			if (glErr != GL11.GL_NO_ERROR) {
				throw new AssertionError("GL error clearing PostFx overrides: 0x" + Integer.toHexString(glErr));
			}
			out.addProperty("glError", glErr);
			return out;
		}
		if ("nuclear".equals(mode)) {
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			invokePostFxFloat(postFxCls, "setTestNuclearIntensity", intensity >= 0.0F ? intensity : 0.08F);
			JsonObject out = readPostFxStatus(postFxCls);
			int glErr = GL11.glGetError();
			if (glErr != GL11.GL_NO_ERROR) {
				throw new AssertionError("GL error setting nuclear PostFx override: 0x" + Integer.toHexString(glErr));
			}
			out.addProperty("glError", glErr);
			return out;
		}
		if ("digamma".equals(mode) || "leaf_drx".equals(mode)) {
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			invokePostFxFloat(postFxCls, "setTestDigammaIntensity", intensity >= 0.0F ? intensity : 0.85F);
			JsonObject out = readPostFxStatus(postFxCls);
			int glErr = GL11.glGetError();
			if (glErr != GL11.GL_NO_ERROR) {
				throw new AssertionError("GL error setting digamma PostFx override: 0x" + Integer.toHexString(glErr));
			}
			out.addProperty("glError", glErr);
			return out;
		}
		if ("desat".equals(mode) || "tom".equals(mode) || "leaf_desat".equals(mode)) {
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			invokePostFxFloat(postFxCls, "setTestDesatIntensity", intensity >= 0.0F ? intensity : 0.95F);
			JsonObject out = readPostFxStatus(postFxCls);
			int glErr = GL11.glGetError();
			if (glErr != GL11.GL_NO_ERROR) {
				throw new AssertionError("GL error setting desat PostFx override: 0x" + Integer.toHexString(glErr));
			}
			out.addProperty("glError", glErr);
			return out;
		}

		if (screenshotBaseDir == null) {
			throw new IllegalArgumentException("screenshotBaseDir is required for PostFx mode '" + mode + "'");
		}
		int w = mc.displayWidth;
		int h = mc.displayHeight;
		if (w <= 0 || h <= 0) {
			throw new IllegalStateException("Invalid display size " + w + "x" + h);
		}

		Method renderMethod = postFxCls.getDeclaredMethod("render");
		renderMethod.setAccessible(true);

		int baselineTex = 0;
		try {
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			File baseFile = ScreenshotVerifier.captureOnClientThread(screenshotBaseDir, "wave5_postfx_baseline");
			ScreenshotVerifier.verify(baseFile);

			baselineTex = copyFramebufferToTexture(w, h);

			// 1. Nuclear (bloom + blur) — use realistic shockwave bloom strength (0.08 -> ~1.92x peak glow without total whiteout)
			blitTextureToScreen(baselineTex, w, h);
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			invokePostFxFloat(postFxCls, "setTestNuclearIntensity", 0.08F);
			renderMethod.invoke(null);
			assertCleanGl("PostFx nuclear");
			File nuclearFile = ScreenshotVerifier.captureOnClientThread(screenshotBaseDir, "wave5_postfx_nuclear");
			ScreenshotVerifier.verify(nuclearFile);

			// 2. Digamma (leaf_drx)
			blitTextureToScreen(baselineTex, w, h);
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			invokePostFxFloat(postFxCls, "setTestDigammaIntensity", 0.85F);
			renderMethod.invoke(null);
			assertCleanGl("PostFx digamma");
			File digammaFile = ScreenshotVerifier.captureOnClientThread(screenshotBaseDir, "wave5_postfx_digamma");
			ScreenshotVerifier.verify(digammaFile);

			// 3. Tom / Desaturation (leaf_desat)
			blitTextureToScreen(baselineTex, w, h);
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			invokePostFxFloat(postFxCls, "setTestDesatIntensity", 0.95F);
			renderMethod.invoke(null);
			assertCleanGl("PostFx desat");
			File desatFile = ScreenshotVerifier.captureOnClientThread(screenshotBaseDir, "wave5_postfx_desat");
			ScreenshotVerifier.verify(desatFile);

			JsonObject status = readPostFxStatus(postFxCls);

			// Restore baseline and clear overrides
			blitTextureToScreen(baselineTex, w, h);
			invokePostFxVoid(postFxCls, "clearTestOverrides");
			assertCleanGl("PostFx cleanup");

			DiffResult digammaDiff = ScreenshotVerifier.meanDiff(baseFile, digammaFile);
			DiffResult desatDiff = ScreenshotVerifier.meanDiff(baseFile, desatFile);
			DiffResult nuclearDiff = ScreenshotVerifier.meanDiff(baseFile, nuclearFile);
			if (nuclearDiff.changedPixels <= 0) {
				throw new AssertionError("Nuclear bloom/blur shader output did not visibly differ from baseline frame");
			}
			if (digammaDiff.changedPixels <= 0) {
				throw new AssertionError("Digamma shader output did not visibly differ from baseline frame");
			}
			if (desatDiff.changedPixels <= 0) {
				throw new AssertionError("Tom desaturation shader output did not visibly differ from baseline frame");
			}

			JsonObject out = new JsonObject();
			out.add("status", status);
			out.addProperty("nuclearChangedPixels", nuclearDiff.changedPixels);
			out.addProperty("digammaChangedPixels", digammaDiff.changedPixels);
			out.addProperty("digammaMeanDiff", digammaDiff.meanRgbDiff);
			out.addProperty("desatChangedPixels", desatDiff.changedPixels);
			out.addProperty("desatMeanDiff", desatDiff.meanRgbDiff);
			out.addProperty("glError", GL11.glGetError());
			return out;
		} finally {
			try {
				invokePostFxVoid(postFxCls, "clearTestOverrides");
			} catch (Throwable ignored) {
			}
			if (baselineTex != 0) {
				GL11.glDeleteTextures(baselineTex);
			}
		}
	}

	// ---------------------------------------------------------------------
	// Internal Helpers
	// ---------------------------------------------------------------------

	private static Map<String, String> parseLangResource(IResourceManager rm, String relPath) throws IOException {
		IResource res = rm.getResource(new ResourceLocation("ntmcursed", relPath));
		Map<String, String> map = new LinkedHashMap<String, String>();
		InputStream in = res.getInputStream();
		try {
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.charAt(0) == '#') {
					continue;
				}
				int eq = line.indexOf('=');
				if (eq > 0) {
					String k = line.substring(0, eq).trim();
					String v = line.substring(eq + 1);
					if (!k.isEmpty()) {
						map.put(k, v);
					}
				}
			}
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException ignored) {
				}
			}
		}
		return map;
	}

	private static boolean resourceExists(IResourceManager rm, ResourceLocation loc) {
		InputStream in = null;
		try {
			IResource res = rm.getResource(loc);
			in = res.getInputStream();
			return in != null;
		} catch (IOException e) {
			return false;
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException ignored) {
				}
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static int auditMachineTooltips(Minecraft mc) {
		String multiblock = StatCollector.translateToLocal("trait._machine.multiblock");
		String modular = StatCollector.translateToLocal("trait._machine.modular");
		String nuclear = StatCollector.translateToLocal("trait._machine.nuclear");
		String steam = StatCollector.translateToLocal("trait._machine.steam");
		String power = StatCollector.translateToLocal("trait._machine.power");
		String condenser = StatCollector.translateToLocal("trait._machine.condenser");
		String core = StatCollector.translateToLocal("trait._machine.multiblock.core");

		Object[][] cases = new Object[][] {
				{Wave2PwrCoreRegistrar.PWR.terminal, new String[] { multiblock, modular }},
				{Wave2PwrCoreRegistrar.PWR.element, new String[] { multiblock, nuclear }},
				{Wave2PwrCoreRegistrar.PWR.channel, new String[] { multiblock, modular, steam }},
				{Wave2PwrCoreRegistrar.PWR.reflector, new String[] { multiblock, modular }},
				{Wave3LftrRegistrar.element, new String[] { multiblock, nuclear }},
				{Wave3LftrRegistrar.arbitrary, new String[] { multiblock }},
				{Wave3AprRegistrar.apr_core, new String[] { multiblock, core }},
				{Wave3HeatexRegistrar.coolant_heatex, new String[] { steam, condenser }},
				{Wave3AmsRegistrar.ams_base, new String[] { multiblock, core, power }},
				{Wave1BRegistrar.wind_turbine_medium, new String[] { power }},
				{Wave1BRegistrar.hp_boiler, new String[0]},
				{ModBlocks.reactor_zirnox, new String[] { steam, nuclear }},
				{ModBlocks.machine_large_turbine, new String[] { power }},
				{ModBlocks.rbmk_rod, new String[] { multiblock, nuclear }}
		};

		for (Object[] spec : cases) {
			Block block = (Block) spec[0];
			String[] expectedTraits = (String[]) spec[1];
			ItemStack stack = new ItemStack(block);
			List<String> lines = stack.getTooltip(mc.thePlayer, false);
			if (lines == null || lines.isEmpty()) {
				throw new AssertionError("Empty tooltip for machine block " + Block.blockRegistry.getNameForObject(block));
			}
			StringBuilder joined = new StringBuilder();
			for (String line : lines) {
				joined.append(line).append('\n');
				if (line.startsWith("tile.") || line.startsWith("item.") || line.startsWith("trait._") || line.startsWith("desc.leafia.")) {
					throw new AssertionError("Untranslated tooltip line on " + Block.blockRegistry.getNameForObject(block) + ": " + line);
				}
			}
			String allText = joined.toString();
			for (String trait : expectedTraits) {
				if (!allText.contains(trait)) {
					throw new AssertionError("Expected MachineTooltip trait '" + trait + "' on "
							+ Block.blockRegistry.getNameForObject(block) + ", got tooltip:\n" + allText);
				}
			}
		}
		return cases.length;
	}

	private static void invokePostFxVoid(Class<?> cls, String name) throws Exception {
		Method m = cls.getDeclaredMethod(name);
		m.setAccessible(true);
		m.invoke(null);
	}

	private static void invokePostFxFloat(Class<?> cls, String name, float val) throws Exception {
		Method m = cls.getDeclaredMethod(name, float.class);
		m.setAccessible(true);
		m.invoke(null, Float.valueOf(val));
	}

	private static JsonObject readPostFxStatus(Class<?> cls) throws Exception {
		Method m = cls.getDeclaredMethod("getShaderStatusJson");
		m.setAccessible(true);
		Object res = m.invoke(null);
		if (res instanceof JsonObject) {
			return (JsonObject) res;
		}
		if (res instanceof String) {
			return new JsonParser().parse((String) res).getAsJsonObject();
		}
		JsonObject obj = new JsonObject();
		obj.add("raw", new JsonPrimitive(String.valueOf(res)));
		return obj;
	}

	private static int copyFramebufferToTexture(int width, int height) {
		int tex = GL11.glGenTextures();
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
		GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
		return tex;
	}

	private static void blitTextureToScreen(int tex, int width, int height) {
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glOrtho(0.0D, 1.0D, 0.0D, 1.0D, -1.0D, 1.0D);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();

		GL11.glViewport(0, 0, width, height);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);

		GL11.glBegin(GL11.GL_QUADS);
		GL11.glTexCoord2f(0.0F, 0.0F);
		GL11.glVertex2f(0.0F, 0.0F);
		GL11.glTexCoord2f(1.0F, 0.0F);
		GL11.glVertex2f(1.0F, 0.0F);
		GL11.glTexCoord2f(1.0F, 1.0F);
		GL11.glVertex2f(1.0F, 1.0F);
		GL11.glTexCoord2f(0.0F, 1.0F);
		GL11.glVertex2f(0.0F, 1.0F);
		GL11.glEnd();

		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}

	private static void assertCleanGl(String stage) {
		int err = GL11.glGetError();
		if (err != GL11.GL_NO_ERROR) {
			throw new AssertionError("OpenGL error during " + stage + ": 0x" + Integer.toHexString(err));
		}
	}
}
