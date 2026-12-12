package com.ntmcursed.mixin.wave4;

import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mods.WeaponModBase;
import com.hbm.items.weapon.sedna.mods.WeaponModLasShotgun;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(value = WeaponModLasShotgun.class, remap = false)
public abstract class MixinWeaponModLasShotgun extends WeaponModBase {

	protected MixinWeaponModLasShotgun(int id, String... slots) {
		super(id, slots);
	}

	@Inject(method = "eval", at = @At("HEAD"), cancellable = true, require = 1)
	private <T> void leafia$onEval(T base, ItemStack gun, String key, Object parent, CallbackInfoReturnable<T> cir) {
		if (!Wave4Hooks.isAmRifle(gun)) {
			return;
		}
		if (Objects.equals(key, Receiver.F_SPLITPROJECTILES) || Objects.equals(key, GunConfig.O_CROSSHAIR)) {
			cir.setReturnValue(base);
		} else if (Objects.equals(key, Receiver.F_BASEDAMAGE) && base instanceof Float) {
			cir.setReturnValue(cast(Float.valueOf(((Float) base).floatValue() / 2.0F), base));
		}
	}
}
