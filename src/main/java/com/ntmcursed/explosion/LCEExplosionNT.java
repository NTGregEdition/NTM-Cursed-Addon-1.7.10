package com.ntmcursed.explosion;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.explosion.DfcExplosion;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Full 1.7.10 port of Leafia's {@code LCEExplosionNT}, supporting all {@link LCEExAttrib}
 * modes ({@code DIGAMMA}, {@code DIGAMMA_CIRCUIT}, {@code LAVA_V}, {@code BALEFIRE}, {@code DFC_FALL}, etc.).
 */
public class LCEExplosionNT extends Explosion {
	public static volatile Consumer<ExplosionNTSyncPacket> clientSyncHook = null;

	public final Set<LCEExAttrib> attributes = new HashSet<LCEExAttrib>();

	private final Random explosionRNG = new Random();
	private final World worldObj;
	protected int resolution = 16;
	@SuppressWarnings("rawtypes")
	protected final Map affectedEntities = new HashMap();
	public float explosionSize;
	public double explosionX;
	public double explosionY;
	public double explosionZ;
	public Entity exploder;
	public int iterationLimit = -1;
	public int affectedBlockCount;

	public float maxExplosionResistance = -1.0F;
	public final List<BlockPos> affectedBlockPositions;
	public final List<BlockPos> ignoreBlockPoses = new ArrayList<BlockPos>();
	public List<BlockPos> fallBlocks;

	public static final List<LCEExAttrib> nukeAttribs = Arrays.asList(
		LCEExAttrib.FIRE, LCEExAttrib.NOPARTICLE, LCEExAttrib.NOSOUND, LCEExAttrib.NODROP, LCEExAttrib.NOHURT
	);

	public LCEExplosionNT(World world, Entity exploder, double x, double y, double z, float strength, List<BlockPos> affected, int count) {
		super(world, exploder, x, y, z, strength);
		this.worldObj = world;
		this.explosionSize = strength;
		this.explosionX = x;
		this.explosionY = y;
		this.explosionZ = z;
		this.exploder = exploder;
		this.affectedBlockPositions = affected;
		this.affectedBlockCount = count;
	}

	public LCEExplosionNT(World world, Entity exploder, double x, double y, double z, float strength) {
		this(world, exploder, x, y, z, strength, new ArrayList<BlockPos>(), 0);
	}

	public LCEExplosionNT addAttrib(LCEExAttrib attrib) {
		attributes.add(attrib);
		return this;
	}

	public LCEExplosionNT addAllAttrib(List<LCEExAttrib> attrib) {
		attributes.addAll(attrib);
		return this;
	}

	public LCEExplosionNT overrideResolution(int res) {
		this.resolution = Math.max(2, res);
		return this;
	}

	public void explode() {
		if (worldObj == null) return;
		doNTExplosionA();
		doNTExplosionB();
		if (!worldObj.isRemote && CursedNet.wrapper != null) {
			ExplosionNTSyncPacket packet = new ExplosionNTSyncPacket();
			packet.x = explosionX;
			packet.y = explosionY;
			packet.z = explosionZ;
			packet.size = explosionSize;
			packet.affectedCount = affectedBlockPositions.size();
			packet.attribs = new ArrayList<LCEExAttrib>(attributes);
			CursedNet.wrapper.sendToAllAround(packet, new TargetPoint(worldObj.provider.dimensionId, explosionX, explosionY, explosionZ, 64.0D));
		}
	}

	public static class ExplosionNTSyncPacket extends RecordablePacket {
		public double x;
		public double y;
		public double z;
		public float size;
		public int affectedCount;
		public List<LCEExAttrib> attribs = new ArrayList<LCEExAttrib>();

