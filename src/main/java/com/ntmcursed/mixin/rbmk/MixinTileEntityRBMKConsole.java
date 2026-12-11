package com.ntmcursed.mixin.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.ntmcursed.hooks.rbmk.RBMKServerHooks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityRBMKConsole.class, remap = false)
public class MixinTileEntityRBMKConsole extends TileEntity {

	@Shadow private int targetX;
	@Shadow private int targetY;
	@Shadow private int targetZ;

	@Inject(method = "receiveControl", at = @At("HEAD"), remap = false)
	private void leafia$onReceiveControl(EntityPlayer player, NBTTagCompound data, CallbackInfo ci) {
		if (data != null && data.hasKey("fuckingstopalldamnautocontrolrods")) {
			RBMKServerHooks.scramConsoleAutoRods(worldObj, targetX, targetY, targetZ);
		}
	}
}
