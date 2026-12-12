package com.ntmcursed.mixin.early.wave4;

import com.ntmcursed.hooks.wave4.Wave4EarlyClientHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(Minecraft.class)
public abstract class MixinMinecraft_DigammaMusic {

	@Inject(method = "func_147109_W()Lnet/minecraft/client/audio/MusicTicker$MusicType;", at = @At("HEAD"), cancellable = true)
	private void leafia$silenceMusicInDigammaCrater(CallbackInfoReturnable<MusicTicker.MusicType> cir) {
		MusicTicker.MusicType silence = Wave4EarlyClientHooks.getDigammaSilenceMusicType();
		if (silence != null) {
			cir.setReturnValue(silence);
		}
	}
}
