package com.ntmcursed.mixin.wave4;

import com.hbm.blocks.machine.Radiobox;
import com.hbm.tileentity.machine.TileEntityRadiobox;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityRadiobox.class, remap = false)
public class MixinTileEntityRadiobox extends TileEntity {

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$guardMissingBlock(CallbackInfo ci) {
		if (this.worldObj == null || !(this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord) instanceof Radiobox)) {
			ci.cancel();
		}
	}
}
