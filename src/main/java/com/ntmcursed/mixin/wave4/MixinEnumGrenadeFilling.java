package com.ntmcursed.mixin.wave4;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling.EnumGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeShell.EnumGrenadeShell;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.function.Consumer;

@Mixin(value = EnumGrenadeFilling.class, remap = false)
public class MixinEnumGrenadeFilling {

	@Shadow
	@Final
	@Mutable
	private static EnumGrenadeFilling[] $VALUES;

	@Invoker("<init>")
	private static EnumGrenadeFilling leafia$constructor(
			String enumName,
			int enumOrdinal,
			Consumer<EntityGrenadeUniversal> explode,
			int bodyColor,
			int labelColor,
			EnumGrenadeShell... compatibleShells) {
		throw new AssertionError();
	}

	@Unique
	private static EnumGrenadeFilling leafia$NULL;

	@Unique
	private static EnumGrenadeFilling leafia$SOL;

	@Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
	private static void leafia$extendEnum(CallbackInfo ci) {
		int base = $VALUES.length;
		EnumGrenadeFilling ifNull = leafia$constructor(
				"NULL",
				base,
				Wave4Hooks.createNullGrenadeConsumer(),
				0xC2C2C2,
				0x383838,
				EnumGrenadeShell.FRAG
		);
		EnumGrenadeFilling sol = leafia$constructor(
				"SOL",
				base + 1,
				Wave4Hooks.createSolGrenadeConsumer(),
				0x114EAF,
				0x000000,
				EnumGrenadeShell.NUKE
		);
		EnumGrenadeFilling[] ext = Arrays.copyOf($VALUES, base + 2);
		ext[base] = ifNull;
		ext[base + 1] = sol;
		$VALUES = ext;
		leafia$NULL = ifNull;
		leafia$SOL = sol;
	}

	@Inject(method = "valueOf", at = @At("HEAD"), cancellable = true, require = 1)
	private static void leafia$valueOf(String name, CallbackInfoReturnable<EnumGrenadeFilling> cir) {
		if ("NULL".equals(name) && leafia$NULL != null) {
			cir.setReturnValue(leafia$NULL);
		} else if ("SOL".equals(name) && leafia$SOL != null) {
			cir.setReturnValue(leafia$SOL);
		}
	}
}
