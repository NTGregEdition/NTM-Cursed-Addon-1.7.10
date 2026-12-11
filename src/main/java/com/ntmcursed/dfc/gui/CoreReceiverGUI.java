// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.input.Keyboard;

import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.util.BobMathUtil;
import com.ntmcursed.dfc.IDfcReceiver;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

/** Absorber screen: tank and power readouts, the share of the core's output it draws and its overheat. */
public class CoreReceiverGUI extends GuiDfcBase {

	private static final int SAVE_COOLDOWN_TICKS = 20;
	/** Ticks of intake the output readout is averaged over: one second. */
	private static final int WINDOW = 20;
	/** HE that NTM's absorber produces per joule it receives. */
	private static final long HE_PER_SPARK = 5000L;

	private final TileEntityCoreReceiver receiver;
	private final IDfcReceiver dfc;
	private final long[] recent = new long[WINDOW];
	private int needle;
	private int saveCooldown;
	private GuiTextField field;

	public CoreReceiverGUI(InventoryPlayer inventory, TileEntityCoreReceiver receiver) {
		super(new ContainerDfcReceiver(inventory, receiver), receiver, "gui_receiver", 205, 167);
		this.receiver = receiver;
		this.dfc = (IDfcReceiver) receiver;
	}

	@Override
	public void initGui() {

		super.initGui();
		Keyboard.enableRepeatEvents(true);

		field = new GuiTextField(fontRendererObj, guiLeft + 15, guiTop + 71, 24, 10);
		field.setTextColor(0x5BBC00);
		field.setDisabledTextColour(0x499500);
		field.setEnableBackgroundDrawing(false);
		field.setMaxStringLength(3);
		field.setText(percent(dfc.dfcLevel()));
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}

	private static String percent(double level) {
		return Integer.toString((int) Math.round(level * 100.0D));
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		recent[needle] = Math.max(dfc.dfcReceived() - dfc.dfcRelayed(), 0L);
		needle = (needle + 1) % WINDOW;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		receiver.tank.renderTankInfo(this, mouseX, mouseY, guiLeft + 10, guiTop + 5, 16, 52);
		drawCustomInfoStat(mouseX, mouseY, guiLeft + 46, guiTop + 6, 16, 52, mouseX, mouseY, BobMathUtil.getShortNumber(receiver.power) + "HE");
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {

		super.mouseClicked(mouseX, mouseY, button);
		field.mouseClicked(mouseX, mouseY, button);

		if(button == 0 && saveCooldown <= 0 && inside(mouseX, mouseY, 51, 66, 17, 17)) {
			try {
				double level = MathHelper.clamp_double(Double.parseDouble(field.getText()) / 100.0D, 0.0D, 1.0D);
				field.setText(percent(level));
				NBTTagCompound data = new NBTTagCompound();
				data.setDouble("level", level);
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
		if(!field.textboxKeyTyped(typed, keyCode)) super.keyTyped(typed, keyCode);
	}

	private void drawRow(String label, String value, int labelX, int y, int color) {
		fontRendererObj.drawString(label, labelX - fontRendererObj.getStringWidth(label) / 2, y, TEXT_COLOR);
		fontRendererObj.drawString(value, 190 - fontRendererObj.getStringWidth(value), y, color);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {

		String name = title();
		fontRendererObj.drawString(name, 114 - fontRendererObj.getStringWidth(name) / 2, 7, TEXT_COLOR);

		long perSecond = 0L;
		for(long joules : recent) perSecond += joules;

		drawRow(I18n.format("gui.dfc.receiver.input"), BobMathUtil.getShortNumber(dfc.dfcReceived()) + "SPK", 103, 21, 0x4EB3DB);
		drawRow(I18n.format("gui.dfc.receiver.relaying"), BobMathUtil.getShortNumber(dfc.dfcRelayed()) + "SPK", 103, 41, 0x4EB3DB);
		drawRow(I18n.format("gui.dfc.receiver.output"), BobMathUtil.getShortNumber(perSecond * HE_PER_SPARK) + "HE/s", 98, 61, 0xD84EDB);

		String inventory = I18n.format("container.inventory");
		fontRendererObj.drawString(inventory, xSize - 8 - fontRendererObj.getStringWidth(inventory), ySize - 96 + 2 + 2, TEXT_COLOR);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		int level = (int) Math.round(35.0D * dfc.dfcLevel());
		drawTexturedModalRect(guiLeft + 192 - level, guiTop + 9, 256 - level, 32, level, 4);

		if(field.isFocused()) drawTexturedModalRect(guiLeft + 7, guiTop + 67, 221, 0, 32, 14);

		if(saveCooldown > 0) {
			saveCooldown--;
			drawTexturedModalRect(guiLeft + 50, guiTop + 65, 221, 14, 18, 18);
		}

		int power = (int) (MathHelper.clamp_double(dfc.dfcReceived() / (double) IDfcReceiver.STRESS_JOULES, 0.0D, 1.0D) * 52.0D);
		drawTexturedModalRect(guiLeft + 46, guiTop + 58 - power, 205, 52 - power, 16, power);

		field.drawTextBox();
		receiver.tank.renderTank(guiLeft + 10, guiTop + 58, zLevel, 16, 52);
	}
}
