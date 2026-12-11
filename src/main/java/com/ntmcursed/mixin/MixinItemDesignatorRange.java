package com.ntmcursed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.blocks.bomb.LaunchPad;
import com.hbm.items.tool.ItemDesingatorRange;
import com.hbm.lib.Library;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** NTM's long range designator only remembers x and z; DFC components need the height too, which the addon stores beside them. */
@Mixin(value = ItemDesingatorRange.class, remap = false)
public abstract class MixinItemDesignatorRange {

	@Inject(method = {"onItemRightClick", "func_77659_a"}, at = @At("RETURN"), remap = false)
	private void dfc$storeHeight(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {

		if(stack.stackTagCompound == null) return;

		// The same trace the original ran, so it lands on the block it just stored
		MovingObjectPosition pos = Library.rayTrace(player, 300, 1);
		if(pos == null || world.getBlock(pos.blockX, pos.blockY, pos.blockZ) instanceof LaunchPad) return;

		stack.stackTagCompound.setInteger("yCoord", pos.blockY);
	}
}
