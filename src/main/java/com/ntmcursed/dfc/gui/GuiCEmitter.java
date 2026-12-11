// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.input.Keyboard;

import com.hbm.util.BobMathUtil;
import com.ntmcursed.dfc.tile.TileCEmitter;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;

/** Creative booster screen: four editable outputs with a selector each and an on/off button. */
public class GuiCEmitter extends GuiDfcBase {

	private static final String[] PREFIXES = {"k", "M", "G", "T", "P", "E", "Z", "Y", "R", "Q"};

	private final TileCEmitter emitter;
	private final GuiTextField[] fields = new GuiTextField[TileCEmitter.PRESETS];
	/** What each field was last set to from the tile, so a value is only rewritten when the server changes it. */
	private final long[] shown = new long[TileCEmitter.PRESETS];
	private final String[] textOnFocus = new String[TileCEmitter.PRESETS];
	private int focused = -1;

	public GuiCEmitter(InventoryPlayer inventory, TileCEmitter emitter) {
		super(new ContainerDfcPart(inventory, emitter), emitter, "gui_cemitter", 176, 170);
		this.emitter = emitter;
	}

	@Override
	public void initGui() {

		super.initGui();
		Keyboard.enableRepeatEvents(true);

		for(int z = 0; z < fields.length; z++) {
			fields[z] = new GuiTextField(fontRendererObj, guiLeft + 12, guiTop + 20 + 14 * z, 29, 7);
			fields[z].setTextColor(0x5BBC00);
			fields[z].setDisabledTextColour(0x499500);
			fields[z].setEnableBackgroundDrawing(false);
			fields[z].setMaxStringLength(5);
			shown[z] = -1L;
		}

		focused = -1;
		syncFields();
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	/** Shortest whole-number form that fits the box, e.g. 20000000 becomes 20M. */
	private static String format(long joules) {

		int exponent = 0;
		long scaled = joules;
		while(scaled >= 1000L && exponent < PREFIXES.length) {
			scaled /= 1000L;
			exponent++;
		}

		return exponent == 0 ? Long.toString(scaled) : scaled + PREFIXES[exponent - 1];
	}

	/** @throws NumberFormatException when the text is not a number with an optional SI suffix */
	private static long parse(String text) {

		String trimmed = text.trim();
		if(trimmed.isEmpty()) throw new NumberFormatException("empty");

		String last = trimmed.substring(trimmed.length() - 1);
		for(int i = 0; i < PREFIXES.length; i++) {
			if(PREFIXES[i].equals(last)) {
				return (long) (Double.parseDouble(trimmed.substring(0, trimmed.length() - 1).trim()) * Math.pow(1000.0D, i + 1));
			}
		}

		return (long) Double.parseDouble(trimmed);
	}

	private void syncFields() {
		for(int z = 0; z < fields.length; z++) {
			if(!fields[z].isFocused() && shown[z] != emitter.joules[z]) {
				shown[z] = emitter.joules[z];
				fields[z].setText(format(shown[z]));
			}
		}
	}

	/** Sends the edited output once its field loses focus; fields that were not edited are left alone. */
	@Override
	public void updateScreen() {

		super.updateScreen();

		int now = -1;
		for(int z = 0; z < fields.length; z++) {
			if(fields[z].isFocused()) now = z;
		}

		if(focused != now) {
			if(focused != -1 && !fields[focused].getText().equals(textOnFocus[focused])) submit(focused);
			if(now != -1) textOnFocus[now] = fields[now].getText();
			focused = now;
		}

		syncFields();
	}

	private void submit(int index) {
		try {
			NBTTagCompound data = new NBTTagCompound();
			data.setLong("joules" + index, parse(fields[index].getText()));
			sendControl(data);
		} catch(NumberFormatException e) {
			// Garbled text is replaced by the tile's value on the next sync
			shown[index] = -1L;
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		drawCustomInfoStat(mouseX, mouseY, guiLeft + 81, guiTop + 14, 8, 39, mouseX, mouseY, I18n.format("gui.dfc.cemitter.output", BobMathUtil.getShortNumber(emitter.output())));
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {

		super.mouseClicked(mouseX, mouseY, button);

		for(int z = 0; z < fields.length; z++) {
			fields[z].mouseClicked(mouseX, mouseY, button);
			if(inside(mouseX, mouseY, 61, 17 + 14 * z, 11, 14)) {
				playClick();
				NBTTagCompound data = new NBTTagCompound();
				data.setInteger("selected", z);
				sendControl(data);
			}
		}

		if(inside(mouseX, mouseY, 76, 57, 18, 18)) {
			playClick();
			NBTTagCompound data = new NBTTagCompound();
			data.setBoolean("isOn", !emitter.isOn);
			sendControl(data);
		}
	}

	@Override
	protected void keyTyped(char typed, int keyCode) {

		if((keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) && focused != -1) {
			fields[focused].setFocused(false);
			return;
		}

		for(GuiTextField field : fields) {
			if(field.textboxKeyTyped(typed, keyCode)) return;
		}

		super.keyTyped(typed, keyCode);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		drawTitle();
		drawInventoryLabel(true);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		for(int z = 0; z < fields.length; z++) {
			if(fields[z].isFocused()) drawTexturedModalRect(guiLeft + 11, guiTop + 19 + 14 * z, 194, 0, 31, 9);
		}

		drawTexturedModalRect(guiLeft + 61, guiTop + 17 + 14 * emitter.selected, 194, 9, 10, 13);

		if(emitter.isOn) drawTexturedModalRect(guiLeft + 75, guiTop + 56, 176, 0, 18, 18);

		int watts = emitter.getWattsScaled(35);
		drawTexturedModalRect(guiLeft + 81, guiTop + 52 - watts, 176, 87 - watts, 4, watts);

		for(GuiTextField field : fields) field.drawTextBox();
	}
}