		@Override
		protected void fromBits(LeafiaBuf buf) {
			this.x = buf.readDouble();
			this.y = buf.readDouble();
			this.z = buf.readDouble();
			this.size = buf.readFloat();
			this.affectedCount = buf.readInt();
			int count = buf.readInt();
			this.attribs = new ArrayList<LCEExAttrib>(count);
			for (int i = 0; i < count; i++) {
				int ord = buf.readByte() & 0xFF;
				if (ord < LCEExAttrib.values().length) {
					this.attribs.add(LCEExAttrib.values()[ord]);
				}
			}
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeDouble(this.x);
			buf.writeDouble(this.y);
			buf.writeDouble(this.z);
			buf.writeFloat(this.size);
			buf.writeInt(this.affectedCount);
			buf.writeInt(this.attribs.size());
			for (int i = 0; i < this.attribs.size(); i++) {
				buf.writeByte(this.attribs.get(i).ordinal());
			}
		}

		public static class Handler implements IMessageHandler<ExplosionNTSyncPacket, IMessage> {
			@Override
			public IMessage onMessage(final ExplosionNTSyncPacket message, MessageContext ctx) {
				if (ctx.side != Side.CLIENT || !FMLCommonHandler.instance().getSide().isClient()) return null;
				final Consumer<ExplosionNTSyncPacket> hook = clientSyncHook;
				if (hook != null) {
					CursedAddon.proxy.queueClientTask(new Runnable() {
						@Override
						public void run() {
							hook.accept(message);
						}
					});
				}
				return null;
			}
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void doNTExplosionA() {
		float origSize = this.explosionSize;
		HashSet<BlockPos> affectedSet = new HashSet<BlockPos>();
		HashSet<BlockPos> fallSet = has(LCEExAttrib.DFC_FALL) ? new HashSet<BlockPos>() : null;

		for (int endX = 0; endX < this.resolution; ++endX) {
			for (int endY = 0; endY < this.resolution; ++endY) {
				for (int endZ = 0; endZ < this.resolution; ++endZ) {
					if (endX == 0 || endX == this.resolution - 1 || endY == 0 || endY == this.resolution - 1 || endZ == 0 || endZ == this.resolution - 1) {
						double ratioX = ((float) endX / ((float) this.resolution - 1.0F) * 2.0F - 1.0F);
						double ratioY = ((float) endY / ((float) this.resolution - 1.0F) * 2.0F - 1.0F);
						double ratioZ = ((float) endZ / ((float) this.resolution - 1.0F) * 2.0F - 1.0F);
						double distance = Math.sqrt(ratioX * ratioX + ratioY * ratioY + ratioZ * ratioZ);
						ratioX /= distance;
						ratioY /= distance;
						ratioZ /= distance;
						float power = this.explosionSize * (0.7F + this.worldObj.rand.nextFloat() * 0.6F);
						double curX = this.explosionX;
						double curY = this.explosionY;
						double curZ = this.explosionZ;

						Material lastMat = Material.air;
						Material lastMat2 = Material.air;
						int steps = 0;
						for (float weaken = 0.3F; power > 0.0F; power -= weaken * 0.75F) {
							int bx = MathHelper.floor_double(curX);
							int by = MathHelper.floor_double(curY);
							int bz = MathHelper.floor_double(curZ);
							BlockPos pos = new BlockPos(bx, by, bz);
							curX += ratioX * weaken;
							curY += ratioY * weaken;
							curZ += ratioZ * weaken;
							if (ignoreBlockPoses.contains(pos)) continue;
							steps++;
							if (iterationLimit >= 0 && steps > iterationLimit) break;

							Block block = this.worldObj.getBlock(bx, by, bz);
							Material mat = block.getMaterial();

							if (mat != Material.air) {
								float resistance = this.exploder != null
									? this.exploder.func_145772_a(this, this.worldObj, bx, by, bz, block)
									: block.getExplosionResistance(null, this.worldObj, bx, by, bz, explosionX, explosionY, explosionZ);
								if (maxExplosionResistance >= 0.0F && resistance > maxExplosionResistance * 3.0F / 5.0F) {
									power = 0.0F;
								}
								power -= (resistance + 0.3F) * weaken;
								if (fallSet != null && power > 0.0F) {
									if (lastMat == Material.air || lastMat2 == Material.air) {
										fallSet.add(pos);
									} else {
										lastMat2 = lastMat;
										lastMat = mat;
										continue;
									}
								}
							}

							if (power > 0.0F && (this.exploder == null || this.exploder.func_145774_a(this, this.worldObj, bx, by, bz, block, power))) {
								affectedSet.add(pos);
							}

							lastMat2 = lastMat;
							lastMat = mat;
						}
					}
				}
			}
		}

		this.affectedBlockPositions.addAll(affectedSet);
		if (fallSet != null) {
			this.fallBlocks = new ArrayList<BlockPos>(fallSet);
		}

		if (!has(LCEExAttrib.NOHURT)) {
			this.explosionSize *= 2.0F;
			int minX = MathHelper.floor_double(this.explosionX - this.explosionSize - 1.0D);
			int maxX = MathHelper.floor_double(this.explosionX + this.explosionSize + 1.0D);
			int minY = MathHelper.floor_double(this.explosionY - this.explosionSize - 1.0D);
			int maxY = MathHelper.floor_double(this.explosionY + this.explosionSize + 1.0D);
			int minZ = MathHelper.floor_double(this.explosionZ - this.explosionSize - 1.0D);
			int maxZ = MathHelper.floor_double(this.explosionZ + this.explosionSize + 1.0D);
			List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder, AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));
			ForgeEventFactory.onExplosionDetonate(this.worldObj, this, list, this.explosionSize);
			Vec3 vec3 = Vec3.createVectorHelper(this.explosionX, this.explosionY, this.explosionZ);

