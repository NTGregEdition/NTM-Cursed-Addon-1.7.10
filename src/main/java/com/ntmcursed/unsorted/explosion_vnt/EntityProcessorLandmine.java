package com.ntmcursed.unsorted.explosion_vnt;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.util.EntityDamageUtil;
import com.ntmcursed.init.LeafiaDamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class EntityProcessorLandmine extends EntityProcessorCrossSmooth {
	public EntityProcessorLandmine(double nodeDist, float fixedDamage) {
		super(nodeDist, fixedDamage * 4.5F);
	}

	@Override
	public void attackEntity(Entity entity, ExplosionVNT source, float amount) {
		if (entity.isEntityAlive()) {
			amount *= 0.5F;
			if (amount <= 22.0F) {
				amount = Math.min(amount, 11.0F);
			}

			DamageSource dmg = LeafiaDamageSource.mine;
			if (!(entity instanceof EntityLivingBase)) {
				entity.attackEntityFrom(dmg, amount);
			} else {
				EntityLivingBase living = (EntityLivingBase) entity;
				EntityDamageUtil.attackEntityFromNT(living, dmg, amount, true, false, 0.0D, this.pierceDT, this.pierceDR);
				if (!entity.isEntityAlive()) {
					ConfettiUtil.decideConfetti(living, dmg);
				}
			}
		}
	}
}
