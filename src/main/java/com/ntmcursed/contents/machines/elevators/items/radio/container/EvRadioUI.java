package com.ntmcursed.contents.machines.elevators.items.radio.container;

import com.hbm.util.EnumUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.EvRadioServerPacket;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem.ElevatorMusic;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class EvRadioUI extends GuiScreenLeafia {
	public int upOrdinal = -1;
	public int downOrdinal = -1;
	public int idleOrdinal = -1;
	public boolean loading = true;
	public static EvRadioUI instance;
	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/elevators/radio_main.png");

	private FiaUIRect changeUp;
	private FiaUIRect changeDown;
	private FiaUIRect changeIdle;
	private boolean screenSwitching = false;

	public EvRadioUI() {
		xSize = 256;
		ySize = 184;
		instance = this;
		if (CursedNet.wrapper != null) {
			CursedNet.wrapper.sendToServer(EvRadioServerPacket.requestSync());
		}
	}

	public EvRadioUI(int upOrdinal, int downOrdinal, int idleOrdinal) {
		xSize = 256;
		ySize = 184;
		instance = this;
		this.upOrdinal = upOrdinal;
		this.downOrdinal = downOrdinal;
		this.idleOrdinal = idleOrdinal;
		this.loading = false;
		sendSaveToServer();
	}

	public void applyServerSync(int upOrdinal, int downOrdinal, int idleOrdinal) {
		this.upOrdinal = upOrdinal;
		this.downOrdinal = downOrdinal;
		this.idleOrdinal = idleOrdinal;
		this.loading = false;
	}

	public void sendSaveToServer() {
		if (!loading && CursedNet.wrapper != null) {
			CursedNet.wrapper.sendToServer(EvRadioServerPacket.save(upOrdinal, downOrdinal, idleOrdinal));
		}
	}

	@Override
	public void initGui() {
		super.initGui();
		instance = this;
		changeUp = new FiaUIRect(this, 208, 19, 39, 12);
		changeDown = new FiaUIRect(this, 208, 73, 39, 12);
		changeIdle = new FiaUIRect(this, 208, 127, 39, 12);
	}

	private void selector(int target) {
		screenSwitching = true;
		playClick(1.0F);
		Minecraft.getMinecraft().displayGuiScreen(new EvRadioUIList(target, upOrdinal, downOrdinal, idleOrdinal));
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (loading) return;
		if (mouseButton == 0) {
			if (changeUp.isMouseIn(mouseX, mouseY)) selector(0);
			else if (changeDown.isMouseIn(mouseX, mouseY)) selector(1);
			else if (changeIdle.isMouseIn(mouseX, mouseY)) selector(2);
		}
	}

	@Override
	public void onGuiClosed() {
		if (instance == this) {
			instance = null;
		}
		if (screenSwitching) return;
		sendSaveToServer();
		super.onGuiClosed();
	}

	private void drawMusicInfo(int y, int ordinal) {
		if (ordinal < 0) return;
		ElevatorMusic music = EnumUtil.grabEnumSafely(ElevatorMusic.class, ordinal);
		fontRendererObj.drawString(music.name, 10, y + 1, 4210752);
		fontRendererObj.drawString("( " + music.artist + " )", 10, y + 1 + 12, 4210752);
	}

	@Override
	protected void drawGuiScreenForegroundLayer(int i, int j) {
		LeafiaGls.color(1, 1, 1);
		String name = I18n.format(Wave3ElevatorRegistrar.ev_radio.getUnlocalizedName() + ".name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
		drawMusicInfo(31, upOrdinal);
		drawMusicInfo(85, downOrdinal);
		drawMusicInfo(139, idleOrdinal);
	}

	@Override
	protected void drawGuiScreenBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		if (loading) LeafiaGls.color(0.9F, 0.9F, 0.9F);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (loading) {
			fontRendererObj.drawString(
					"Loading...",
					guiLeft + xSize / 2 - fontRendererObj.getStringWidth("Loading...") / 2,
					guiTop + ySize / 2 - 6,
					0xFFFFFF,
					true
			);
			LeafiaGls.color(1, 1, 1);
			return;
		}
		if (changeUp.isMouseIn(mouseX, mouseY)) drawTexturedModalByFiaRect(changeUp, 0, 184);
		if (changeDown.isMouseIn(mouseX, mouseY)) drawTexturedModalByFiaRect(changeDown, 0, 184);
		if (changeIdle.isMouseIn(mouseX, mouseY)) drawTexturedModalByFiaRect(changeIdle, 0, 184);
	}
}
