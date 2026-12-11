package com.ntmcursed.dev.gui;

import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import java.util.Arrays;
import java.util.List;

@SideOnly(Side.CLIENT)
public abstract class LCEGuiInfoContainer extends GuiInfoContainer {
	private static final ResourceLocation UI_CLICK = new ResourceLocation("gui.button.press");

	public boolean clickDown = false;

	public LCEGuiInfoContainer(Container container) {
		super(container);
	}

	protected void playClick(float pitch) {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(UI_CLICK, pitch));
	}

	protected void playDenied() {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(UI_CLICK, 0.5F));
	}

	protected void drawTexturedModalByFiaRect(FiaUIRect rect, int tx, int ty) {
		drawTexturedModalRect(rect.guiLeft + rect.x, rect.guiTop + rect.y, tx, ty, rect.w, rect.h);
	}

	public void drawFluidInfo(String[] text, int x, int y) {
		this.func_146283_a(Arrays.asList(text), x, y);
	}

	public void drawFluidInfo(List<String> text, int x, int y) {
		this.func_146283_a(text, x, y);
	}

	public void drawElectricityInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, long power, long maxPower) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			gui.drawFluidInfo(new String[]{BobMathUtil.getShortNumber(power) + "/" + BobMathUtil.getShortNumber(maxPower) + "HE"}, mouseX, mouseY);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		clickDown = true;
		super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		if (state >= 0) {
			clickDown = false;
		}
		super.mouseMovedOrUp(mouseX, mouseY, state);
	}
}
