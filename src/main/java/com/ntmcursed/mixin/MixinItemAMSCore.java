package com.ntmcursed.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.items.special.ItemAMSCore;
import com.hbm.util.BobMathUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.CoreStats;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Community Edition appends the core's DFC stats to its tooltip ({@code [DFC Core]}, power, heat and fuel). The 1.7.10
 * item keeps the old AMS numbers, so the lines are written from the reworked core's table instead.
 */
@Mixin(value = ItemAMSCore.class, remap = false)
public abstract class MixinItemAMSCore extends Item {

	@Inject(method = {"addInformation", "func_77624_a"}, at = @At("TAIL"), remap = false)
	@SuppressWarnings({"unchecked", "rawtypes"})
	private void dfc$tooltip(ItemStack stack, EntityPlayer player, List list, boolean advanced, CallbackInfo ci) {

		if(CursedConfig.disableAddonDFC) return;
		CoreStats.Core core = CoreStats.core(stack);
		if(core == null) return;

		list.add("§3[DFC Core]§r");
		list.add(" §bPower: " + BobMathUtil.getShortNumber(core.power));
		list.add(" §bHeat: " + (core.heat > 1 ? "§c+" : "§a") + (Math.round(core.heat * 1000) * .10 - 100) + "%");
		list.add(" §bFuel: " + (core.fuel > 1 ? "§c+" : "§a") + (Math.round(core.fuel * 1000) * .10 - 100) + "%");
	}
}
