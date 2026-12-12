package com.ntmcursed.mixin.wave4;

import com.hbm.items.tool.ItemDiscord;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ItemDiscord.class, remap = false)
public class MixinItemDiscord {

	@Redirect(
		method = {"onItemRightClick", "func_77659_a"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/lib/Library;rayTrace(Lnet/minecraft/entity/player/EntityPlayer;DF)Lnet/minecraft/util/MovingObjectPosition;",
			remap = false
		),
		require = 1
	)
	private MovingObjectPosition leafia$creativeExtendRange(EntityPlayer player, double length, float interpolation) {
		return Wave4Hooks.rayTraceDiscord(player, length, interpolation);
	}
}
