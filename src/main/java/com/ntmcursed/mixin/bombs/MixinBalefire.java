package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.bomb.Balefire;
import com.ntmcursed.init.Wave2BombsRegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(value = Balefire.class, remap = false)
public abstract class MixinBalefire extends BlockFire {
	@Unique
	private void leafia$catchBalefire(World world, int x, int y, int z, int chance, Random rand, int age, ForgeDirection face) {
		Block target = world.getBlock(x, y, z);
		int flammability = target.getFlammability(world, x, y, z, face);
		if (flammability <= 0) return;

		if (rand.nextInt(chance) < flammability) {
			boolean isTnt = target == Blocks.tnt;
			if (rand.nextInt(age + 10) < 8 && !world.canLightningStrikeAt(x, y, z)) {
				int nextAge = Math.min(15, age + rand.nextInt(5) / 4);
				world.setBlock(x, y, z, this, nextAge, 3);
			} else {
				world.setBlock(x, y, z, Wave2BombsRegistrar.ash_balefire, 0, 3);
			}
			if (isTnt) {
				Blocks.tnt.onBlockDestroyedByPlayer(world, x, y, z, 1);
			}
		}
	}

	@Unique
	private boolean leafia$canNeighborCatchFire(World world, int x, int y, int z) {
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (this.canCatchFire(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.getOpposite())) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private int leafia$getNeighborEncouragement(World world, int x, int y, int z) {
		if (!world.isAirBlock(x, y, z)) {
			return 0;
		}
		int max = 0;
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			max = this.getChanceToEncourageFire(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, max, dir.getOpposite());
		}
		return max;
	}

	@Inject(method = {"updateTick", "func_149674_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onUpdateTick(World world, int x, int y, int z, Random rand, CallbackInfo ci) {
		if (world.getGameRules().getGameRuleBooleanValue("doFireTick")) {
			if (!world.doChunksNearChunkExist(x, y, z, 2)) {
				ci.cancel();
				return;
			}
			if (!this.canPlaceBlockAt(world, x, y, z)) {
				world.setBlockToAir(x, y, z);
				ci.cancel();
				return;
			}

			boolean eternal = world.getBlock(x, y - 1, z) == Wave2BombsRegistrar.baleonitite;
			int age = world.getBlockMetadata(x, y, z);
			if (age < 15) {
				world.setBlockMetadataWithNotify(x, y, z, age + rand.nextInt(3) / 2, 4);
			}

			world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world) + rand.nextInt(35));

			if (!eternal) {
				if (!leafia$canNeighborCatchFire(world, x, y, z)) {
					if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) || age > 3) {
						world.setBlockToAir(x, y, z);
					}
					ci.cancel();
					return;
				}
				if (!this.canCatchFire(world, x, y - 1, z, ForgeDirection.UP) && age == 15 && rand.nextInt(4) == 0) {
					world.setBlockToAir(x, y, z);
					ci.cancel();
					return;
				}
			}

			boolean humid = world.isBlockHighHumidity(x, y, z);
			int humidMod = humid ? -50 : 0;

			leafia$catchBalefire(world, x + 1, y, z, 100 + humidMod, rand, age, ForgeDirection.WEST);
			leafia$catchBalefire(world, x - 1, y, z, 100 + humidMod, rand, age, ForgeDirection.EAST);
			leafia$catchBalefire(world, x, y - 1, z, 80 + humidMod, rand, age, ForgeDirection.UP);
			leafia$catchBalefire(world, x, y + 1, z, 80 + humidMod, rand, age, ForgeDirection.DOWN);
			leafia$catchBalefire(world, x, y, z - 1, 100 + humidMod, rand, age, ForgeDirection.SOUTH);
			leafia$catchBalefire(world, x, y, z + 1, 100 + humidMod, rand, age, ForgeDirection.NORTH);

			for (int dx = -1; dx <= 1; ++dx) {
				for (int dz = -1; dz <= 1; ++dz) {
					for (int dy = -1; dy <= 4; ++dy) {
						if (dx != 0 || dy != 0 || dz != 0) {
							int chance = 100;
							if (dy > 1) {
								chance += (dy - 1) * 100;
							}
							int bx = x + dx;
							int by = y + dy;
							int bz = z + dz;
							int encouragement = leafia$getNeighborEncouragement(world, bx, by, bz);
							if (encouragement > 0) {
								int spread = (encouragement + 40 + world.difficultySetting.getDifficultyId() * 7) / (age + 30);
								if (humid) {
									spread /= 2;
								}
								if (spread > 0 && rand.nextInt(chance) <= spread
										&& (!world.canLightningStrikeAt(bx, by, bz) || world.getBlock(bx, by - 1, bz) == Wave2BombsRegistrar.baleonitite)) {
									int nextAge = Math.min(15, age + rand.nextInt(5) / 4);
									world.setBlock(bx, by, bz, this, nextAge, 3);
								}
							}
						}
					}
				}
			}
		}
		ci.cancel();
	}
}
