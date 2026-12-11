package com.ntmcursed.mixin;

import java.util.Random;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.config.WorldConfig;
import com.hbm.entity.projectile.EntityMeteor;
import com.hbm.world.feature.Meteorite;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.meteor.DiverterBlock;
import com.ntmcursed.meteor.MeteorCrater;
import com.ntmcursed.net.FxSender;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Leafia's meteor changes: meteors are diverted around chunks protected by a Meteor Protection Beacon,
 * falling meteors rumble the screens around them and impacts leave a crater.
 */
@Mixin(value = EntityMeteor.class, remap = false)
public abstract class MixinEntityMeteor extends Entity {

	@Shadow public boolean safe;

	@Unique private double dfc$divertAngle = Math.random() * Math.PI * 2.0D;

	protected MixinEntityMeteor(World world) {
		super(world);
	}

	@Inject(method = {"onUpdate", "func_70071_h_"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$divert(CallbackInfo ci) {

		if(worldObj.isRemote) return;

		boolean moved = false;

		for(int guard = 0; guard < 256; guard++) {

			// Truncation instead of floor is how the original does it
			int cx = (int) (posX / 16.0D);
			int cz = (int) (posZ / 16.0D);

			if(!DiverterBlock.isProtected(worldObj, cx, cz)) break;

			double divertX = Math.cos(dfc$divertAngle);
			double divertZ = Math.sin(dfc$divertAngle);
			int step = CursedConfig.meteorDiverterProtectionRadius * 16;
			moved = true;
			setPosition(posX + divertX * step, posY, posZ + divertZ * step);
		}

		if(moved) {
			// The renderer keeps interpolating the old entity back and forth, so the meteor is replaced by a fresh one
			this.setDead();
			EntityMeteor replacement = new EntityMeteor(worldObj);
			replacement.safe = this.safe;
			replacement.setPosition(posX, posY, posZ);
			replacement.motionX = motionX;
			replacement.motionY = motionY;
			replacement.motionZ = motionZ;
			worldObj.spawnEntityInWorld(replacement);
			ci.cancel();
			return;
		}

		if(worldObj.getTotalWorldTime() % 5L == 0L && !safe) {
			FxSender.shake(worldObj, Math.floor(posX) + 0.5D, Math.floor(posY) + 0.5D, Math.floor(posZ) + 0.5D, 250.0D,
					"type=smooth", "preset=RUPTURE", "blurDulling*2", "duration/4", "speed/2", "intensity/4", "range=200");
		}
	}

	/** The buried meteor sits two blocks deeper so that it ends up below the crater floor. */
	@Redirect(method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "INVOKE", target = "Lcom/hbm/world/feature/Meteorite;generate(Lnet/minecraft/world/World;Ljava/util/Random;IIIZZZ)V", remap = false),
			remap = false, require = 1)
	private void dfc$spawnMeteorite(Meteorite instance, World world, Random rand, int x, int y, int z, boolean isSafe, boolean special, boolean damaging) {
		if(!isSafe && CursedConfig.enableMeteorCraters) y -= 2;
		instance.generate(world, rand, x, y, z, isSafe, special, damaging);
	}

	/** Replaces the rubble and smoke of the impact with the crater, by switching the "tails" branch off. */
	@Redirect(method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "FIELD", target = "Lcom/hbm/config/WorldConfig;enableMeteorTails:Z", opcode = Opcodes.GETSTATIC, ordinal = 0, remap = false),
			remap = false, require = 1)
	private boolean dfc$impact() {

		if(!CursedConfig.enableMeteorCraters) return WorldConfig.enableMeteorTails;

		if(WorldConfig.enableMeteorTails && !safe) {
			// Both coordinates use the Z motion in the original code as well
			double x = posX + motionZ * 4.0D;
			double z = posZ + motionZ * 4.0D;
			MeteorCrater.createEffect(worldObj, x, posY, z);
			MeteorCrater.createCrater(worldObj, MathHelper.floor_double(x), MathHelper.floor_double(posY), MathHelper.floor_double(z));
		}

		return false;
	}
}
