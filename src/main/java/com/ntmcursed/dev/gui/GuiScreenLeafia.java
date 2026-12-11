package com.ntmcursed.dev.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiScreenLeafia extends GuiScreen {
	private static final ResourceLocation UI_CLICK = new ResourceLocation("gui.button.press");

	public int xSize = 176;
	public int ySize = 166;
	public int guiLeft;
	public int guiTop;

	protected void drawTexturedModalByFiaRect(FiaUIRect rect, int tx, int ty) {
		drawTexturedModalRect(rect.guiLeft + rect.x, rect.guiTop + rect.y, tx, ty, rect.w, rect.h);
	}

	protected void playClick(float pitch) {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(UI_CLICK, pitch));
	}

	protected void playDenied() {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(UI_CLICK, 0.5F));
	}

	@Override
	public void initGui() {
		super.initGui();
		this.guiLeft = (this.width - this.xSize) / 2;
		this.guiTop = (this.height - this.ySize) / 2;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawGuiScreenBackgroundLayer(partialTicks, mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, partialTicks);
		GL11.glPushMatrix();
		GL11.glTranslated(guiLeft, guiTop, 0);
		drawGuiScreenForegroundLayer(mouseX, mouseY);
		GL11.glPopMatrix();
	}

	protected void drawGuiScreenForegroundLayer(int mouseX, int mouseY) {}
	protected void drawGuiScreenBackgroundLayer(float partialTicks, int mouseX, int mouseY) {}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.thePlayer.closeScreen();
		}
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
}
