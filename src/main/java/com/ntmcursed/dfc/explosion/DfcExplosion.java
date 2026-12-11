// SPDX-FileCopyrightText: 2020-2021 Drillgon200 <drillgon200@gmail.com>
// SPDX-FileCopyrightText: 2025 Leafia
// SPDX-FileCopyrightText: 2026 xlzv
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LGPL-3.0-only

package com.ntmcursed.dfc.explosion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.ntmcursed.net.FxSender;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

/**
 * Ray cast explosion used by the DFC. Port of Leafia's LCEExplosionNT (itself based on NTM's ExplosionNT):
 * optional resistance cap, iteration cap, ignored positions and a mode where blocks above open air topple instead of vanishing.
 */
public class DfcExplosion extends Explosion {

	public static final int FIRE = 1;
	public static final int DFC_FALL = 2;

	private static final float STEP = 0.3F;

	private final World world;
	private final List<int[]> ignored = new ArrayList<int[]>();
	private final Set<ChunkPosition> affected = new HashSet<ChunkPosition>();
	private int resolution = 16;
	private int iterationLimit = -1;
	private float maxResistance = -1.0F;
	private int flags;

	public DfcExplosion(World world, double x, double y, double z, float strength) {
		super(world, null, x, y, z, strength);
		this.world = world;
	}

	public DfcExplosion resolution(int resolution) {
		this.resolution = Math.max(resolution, 2);
		return this;
	}

	public DfcExplosion iterationLimit(int limit) {
		this.iterationLimit = limit;
		return this;
	}

	/** Rays stop at blocks whose resistance exceeds three fifths of this value. */
	public DfcExplosion maxResistance(float resistance) {
		this.maxResistance = resistance;
		return this;
	}

	public DfcExplosion ignore(int x, int y, int z) {
		ignored.add(new int[] {x, y, z});
		return this;
	}

	public DfcExplosion flags(int flags) {
		this.flags = flags;
		return this;
	}

	private boolean has(int flag) {
		return (flags & flag) != 0;
	}

	/** Sound and particles reach clients within this many blocks, the same reach the addon's explosion sync packet has. */
	private static final double FX_RANGE = 64.0D;

