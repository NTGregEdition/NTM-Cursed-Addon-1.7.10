package com.ntmcursed.contents.building.pinkdoor;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockModDoor;
import com.hbm.entity.projectile.EntityBoxcar;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityFallingNuke;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.entity.projectile.EntityRBMKDebris.DebrisType;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.interfaces.IBomb;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket;
import com.ntmcursed.init.Wave1ERegistrar;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.item.Item;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/** The pink door. Do not wire this to a detonator. */
public class BlockPinkDoor extends BlockModDoor implements IBomb {

	public BlockPinkDoor(Material material, String name) {
		super(material);
		this.setBlockName(name);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/door_nuke");
		this.setStepSound(soundTypeWood);
		this.setHardness(3.0F);
		this.setCreativeTab(null);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return (meta & 8) != 0 ? null : Wave1ERegistrar.door_fuckoff;
	}

	@Override
	public Item getItem(World world, int x, int y, int z) {
		return Wave1ERegistrar.door_fuckoff;
	}

	private void spawnDebris(World world, int x, int y, int z, DebrisType type) {
		EntityRBMKDebris debris = new EntityRBMKDebris(world, x + 0.5D, y + 1.0D, z + 0.5D, type);
		debris.motionX = world.rand.nextGaussian() * 0.25D * 2.0D;
		debris.motionZ = world.rand.nextGaussian() * 0.25D * 2.0D;
		debris.motionY = 0.5D + world.rand.nextDouble() * 1.5D;
		if (type == DebrisType.LID) {
			debris.motionX *= 0.5D;
			debris.motionY += 0.5D;
			debris.motionZ *= 0.5D;
		}
		world.spawnEntityInWorld(debris);
	}

	private void spawnDropNuke(World world, int x, int z, int height) {
		EntityBulletBaseMK4 nuke = new EntityBulletBaseMK4(world, XFactoryCatapult.nuke_high, 100.0F, 0.0F, 0.0F, 90.0F);
		nuke.setPosition(x + 0.5D, world.getHeightValue(x, z) + height, z + 0.5D);
		nuke.setVelocity(0.0D, -0.15D, 0.0D);
		world.spawnEntityInWorld(nuke);
	}

	@Override
	public BombReturnCode explode(World world, int x, int y, int z) {
		if (!world.isRemote) {
			world.setBlockToAir(x, y, z);

			CursedNet.wrapper.sendToAllAround(
					new ShakecamPacket(new String[] {
							"type=smooth",
							"preset=RUPTURE",
							"duration/2",
							"blurDulling*4", "blurExponent*2",
							"speed*1.5", "duration/2",
							"range=300"
					}).setPos(new BlockPos(x, y, z)),
					new NetworkRegistry.TargetPoint(world.provider.dimensionId, x + 0.5D, y + 0.5D, z + 0.5D, 350.0D)
			);

			world.createExplosion(null, x + 0.5D, y + 0.5D, z + 0.5D, 15.0F, true);
			new LeafiaParticlePacket.PinkRBMK().emit(
					Vec3.createVectorHelper(x + 0.5D, y - 0.5D, z + 0.5D),
					Vec3.createVectorHelper(0.0D, 0.0D, 0.0D),
					world.provider.dimensionId
			);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:block.rbmk_explosion", 30.0F, 1.0F);

			for (int i = 0; i < 15; i++) spawnDebris(world, x, y, z, DebrisType.BLANK);
			for (int i = 0; i < 10; i++) spawnDebris(world, x, y, z, DebrisType.GRAPHITE);
			for (int i = 0; i < 4; i++) spawnDebris(world, x, y, z, DebrisType.LID);
			for (int i = 0; i < 6; i++) spawnDebris(world, x, y, z, DebrisType.FUEL);
			for (int i = 0; i < 9; i++) spawnDebris(world, x, y, z, DebrisType.ROD);

			ExplosionLarge.spawnShrapnelShower(world, x + 0.5D, y + 0.5D, z + 0.5D, 0.0D, 1.0D, 0.0D, 35, 0.2D);
			ExplosionLarge.spawnShrapnels(world, x + 0.5D, y + 0.5D, z + 0.5D, 8);
			ExplosionChaos.cluster(world, x + 0.5D, y + 0.5D, z + 0.5D, 24, 0.0F, -45.0F, 180.0F, 25.0F, 1.0F);
			ExplosionChaos.pc(world, x + 0.5D, y + 0.5D, z + 0.5D, 30.0D);

			for (int i = 0; i < 25; i++) {
				int fx = x + world.rand.nextInt(201) - 100;
				int fy = world.rand.nextInt(50) + 455;
				int fz = z + world.rand.nextInt(201) - 100;
				world.spawnEntityInWorld(new EntityFallingBlock(world, fx, fy, fz, ModBlocks.corium_block, 0));
			}

			for (int i = 0; i < 19; i++) {
				if (i == 2 || i == 3) {
					EntityBoxcar pippo = new EntityBoxcar(world);
					pippo.posX = x + world.rand.nextGaussian() * 25.0D;
					pippo.posY = 350.0D;
					pippo.posZ = z + world.rand.nextGaussian() * 25.0D;
					world.spawnEntityInWorld(pippo);
					continue;
				}
				int ox = (int) ((world.rand.nextDouble() * 2.0D - 0.5D) * 20.0D);
				int oz = (int) ((world.rand.nextDouble() * 2.0D - 0.5D) * 20.0D);
				spawnDropNuke(world, x + ox, z + oz, 50 + i * 15);
			}

			EntityFallingNuke nuke = new EntityFallingNuke(world, 0.0F, 0.0F, 174.0F, 0.0F, 50.0F, 0.0F, 0.0F);
			nuke.setPosition(x + 0.5D, world.getHeightValue(x, z) + 80.0D, z + 0.5D);
			world.spawnEntityInWorld(nuke);
		}
		return BombReturnCode.DETONATED;
	}
}
