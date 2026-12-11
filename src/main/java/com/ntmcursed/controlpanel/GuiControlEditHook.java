package com.ntmcursed.controlpanel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Extension hook for extra {@link SubElement} screens and node actions (used by the Phase 3B IC10 editor).
 */
@SideOnly(Side.CLIENT)
public interface GuiControlEditHook {

	void onInitGui(GuiControlEdit gui);

	void onHandleMouseInput(GuiControlEdit gui);

	void onNodeElementPressed(GuiControlEdit gui, NodeElement element);
}
