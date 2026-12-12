package com.ntmcursed.mixin.wave5;

import com.hbm.items.tool.ItemDesingator;
import com.hbm.items.tool.ItemDesingatorRange;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Includes stored {@code yCoord} in {@code IDesignatorItem.getCoords(...)} on HBM designators,
 * matching upstream {@code MixinItemDesignatorRange.getCoords}.
 */
@Mixin(value = {ItemDesingator.class, ItemDesingatorRange.class}, remap = false)
public class MixinItemDesignatorRangeCoords {

	@Inject(method = "getCoords", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void leafia$includeYCoord(World world, ItemStack stack, int x, int y, int z, CallbackInfoReturnable<Vec3> cir) {
		if (stack != null && stack.stackTagCompound != null) {
			cir.setReturnValue(Vec3.createVectorHelper(
					stack.stackTagCompound.getInteger("xCoord"),
					stack.stackTagCompound.getInteger("yCoord"),
					stack.stackTagCompound.getInteger("zCoord")
			));
		}
	}
}
