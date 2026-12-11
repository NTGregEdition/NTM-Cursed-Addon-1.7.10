package com.ntmcursed.mixin;

import java.util.Arrays;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;

/** Appends the addon's six battery packs to NTM's battery enum, same constants and order as the original. */
@Mixin(value = EnumBatteryPack.class, remap = false)
public abstract class MixinEnumBatteryPack {

	@Shadow @Final @Mutable private static EnumBatteryPack[] $VALUES;

	@Invoker("<init>")
	private static EnumBatteryPack dfc$ctorBool(String enumName, int enumOrdinal, String tex, long dischargeRate, boolean capacitor) {
		throw new AssertionError();
	}

	@Invoker("<init>")
	private static EnumBatteryPack dfc$ctorDuration(String enumName, int enumOrdinal, String tex, long dischargeRate, long duration) {
		throw new AssertionError();
	}

	// 1.7.10's enum has no VALUES field to beat, so this runs once $VALUES is already assigned
	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void dfc$extendEnum(CallbackInfo ci) {
		int base = $VALUES.length;
		EnumBatteryPack desh = dfc$ctorBool("BATTERY_DESH", base, "battery_desh", 175_000L, false);
		EnumBatteryPack euphemium = dfc$ctorBool("BATTERY_EUPHEMIUM", base + 1, "battery_euphemium", 1_500_000L, false);
		EnumBatteryPack slop = dfc$ctorDuration("BATTERY_SLOP", base + 2, "battery_slop", 12_222_222L, 20L * 60L * 10L);
		EnumBatteryPack spk = dfc$ctorDuration("BATTERY_SPK", base + 3, "battery_spk", 16_666_666_667L, 20L * 60L * 5L);
		EnumBatteryPack electro = dfc$ctorDuration("BATTERY_ELECTRO", base + 4, "battery_electro", 166_666_666_667L, 20L * 60L * 5L);
		EnumBatteryPack saturnite = dfc$ctorBool("BATTERY_SATURNITE", base + 5, "battery_saturnite", 800_000L, false);
		EnumBatteryPack[] ext = Arrays.copyOf($VALUES, base + 6);
		ext[base] = desh;
		ext[base + 1] = euphemium;
		ext[base + 2] = slop;
		ext[base + 3] = spk;
		ext[base + 4] = electro;
		ext[base + 5] = saturnite;
		$VALUES = ext;
	}

	// the stock check is ordinal-based and would turn every appended pack into a capacitor
	@Inject(method = "isCapacitor", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$isCapacitor(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(((Enum<?>) (Object) this).name().startsWith("CAPACITOR_"));
	}
}
