package com.ntmcursed.mixin.pwr;

import com.hbm.lib.HbmChestContents;
import com.ntmcursed.hooks.pwr.PWRHooks;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HbmChestContents.class, remap = false)
public class MixinHbmChestContents {
	@Inject(
		method = "weighted(Lnet/minecraft/item/Item;IIII)Lnet/minecraft/util/WeightedRandomChestContent;",
		at = @At("RETURN"),
		require = 1
	)
	private static void ntmcursed$onWeightedItem(Item item, int meta, int min, int max, int weight, CallbackInfoReturnable<WeightedRandomChestContent> cir) {
		PWRHooks.rewriteChestContent(cir.getReturnValue());
	}

	@Inject(
		method = "weighted(Lnet/minecraft/block/Block;IIII)Lnet/minecraft/util/WeightedRandomChestContent;",
		at = @At("RETURN"),
		require = 1
	)
	private static void ntmcursed$onWeightedBlock(Block block, int meta, int min, int max, int weight, CallbackInfoReturnable<WeightedRandomChestContent> cir) {
		PWRHooks.rewriteChestContent(cir.getReturnValue());
	}

	@Inject(
		method = "weighted(Lnet/minecraft/item/ItemStack;III)Lnet/minecraft/util/WeightedRandomChestContent;",
		at = @At("RETURN"),
		require = 1
	)
	private static void ntmcursed$onWeightedStack(ItemStack stack, int min, int max, int weight, CallbackInfoReturnable<WeightedRandomChestContent> cir) {
		PWRHooks.rewriteChestContent(cir.getReturnValue());
	}
}
