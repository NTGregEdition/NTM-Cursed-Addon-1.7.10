// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.gui;

import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.IDfcCore;

import net.minecraft.entity.player.InventoryPlayer;

/** Injector screen: both fuel tanks, with a glow in the middle that follows the state of the core it feeds. */
public class GuiInjector extends GuiDfcBase {

	private static final double HOT_TEMPERATURE = 100.0D;
	private static final double WHITE_HOT_TEMPERATURE = 1500.0D;

	private final TileEntityCoreInjector injector;

	public GuiInjector(InventoryPlayer inventory, TileEntityCoreInjector injector) {
		super(new ContainerDfcInjector(inventory, injector), injector, "gui_injector", 176, 166);
		this.injector = injector;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		injector.tanks[0].renderTankInfo(this, mouseX, mouseY, guiLeft + 35, guiTop + 16, 16, 52);
		injector.tanks[1].renderTankInfo(this, mouseX, mouseY, guiLeft + 125, guiTop + 16, 16, 52);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		drawTitle();
		drawInventoryLabel(false);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {

		drawPanel();

		TileEntityCore core = ((IDfcComponent) injector).dfcAim().core;
		if(core != null) {
			double temperature = ((IDfcCore) core).dfcState().temperature;
			if(temperature >= WHITE_HOT_TEMPERATURE) drawTexturedModalRect(guiLeft + 53, guiTop + 15, 176, 87, 70, 70);
			else if(temperature >= HOT_TEMPERATURE) drawTexturedModalRect(guiLeft + 53, guiTop + 15, 176, 29, 70, 57);
			else if(core.tanks[0].getFill() > 0 && core.tanks[1].getFill() > 0) drawTexturedModalRect(guiLeft + 72, guiTop + 36, 176, 0, 32, 28);
		}

		injector.tanks[0].renderTank(guiLeft + 35, guiTop + 69, zLevel, 16, 52);
		injector.tanks[1].renderTank(guiLeft + 125, guiTop + 69, zLevel, 16, 52);
	}
}
