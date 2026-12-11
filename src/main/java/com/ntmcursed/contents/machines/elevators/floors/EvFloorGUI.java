package com.ntmcursed.contents.machines.elevators.floors;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EvFloorGUI extends GuiScreenLeafia {
	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/elevators/floor.png");
	private final EvFloorTE te;
	private GuiTextField field;
	private int click = 0;

	public EvFloorGUI(EvFloorTE te) {
		super();
		this.te = te;
		this.xSize = 66;
		this.ySize = 36;
	}

	@Override
	public void initGui() {
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		this.field = new GuiTextField(this.fontRendererObj, guiLeft + 7 + 12, guiTop + 15 + 4, 24 - 4, 10);
		this.field.setTextColor(0x5BBC00);
		this.field.setDisabledTextColour(0x499500);
		this.field.setEnableBackgroundDrawing(false);
		this.field.setMaxStringLength(2);
		this.field.setText(Integer.toString(te.floor));
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		super.onGuiClosed();
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		field.mouseClicked(mouseX, mouseY, mouseButton);
		if (mouseX - guiLeft >= 43 && mouseY - guiTop >= 13 && mouseX - guiLeft <= 43 + 18 && mouseY - guiTop <= 13 + 18) {
			if (mouseButton == 0 && click <= 0) {
				try {
					int floor = Integer.parseInt(field.getText());
					click = 20;
					playClick(1.0F);
					LeafiaPacket._start(te).__write(0, floor).__sendToServer();
					field.setText(Integer.toString(floor));
				} catch (NumberFormatException ignored) {
					playDenied();
				}
			}
		}
	}

	@Override
	protected void drawGuiScreenForegroundLayer(int i, int j) {
		String name = I18nUtil.resolveKey("gui.evfloor", te.floor);
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 4, 4210752);
	}

	@Override
	protected void drawGuiScreenBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (field.isFocused()) {
			drawTexturedModalRect(guiLeft + 7, guiTop + 15, 84, 0, 32, 14);
		}
		if (click > 0) {
			click--;
			drawTexturedModalRect(guiLeft + 43, guiTop + 13, 66, 0, 18, 18);
		}
		this.field.drawTextBox();
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (!this.field.textboxKeyTyped(typedChar, keyCode)) {
			super.keyTyped(typedChar, keyCode);
		}
	}
}
