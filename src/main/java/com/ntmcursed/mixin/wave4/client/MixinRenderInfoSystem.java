package com.ntmcursed.mixin.wave4.client;

import com.hbm.render.util.RenderInfoSystem;
import com.hbm.render.util.RenderInfoSystem.InfoEntry;
import com.ntmcursed.hooks.wave4.Wave4ClientHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashMap;
import java.util.List;

@SideOnly(Side.CLIENT)
@Mixin(value = RenderInfoSystem.class, remap = false)
public class MixinRenderInfoSystem {

	@Shadow
	private static HashMap<Integer, InfoEntry> messages;

	@Redirect(
		method = "onOverlayRender",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/Collections;sort(Ljava/util/List;)V",
			remap = false
		),
		require = 1
	)
	@SuppressWarnings("unchecked")
	private void leafia$sortMessagesById(List list) {
		Wave4ClientHooks.sortInfoEntriesById(messages, list);
	}
}
