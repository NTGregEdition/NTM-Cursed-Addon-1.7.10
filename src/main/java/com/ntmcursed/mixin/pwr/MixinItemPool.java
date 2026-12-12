package com.ntmcursed.mixin.pwr;

import com.hbm.itempool.ItemPool;
import com.ntmcursed.hooks.pwr.PWRHooks;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = ItemPool.class, remap = false)
public class MixinItemPool {
	@Shadow
	private List<WeightedRandomChestContent> buildingList;

	@Inject(
		method = "add(Lnet/minecraft/item/Item;IIII)Lcom/hbm/itempool/ItemPool;",
		at = @At("RETURN"),
		require = 1
	)
	private void ntmcursed$onAddItem(Item item, int meta, int min, int max, int weight, CallbackInfoReturnable<ItemPool> cir) {
		if (buildingList != null && !buildingList.isEmpty()) {
			PWRHooks.rewriteChestContent(buildingList.get(buildingList.size() - 1));
		}
	}

	@Inject(
		method = "add(Lnet/minecraft/block/Block;IIII)Lcom/hbm/itempool/ItemPool;",
		at = @At("RETURN"),
		require = 1
	)
	private void ntmcursed$onAddBlock(Block block, int meta, int min, int max, int weight, CallbackInfoReturnable<ItemPool> cir) {
		if (buildingList != null && !buildingList.isEmpty()) {
			PWRHooks.rewriteChestContent(buildingList.get(buildingList.size() - 1));
		}
	}

	@Inject(
		method = "add(Lnet/minecraft/item/ItemStack;III)Lcom/hbm/itempool/ItemPool;",
		at = @At("RETURN"),
		require = 1
	)
	private void ntmcursed$onAddStack(ItemStack stack, int min, int max, int weight, CallbackInfoReturnable<ItemPool> cir) {
		if (buildingList != null && !buildingList.isEmpty()) {
			PWRHooks.rewriteChestContent(buildingList.get(buildingList.size() - 1));
		}
	}
}
