package com.ntmcursed.contents.bomb.missile;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.ntmcursed.contents.bomb.missile.customnuke.entity.CustomNukeMissileEntity;
import com.ntmcursed.database.AirbustMissiles;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Airburst detonation helpers for missiles in flight.
 */
public final class AirburstLogic {
	private AirburstLogic() {
	}

	public static boolean shouldDetonateInAir(EntityMissileBaseNT missile) {
		if (missile == null) {
			return false;
		}
		if (missile instanceof CustomNukeMissileEntity) {
			return ((CustomNukeMissileEntity) missile).shouldDetonateInAir();
		}
		ItemStack info = missile.getMissileItemForInfo();
		return info != null && AirbustMissiles.defaultAirDetonationMissiles.contains(info.getItem());
	}

	public static MovingObjectPosition generateFakeMOP(EntityMissileBaseNT missile) {
		int bx = MathHelper.floor_double(missile.posX);
		int by = MathHelper.floor_double(missile.posY);
		int bz = MathHelper.floor_double(missile.posZ);
		return new MovingObjectPosition(bx, by, bz, 1, Vec3.createVectorHelper(missile.posX, missile.posY, missile.posZ));
	}

	public static void checkAirburst(EntityMissileBaseNT missile) {
		if (missile == null || missile.worldObj == null || missile.worldObj.isRemote || missile.isDead) {
			return;
		}
		if (!shouldDetonateInAir(missile)) {
			return;
		}
		// Require descent so missiles launching near their target do not detonate on the pad.
		if (missile.ticksExisted <= 10 || missile.motionY >= 0.0D) {
			return;
		}
		int bx = MathHelper.floor_double(missile.posX);
		int bz = MathHelper.floor_double(missile.posZ);
		int surfaceY = missile.worldObj.getHeightValue(bx, bz);
		if (Math.abs(missile.targetX - missile.posX) < 20.0D
				&& Math.abs(missile.targetZ - missile.posZ) < 20.0D
				&& missile.posY - surfaceY < 50.0D) {
			missile.onMissileImpact(generateFakeMOP(missile));
			if (!missile.isDead) {
				missile.setDead();
			}
		}
	}

	@SuppressWarnings("unchecked")
	public static void tickWorldAirbursts(World world) {
		if (world == null || world.isRemote) {
			return;
		}
		List<Object> entities = world.loadedEntityList;
		for (int i = 0; i < entities.size(); i++) {
			Object obj = entities.get(i);
			if (obj instanceof EntityMissileBaseNT) {
				checkAirburst((EntityMissileBaseNT) obj);
			}
		}
	}
}
