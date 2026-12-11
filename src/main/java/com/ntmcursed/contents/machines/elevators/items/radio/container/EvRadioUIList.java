package com.ntmcursed.contents.machines.elevators.items.radio.container;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem.ElevatorMusic;
import com.ntmcursed.dev.LeafiaUtil.ScrollUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class EvRadioUIList extends GuiScreenLeafia {
	public int upOrdinal;
	public int downOrdinal;
	public int idleOrdinal;
	public final int target;
	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/elevators/radio_change.png");

	private FiaUIRect scrollRect;
	private int scroll = 0;
	private boolean scrollin = false;
	private boolean screenSwitching = false;

	public EvRadioUIList(int target, int upOrdinal, int downOrdinal, int idleOrdinal) {
		xSize = 256;
		ySize = 184;
		this.target = target;
		this.upOrdinal = upOrdinal;
		this.downOrdinal = downOrdinal;
		this.idleOrdinal = idleOrdinal;
	}

	private int getMaxScroll() {
		return ElevatorMusic.values().length - 9;
	}

	@Override
	public void initGui() {
		super.initGui();
		scrollRect = new FiaUIRect(this, 236, 18, 12, 160);
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int i = -MathHelper.clamp_int(Mouse.getEventDWheel(), -1, 1);
		if (getMaxScroll() > 0) {
			scroll = MathHelper.clamp_int(scroll + i, 0, getMaxScroll());
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		if (button == 0) {
			if (scrollRect.isMouseIn(mouseX, mouseY)) {
				scrollin = true;
			}
			for (int i = scroll; i <= scroll + 8; i++) {
				if (i < ElevatorMusic.values().length + 1) {
					int x = guiLeft + 8;
					int y = guiTop + 17 + (i - scroll) * 18;
					boolean isHovered = mouseX >= x && mouseY >= y && mouseX < x + 223 && mouseY < y + 18;
					if (isHovered) {
						if (target == 0) upOrdinal = i - 1;
						else if (target == 1) downOrdinal = i - 1;
						else if (target == 2) idleOrdinal = i - 1;
						playClick(1.0F);
						goBack();
						return;
					}
				}
			}
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		super.mouseMovedOrUp(mouseX, mouseY, state);
		if (state == 0) {
			scrollin = false;
		}
	}

	@Override
	public void onGuiClosed() {
		if (screenSwitching) return;
		goBack();
	}

	private void goBack() {
		screenSwitching = true;
		Minecraft.getMinecraft().displayGuiScreen(new EvRadioUI(upOrdinal, downOrdinal, idleOrdinal));
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			goBack();
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawGuiScreenBackgroundLayer(f, mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, f);
		LeafiaGls.color(1, 1, 1);
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(guiLeft, guiTop, 0);
		this.drawGuiScreenForegroundLayer(mouseX, mouseY);
		LeafiaGls.popMatrix();
	}

	@Override
	protected void drawGuiScreenForegroundLayer(int i, int j) {
		String name = I18n.format(Wave3ElevatorRegistrar.ev_radio.getUnlocalizedName() + ".name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
	}

	@Override
	protected void drawGuiScreenBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int maxScroll = Math.max(getMaxScroll(), 0);
		scroll = MathHelper.clamp_int(scroll, 0, maxScroll);
		int scrollBarPos = 0;
		if (maxScroll > 0) {
			if (scrollin) {
				scroll = ScrollUtil._getScrollOffset(15, 160, mouseY - 18 - guiTop, maxScroll);
			}
			scrollBarPos = ScrollUtil.getScrollBarPos(15, 160, ScrollUtil._getScrollRatio(scroll, maxScroll));
		}
		drawTexturedModalRect(guiLeft + 236, guiTop + 18 + scrollBarPos, (maxScroll > 0) ? 0 : 12, 220, 12, 15);

		LeafiaGls.color(1, 1, 1);
		for (int i = scroll; i <= scroll + 8; i++) {
			if (i < ElevatorMusic.values().length + 1) {
				int x = guiLeft + 8;
				int drawY = guiTop + 17 + (i - scroll) * 18;
				String s = "None";
				if (i >= 1) {
					ElevatorMusic element = ElevatorMusic.values()[i - 1];
					s = element.artist + " - " + element.name;
				}
				boolean isHovered = mouseX >= x && mouseY >= drawY && mouseX < x + 223 && mouseY < drawY + 18;
				LeafiaGls.color(1, 1, 1);
				drawTexturedModalRect(x, drawY, 0, isHovered ? 202 : 184, 223, 18);
				LeafiaGls.color(1, 1, 1);
				fontRendererObj.drawString(s, x + 5, drawY + 5, 0xFFFFFF, true);
				Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
			}
		}
	}
}
