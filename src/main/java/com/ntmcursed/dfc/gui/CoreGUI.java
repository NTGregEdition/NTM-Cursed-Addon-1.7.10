// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import org.lwjgl.opengl.GL11;

import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.dfc.CoreStats;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

/** Core screen: both fuel tanks, the temperature, stabilization and energy gauges and the potential dial. */
public class CoreGUI extends GuiDfcBase {

	private static final String[] SI_PREFIXES = {"k", "M", "G", "T", "P", "E", "Z", "Y", "R", "Q"};
	private static final int GAUGE_WIDTH = 70;
	/** Full scale of the energy gauges; in the core's own energy units. */
	private static final double GAUGE_ENERGY = 100000.0D;
	/** The melting temperature bar holds each of its two frames for this many ticks. */
	private static final int FLASH_HALF_PERIOD = 4;

	private final TileEntityCore core;
	private final DfcCoreState state;
	/** The dial never quite reaches full scale and twitches a little, re-rolled every tick. */
	private float dialMax = 0.9F;

	public CoreGUI(InventoryPlayer inventory, TileEntityCore core) {
		super(new ContainerDfcCore(inventory, core), core, "gui_core", 176, 204);
		this.core = core;
		this.state = ((IDfcCore) core).dfcState();
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		dialMax = 0.9F + mc.theWorld.rand.nextFloat() * 0.08F;
	}

	/** Like an SI-prefixed "%01.3f" without the space; values below one are left unscaled. */
	private static String siNoSpace(double value) {
		int exponent = value > 0.0D ? (int) Math.min(Math.max(Math.floor(Math.log(value) / Math.log(1000.0D)), 0.0D), SI_PREFIXES.length) : 0;
		return String.format("%01.3f", value / Math.pow(1000.0D, exponent)) + (exponent == 0 ? "" : SI_PREFIXES[exponent - 1]);
	}

	private static int gauge(double fraction) {
		return (int) (GAUGE_WIDTH * MathHelper.clamp_double(fraction, 0.0D, 1.0D));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {

		super.drawScreen(mouseX, mouseY, partialTicks);

		core.tanks[0].renderTankInfo(this, mouseX, mouseY, guiLeft + 8, guiTop + 7, 16, 80);
		core.tanks[1].renderTankInfo(this, mouseX, mouseY, guiLeft + 152, guiTop + 7, 16, 80);

		String error = I18n.format("gui.dfc.core.error");

		String temperature = String.format("%01.1f", state.temperature) + "°C" + EnumChatFormatting.DARK_GRAY + " / " + state.meltingPoint;
		drawCustomInfoStat(mouseX, mouseY, guiLeft + 7, guiTop + 98, 70, 4, mouseX, mouseY,
				I18n.format("gui.dfc.core.temperature", state.temperature >= DfcCoreState.FAILSAFE_LEVEL ? error : temperature));

		drawCustomInfoStat(mouseX, mouseY, guiLeft + 7, guiTop + 102, 70, 4, mouseX, mouseY,
				I18n.format("gui.dfc.core.stabilization", Math.round(state.stabilization * 100.0D)));

		drawCustomInfoStat(mouseX, mouseY, guiLeft + 84, guiTop + 98, 70, 4, mouseX, mouseY,
				I18n.format("gui.dfc.core.energy", state.containedEnergy >= DfcCoreState.FAILSAFE_LEVEL ? error : siNoSpace(state.containedEnergy * 1000.0D) + "SPK"));

		drawCustomInfoStat(mouseX, mouseY, guiLeft + 84, guiTop + 102, 70, 4, mouseX, mouseY,
				I18n.format("gui.dfc.core.expelling", String.format("%01.3f", state.expellingEnergy / 1000.0D)));

		drawCustomInfoStat(mouseX, mouseY, guiLeft + 161, guiTop + 98, 8, 8, mouseX, mouseY,
				I18n.format("gui.dfc.core.potential", Math.round(state.potentialGain * 100.0D)));
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = title();
		fontRendererObj.drawString(name, xSize - 8 - fontRendererObj.getStringWidth(name), ySize - 96 + 2, TEXT_COLOR);
		drawInventoryLabel(false);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		if(state.temperature < state.meltingPoint) {
			drawTexturedModalRect(guiLeft + 7, guiTop + 98, 0, 204, gauge(state.temperature / state.meltingPoint), 4);
		} else {
			// Past the melting point the bar blinks between two frames
			long frame = (mc.theWorld.getTotalWorldTime() % 8L) / FLASH_HALF_PERIOD;
			drawTexturedModalRect(guiLeft + 7, guiTop + 98, 0, 224 + 4 * (int) frame, GAUGE_WIDTH, 4);
		}

		drawTexturedModalRect(guiLeft + 7, guiTop + 102, 0, 208, gauge((CoreStats.stabilizationDiv(state.stabilization) - 1.0D) / 10.0D), 4);
		drawTexturedModalRect(guiLeft + 84, guiTop + 98, 0, 216, gauge(state.containedEnergy / GAUGE_ENERGY), 4);
		drawTexturedModalRect(guiLeft + 84, guiTop + 102, 0, 220, gauge(state.expellingEnergy / GAUGE_ENERGY), 4);

		GL11.glPushMatrix();
		GL11.glTranslatef(guiLeft + 165, guiTop + 102, 0.0F);
		GL11.glScalef(0.4F, 0.4F, 1.0F);
		GL11.glRotatef((float) Math.min((state.potentialGain - 1.0D) / 9.0D, dialMax) * 360.0F, 0.0F, 0.0F, 1.0F);
		GL11.glTranslatef(-2.5F, -9.5F, 0.0F);
		drawTexturedModalRect(0, 0, 176, 0, 5, 12);
		GL11.glPopMatrix();

		if(state.hasCore) drawTexturedModalRect(guiLeft + 70, guiTop + 29, 220, 0, 36, 36);

		core.tanks[0].renderTank(guiLeft + 8, guiTop + 88, zLevel, 16, 80);
		core.tanks[1].renderTank(guiLeft + 152, guiTop + 88, zLevel, 16, 80);
	}
}
