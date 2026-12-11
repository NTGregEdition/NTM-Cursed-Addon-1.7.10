package com.ntmcursed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.items.tool.ItemDesingator;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** NTM's designator only remembers x and z; DFC components need the height too, which the addon stores beside them. */
@Mixin(value = ItemDesingator.class, remap = false)
public abstract class MixinItemDesignator {

	@Inject(method = {"onItemUse", "func_77648_a"}, at = @At("RETURN"), remap = false)
	private void dfc$storeHeight(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if(cir.getReturnValueZ() && stack.stackTagCompound != null) stack.stackTagCompound.setInteger("yCoord", y);
	}
}
