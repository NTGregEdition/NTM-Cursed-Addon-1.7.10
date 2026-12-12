package com.ntmcursed.mixin.wave4;

import com.hbm.entity.projectile.EntityChemical;
import com.hbm.entity.projectile.EntityThrowableNT;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityChemical.class, remap = false)
public abstract class MixinEntityChemical extends EntityThrowableNT {

	protected MixinEntityChemical(World world) {
		super(world);
	}

	@Inject(method = "onImpact", at = @At("TAIL"), require = 1)
	private void leafia$onImpact(MovingObjectPosition mop, CallbackInfo ci) {
		Wave4Hooks.onEntityChemicalImpact((EntityChemical) (Object) this, mop);
	}
}
