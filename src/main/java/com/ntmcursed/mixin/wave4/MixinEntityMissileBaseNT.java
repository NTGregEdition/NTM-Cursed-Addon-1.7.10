package com.ntmcursed.mixin.wave4;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.entity.projectile.EntityThrowableInterp;
import com.hbm.explosion.ExplosionLarge;
import com.ntmcursed.contents.bomb.missile.AirburstLogic;
import com.ntmcursed.interfaces.wave4.IMixinEntityMissileBaseNT;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = EntityMissileBaseNT.class, remap = false)
public abstract class MixinEntityMissileBaseNT extends EntityThrowableInterp implements IMixinEntityMissileBaseNT {

	@Shadow
	public int targetX;

	@Shadow
	public int targetZ;

	@Shadow
	public abstract void onMissileImpact(MovingObjectPosition mop);

	@Shadow
	public abstract List<ItemStack> getDebris();

	@Shadow
	public abstract ItemStack getDebrisRareDrop();

	protected MixinEntityMissileBaseNT(World world) {
		super(world);
	}

	@Inject(
		method = {"onUpdate", "func_70071_h_"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/entity/missile/EntityMissileBaseNT;loadNeighboringChunks(II)V",
			remap = false
		),
		require = 1
	)
	private void leafia$checkAirburstOnUpdate(CallbackInfo ci) {
		if (!this.worldObj.isRemote && !this.isDead && shouldDetonateInAir()) {
			int bx = MathHelper.floor_double(this.posX);
			int bz = MathHelper.floor_double(this.posZ);
			int surfaceY = this.worldObj.getHeightValue(bx, bz);
			if (Math.abs(targetX - posX) < 20.0D && Math.abs(targetZ - posZ) < 20.0D && posY - surfaceY < 50.0D) {
				onMissileImpact(AirburstLogic.generateFakeMOP((EntityMissileBaseNT) (Object) this));
			}
		}
	}

	/**
	 * @author ntmleafia
	 * @reason anti-ballistic missile payload interaction
	 */
	@Overwrite
	protected void killMissile() {
		if (!this.isDead) {
			this.setDead();
			if (interactABMissile()) {
				ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 5.0F, true, false, true);
				ExplosionLarge.spawnShrapnelShower(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 15, 0.075D);
				ExplosionLarge.spawnMissileDebris(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 0.25D, getDebris(), getDebrisRareDrop());
			}
		}
	}

	@Override
	public void leafia$killMissile() {
		killMissile();
	}
}