			for (int i = 0; i < list.size(); ++i) {
				Entity entity = (Entity) list.get(i);
				double fraction = entity.getDistance(this.explosionX, this.explosionY, this.explosionZ) / (double) this.explosionSize;
				if (fraction <= 1.0D) {
					double dx = entity.posX - this.explosionX;
					double dy = entity.posY + (double) entity.getEyeHeight() - this.explosionY;
					double dz = entity.posZ - this.explosionZ;
					double dist = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
					if (dist != 0.0D) {
						dx /= dist;
						dy /= dist;
						dz /= dist;
						double exposure = this.worldObj.getBlockDensity(vec3, entity.boundingBox);
						double impact = (1.0D - fraction) * exposure;
						entity.attackEntityFrom(DamageSource.setExplosionSource(this), (float) ((int) ((impact * impact + impact) / 2.0D * 8.0D * (double) this.explosionSize + 1.0D)));
						double knockback = EnchantmentProtection.func_92092_a(entity, impact);
						entity.motionX += dx * knockback;
						entity.motionY += dy * knockback;
						entity.motionZ += dz * knockback;
						if (entity instanceof EntityPlayer) {
							this.affectedEntities.put(entity, Vec3.createVectorHelper(dx * impact, dy * impact, dz * impact));
						}
					}
				}
			}

			this.explosionSize = origSize;
		}
	}

