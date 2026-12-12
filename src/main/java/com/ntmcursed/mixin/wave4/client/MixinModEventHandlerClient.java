package com.ntmcursed.mixin.wave4.client;

import com.hbm.main.ModEventHandlerClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = ModEventHandlerClient.class, remap = false)
public class MixinModEventHandlerClient {

	@Inject(method = "onOpenGUI", at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onOpenGUI(GuiOpenEvent event, CallbackInfo ci) {
		if (event != null && event.gui instanceof GuiMainMenu) {
			ci.cancel();
		}
	}
}
