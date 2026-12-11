// SPDX-FileCopyrightText: 2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.opengl.GL11;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.tile.TilePulser;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

/** Keypad-locked pulser screen. Nothing but the keypad responds until the server accepts the code. */
public class GuiPulser extends GuiDfcBase {

	private static final ResourceLocation KEYPAD_SOUND = new ResourceLocation(CursedAddon.MODID, "ui.button.keypad");

	private static final int KEYPAD_X = 10;
	private static final int KEYPAD_Y = 18;
	private static final int KEYPAD_STRIDE = 10;
	private static final int KEYPAD_SIZE = 9;
	private static final int KEYPAD_COLUMNS = 3;
	private static final int KEYPAD_KEYS = 12;
	private static final int KEY_ENTER = 11;
	private static final int KEY_CLEAR = 12;

	/** The screen that is waiting for the server's answer to its code. */
	private static GuiPulser open;

	private final TilePulser pulser;
	private String code = "";
	private String auth = "";
	private boolean blocked;
	private boolean unlocked;

	public GuiPulser(InventoryPlayer inventory, TilePulser pulser) {
		super(new ContainerDfcPart(inventory, pulser), pulser, "gui_pulser", 176, 166);
		this.pulser = pulser;
		open = this;
	}

	/** Runs on the client thread when the server has judged the code that was sent. */
	public static void onAuth(boolean granted) {

		GuiPulser gui = open;
		if(gui == null) return;

		if(granted) {
			gui.playClick();
			gui.auth = gui.code;
			gui.unlocked = true;
		} else {
			gui.playDenied();
			gui.code = "";
		}

		gui.blocked = false;
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		if(open == this) open = null;
	}

	private int keyX(int key) {
		return KEYPAD_X + KEYPAD_STRIDE * (key % KEYPAD_COLUMNS);
	}

	private int keyY(int key) {
		return KEYPAD_Y + KEYPAD_STRIDE * (key / KEYPAD_COLUMNS);
	}

	private boolean overKey(int mouseX, int mouseY, int key) {
		return inside(mouseX, mouseY, keyX(key), keyY(key), KEYPAD_SIZE, KEYPAD_SIZE);
	}

