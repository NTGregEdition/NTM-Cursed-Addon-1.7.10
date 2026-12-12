package com.ntmcursed.mixin.wave4;

import com.hbm.handler.BossSpawnHandler;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BossSpawnHandler.class, remap = false)
public abstract class MixinBossSpawnHandler {

	@Redirect(
		method = "meteorUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/handler/BossSpawnHandler;spawnMeteorAtPlayer(Lnet/minecraft/entity/player/EntityPlayer;Z)V",
			remap = false
		),
		require = 1
	)
	private static void leafia$throttleMeteorSpawn(EntityPlayer player, boolean repell) {
		if (player != null && player.worldObj != null && player.worldObj.rand.nextInt(6) == 0) {
			BossSpawnHandler.spawnMeteorAtPlayer(player, repell);
		}
	}
}
