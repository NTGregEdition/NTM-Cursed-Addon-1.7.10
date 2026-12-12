package com.ntmcursed.init;

import com.ntmcursed.contents.cannery.AddonJars;
import com.ntmcursed.eventbuses.LeafiaClientListener.HandlerClient;
import com.ntmcursed.render.GuiEasterEgg;
import com.ntmcursed.transformer.LeafiaGeneralLocal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiScreenEvent;

import java.util.Random;
import java.util.function.Consumer;

@SideOnly(Side.CLIENT)
public final class Wave4CanneryMiscClient {

	private static boolean clientInited = false;
	private static boolean seenEasterEgg = false;
	private static final Random EASTER_EGG_RAND = new Random();

	private Wave4CanneryMiscClient() {
	}

	public static void init() {
		if (clientInited) {
			return;
		}
		clientInited = true;

		HandlerClient.GUI_INIT_HOOKS.add(new Consumer<GuiScreenEvent.InitGuiEvent.Post>() {
			@Override
			public void accept(GuiScreenEvent.InitGuiEvent.Post event) {
				if (event.gui instanceof GuiMainMenu && !seenEasterEgg) {
					seenEasterEgg = true;
					if (EASTER_EGG_RAND.nextInt(512) == 0) {
						Minecraft.getMinecraft().displayGuiScreen(new GuiEasterEgg());
						LeafiaGeneralLocal.actuallySeenEasterEgg = true;
					}
				}
			}
		});
	}

	public static void postInit() {
		registerCannery();
	}

	public static void registerCannery() {
		AddonJars.initJars();
	}
}
