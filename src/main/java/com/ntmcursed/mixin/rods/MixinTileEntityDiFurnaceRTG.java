package com.ntmcursed.mixin.rods;

import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityDiFurnaceRTG;
import com.ntmcursed.hooks.rods.DiFurnaceRTGHooks;
import com.ntmcursed.interfaces.rods.IDiFurnaceRTGAccess;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityDiFurnaceRTG.class, remap = false)
public abstract class MixinTileEntityDiFurnaceRTG extends TileEntityMachineBase implements IDiFurnaceRTGAccess {

	@Shadow
	private short processSpeed;

	protected MixinTileEntityDiFurnaceRTG(int scount) {
		super(scount);
	}

	@Override
	public short ntmcursed$getProcessSpeed() {
		return this.processSpeed;
	}

	@Override
	public void ntmcursed$setProcessSpeed(short speed) {
		this.processSpeed = speed;
	}

	@Inject(method = "<init>", at = @At("TAIL"), require = 1)
	private void ntmcursed$onInit(CallbackInfo ci) {
		this.slots = DiFurnaceRTGHooks.resizeSlotsForInit(this.slots);
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onUpdateEntity(CallbackInfo ci) {
		if (DiFurnaceRTGHooks.onUpdateEntityHead((TileEntityDiFurnaceRTG) (Object) this)) {
			ci.cancel();
		}
	}

	@Inject(method = "hasPower", at = @At("RETURN"), cancellable = true, require = 1)
	private void ntmcursed$onHasPower(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(DiFurnaceRTGHooks.adjustHasPowerReturn((TileEntityDiFurnaceRTG) (Object) this, this));
	}

	@Inject(method = {"isItemValidForSlot", "func_94041_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onIsItemValidForSlot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		Boolean override = DiFurnaceRTGHooks.isItemValidForSlotOverride(slot, stack);
		if (override != null) {
			cir.setReturnValue(override);
		}
	}

	@Inject(method = {"getAccessibleSlotsFromSide", "func_94128_d"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onGetAccessibleSlotsFromSide(int side, CallbackInfoReturnable<int[]> cir) {
		cir.setReturnValue(DiFurnaceRTGHooks.ACCESSIBLE_SLOTS_10);
	}
}
