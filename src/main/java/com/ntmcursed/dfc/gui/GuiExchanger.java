// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.input.Keyboard;

import com.ntmcursed.dfc.tile.TileExchanger;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;

/** Heat exchanger screen: amount and delay apply as you type, compression is applied with the save button. */
public class GuiExchanger extends GuiDfcBase {

	private static final int AMOUNT = 0;
	private static final int DELAY = 1;
	private static final int COMPRESSION = 2;
	private static final int SAVE_COOLDOWN_TICKS = 20;

	private final TileExchanger exchanger;
	private final GuiTextField[] fields = new GuiTextField[3];
	/** What the fields were last set to from the tile, so a typed value is only replaced when the server disagrees. */
	private final int[] shown = new int[3];
	private int saveCooldown;

	public GuiExchanger(InventoryPlayer inventory, TileExchanger exchanger) {
		super(new ContainerDfcPart(inventory, exchanger), exchanger, "gui_exchanger", 176, 184);
		this.exchanger = exchanger;
	}

	@Override
	public void initGui() {

		super.initGui();
		Keyboard.enableRepeatEvents(true);

		fields[AMOUNT] = new GuiTextField(fontRendererObj, guiLeft + 74, guiTop + 28, 30, 10);
		fields[DELAY] = new GuiTextField(fontRendererObj, guiLeft + 74, guiTop + 46, 24, 10);
		fields[COMPRESSION] = new GuiTextField(fontRendererObj, guiLeft + 90, guiTop + 72, 24, 10);

		for(GuiTextField field : fields) {
			field.setTextColor(0x5BBC00);
			field.setDisabledTextColour(0x499500);
			field.setEnableBackgroundDrawing(false);
			field.setText("0");
		}

		fields[AMOUNT].setMaxStringLength(5);
		fields[DELAY].setMaxStringLength(4);
		fields[COMPRESSION].setMaxStringLength(2);
		shown[AMOUNT] = shown[DELAY] = shown[COMPRESSION] = 0;
		syncFields();
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	private void syncFields() {
		sync(AMOUNT, exchanger.amountToHeat);
		sync(DELAY, exchanger.tickDelay);
		sync(COMPRESSION, exchanger.compression);
	}

	private void sync(int index, int value) {
		if(shown[index] != value) {
			shown[index] = value;
			fields[index].setText(Integer.toString(value));
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {

		super.drawScreen(mouseX, mouseY, partialTicks);

		exchanger.input.renderTankInfo(this, mouseX, mouseY, guiLeft + 24, guiTop + 30, 16, 52);
		exchanger.output.renderTankInfo(this, mouseX, mouseY, guiLeft + 136, guiTop + 30, 16, 52);

		if(inside(mouseX, mouseY, 70, 22, 36, 18)) drawInfo(mouseX, mouseY, I18n.format("gui.heatex.amount"));
		if(inside(mouseX, mouseY, 70, 40, 36, 18)) drawInfo(mouseX, mouseY, I18n.format("gui.heatex.cycle"));
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {

		super.mouseClicked(mouseX, mouseY, button);

		for(GuiTextField field : fields) field.mouseClicked(mouseX, mouseY, button);

		if(button == 0 && saveCooldown == 0 && inside(mouseX, mouseY, 115, 66, 18, 18)) {
			try {
				int value = Integer.parseInt(fields[COMPRESSION].getText());
				if(value <= 0) {
					playDenied();
					return;
				}
				NBTTagCompound data = new NBTTagCompound();
				data.setInteger("compression", value);
				sendControl(data);
				playClick();
				saveCooldown = SAVE_COOLDOWN_TICKS;
			} catch(NumberFormatException e) {
				playDenied();
			}
		}
	}

	@Override
	protected void keyTyped(char typed, int keyCode) {

		for(GuiTextField field : fields) {
			if(field.textboxKeyTyped(typed, keyCode)) {
				sendTyped(AMOUNT, "amount");
				sendTyped(DELAY, "delay");
				return;
			}
		}

		super.keyTyped(typed, keyCode);
	}

	/** Sends a field's number to the server while it is being edited; half-typed text is skipped. */
	private void sendTyped(int index, String key) {

		if(!fields[index].isFocused()) return;

		try {
			NBTTagCompound data = new NBTTagCompound();
			data.setInteger(key, Integer.parseInt(fields[index].getText()));
			sendControl(data);
		} catch(NumberFormatException ignored) {
			// An empty or partial field has nothing to send yet
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		drawTitle();
		drawInventoryLabel(false);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		if(saveCooldown > 0) {
			saveCooldown--;
			drawTexturedModalRect(guiLeft + 115, guiTop + 66, 176, 14, 18, 18);
		}

		if(fields[AMOUNT].isFocused()) drawTexturedModalRect(guiLeft + 72, guiTop + 24, 176, 0, 32, 14);
		if(fields[DELAY].isFocused()) drawTexturedModalRect(guiLeft + 72, guiTop + 42, 176, 0, 32, 14);
		if(fields[COMPRESSION].isFocused()) drawTexturedModalRect(guiLeft + 81, guiTop + 68, 176, 0, 32, 14);

		for(GuiTextField field : fields) field.drawTextBox();

		exchanger.input.renderTank(guiLeft + 24, guiTop + 31 + 52, zLevel, 16, 52);
		exchanger.output.renderTank(guiLeft + 136, guiTop + 31 + 52, zLevel, 16, 52);

		syncFields();
	}
}