	public void doNTExplosionB() {
		if (!has(LCEExAttrib.NOSOUND)) {
			if (worldObj.isRemote) {
				this.worldObj.playSound(this.explosionX, this.explosionY, this.explosionZ, "random.explode", 4.0F, (1.0F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.2F) * 0.7F, false);
			} else {
				this.worldObj.playSoundEffect(this.explosionX, this.explosionY, this.explosionZ, "random.explode", 4.0F, (1.0F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.2F) * 0.7F);
			}
		}

		if (!has(LCEExAttrib.NOPARTICLE)) {
			if (this.explosionSize >= 2.0F) {
				this.worldObj.spawnParticle("hugeexplosion", this.explosionX, this.explosionY, this.explosionZ, 1.0D, 0.0D, 0.0D);
			} else {
				this.worldObj.spawnParticle("largeexplode", this.explosionX, this.explosionY, this.explosionZ, 1.0D, 0.0D, 0.0D);
			}
		}

		if (!worldObj.isRemote && has(LCEExAttrib.DFC_FALL) && fallBlocks != null) {
			Set<BlockPos> fallSet = new HashSet<BlockPos>(fallBlocks);
			for (int idx = 0; idx < fallBlocks.size(); idx++) {
				BlockPos pos = fallBlocks.get(idx);
				int px = pos.getX();
				int py = pos.getY();
				int pz = pos.getZ();
				Block block = worldObj.getBlock(px, py, pz);
				if (block.getMaterial() == Material.air) continue;

				boolean canFall = true;
				int checkY = py;
				while (true) {
					if (!fallSet.contains(new BlockPos(px, checkY, pz))) {
						canFall = false;
						break;
					}
					if (worldObj.getBlock(px, checkY - 1, pz).getMaterial().isReplaceable()) {
						break;
					}
					checkY--;
				}

				if (canFall && DfcExplosion.isSolidCube(block) && !(block instanceof ITileEntityProvider) && worldObj.rand.nextInt(5) > 0) {
					int meta = worldObj.getBlockMetadata(px, py, pz);
					worldObj.setBlockToAir(px, py, pz);
					EntityFallingBlock falling = new EntityFallingBlock(worldObj, px + 0.5D, py, pz + 0.5D, block, meta);
					falling.field_145812_b = 1;
					worldObj.spawnEntityInWorld(falling);
				} else {
					worldObj.setBlockToAir(px, py, pz);
				}
			}
		}

		if (!has(LCEExAttrib.DFC_FALL)) {
			if (!has(LCEExAttrib.NOPARTICLE)) {
				int maxParticles = Math.min(3000, this.affectedBlockCount);
				for (int l = 0; l < maxParticles; ++l) {
					double rx = this.worldObj.rand.nextFloat() - 0.5D;
					double ry = this.worldObj.rand.nextFloat() - 0.5D;
					double rz = this.worldObj.rand.nextFloat() - 0.5D;
					double rLen = Math.sqrt(rx * rx + ry * ry + rz * rz);
					if (rLen == 0.0D) continue;
					double scale = this.explosionSize * this.worldObj.rand.nextFloat();
					double vx = rx / rLen * scale;
					double vy = ry / rLen * scale;
					double vz = rz / rLen * scale;
					double px = this.explosionX + vx;
					double py = this.explosionY + vy;
					double pz = this.explosionZ + vz;
					double dist = MathHelper.sqrt_double(vx * vx + vy * vy + vz * vz);
					if (dist == 0.0D) continue;
					double dx = vx / dist;
					double dy = vy / dist;
					double dz = vz / dist;
					double speed = 0.5D / (dist / (double) this.explosionSize + 0.1D);
					speed *= (this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3F);
					dx *= speed;
					dy *= speed;
					dz *= speed;
					if (this.worldObj.isAirBlock(MathHelper.floor_double(px), MathHelper.floor_double(py), MathHelper.floor_double(pz))) {
						this.worldObj.spawnParticle("explode", (px + this.explosionX) / 2.0D, (py + this.explosionY) / 2.0D, (pz + this.explosionZ) / 2.0D, dx, dy, dz);
						this.worldObj.spawnParticle("smoke", px, py, pz, dx, dy, dz);
					}
				}
			}

			if (!worldObj.isRemote) {
				Iterator<BlockPos> iterator = this.affectedBlockPositions.iterator();
				while (iterator.hasNext()) {
					BlockPos pos = iterator.next();
					int bx = pos.getX();
					int by = pos.getY();
					int bz = pos.getZ();
					Block block = this.worldObj.getBlock(bx, by, bz);

					if (block.getMaterial() != Material.air) {
						if (block.canDropFromExplosion(this) && !has(LCEExAttrib.NODROP)) {
							float chance = has(LCEExAttrib.ALLDROP) ? 1.0F : 1.0F / this.explosionSize;
							block.dropBlockAsItemWithChance(this.worldObj, bx, by, bz, this.worldObj.getBlockMetadata(bx, by, bz), chance, 0);
						}

						boolean normalCube = block.isNormalCube(this.worldObj, bx, by, bz);
						block.onBlockExploded(this.worldObj, bx, by, bz, this);

						if (normalCube) {
							if (has(LCEExAttrib.DIGAMMA)) {
								this.worldObj.setBlock(bx, by, bz, ModBlocks.ash_digamma);
								if (this.explosionRNG.nextInt(5) == 0 && this.worldObj.isAirBlock(bx, by + 1, bz)) {
									this.worldObj.setBlock(bx, by + 1, bz, ModBlocks.fire_digamma);
								}
							} else if (has(LCEExAttrib.DIGAMMA_CIRCUIT)) {
								if (bx % 3 == 0 && bz % 3 == 0) {
									this.worldObj.setBlock(bx, by, bz, ModBlocks.pribris_digamma);
								} else if ((bx % 3 == 0 || bz % 3 == 0) && this.explosionRNG.nextBoolean()) {
									this.worldObj.setBlock(bx, by, bz, ModBlocks.pribris_digamma);
								} else {
									this.worldObj.setBlock(bx, by, bz, ModBlocks.ash_digamma);
									if (this.explosionRNG.nextInt(5) == 0 && this.worldObj.isAirBlock(bx, by + 1, bz)) {
										this.worldObj.setBlock(bx, by + 1, bz, ModBlocks.fire_digamma);
									}
								}
							} else if (has(LCEExAttrib.LAVA_V)) {
								this.worldObj.setBlock(bx, by, bz, ModBlocks.volcanic_lava_block);
							}
						}
					}
				}

				if (has(LCEExAttrib.FIRE) || has(LCEExAttrib.BALEFIRE) || has(LCEExAttrib.LAVA)) {
					iterator = this.affectedBlockPositions.iterator();
					while (iterator.hasNext()) {
						BlockPos pos = iterator.next();
						int bx = pos.getX();
						int by = pos.getY();
						int bz = pos.getZ();
						Block block = this.worldObj.getBlock(bx, by, bz);
						Block below = this.worldObj.getBlock(bx, by - 1, bz);

						boolean shouldReplace = has(LCEExAttrib.ALLMOD) || this.explosionRNG.nextInt(3) == 0;
						if (block.getMaterial() == Material.air && below.func_149730_j() && shouldReplace) {
							if (has(LCEExAttrib.FIRE)) {
								this.worldObj.setBlock(bx, by, bz, Blocks.fire);
							} else if (has(LCEExAttrib.BALEFIRE)) {
								this.worldObj.setBlock(bx, by, bz, ModBlocks.balefire);
							} else if (has(LCEExAttrib.LAVA)) {
								this.worldObj.setBlock(bx, by, bz, Blocks.flowing_lava);
							}
						}
					}
				}
			}
		}
	}

	@Override
	@SuppressWarnings("rawtypes")
	public Map func_77277_b() {
		return this.affectedEntities;
	}

	@Override
	public EntityLivingBase getExplosivePlacedBy() {
		return this.exploder == null ? null : (this.exploder instanceof EntityTNTPrimed ? ((EntityTNTPrimed) this.exploder).getTntPlacedBy() : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase) this.exploder : null));
	}

	public boolean has(LCEExAttrib attrib) {
		return this.attributes.contains(attrib);
	}

	public enum LCEExAttrib {
		FIRE,
		BALEFIRE,
		DIGAMMA,
		DIGAMMA_CIRCUIT,
		LAVA,
		LAVA_V,
		ALLMOD,
		ALLDROP,
		NODROP,
		NOPARTICLE,
		NOSOUND,
		NOHURT,
		DFC_FALL
	}
}
