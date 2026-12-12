package com.ntmcursed.mixin.wave4;

import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryEnergy;
import com.hbm.items.weapon.sedna.mods.WeaponModBase;
import com.hbm.items.weapon.sedna.mods.WeaponModScope;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(value = WeaponModScope.class, remap = false)
public abstract class MixinWeaponModScope extends WeaponModBase {

	protected MixinWeaponModScope(int id, String... slots) {
		super(id, slots);
	}

	@Inject(method = "eval", at = @At("HEAD"), cancellable = true, require = 1)
	private <T> void leafia$onEval(T base, ItemStack gun, String key, Object parent, CallbackInfoReturnable<T> cir) {
		if (Wave4Hooks.isAmRifle(gun) && Objects.equals(key, GunConfig.O_SCOPETEXTURE)) {
			cir.setReturnValue(cast(XFactoryEnergy.scope_luna, base));
		}
	}
}
