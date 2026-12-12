package com.ntmcursed.contents.network.fluid.gauges;

import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class FluidDuctGaugeGUI extends GuiScreenLeafia {

	private GuiTextField field;
	private final FluidDuctGaugeTE te;

	public FluidDuctGaugeGUI(FluidDuctGaugeTE te) {
		this.te = te;
	}

	@Override
	public void initGui() {
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		this.buttonList.clear();
		field = new GuiTextField(this.fontRendererObj, this.width / 2 - 50, 100, 90, 20);
		field.setText(String.valueOf(te.maximum));
		field.setFocused(true);
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		try {
			LeafiaPacket._start(te).__write(0, Long.valueOf(Long.parseLong(field.getText()))).__sendToServer();
			playClick(1.0F);
		} catch (NumberFormatException ignored) {
			playDenied();
		}
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		field.updateCursorCounter();
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (field.textboxKeyTyped(typedChar, keyCode)) {
			return;
		}
		if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.thePlayer.closeScreen();
			return;
		}
		super.keyTyped(typedChar, keyCode);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		field.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		this.drawDefaultBackground();
		this.fontRendererObj.drawString("Gauge Max:", this.width / 2 - 50, 80, 0xA0A0A0);
		field.drawTextBox();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
