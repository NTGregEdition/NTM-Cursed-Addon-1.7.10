package com.ntmcursed.passive;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.main.NTMSounds;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class DispenserBullet extends BehaviorProjectileDispense {
	public static void register(Item item, int id) {
		DispenserBullet behavior = new DispenserBullet();
		behavior.id = id;
		BlockDispenser.dispenseBehaviorRegistry.putObject(item, behavior);
	}

	protected int id = -1;

	@Override
	public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		World world = source.getWorld();
		IPosition iposition = BlockDispenser.func_149939_a(source);
		EnumFacing enumfacing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		IProjectile iprojectile = this.getProjectileEntity(world, iposition);
		Entity ent = (Entity) iprojectile;
		ent.setPosition(
			ent.posX + enumfacing.getFrontOffsetX() * 1.25D,
			ent.posY + enumfacing.getFrontOffsetY() * 1.25D,
			ent.posZ + enumfacing.getFrontOffsetZ() * 1.25D
		);
		iprojectile.setThrowableHeading(
			enumfacing.getFrontOffsetX(),
			(float) enumfacing.getFrontOffsetY() + 0.1F,
			enumfacing.getFrontOffsetZ(),
			this.func_82500_b(),
			this.func_82498_a()
		);
		world.spawnEntityInWorld(ent);
		stack.splitStack(1);
		return stack;
	}

	@Override
	protected void playDispenseSound(IBlockSource source) {
		source.getWorld().playSoundEffect(
			source.getXInt() + 0.5D,
			source.getYInt() + 0.5D,
			source.getZInt() + 0.5D,
			NTMSounds.GUN_FATMAN_FIRE,
			1.0F,
			1.0F
		);
	}

	@Override
	protected IProjectile getProjectileEntity(World world, IPosition position) {
		BulletConfig cfg = (id >= 0 && id < BulletConfig.configs.size()) ? BulletConfig.configs.get(id) : XFactoryCatapult.nuke_high;
		if (cfg == null) {
			cfg = XFactoryCatapult.nuke_high;
		}
		EntityBulletBaseMK4 projectile = new EntityBulletBaseMK4(world);
		projectile.setBulletConfig(cfg);
		projectile.damage = XFactoryCatapult.GUN_FATMAN_DAMAGE.get() * cfg.damageMult;
		projectile.setPosition(position.getX(), position.getY(), position.getZ());
		return projectile;
	}

	@Override
	protected float func_82498_a() {
		return super.func_82498_a() * 0.2F;
	}

	@Override
	protected float func_82500_b() {
		return super.func_82500_b() * 9.0F;
	}
}
