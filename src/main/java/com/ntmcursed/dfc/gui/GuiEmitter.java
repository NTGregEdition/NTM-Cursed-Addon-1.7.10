// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.input.Keyboard;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.util.BobMathUtil;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.MathHelper;

/** Standard booster screen in Leafia's layout: coolant and power gauges side by side, wattage display, beam strip. */
public class GuiEmitter extends GuiDfcBase {

	private static final int SAVE_FLASH_TICKS = 20;

	private final TileEntityCoreEmitter emitter;
	private GuiTextField field;
	private int saveFlash;

	public GuiEmitter(InventoryPlayer inventory, TileEntityCoreEmitter emitter) {
		super(new ContainerDfcEmitter(inventory, emitter), emitter, "gui_emitter", 176, 170);
		this.emitter = emitter;
	}

	@Override
	public void initGui() {

		super.initGui();
		Keyboard.enableRepeatEvents(true);

		field = new GuiTextField(fontRendererObj, guiLeft + 88, guiTop + 62, 24, 10);
		field.setTextColor(0x5BBC00);
		field.setDisabledTextColour(0x499500);
		field.setEnableBackgroundDrawing(false);
		field.setMaxStringLength(3);
		field.setText(String.valueOf(emitter.watts));
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if(saveFlash > 0) saveFlash--;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {

		super.drawScreen(mouseX, mouseY, partialTicks);

		emitter.tank.renderTankInfo(this, mouseX, mouseY, guiLeft + 13, guiTop + 21, 16, 52);
		drawElectricityInfo(this, mouseX, mouseY, guiLeft + 49, guiTop + 21, 16, 52, emitter.power, TileEntityCoreEmitter.maxPower);
		drawCustomInfoStat(mouseX, mouseY, guiLeft + 79, guiTop + 14, 8, 39, mouseX, mouseY, I18n.format("gui.dfc.cemitter.output", BobMathUtil.getShortNumber(emitter.prev)));
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {

		super.mouseClicked(mouseX, mouseY, button);
		field.mouseClicked(mouseX, mouseY, button);

		if(saveFlash == 0 && inside(mouseX, mouseY, 124, 56, 18, 18)) {
			try {
				int watts = MathHelper.clamp_int((int) Double.parseDouble(field.getText()), 1, 100);
				field.setText(Integer.toString(watts));
				playClick();
				PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(emitter.xCoord, emitter.yCoord, emitter.zCoord, watts, 0));
				saveFlash = SAVE_FLASH_TICKS;
			} catch(NumberFormatException e) {
				// Garbled text is simply not saved
			}
		}

		if(inside(mouseX, mouseY, 151, 56, 18, 18)) {
			playClick();
			PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(emitter.xCoord, emitter.yCoord, emitter.zCoord, 0, 1));
		}
	}

	@Override
	protected void keyTyped(char typed, int keyCode) {
		if(!field.textboxKeyTyped(typed, keyCode)) super.keyTyped(typed, keyCode);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		drawTitle();
		drawInventoryLabel(true);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		if(field.isFocused()) drawTexturedModalRect(guiLeft + 81, guiTop + 58, 210, 0, 32, 14);
		if(emitter.isOn) drawTexturedModalRect(guiLeft + 151, guiTop + 56, 192, 0, 18, 18);
		if(saveFlash > 0) drawTexturedModalRect(guiLeft + 124, guiTop + 56, 192, 18, 18, 18);

		int watts = MathHelper.clamp_int(emitter.watts, 0, 100) * 35 / 100;
		drawTexturedModalRect(guiLeft + 81, guiTop + 52 - watts, 176, 87 - watts, 4, watts);

		int power = (int) emitter.getPowerScaled(52);
		drawTexturedModalRect(guiLeft + 49, guiTop + 73 - power, 176, 52 - power, 16, power);

		if(emitter.isOn && emitter.power > 500000L) drawTexturedModalRect(guiLeft + 149, guiTop + 33, 176, 87, 80, 3);

		field.drawTextBox();

		emitter.tank.renderTank(guiLeft + 13, guiTop + 73, zLevel, 16, 52);
	}
}
