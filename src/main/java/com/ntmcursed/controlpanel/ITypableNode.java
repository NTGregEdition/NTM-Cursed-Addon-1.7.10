package com.ntmcursed.controlpanel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public interface ITypableNode {
	@SideOnly(Side.CLIENT)
	float[] getValueBox();

	@SideOnly(Side.CLIENT)
	boolean isTyping();

	@SideOnly(Side.CLIENT)
	void startTyping();

	@SideOnly(Side.CLIENT)
	void stopTyping();

	@SideOnly(Side.CLIENT)
	void keyTyped(char c, int key);
}
