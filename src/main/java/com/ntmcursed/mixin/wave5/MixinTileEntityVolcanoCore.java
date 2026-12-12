package com.ntmcursed.mixin.wave5;

import com.hbm.blocks.bomb.BlockVolcano.TileEntityVolcanoCore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents active volcano cores from ticking/erupting on dedicated servers (matching upstream {@code FuckOff}).
 */
@Mixin(value = TileEntityVolcanoCore.class, remap = false)
public abstract class MixinTileEntityVolcanoCore extends TileEntity {

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$guardDedicatedServerUpdate(CallbackInfo ci) {
		if (this.worldObj == null || this.worldObj.isRemote) {
			return;
		}
		MinecraftServer server = MinecraftServer.getServer();
		if (server != null && server.isDedicatedServer()) {
			ci.cancel();
		}
	}
}
