package com.ntmcursed.mixin.rods;

import com.hbm.inventory.container.ContainerReactorResearch;
import com.ntmcursed.hooks.rods.ReactorResearchHooks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContainerReactorResearch.class, remap = false)
public abstract class MixinContainerReactorResearch extends Container {

	@Inject(method = {"transferStackInSlot", "func_82846_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onTransferStackInSlot(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (ReactorResearchHooks.shouldInterceptShiftClick(this.inventorySlots, index)) {
			cir.setReturnValue(ReactorResearchHooks.handleShiftClick(this.inventorySlots, index));
		}
	}
}
