package com.ntmcursed.contents.gear.advisor.container;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.advisor.AdvisorItem.AdvisorSignalType;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import com.ntmcursed.init.Wave4GearRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class AdvisorSubUIBackup extends GuiScreenLeafia implements IAdvisorUI {
	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/items/advisor/ui/main.png");
	final int scr;
	boolean screenSwitching = false;

	public AdvisorSubUIBackup(int scroll) {
		AdvisorUI.instance = this;
		xSize = 195;
		ySize = 145;
		scr = scroll;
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
	}
}
