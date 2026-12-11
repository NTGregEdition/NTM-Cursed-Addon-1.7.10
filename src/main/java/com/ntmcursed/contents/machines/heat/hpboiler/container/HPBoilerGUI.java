package com.ntmcursed.contents.machines.heat.hpboiler.container;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.heat.hpboiler.HPBoilerTE;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class HPBoilerGUI extends LCEGuiInfoContainer {
	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ntmf/ngf_hpboiler/gui.png");

	private final HPBoilerTE entity;
	private GuiTextField field;
	private FiaUIRect button;
	private int saveButtonCooldown = 0;

	public HPBoilerGUI(InventoryPlayer invPlayer, HPBoilerTE entity) {
		super(new HPBoilerContainer(invPlayer, entity));
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 185;
	}

	@Override
	public void initGui() {
		super.initGui();
		button = new FiaUIRect(this, 88, 52, 18, 18);
		field = new GuiTextField(this.fontRendererObj, guiLeft + 72 + 9, guiTop + 36 + 4, 24, 10);
		field.setTextColor(0x5BBC00);
		field.setDisabledTextColour(0x499500);
		field.setEnableBackgroundDrawing(false);
		field.setText(Integer.toString(entity.compression));
		field.setMaxStringLength(2);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (field != null) {
			field.updateCursorCounter();
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		LeafiaClientUtil.renderTankInfo(entity.input, this, mouseX, mouseY, guiLeft + 44, guiTop + 17, 16, 52);
		LeafiaClientUtil.renderTankInfo(entity.output, this, mouseX, mouseY, guiLeft + 116, guiTop + 17, 16, 52);
		drawCustomInfoStat(mouseX, mouseY, guiLeft + 84, guiTop + 16, 8, 18, mouseX, mouseY, new String[]{entity.heat + " TU"});
		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int x, int y, int mouseButton) {
		super.mouseClicked(x, y, mouseButton);
		if (field != null) {
			field.mouseClicked(x, y, mouseButton);
		}
		if (mouseButton == 0 && button != null && button.isMouseIn(x, y) && saveButtonCooldown <= 0) {
			try {
				int value = Integer.parseInt(field.getText());
				if (value <= 0) {
					playDenied();
					return;
				}
				LeafiaPacket._start(entity).__write(0, value).__sendToServer();
				playClick(1.0F);
				saveButtonCooldown = 20;
			} catch (NumberFormatException ignored) {
				playDenied();
			}
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = this.entity.hasCustomInventoryName() ? this.entity.getInventoryName() : I18n.format(this.entity.getName());
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int heatpx = entity.heatReq > 0 ? Math.min(entity.heat * 16 / entity.heatReq, 16) : 0;
		drawTexturedModalRect(guiLeft + 85, guiTop + 17 + 16 - heatpx, 194, 14 + 16 - heatpx, 6, heatpx);
		if (saveButtonCooldown > 0) {
			drawTexturedModalRect(guiLeft + 88, guiTop + 52, 176, 14, 18, 18);
			saveButtonCooldown--;
		}
		if (field != null) {
			if (field.isFocused()) {
				drawTexturedModalRect(guiLeft + 72, guiTop + 36, 176, 0, 32, 14);
			}
			field.drawTextBox();
		}
		entity.input.renderTank(guiLeft + 44, guiTop + 17 + 52, zLevel, 16, 52);
		entity.output.renderTank(guiLeft + 116, guiTop + 17 + 52, zLevel, 16, 52);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (field != null && field.textboxKeyTyped(typedChar, keyCode)) {
			return;
		}
		super.keyTyped(typedChar, keyCode);
	}
}
