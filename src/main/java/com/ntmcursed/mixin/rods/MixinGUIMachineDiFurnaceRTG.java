package com.ntmcursed.mixin.rods;

import com.hbm.inventory.gui.GUIMachineDiFurnaceRTG;
import com.ntmcursed.CursedAddon;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GUIMachineDiFurnaceRTG.class, remap = false)
public abstract class MixinGUIMachineDiFurnaceRTG {

	@Shadow
	public static ResourceLocation texture;

	@Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
	private static void ntmcursed$onClInit(CallbackInfo ci) {
		texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/processing/gui_rtg_difurnace.png");
	}
}
