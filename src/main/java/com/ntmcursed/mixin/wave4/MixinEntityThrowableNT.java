package com.ntmcursed.mixin.wave4;

import com.hbm.entity.projectile.EntityThrowableNT;
import com.ntmcursed.interfaces.wave4.IMixinEntityMissileBaseNT;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityThrowableNT.class, remap = false)
public abstract class MixinEntityThrowableNT extends Entity {

	@Shadow
	protected abstract void onImpact(MovingObjectPosition mop);

	protected MixinEntityThrowableNT(World world) {
		super(world);
	}

	@Redirect(
		method = {"onUpdate", "func_70071_h_"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/entity/projectile/EntityThrowableNT;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V",
			remap = false
		),
		require = 1
	)
	private void leafia$interceptMissileImpact(EntityThrowableNT instance, MovingObjectPosition mop) {
		if ((Object) this instanceof IMixinEntityMissileBaseNT) {
			IMixinEntityMissileBaseNT missile = (IMixinEntityMissileBaseNT) (Object) this;
			if (missile.shouldDetonateInAir()) {
				missile.leafia$killMissile();
				return;
			}
		}
		onImpact(mop);
	}
}
