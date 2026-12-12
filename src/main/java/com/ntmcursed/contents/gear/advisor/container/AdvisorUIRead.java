package com.ntmcursed.contents.gear.advisor.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.advisor.AdvisorItem.AdvisorSignalType;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import com.ntmcursed.init.Wave4GearRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SideOnly(Side.CLIENT)
public class AdvisorUIRead extends GuiScreenLeafia implements IAdvisorUI {
	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/items/advisor/ui/message.png");
	final String str;
	final int scr;
	FiaUIRect closeRect;
	boolean screenSwitching = false;

	public AdvisorUIRead(String message, int scroll) {
		AdvisorUI.instance = this;
		xSize = 195;
		ySize = 145;
		str = message;
		scr = scroll;
	}

	@Override
	public void initGui() {
		super.initGui();
		closeRect = new FiaUIRect(this, 8, 123, 48, 17);
	}

	void drawButton(String s, FiaUIRect rect) {
		int width = fontRendererObj.getStringWidth(s);
		fontRendererObj.drawString(s, rect.guiLeft + rect.x + rect.w / 2 - width / 2, rect.guiTop + rect.y + 5, 4210752);
	}

	@Override
	public void onGuiClosed() {
		if (screenSwitching) {
			return;
		}
		AdvisorUI.instance = null;
		Wave4GearPackets.sendAdvisorActionToServer(AdvisorSignalType.CLOSE, null, 0);
		super.onGuiClosed();
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			screenSwitching = true;
			Minecraft.getMinecraft().displayGuiScreen(new AdvisorUI(scr));
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (mouseButton == 0 && closeRect.isMouseIn(mouseX, mouseY)) {
			playClick(1.0F);
			screenSwitching = true;
			Minecraft.getMinecraft().displayGuiScreen(new AdvisorUI(scr));
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, f);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPushMatrix();
		GL11.glTranslated(guiLeft, guiTop, 0.0D);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glPopMatrix();
	}

	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = I18n.format(Wave4GearRegistrar.advisor.getUnlocalizedName() + ".name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
	}

	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (closeRect.isMouseIn(mouseX, mouseY)) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
			drawTexturedModalByFiaRect(closeRect, 8, 123);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		}
		List<String> text = new ArrayList<String>();
		for (String s : I18nUtil.autoBreak(fontRendererObj, str, 162 - 10)) {
			text.addAll(Arrays.asList(s.split("\\$")));
		}
		int i = 0;
		for (String s : text) {
			fontRendererObj.drawString(s, guiLeft + 8 + 5, guiTop + 17 + 5 + 11 * (i++), 0xa0a0a0, true);
		}
		drawButton(I18nUtil.resolveKey("item.advisor.gui.message.close"), closeRect);
	}
}
