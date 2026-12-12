package com.ntmcursed.contents.gear.combat.guns;

import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.ItemGunBaseNT.WeaponQuality;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.factory.GunFactory.EnumModSpecial;
import com.hbm.items.weapon.sedna.mags.MagazineInfinite;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager.WeaponModDefinition;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EntityDamageUtil;
import com.ntmcursed.contents.gear.combat.guns.am_rifle.AMRifle;
import com.ntmcursed.contents.miscellanous.slop.SlopTE;
import com.ntmcursed.init.LeafiaDamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

import java.util.function.BiConsumer;

import static com.hbm.items.weapon.sedna.mods.XWeaponModManager.ID_LAS_SHOTGUN;
import static com.hbm.items.weapon.sedna.mods.XWeaponModManager.ID_SCOPE;

/**
 * Common registration & configuration for addon Sedna firearms.
 */
public final class GunInit {
	public static BulletConfig am_beam;
	public static ItemGunBaseNT am_rifle;

	public static final BiConsumer<EntityBulletBeamBase, MovingObjectPosition> LAMBDA_AM_BEAM_HIT =
			new BiConsumer<EntityBulletBeamBase, MovingObjectPosition>() {
				@Override
				public void accept(EntityBulletBeamBase bullet, MovingObjectPosition mop) {
					if (mop.typeOfHit == MovingObjectType.ENTITY) {
						Entity entity = mop.entityHit;
						if (entity == null) {
							return;
						}
						if (entity instanceof EntityLivingBase && ((EntityLivingBase) entity).getHealth() <= 0.0F) {
							return;
						}
						DamageSource source = LeafiaDamageSource.amRifle(bullet, bullet.getThrower());
						if (entity instanceof EntityLivingBase) {
							EntityLivingBase living = (EntityLivingBase) entity;
							float health = living.getHealth();
							EntityDamageUtil.attackEntityFromIgnoreIFrame(entity, source, bullet.damage);
							float desiredHealth = Math.max(0.0F, health - bullet.damage);
							if (living.getHealth() > desiredHealth) {
								living.setHealth(desiredHealth);
								if (desiredHealth <= 0.0F) {
									SlopTE.tryKill(living);
									living.onDeath(source);
								}
							}
						} else {
							EntityDamageUtil.attackEntityFromIgnoreIFrame(entity, source, bullet.damage);
						}
					}
				}
			};

	private GunInit() {
	}

	public static void init() {
		if (am_rifle != null) {
			return;
		}
		am_beam = new BulletConfig()
				.setupDamageClass(DamageResistanceHandler.DamageClass.LASER)
				.setBeam()
				.setSpread(0.0F)
				.setLife(5)
				.setRenderRotations(false)
				.setOnBeamImpact(LAMBDA_AM_BEAM_HIT)
				.setDoesPenetrate(true);

		am_rifle = new AMRifle(
				WeaponQuality.SECRET,
				"gun_leafia_amrifle",
				new GunConfig()
						.dura(50.0F)
						.draw(10)
						.crosshair(Crosshair.CIRCLE)
						.rec(
								new Receiver(0)
										.dmg(200.0F)
										.mag(new MagazineInfinite(am_beam))
										.offset(0.75D, -0.0625D * 1.5D, -0.1875D)
										.setupStandardFire()
										.fire(new BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext>() {
											@Override
											public void accept(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
												AMRifle.fire(stack, ctx);
											}
										})
						)
						.setupStandardConfiguration()
						.pp(new BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext>() {
							@Override
							public void accept(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
								AMRifle.primary(stack, ctx);
							}
						})
						.anim(AMRifle.LAMBDA_AMRIFLE)
						.orchestra(new BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext>() {
							@Override
							public void accept(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
								AMRifle.orchestra(stack, ctx);
							}
						})
		);
	}

	public static void initMods() {
		if (am_rifle == null) {
			return;
		}
		WeaponModDefinition scopeDef = getDef(EnumModSpecial.SCOPE);
		if (scopeDef != null && XWeaponModManager.idToMod.containsKey(ID_SCOPE)) {
			scopeDef.addMod(new Item[] { am_rifle }, XWeaponModManager.idToMod.get(ID_SCOPE));
		}
		WeaponModDefinition shotgunDef = getDef(EnumModSpecial.LAS_SHOTGUN);
		if (shotgunDef != null && XWeaponModManager.idToMod.containsKey(ID_LAS_SHOTGUN)) {
			shotgunDef.addMod(new Item[] { am_rifle }, XWeaponModManager.idToMod.get(ID_LAS_SHOTGUN));
		}
	}

	public static WeaponModDefinition getDef(EnumModSpecial num) {
		return XWeaponModManager.stackToMod.get(new ComparableStack(ModItems.weapon_mod_special, 1, num.ordinal()));
	}
}
