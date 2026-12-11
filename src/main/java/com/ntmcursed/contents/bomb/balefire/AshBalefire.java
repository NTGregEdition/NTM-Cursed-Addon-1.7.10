package com.ntmcursed.contents.bomb.balefire;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.items.ModItems;
import com.hbm.potion.HbmPotion;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.client.fx.particles.ParticleBalefire;
import com.ntmcursed.client.fx.particles.ParticleBalefireLava;
import com.ntmcursed.contents.minerals.corium.ICoriumOre;
import com.ntmcursed.init.Wave2BombsRegistrar;
import com.ntmcursed.shit.BlockFallingLeafia;
import com.ntmcursed.shit.Bruh;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class AshBalefire extends BlockFallingLeafia {

	public AshBalefire(Material mat, String s, SoundType type) {
		super(mat, s, type);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/ash_balefire");
		this.setTickRandomly(true);
		this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
	}

	@Override
	public int tickRate(World worldIn) {
		return 1;
	}

	@Override
	public void setBlockBoundsForItemRender() {
		this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int layers = (world.getBlockMetadata(x, y, z) & 7) + 1;
		this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, layers * 0.125F, 1.0F);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		int l = world.getBlockMetadata(x, y, z) & 7;
		return AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0D, y + (double) (l * 0.125F), z + 1.0D);
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		if (side == 1) {
			return true;
		}
		if (world.getBlock(x, y, z) == this) {
			return false;
		}
		return super.shouldSideBeRendered(world, x, y, z, side);
	}

	@Override
	public boolean spaceBelow(World world, int x, int y, int z) {
		if (y <= 0) return false;
		Block below = world.getBlock(x, y - 1, z);
		return !below.isOpaqueCube() && !below.isSideSolid(world, x, y - 1, z, ForgeDirection.UP);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote) {
			world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
		}
	}

	@Override
	public void blockLanded(World world, BlockPos pos, Block block, int meta, Bruh entity, Random rand) {
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		int inLayers = (meta & 7) + 1;

		if (!spaceBelow(world, x, y, z)) {
			Block existing = world.getBlock(x, y, z);
			if (existing.isReplaceable(world, x, y, z) && existing != this) {
				world.setBlock(x, y, z, this, meta & 7, 3);
				return;
			} else if (existing == Wave2BombsRegistrar.ash_balefire) {
				int existingLayers = (world.getBlockMetadata(x, y, z) & 7) + 1;
				int combined = existingLayers + inLayers;
				world.setBlockMetadataWithNotify(x, y, z, Math.min(combined, 8) - 1, 3);
				if (combined > 8 && y + 1 < 256 && world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
					world.setBlock(x, y + 1, z, this, (combined - 8) - 1, 3);
					return;
				} else if (combined > 8) {
					int count = drops(combined - 8, rand);
					if (count > 0) {
						entity.entityDropItem(new ItemStack(ModItems.powder_balefire, count), 1.0F);
					}
				}
				return;
			}
		}

		int count = drops(inLayers, rand);
		if (count > 0) {
			entity.entityDropItem(new ItemStack(ModItems.powder_balefire, count), 0.0F);
		}
	}

	private int drops(int layers, Random random) {
		return Math.floorDiv(layers, 2) - random.nextInt(2);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return ModItems.powder_balefire;
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return Math.max(0, drops((meta & 7) + 1, random));
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		entity.setFire(6);
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			((EntityLivingBase) entity).addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 5 * 5, 4));
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		entity.setFire(6);
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			((EntityLivingBase) entity).addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 5 * 5, 4));
		}
	}

	protected boolean isSurroundingBlockFlammable(World world, int x, int y, int z) {
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (this.getCanBlockBurn(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)) {
				return true;
			}
		}
		return false;
	}

	private boolean getCanBlockBurn(World world, int x, int y, int z) {
		if (y < 0 || y >= 256 || !world.blockExists(x, y, z)) return false;
		return world.getBlock(x, y, z).getMaterial().getCanBurn();
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (world.isRemote) return;
		int meta = world.getBlockMetadata(x, y, z);
		int layers = (meta & 7) + 1;

		if (rand.nextInt(4000) == 0) {
			if (layers <= 2) {
				world.setBlock(x, y, z, ModBlocks.balefire);
				return;
			} else {
				world.setBlockMetadataWithNotify(x, y, z, (layers - 2) - 1, 3);
			}
		} else if (rand.nextInt(8) < layers) {
			int tx = x + rand.nextInt(5) - 2;
			int ty = y + rand.nextInt(5) - 2;
			int tz = z + rand.nextInt(5) - 2;
			if (ty >= 0 && ty < 256 && world.blockExists(tx, ty, tz)) {
				Block targetBlock = world.getBlock(tx, ty, tz);
				if (world.isAirBlock(tx, ty, tz) || targetBlock == Wave2BombsRegistrar.ash_balefire) {
					if (isSurroundingBlockFlammable(world, tx, ty, tz)) {
						world.setBlock(tx, ty, tz, ModBlocks.balefire);
					}
				} else {
					if (targetBlock == Blocks.cobblestone
						|| targetBlock == Blocks.stone
						|| targetBlock == Wave2BombsRegistrar.baleonitite
						|| targetBlock == Blocks.monster_egg
						|| targetBlock.getMaterial() == Material.rock) {
						if (targetBlock != ModBlocks.block_corium
							&& targetBlock != ModBlocks.block_corium_cobble
							&& !(targetBlock instanceof ICoriumOre)) {
							int rng = (rand.nextInt(3) + 1) ^ 2;
							if (rng <= 1) {
								world.setBlock(tx, ty, tz, Wave2BombsRegistrar.baleonitite, 2, 3);
							} else if (rng <= 4) {
								world.setBlock(tx, ty, tz, Wave2BombsRegistrar.baleonitite, 1, 3);
							} else if (rng <= 9) {
								world.setBlock(tx, ty, tz, Wave2BombsRegistrar.baleonitite, 0, 3);
							}
						}
					}
				}
			}
		}
		ChunkRadiationManager.proxy.incrementRad(world, x, y, z, 80.0F * 0.01F);
		super.updateTick(world, x, y, z, rand);
		world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world) + rand.nextInt(5));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		super.randomDisplayTick(world, x, y, z, rand);
		if (rand.nextDouble() < 0.2D) {
			world.playSound(x + 0.5D, y, z + 0.5D, "fire.fire", 1.0F, 1.5F, false);
		}
		int layers = (world.getBlockMetadata(x, y, z) & 7) + 1;
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (dir == ForgeDirection.DOWN) continue;
			for (int rep = 0; rep < 2; rep += (rand.nextInt(2) + 1)) {
				int nx = x + dir.offsetX;
				int ny = y + dir.offsetY;
				int nz = z + dir.offsetZ;
				if (world.getBlock(nx, ny, nz).getMaterial() == Material.air) {
					double offs = rand.nextDouble();
					if (dir != ForgeDirection.UP && offs * 8.0D > layers) {
						continue;
					}
					double ix = x + 0.5D + dir.offsetX + rand.nextDouble() - 0.5D;
					double iy = y + offs;
					double iz = z + 0.5D + dir.offsetZ + rand.nextDouble() - 0.5D;

					if (dir.offsetX != 0) {
						ix = x + 0.5D + dir.offsetX * 0.5D + rand.nextDouble() * 0.125D * dir.offsetX;
					}
					if (dir.offsetY != 0) {
						iy = y + layers / 8.0D + rand.nextDouble() * 0.125D;
					}
					if (dir.offsetZ != 0) {
						iz = z + 0.5D + dir.offsetZ * 0.5D + rand.nextDouble() * 0.125D * dir.offsetZ;
					}

					ParticleBalefire fx = new ParticleBalefire(world, ix, iy, iz);
					Minecraft.getMinecraft().effectRenderer.addEffect(fx);
					if (rand.nextInt(2) == 0) {
						ParticleBalefireLava fx2 = new ParticleBalefireLava(world, ix, iy, iz);
						Minecraft.getMinecraft().effectRenderer.addEffect(fx2);
					}
					world.spawnParticle("smoke", ix, iy, iz, 0.0D, 0.0D, 0.0D);
					world.spawnParticle("smoke", ix, iy, iz, 0.0D, 0.1D, 0.0D);
				}
			}
		}
	}
}