	private void send(String key, boolean value) {
		NBTTagCompound data = new NBTTagCompound();
		data.setString("auth", auth);
		data.setBoolean(key, value);
		sendControl(data);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {

		super.drawScreen(mouseX, mouseY, partialTicks);

		if(!unlocked) return;

		drawElectricityInfo(this, mouseX, mouseY, guiLeft + 57, guiTop + 20, 16, 52, pulser.power, pulser.getMaxPower());

		if(inside(mouseX, mouseY, 7, 61, 18, 18)) {
			drawInfo(mouseX, mouseY, I18n.format(pulser.isOn ? "tile.dfc_pulser.gui.switch1.on" : "tile.dfc_pulser.gui.switch1.off"));
		}

		if(inside(mouseX, mouseY, 33, 63, 14, 14)) {
			drawInfo(mouseX, mouseY, EnumChatFormatting.RED + I18n.format("tile.dfc_pulser.gui.switch2"));
		}

		if(inside(mouseX, mouseY, 83, 17, 4, 35)) {
			float timeLeft = (DfcCoreState.DETONATION_TICKS - pulser.getDetonationTicks()) / 20.0F;
			if(pulser.isCharging()) timeLeft -= partialTicks / 20.0F;
			drawInfo(mouseX, mouseY, EnumChatFormatting.RED + String.format("%02.2fs", timeLeft));
		}

		if(pulser.getPulserCount() >= 1 && inside(mouseX, mouseY, 86, 59, 67, 16)) {
			int power = pulser.getPulserCount();
			String radius;
			if(power == 1) {
				radius = I18n.format("tile.dfc_pulser.gui.radius.minimal");
			} else {
				int blocks = 130 * (power - 1);
				if(power >= 5) blocks += 30 * (power - 8);
				if(power >= 8) blocks += 100 * (power - 8);
				radius = blocks + "m";
			}
			drawInfo(mouseX, mouseY, I18n.format("tile.dfc_pulser.gui.radius", radius));
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {

		drawTitle();

		String message = "";
		if(!pulser.hasCore()) message = I18n.format("tile.dfc_pulser.gui.status.connect");
		else if(!unlocked) message = I18n.format(pulser.codeSet ? "tile.dfc_pulser.gui.status.code" : "tile.dfc_pulser.gui.status.new", code);

		if(!message.isEmpty()) {
			fontRendererObj.drawStringWithShadow(message, xSize / 2 + 10 - fontRendererObj.getStringWidth(message) / 2, 41, 0xFFFFFF);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {

		super.mouseClicked(mouseX, mouseY, button);
		if(button != 0) return;

		if(inside(mouseX, mouseY, 7, 61, 18, 18)) {
			if(unlocked) {
				playClick();
				send("isOn", !pulser.isOn);
			} else {
				playDenied();
			}
		}

		if(inside(mouseX, mouseY, 33, 63, 14, 14)) {
			if(unlocked) {
				playClick();
				send("detonate", !pulser.isCharging());
			} else {
				playDenied();
			}
		}

		for(int i = 0; i < KEYPAD_KEYS; i++) {
			if(overKey(mouseX, mouseY, i) && !blocked) {
				if(unlocked) playDenied();
				else press(i + 1);
			}
		}
	}

	/** @param key 1-9 are the digits, 10 is zero, 11 submits the code and 12 clears it */
	private void press(int key) {

		if(key == KEY_ENTER) {
			if(code.isEmpty()) {
				playDenied();
				return;
			}
			blocked = true;
			NBTTagCompound data = new NBTTagCompound();
			data.setString("code", code);
			sendControl(data);
			return;
		}

		if(key == KEY_CLEAR) {
			code = "";
		} else if(code.length() < TilePulser.MAX_CODE_LENGTH) {
			code = code + (key == 10 ? 0 : key);
		} else {
			playDenied();
			return;
		}

		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(KEYPAD_SOUND, 1.0F));
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		if(!unlocked) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
			for(int i = 0; i < KEYPAD_KEYS; i++) {
				if(overKey(mouseX, mouseY, i)) drawTexturedModalRect(guiLeft + keyX(i), guiTop + keyY(i), keyX(i), keyY(i), KEYPAD_SIZE, KEYPAD_SIZE);
			}
		}

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		if(pulser.isOn) drawTexturedModalRect(guiLeft + 7, guiTop + 61, 192, 0, 18, 18);

		if(pulser.hasCore()) {

			if(pulser.isCharging()) drawTexturedModalRect(guiLeft + 33, guiTop + 63, 210, 0, 14, 14);

			// Only the highest tier lights up, the ones below it are dimmed
			int power = pulser.getPulserCount();
			if(power >= 8) {
				drawTexturedModalRect(guiLeft + 137, guiTop + 59, 240, 18, 16, 16);
				GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
			}
			if(power >= 5) {
				drawTexturedModalRect(guiLeft + 120, guiTop + 59, 224, 18, 16, 16);
				GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
			}
			if(power >= 2) {
				drawTexturedModalRect(guiLeft + 103, guiTop + 59, 208, 18, 16, 16);
				GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
			}
			if(power >= 1) drawTexturedModalRect(guiLeft + 86, guiTop + 59, 192, 18, 16, 16);

			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		}

		int detonation = pulser.getDetonationScaled(35);
		drawTexturedModalRect(guiLeft + 83, guiTop + 52 - detonation, 176, 87 - detonation, 4, detonation);

		int charge = (int) pulser.getPowerScaled(52);
		drawTexturedModalRect(guiLeft + 57, guiTop + 73 - charge, 176, 52 - charge, 16, charge);
	}
}
