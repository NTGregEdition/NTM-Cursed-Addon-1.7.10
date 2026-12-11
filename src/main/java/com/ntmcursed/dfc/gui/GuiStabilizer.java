// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.input.Keyboard;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.ntmcursed.dfc.IDfcStabilizer;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.MathHelper;

/** Stabilizer screen in the NTM 1.12 layout: power gauge on the left, lens holder, wattage display and save button. */
public class GuiStabilizer extends GuiDfcBase {

	private static final int SAVE_FLASH_TICKS = 20;

	private final TileEntityCoreStabilizer stabilizer;
	private GuiTextField field;
	private int saveFlash;

	public GuiStabilizer(InventoryPlayer inventory, TileEntityCoreStabilizer stabilizer) {
		super(new ContainerDfcStabilizer(inventory, stabilizer), stabilizer, "gui_stabilizer", 176, 170);
		this.stabilizer = stabilizer;
	}

	@Override
	public void initGui() {

		super.initGui();
		Keyboard.enableRepeatEvents(true);

		field = new GuiTextField(fontRendererObj, guiLeft + 60, guiTop + 62, 24, 10);
		field.setTextColor(0x148EC2);
		field.setDisabledTextColour(0x0A6C94);
		field.setEnableBackgroundDrawing(false);
		field.setMaxStringLength(3);
		field.setText(String.valueOf(stabilizer.watts));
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
		drawElectricityInfo(this, mouseX, mouseY, guiLeft + 13, guiTop + 20, 16, 52, stabilizer.power, stabilizer.getMaxPower());
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {

		super.mouseClicked(mouseX, mouseY, button);
		field.mouseClicked(mouseX, mouseY, button);

		if(saveFlash == 0 && inside(mouseX, mouseY, 115, 55, 18, 18)) {
			try {
				int watts = MathHelper.clamp_int((int) Double.parseDouble(field.getText()), 1, 100);
				field.setText(Integer.toString(watts));
				playClick();
				PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(stabilizer.xCoord, stabilizer.yCoord, stabilizer.zCoord, watts, 0));
				saveFlash = SAVE_FLASH_TICKS;
			} catch(NumberFormatException e) {
				// Garbled text is simply not saved
			}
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

		if(field.isFocused()) drawTexturedModalRect(guiLeft + 53, guiTop + 58, 192, 0, 32, 14);

		int watts = MathHelper.clamp_int(stabilizer.watts, 0, 100) * 35 / 100;
		drawTexturedModalRect(guiLeft + 81, guiTop + 52 - watts, 176, 87 - watts, 4, watts);

		int power = (int) stabilizer.getPowerScaled(52);
		drawTexturedModalRect(guiLeft + 13, guiTop + 73 - power, 176, 52 - power, 16, power);

		if(((IDfcStabilizer) stabilizer).dfcActive()) {
			drawTexturedModalRect(guiLeft + 43, guiTop + 33, 0, 170, 25, 2);
			drawTexturedModalRect(guiLeft + 149, guiTop + 33, 176, 87, 80, 3);
		}

		if(saveFlash > 0) drawTexturedModalRect(guiLeft + 115, guiTop + 56, 192, 14, 18, 18);

		field.drawTextBox();
	}
}
