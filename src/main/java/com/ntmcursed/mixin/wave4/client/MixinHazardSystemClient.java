package com.ntmcursed.mixin.wave4.client;

import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.ntmcursed.hazards.types.LCERad;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@SideOnly(Side.CLIENT)
@Mixin(value = HazardSystem.class, remap = false)
public class MixinHazardSystemClient {

	@Redirect(
		method = "addFullTooltip",
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/hazard/type/HazardTypeBase;addHazardInformation(Lnet/minecraft/entity/player/EntityPlayer;Ljava/util/List;FLnet/minecraft/item/ItemStack;Ljava/util/List;)V",
			remap = false
		),
		require = 1
	)
	@SuppressWarnings("rawtypes")
	private static void leafia$filterRadioactiveTooltip(
			HazardTypeBase instance,
			EntityPlayer player,
			List list,
			float level,
			ItemStack stack,
			List<HazardModifier> modifiers) {
		if (!(instance instanceof HazardTypeRadiation) && !(instance instanceof LCERad)) {
			instance.addHazardInformation(player, list, level, stack, modifiers);
		}
	}

	@Inject(method = "addFullTooltip", at = @At("HEAD"), require = 1)
	@SuppressWarnings("unchecked")
	private static void leafia$addClassifiedRadTooltip(ItemStack stack, EntityPlayer player, List list, CallbackInfo ci) {
		Wave4Hooks.addClassifiedRadiationTooltip(stack, player, list);
	}
}
