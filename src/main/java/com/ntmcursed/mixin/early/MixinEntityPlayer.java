package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer {

	@Inject(
		method = "func_146097_a(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/item/EntityItem;",
		at = @At("RETURN")
	)
	private void leafia$trackDroppedItem(ItemStack droppedItem, boolean dropAround, boolean traceItem, CallbackInfoReturnable<EntityItem> cir) {
		EntityItem entityItem = cir.getReturnValue();
		if (entityItem != null) {
			EarlyMixinHooks.onItemDroppedByPlayer((EntityPlayer) (Object) this, entityItem);
		}
	}
}
