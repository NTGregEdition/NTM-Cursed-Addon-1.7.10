package com.ntmcursed.mixin.wave4;

import com.hbm.items.tool.ItemGeigerCounter;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemGeigerCounter.class, remap = false)
public class MixinItemGeigerCounter {

	@Inject(method = {"onUpdate", "func_77663_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onGeigerUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected, CallbackInfo ci) {
		Wave4Hooks.onGeigerUpdate(world, entity);
		ci.cancel();
	}
}
