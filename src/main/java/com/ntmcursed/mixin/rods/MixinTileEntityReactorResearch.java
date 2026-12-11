package com.ntmcursed.mixin.rods;

import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityReactorResearch;
import com.ntmcursed.hooks.rods.ReactorResearchHooks;
import com.ntmcursed.interfaces.rods.IReactorResearchAccess;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityReactorResearch.class, remap = false)
public abstract class MixinTileEntityReactorResearch extends TileEntityMachineBase implements IReactorResearchAccess {

	protected MixinTileEntityReactorResearch(int scount) {
		super(scount);
	}

	@Override
	@Invoker("explode")
	public abstract void ntmcursed$explode();

	@Inject(
			method = {"updateEntity", "func_145845_h"},
			at = @At(
					value = "INVOKE",
					target = "Lcom/hbm/tileentity/machine/TileEntityReactorResearch;reaction()V",
					shift = Shift.AFTER,
					remap = false
			),
			cancellable = true,
			require = 1
	)
	private void ntmcursed$onAfterReaction(CallbackInfo ci) {
		if (ReactorResearchHooks.onAfterReaction((TileEntityReactorResearch) (Object) this, this)) {
			ci.cancel();
		}
	}

	@Inject(method = {"isItemValidForSlot", "func_94041_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onIsItemValidForSlot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		Boolean override = ReactorResearchHooks.isItemValidForSlotOverride(slot, stack);
		if (override != null) {
			cir.setReturnValue(override);
		}
	}

	@Inject(method = {"canExtractItem", "func_102008_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onCanExtractItem(int slot, ItemStack stack, int side, CallbackInfoReturnable<Boolean> cir) {
		Boolean override = ReactorResearchHooks.canExtractItemOverride(slot, stack);
		if (override != null) {
			cir.setReturnValue(override);
		}
	}
}
