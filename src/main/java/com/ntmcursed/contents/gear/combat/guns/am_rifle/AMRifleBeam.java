package com.ntmcursed.contents.gear.combat.guns.am_rifle;

import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.util.EntityDamageUtil;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.math.FiaMatrix.RotationOrder;
import com.ntmcursed.dev.math.FiaMatrix.TupleRotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Hitscan beam projectile fired by the Anti-Mass Rifle, supporting lock-on trajectory aiming.
 */
public class AMRifleBeam extends EntityBulletBeamBase {
	public AMRifleBeam(World world) {
		super(world);
	}

	public AMRifleBeam(
			EntityLivingBase entity,
			Entity lockTarget,
			BulletConfig config,
			float baseDamage,
			double sideOffset,
			double heightOffset,
			double frontOffset
	) {
		this(entity.worldObj);
		this.thrower = entity;
		this.setBulletConfig(config);
		this.damage = baseDamage * this.config.damageMult;

		Vec3 eyePos = (thrower instanceof EntityPlayer)
				? EntityDamageUtil.getPosition((EntityPlayer) thrower)
				: Vec3.createVectorHelper(thrower.posX, thrower.posY + thrower.getEyeHeight(), thrower.posZ);

		if (lockTarget == null) {
			this.setLocationAndAngles(eyePos.xCoord, eyePos.yCoord, eyePos.zCoord, thrower.rotationYaw, thrower.rotationPitch);
		} else {
			FiaMatrix mat = new FiaMatrix(
					eyePos,
					Vec3.createVectorHelper(lockTarget.posX, lockTarget.posY + lockTarget.getEyeHeight(), lockTarget.posZ)
			);
			TupleRotation rot = mat.getRotation(RotationOrder.YXZ);
			this.setLocationAndAngles(eyePos.xCoord, eyePos.yCoord, eyePos.zCoord, (float) -rot.angleY + 180.0F, (float) -rot.angleX);
		}

		Vec3 offset = Vec3.createVectorHelper(sideOffset, heightOffset, frontOffset);
		offset.rotateAroundX(-this.rotationPitch / 180.0F * (float) Math.PI);
		offset.rotateAroundY(-this.rotationYaw / 180.0F * (float) Math.PI);

		this.posX += offset.xCoord;
		this.posY += offset.yCoord;
		this.posZ += offset.zCoord;
		this.setPosition(this.posX, this.posY, this.posZ);

		this.headingX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
		this.headingZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
		this.headingY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI);

		double range = 250.0D;
		this.headingX *= range;
		this.headingY *= range;
		this.headingZ *= range;

		performHitscan();
	}
}
