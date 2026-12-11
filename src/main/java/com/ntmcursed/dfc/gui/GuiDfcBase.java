// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.TileEntityMachineBase;
import com.ntmcursed.CursedAddon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/** Base of the DFC screens: Leafia's background texture, her title/label placement and click sounds. */
public abstract class GuiDfcBase extends GuiInfoContainer {

	protected static final int TEXT_COLOR = 0x404040;

	private static final ResourceLocation CLICK = new ResourceLocation("gui.button.press");
	private static final ResourceLocation DENIED = new ResourceLocation(CursedAddon.MODID, "ui.button.invalid");

	protected final TileEntityMachineBase machine;
	private final ResourceLocation texture;

	/** @param texture file name under textures/gui/dfc without the extension */
	protected GuiDfcBase(Container container, TileEntityMachineBase machine, String texture, int width, int height) {
		super(container);
		this.machine = machine;
		this.texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/dfc/" + texture + ".png");
		this.xSize = width;
		this.ySize = height;
	}

	protected void sendControl(NBTTagCompound data) {
		PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, machine.xCoord, machine.yCoord, machine.zCoord));
	}

	/** @param x left edge relative to the panel */
	protected boolean inside(int mouseX, int mouseY, int x, int y, int width, int height) {
		return guiLeft + x <= mouseX && mouseX < guiLeft + x + width && guiTop + y <= mouseY && mouseY < guiTop + y + height;
	}

	protected void playClick() {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(CLICK, 1.0F));
	}

	protected void playDenied() {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(DENIED, 1.0F));
	}

	protected String title() {
		String name = machine.getInventoryName();
		return machine.hasCustomInventoryName() ? name : I18n.format(name).trim();
	}

	protected void drawTitle() {
		fontRendererObj.drawString(title(), xSize / 2 - fontRendererObj.getStringWidth(title()) / 2, 6, TEXT_COLOR);
	}

	protected void drawInventoryLabel(boolean rightAligned) {
		String label = I18n.format("container.inventory");
		int x = rightAligned ? xSize - 8 - fontRendererObj.getStringWidth(label) : 8;
		fontRendererObj.drawString(label, x, ySize - 96 + 2, TEXT_COLOR);
	}

	/** Draws the whole panel texture and leaves the texture bound for the bars and highlights drawn on top. */
	protected void drawPanel() {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
	}
}
