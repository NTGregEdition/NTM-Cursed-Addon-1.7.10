package com.ntmcursed.init;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class LeafiaKeybinds {

	@SideOnly(Side.CLIENT)
	public static void register() {
		Local.register();
	}

	@SideOnly(Side.CLIENT)
	public static class Local {
		public static final String category = "key.categories.leafia";
		public static final KeyBinding laserKey = new KeyBinding(category + ".laser", Keyboard.KEY_R, category);

		public static void register() {
			ClientRegistry.registerKeyBinding(laserKey);
		}
	}
}
