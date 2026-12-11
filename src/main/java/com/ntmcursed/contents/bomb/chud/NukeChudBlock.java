package com.ntmcursed.contents.bomb.chud;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionHandler.PollutionType;
import com.hbm.interfaces.IBomb;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NukeChudBlock extends AddonBlockBase implements ITileEntityProvider, IBomb, ITooltipProvider {
	private static final Method FILL_SPACE_METHOD;

	static {
		try {
			FILL_SPACE_METHOD = BlockDummyable.class.getDeclaredMethod("fillSpace", World.class, int.class, int.class, int.class, ForgeDirection.class, int.class);
			FILL_SPACE_METHOD.setAccessible(true);
		} catch (Exception e) {
			throw new RuntimeException("Failed to reflect BlockDummyable.fillSpace", e);
		}
	}

	public NukeChudBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":sellafield_slaked");
		this.isBlockContainer = true;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new NukeChudTE();
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote && world.isBlockIndirectlyGettingPowered(x, y, z)) {
			world.setBlockToAir(x, y, z);
			igniteTestBomb(world, null, x, y, z);
		}
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	public boolean igniteTestBomb(World world, Entity detonator, int x, int y, int z) {
		if (!world.isRemote) {
			world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.explode", 20.0F, 1.0F);
			int range = 50;
			Set<ChunkPosition> dummyCores = new HashSet<ChunkPosition>();
			for (int xo = -range; xo <= range; xo++) {
				for (int yo = -range; yo <= range; yo++) {
					for (int zo = -range; zo <= range; zo++) {
						int bx = x + xo;
						int by = y + yo;
						int bz = z + zo;
						if (by < 0 || by > 255) continue;
						Block block = world.getBlock(bx, by, bz);
						if (block instanceof BlockDummyable) {
							int[] core = ((BlockDummyable) block).findCore(world, bx, by, bz);
							if (core != null) {
								dummyCores.add(new ChunkPosition(core[0], core[1], core[2]));
							}
						}
						if (block == Blocks.grass) {
							if (world.rand.nextInt(3) == 2) {
								world.setBlock(bx, by, bz, ModBlocks.dirt_oily, 0, 3);
							} else {
								world.setBlock(bx, by, bz, ModBlocks.dirt_dead, 0, 3);
							}
						} else if (block instanceof BlockLeaves) {
							world.setBlockToAir(bx, by, bz);
						} else if (block instanceof BlockTallGrass) {
							world.setBlock(bx, by, bz, ModBlocks.plant_dead, world.rand.nextInt(5), 3);
						} else if (block != Blocks.air) {
							String reg = Block.blockRegistry.getNameForObject(block);
							if (reg != null && (reg.contains("brick") || reg.contains("concrete"))) {
								world.setBlockToAir(bx, by, bz);
							}
						}
					}
				}
			}

			for (ChunkPosition corePos : dummyCores) {
				int cx = corePos.chunkPosX;
				int cy = corePos.chunkPosY;
				int cz = corePos.chunkPosZ;
				Block blk = world.getBlock(cx, cy, cz);
				if (blk instanceof BlockDummyable) {
					BlockDummyable dummyable = (BlockDummyable) blk;
					int meta = world.getBlockMetadata(cx, cy, cz);
					world.setBlockToAir(cx, cy, cz);
					int ny = cy + world.rand.nextInt(15) + 10;
					if (ny < 250 && meta >= 12) {
						ForgeDirection dir = ForgeDirection.getOrientation(meta - BlockDummyable.offset);
						world.setBlock(cx, ny, cz, dummyable, dir.ordinal() + BlockDummyable.offset, 2);
						try {
							int ox = cx - dir.offsetX * dummyable.getOffset();
							int oy = ny - dir.offsetY * dummyable.getOffset();
							int oz = cz - dir.offsetZ * dummyable.getOffset();
							FILL_SPACE_METHOD.invoke(dummyable, world, ox, oy, oz, dir, dummyable.getOffset());
						} catch (Throwable e) {
							throw new RuntimeException(e);
						}
					}
				}
			}

			for (int i = 0; i < 15; i++) {
				generateYellowBarrelTower(world, x + world.rand.nextInt(range * 2 + 1) - range, z + world.rand.nextInt(range * 2 + 1) - range);
			}
			pollute(world, x, y, z);
			return true;
		}
		return false;
	}

	public static void generateYellowBarrelTower(World world, int x, int z) {
		for (int xo = -2; xo <= 2; xo++) {
			for (int zo = -2; zo <= 2; zo++) {
				if ((zo == -2 || zo == 2) && (xo == -2 || xo == 2)) {
					if (world.rand.nextInt(3) != 0) continue;
				}
				int y = world.getHeightValue(x + xo, z + zo);
				placeYellowBarrel(world, x + xo, y, z + zo, 100);
			}
		}
		int y = world.getHeightValue(x, z);
		int height = 15 + world.rand.nextInt(10);
		for (int yo = 0; yo < height; yo++) {
			placeYellowBarrel(world, x, y + yo, z, 100);
			if (yo < height - 2) {
				placeYellowBarrel(world, x + 1, y + yo, z, 65);
				placeYellowBarrel(world, x - 1, y + yo, z, 65);
				placeYellowBarrel(world, x, y + yo, z + 1, 65);
				placeYellowBarrel(world, x, y + yo, z - 1, 65);
				placeYellowBarrel(world, x + 1, y + yo, z + 1, 20);
				placeYellowBarrel(world, x + 1, y + yo, z - 1, 20);
				placeYellowBarrel(world, x - 1, y + yo, z + 1, 20);
				placeYellowBarrel(world, x - 1, y + yo, z - 1, 20);
			}
		}
	}

	public static void placeYellowBarrel(World world, int x, int y, int z, int chance) {
		if (y < 0 || y > 255) return;
		if (chance < 100 && world.rand.nextInt(100) > chance) return;
		if (world.rand.nextBoolean()) {
			world.setBlock(x, y, z, ModBlocks.yellow_barrel, 0, 3);
		} else {
			world.setBlock(x, y, z, ModBlocks.sellafield, world.rand.nextInt(3) + 3, 3);
		}
	}

	// Pollution regions are 64x64 (PollutionHandler keys on pos >> 6). Native diffusion is slow,
	// so seed an immediate Gaussian fallout footprint.
	private static void pollute(World world, int x, int y, int z) {
		int cx = x >> 6;
		int cz = z >> 6;
		final int regionRadius = 3;
		final double sigma = 1.5;
		for (int dx = -regionRadius; dx <= regionRadius; dx++) {
			for (int dz = -regionRadius; dz <= regionRadius; dz++) {
				float amount = (float) (10000.0 * Math.exp(-(dx * dx + dz * dz) / (2.0 * sigma * sigma)));
				if (amount < 1.0F) continue;
				PollutionHandler.incrementPollution(world, (cx + dx) << 6, y, (cz + dz) << 6, PollutionType.SOOT, amount);
			}
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
		int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		int meta;
		if (i == 0) meta = 5;
		else if (i == 1) meta = 3;
		else if (i == 2) meta = 4;
		else meta = 2;
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
	}

	@Override
	public BombReturnCode explode(World world, int x, int y, int z) {
		if (!world.isRemote) {
			world.setBlockToAir(x, y, z);
			igniteTestBomb(world, null, x, y, z);
			return BombReturnCode.DETONATED;
		}
		return BombReturnCode.UNDEFINED;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		tooltip.add("\u00a72[Chud Bomb]\u00a7r");
		tooltip.add(" \u00a7e" + I18nUtil.resolveKey("desc.radius", 50) + "\u00a7r");
	}
}