	public void explode() {
		if(world.isRemote) return;
		Set<ChunkPosition> falling = castRays();
		hurtEntities();
		world.playSoundEffect(explosionX, explosionY, explosionZ, "random.explode", 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
		int count = affected.size();
		applyBlocks(falling);
		FxSender.explosion(world, explosionX, explosionY, explosionZ, explosionSize, count, flags, FX_RANGE);
	}

	/**
	 * Client half of an explosion: sound, the big flash particle and, unless blocks topple, the spray of smoke.
	 * Runs on the client when the explosion packet arrives.
	 */
	public static void clientEffects(World world, double x, double y, double z, float size, int affectedCount, int flags) {

		world.playSound(x, y, z, "random.explode", 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F, false);
		world.spawnParticle(size >= 2.0F ? "hugeexplosion" : "largeexplode", x, y, z, 1.0D, 0.0D, 0.0D);

		if((flags & DFC_FALL) != 0) return;

		for(int i = 0; i < Math.min(3000, affectedCount); i++) {

			double rx = world.rand.nextFloat() - 0.5D;
			double ry = world.rand.nextFloat() - 0.5D;
			double rz = world.rand.nextFloat() - 0.5D;
			double rl = Math.sqrt(rx * rx + ry * ry + rz * rz);
			double scale = size * world.rand.nextFloat();
			double vx = rx / rl * scale;
			double vy = ry / rl * scale;
			double vz = rz / rl * scale;

			double px = x + vx;
			double py = y + vy;
			double pz = z + vz;
			double length = Math.sqrt(vx * vx + vy * vy + vz * vz);
			vx /= length;
			vy /= length;
			vz /= length;

			double speed = 0.5D / (length / size + 0.1D);
			speed *= world.rand.nextFloat() * world.rand.nextFloat() + 0.3F;
			vx *= speed;
			vy *= speed;
			vz *= speed;

			if(world.isAirBlock(MathHelper.floor_double(px), MathHelper.floor_double(py), MathHelper.floor_double(pz))) {
				world.spawnParticle("explode", (px + x) / 2.0D, (py + y) / 2.0D, (pz + z) / 2.0D, vx, vy, vz);
				world.spawnParticle("smoke", px, py, pz, vx, vy, vz);
			}
		}
	}

	private boolean isIgnored(int x, int y, int z) {
		for(int i = 0; i < ignored.size(); i++) {
			int[] pos = ignored.get(i);
			if(pos[0] == x && pos[1] == y && pos[2] == z) return true;
		}
		return false;
	}

	/** @return the blocks that were reached with air beside them, only filled in DFC_FALL mode */
	private Set<ChunkPosition> castRays() {

		Set<ChunkPosition> falling = has(DFC_FALL) ? new HashSet<ChunkPosition>() : null;
		float divisor = resolution - 1.0F;
		int last = resolution - 1;

		for(int i = 0; i < resolution; i++) {
			for(int j = 0; j < resolution; j++) {
				for(int k = 0; k < resolution; k++) {

					if(i != 0 && i != last && j != 0 && j != last && k != 0 && k != last) continue;

					double dx = i / divisor * 2.0F - 1.0F;
					double dy = j / divisor * 2.0F - 1.0F;
					double dz = k / divisor * 2.0F - 1.0F;
					double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
					dx /= length;
					dy /= length;
					dz /= length;

					castRay(dx, dy, dz, falling);
				}
			}
		}

		return falling;
	}

	private void castRay(double dx, double dy, double dz, Set<ChunkPosition> falling) {

		float power = explosionSize * (0.7F + world.rand.nextFloat() * 0.6F);
		double cx = explosionX;
		double cy = explosionY;
		double cz = explosionZ;
		Material lastMaterial = Material.air;
		Material lastMaterial2 = Material.air;
		int iterations = 0;

		for(; power > 0.0F; power -= STEP * 0.75F) {

			int x = MathHelper.floor_double(cx);
			int y = MathHelper.floor_double(cy);
			int z = MathHelper.floor_double(cz);
			cx += dx * STEP;
			cy += dy * STEP;
			cz += dz * STEP;

			if(isIgnored(x, y, z)) continue;
			if(iterationLimit >= 0 && ++iterations > iterationLimit) break;

			Block block = world.getBlock(x, y, z);
			Material material = block.getMaterial();

			if(material != Material.air) {
				float resistance = block.getExplosionResistance(null, world, x, y, z, explosionX, explosionY, explosionZ);
				if(maxResistance >= 0.0F && resistance > maxResistance * 3.0F / 5.0F) power = 0.0F;
				power -= (resistance + STEP) * STEP;

				if(falling != null && power > 0.0F) {
					if(lastMaterial == Material.air || lastMaterial2 == Material.air) {
						falling.add(new ChunkPosition(x, y, z));
					} else {
						lastMaterial2 = lastMaterial;
						lastMaterial = material;
						continue;
					}
				}
			}

			if(power > 0.0F) affected.add(new ChunkPosition(x, y, z));

			lastMaterial2 = lastMaterial;
			lastMaterial = material;
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void hurtEntities() {

		float size = explosionSize * 2.0F;
		int minX = MathHelper.floor_double(explosionX - size - 1.0D);
		int maxX = MathHelper.floor_double(explosionX + size + 1.0D);
		int minY = MathHelper.floor_double(explosionY - size - 1.0D);
		int maxY = MathHelper.floor_double(explosionY + size + 1.0D);
		int minZ = MathHelper.floor_double(explosionZ - size - 1.0D);
		int maxZ = MathHelper.floor_double(explosionZ + size + 1.0D);

		@SuppressWarnings("unchecked")
		List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));
		Vec3 origin = Vec3.createVectorHelper(explosionX, explosionY, explosionZ);
		DamageSource source = DamageSource.setExplosionSource(this);

		for(int i = 0; i < list.size(); i++) {

			Entity entity = list.get(i);
			double fraction = entity.getDistance(explosionX, explosionY, explosionZ) / size;
			if(fraction > 1.0D) continue;

			double dx = entity.posX - explosionX;
			double dy = entity.posY + entity.getEyeHeight() - explosionY;
			double dz = entity.posZ - explosionZ;
			double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
			if(distance == 0.0D) continue;

			dx /= distance;
			dy /= distance;
			dz /= distance;

			double exposure = world.getBlockDensity(origin, entity.boundingBox);
			double impact = (1.0D - fraction) * exposure;
			entity.attackEntityFrom(source, (int) ((impact * impact + impact) / 2.0D * 8.0D * size + 1.0D));
			double knockback = EnchantmentProtection.func_92092_a(entity, impact);
			entity.motionX += dx * knockback;
			entity.motionY += dy * knockback;
			entity.motionZ += dz * knockback;

			// Players get their push through the explosion's own map, which the server sends to the client
			if(entity instanceof EntityPlayer) func_77277_b().put(entity, Vec3.createVectorHelper(dx * impact, dy * impact, dz * impact));
		}
	}

	private void applyBlocks(Set<ChunkPosition> falling) {

		if(falling != null) {
			applyFalling(falling);
			return;
		}

		for(ChunkPosition pos : affected) {
			int x = pos.chunkPosX;
			int y = pos.chunkPosY;
			int z = pos.chunkPosZ;
			Block block = world.getBlock(x, y, z);
			if(block.getMaterial() == Material.air) continue;
			if(block.canDropFromExplosion(this)) block.dropBlockAsItemWithChance(world, x, y, z, world.getBlockMetadata(x, y, z), 1.0F / explosionSize, 0);
			block.onBlockExploded(world, x, y, z, this);
		}

		if(!has(FIRE)) return;

		for(ChunkPosition pos : affected) {
			int x = pos.chunkPosX;
			int y = pos.chunkPosY;
			int z = pos.chunkPosZ;
			if(world.getBlock(x, y, z).getMaterial() == Material.air && world.getBlock(x, y - 1, z).isOpaqueCube() && world.rand.nextInt(3) == 0) world.setBlock(x, y, z, Blocks.fire);
		}
	}

	private void applyFalling(Set<ChunkPosition> falling) {

		for(ChunkPosition pos : falling) {

			int x = pos.chunkPosX;
			int y = pos.chunkPosY;
			int z = pos.chunkPosZ;
			Block block = world.getBlock(x, y, z);
			if(block.getMaterial() == Material.air) continue;

			if(canTopple(falling, x, y, z) && isSolidCube(block) && !(block instanceof ITileEntityProvider) && world.rand.nextInt(5) > 0) {
				// The entity clears the block itself on its first tick
				world.spawnEntityInWorld(new EntityFallingBlock(world, x + 0.5D, y, z + 0.5D, block, world.getBlockMetadata(x, y, z)));
			} else {
				world.setBlockToAir(x, y, z);
			}
		}

		for(ChunkPosition pos : affected) {
			if(!falling.contains(pos)) world.setBlockToAir(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
		}
	}

	/** A block topples when a column of affected blocks below it ends in open space. */
	private boolean canTopple(Set<ChunkPosition> falling, int x, int y, int z) {

		int check = y;

		while(true) {
			if(!falling.contains(new ChunkPosition(x, check, z))) return false;
			if(world.getBlock(x, check - 1, z).getMaterial().isReplaceable()) return true;
			check--;
		}
	}

	/** Leafia's isSolidVisibleCube: a full, solid, non replaceable block drawn by its model. */
	public static boolean isSolidCube(Block block) {
		Material material = block.getMaterial();
		return block.renderAsNormalBlock() && material.isSolid() && !material.isReplaceable() && block.getRenderType() == 0;
	}
}
