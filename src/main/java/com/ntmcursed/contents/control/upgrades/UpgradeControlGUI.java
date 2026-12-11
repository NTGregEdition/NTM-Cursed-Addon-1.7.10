package com.ntmcursed.contents.control.upgrades;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.control.upgrades.AddonUpgradeItem.ControlUpgradeFreqPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class UpgradeControlGUI extends GuiScreenLeafia {
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/gui/upgrade_control.png");
	protected GuiTextField frequency;
	public String defaultFreq;

	private static final int TEXT_COLOR = 0x00FF00;
	private static final int DISABLED_TEXT_COLOR = 0x00FF00;

	public UpgradeControlGUI(String defaultFreq) {
		this.xSize = 125;
		this.ySize = 42;
		this.defaultFreq = defaultFreq != null ? defaultFreq : "";
	}

	@Override
	public void initGui() {
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		int oX = 4;
		int oY = 4;
		this.frequency = new GuiTextField(this.fontRendererObj, guiLeft + 25 + oX, guiTop + 18 + oY, 90 - oX * 2, 14);
		this.frequency.setTextColor(TEXT_COLOR);
		this.frequency.setDisabledTextColour(DISABLED_TEXT_COLOR);
		this.frequency.setEnableBackgroundDrawing(false);
		this.frequency.setMaxStringLength(10);
		this.frequency.setText(defaultFreq);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (this.frequency != null) {
			this.frequency.updateCursorCounter();
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		this.drawDefaultBackground();
		this.drawGuiContainerBackgroundLayer();
		super.drawScreen(mouseX, mouseY, partialTicks);
		GL11.glDisable(GL11.GL_LIGHTING);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	private void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = I18nUtil.resolveKey("item.upgrade_control.name");
		this.fontRendererObj.drawString(
			name,
			this.guiLeft + this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2,
			this.guiTop + 6,
			0x404040
		);
	}

	private void drawGuiContainerBackgroundLayer() {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (this.frequency != null) {
			this.frequency.drawTextBox();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (this.frequency != null) {
			this.frequency.mouseClicked(mouseX, mouseY, mouseButton);
		}
	}

	@Override
	protected void keyTyped(char c, int key) {
		if (this.frequency != null && this.frequency.textboxKeyTyped(c, key)) {
			return;
		}
		super.keyTyped(c, key);
	}

	@Override
	public void onGuiClosed() {
		if (this.frequency != null) {
			LeafiaCustomPacket.__start(new ControlUpgradeFreqPacket(this.frequency.getText())).__sendToServer();
		}
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
}
