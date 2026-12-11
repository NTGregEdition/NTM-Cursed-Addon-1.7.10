package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionBalefire;
import com.ntmcursed.init.Wave2BombsRegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ExplosionBalefire.class, remap = false)
public class MixinExplosionBalefire {
	@Shadow
	public int radius;
	@Shadow
	public int posX;
	@Shadow
	public int posY;
	@Shadow
	public int posZ;
	@Shadow
	public World worldObj;

	/**
	 * @author ntmleafia
	 * @reason use LCE algorithm
	 */
	@Overwrite
	private void breakColumn(int x, int z) {
		double dist = Math.sqrt(x * x + z * z);
		int amplitude = (int) (this.radius - dist);

		if (amplitude > 0) {
			int pX = this.posX + x;
			int pZ = this.posZ + z;

			int y = Math.min(255, this.posY + 5);
			int ystart = y;
			for (int y0 = y; y0 >= 0; y0--) {
				Block at = this.worldObj.getBlock(pX, y0, pZ);
				if (at.isReplaceable(this.worldObj, pX, y0, pZ)) {
					this.worldObj.setBlockToAir(pX, y0, pZ);
				}
				if (this.worldObj.isAirBlock(pX, y0, pZ)) {
					y = y0;
				} else {
					break;
				}
			}

			int maxdepth = (int) (10 + this.radius * 0.25D);
			int voidDepth = (int) ((maxdepth * amplitude / (double) this.radius) + (Math.sin(amplitude * 0.15D + 2.0D) * 2.0D));

			int yend = Math.min(255, (int) (ystart + maxdepth * 2.5D * Math.pow(Math.cos(dist / (double) this.radius * Math.PI / 2.0D), 0.375D)) - this.worldObj.rand.nextInt(5));
			for (int yc = Math.max(0, ystart); yc < yend - 10; yc++) {
				this.worldObj.setBlock(pX, yc, pZ, Blocks.air, 0, 2);
			}
			int depth = Math.max(y - voidDepth, 0);

			while (y > depth) {
				Block b = this.worldObj.getBlock(pX, y, pZ);
				if (b == ModBlocks.block_schrabidium_cluster) {
					if (this.worldObj.rand.nextInt(10) == 0) {
						this.worldObj.setBlock(pX, y + 1, pZ, ModBlocks.balefire);
						this.worldObj.setBlock(pX, y, pZ, ModBlocks.block_euphemium_cluster, this.worldObj.getBlockMetadata(pX, y, pZ), 3);
					}
					return;
				} else if (b == ModBlocks.cmb_brick_reinforced) {
					if (this.worldObj.rand.nextInt(10) == 0) {
						this.worldObj.setBlock(pX, y + 1, pZ, ModBlocks.balefire);
					}
					return;
				}
				this.worldObj.setBlockToAir(pX, y, pZ);
				y--;
			}

			if (this.worldObj.rand.nextInt(10) == 0) {
				this.worldObj.setBlock(pX, depth + 1, pZ, ModBlocks.balefire);
				Block b = this.worldObj.getBlock(pX, y, pZ);
				if (b == ModBlocks.block_schrabidium_cluster) {
					this.worldObj.setBlock(pX, y, pZ, ModBlocks.block_euphemium_cluster, this.worldObj.getBlockMetadata(pX, y, pZ), 3);
				}
			}

			int startDepth = (int) (6 * amplitude / (double) this.radius);
			for (int i = 0; i <= startDepth; i++) {
				if (depth - i < 0) break;
				if (this.worldObj.getBlock(pX, depth - i, pZ).getMaterial() == Material.rock) {
					this.worldObj.setBlock(pX, depth - i, pZ, Wave2BombsRegistrar.baleonitite, Math.min(5, startDepth - i), 3);
					break;
				}
			}
		}
	}
}
