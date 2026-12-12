package com.ntmcursed.contents.gear.combat.guns;

import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.items.weapon.sedna.factory.GunFactoryClient;
import com.hbm.items.weapon.sedna.factory.LegoClient;
import com.ntmcursed.llib.math.LeafiaColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.function.BiConsumer;

/**
 * Client-side HUD and beam renderer setup for addon Sedna firearms.
 */
@SideOnly(Side.CLIENT)
public final class GunInitLocal {
	public static final BiConsumer<EntityBulletBeamBase, Float> RENDER_LASER_RAINBOW =
			new BiConsumer<EntityBulletBeamBase, Float>() {
				@Override
				public void accept(EntityBulletBeamBase bullet, Float interp) {
					LeafiaColor color = LeafiaColor.fromHSV(bullet.worldObj.rand.nextDouble() * 360.0D, 1.0D, 0.5D);
					LegoClient.renderStandardLaser(
							bullet,
							interp.floatValue(),
							(int) (color.red * 255.0D),
							(int) (color.green * 255.0D),
							(int) (color.blue * 255.0D)
					);
				}
			};

	private GunInitLocal() {
	}

	public static void init() {
		if (GunInit.am_rifle != null) {
			GunInit.am_rifle.getConfig(null, 0).hud(LegoClient.HUD_COMPONENT_DURABILITY);
		}
		if (GunInit.am_beam != null) {
			GunFactoryClient.setRendererBulkBeam(RENDER_LASER_RAINBOW, GunInit.am_beam);
		}
	}
}
