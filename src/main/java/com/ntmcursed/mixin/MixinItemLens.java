package com.ntmcursed.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemLens;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.LensStats;
import com.ntmcursed.dfc.item.ItemDfcLens;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** The base stabilizer lens gets the same modifier lines as the addon lenses. */
@Mixin(value = ItemLens.class, remap = false)
public abstract class MixinItemLens {

	@Inject(method = {"addInformation", "func_77624_a"}, at = @At("RETURN"), remap = false)
	@SuppressWarnings({"unchecked", "rawtypes"})
	private void dfc$standardModifiers(ItemStack stack, EntityPlayer player, List list, boolean advanced, CallbackInfo ci) {
		if(CursedConfig.disableAddonDFC) return;
		if(stack.getItem() == ModItems.ams_lens) ItemDfcLens.addModifiers(list, LensStats.STANDARD);
	}
}
