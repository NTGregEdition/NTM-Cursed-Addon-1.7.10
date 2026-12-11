package com.ntmcursed.mixin.rods;

import com.hbm.inventory.container.ContainerMachineDiFurnaceRTG;
import com.hbm.tileentity.machine.TileEntityDiFurnaceRTG;
import com.ntmcursed.hooks.rods.DiFurnaceRTGHooks;
import com.ntmcursed.hooks.rods.SlotLeafiaRod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContainerMachineDiFurnaceRTG.class, remap = false)
public abstract class MixinContainerMachineDiFurnaceRTG extends Container {

	@Inject(method = "<init>", at = @At("TAIL"), require = 1)
	private void ntmcursed$onInit(InventoryPlayer playerInv, TileEntityDiFurnaceRTG teIn, CallbackInfo ci) {
		this.addSlotToContainer(new SlotLeafiaRod(teIn, 9, 4, 36));
	}

	@Inject(method = {"transferStackInSlot", "func_82846_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void ntmcursed$onTransferStackInSlot(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (DiFurnaceRTGHooks.shouldInterceptShiftClick(this.inventorySlots, index)) {
			cir.setReturnValue(DiFurnaceRTGHooks.handleShiftClick(this.inventorySlots, player, index));
		}
	}
}
