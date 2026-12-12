package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.ntmcursed.CursedConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiMainMenu;

@SideOnly(Side.CLIENT)
@Mixin(GuiMainMenu.class)
public abstract class MixinGuiMainMenu_WackySplashes {

	@Redirect(
		method = "<init>()V",
		at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;isEmpty()Z", ordinal = 0)
	)
	private boolean leafia$injectWackySplashes(ArrayList<String> splashes) {
		if (CursedConfig.enableWackySplashes) {
			EarlyMixinHooks.Client.injectWackySplashes(splashes);
		}
		return splashes.isEmpty();
	}
}
