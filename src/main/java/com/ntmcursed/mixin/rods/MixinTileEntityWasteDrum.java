package com.ntmcursed.mixin.rods;

import com.hbm.tileentity.machine.TileEntityWasteDrum;
import com.ntmcursed.hooks.rods.WasteDrumHooks;
import com.ntmcursed.interfaces.rods.IWasteDrumAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityWasteDrum.class, remap = false)
public abstract class MixinTileEntityWasteDrum extends TileEntity implements IWasteDrumAccess {

	@Shadow
	private ItemStack[] slots;

	@Override
	public ItemStack[] ntmcursed$getSlots() {
		return this.slots;
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"), require = 1)
	private void ntmcursed$onUpdateEntityTail(CallbackInfo ci) {
		WasteDrumHooks.onUpdateEntityTail((TileEntityWasteDrum) (Object) this, this);
	}

	@Inject(method = {"isItemValidForSlot", "func_94041_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onIsItemValidForSlot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		Boolean override = WasteDrumHooks.isItemValidForSlotOverride(stack);
		if (override != null) {
			cir.setReturnValue(override);
		}
	}

	@Inject(method = {"canExtractItem", "func_102008_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onCanExtractItem(int slot, ItemStack stack, int side, CallbackInfoReturnable<Boolean> cir) {
		Boolean override = WasteDrumHooks.canExtractItemOverride(stack);
		if (override != null) {
			cir.setReturnValue(override);
		}
	}
}
