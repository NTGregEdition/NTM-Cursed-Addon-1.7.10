package com.ntmcursed.shit;

import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class Bruh extends EntityFallingBlock {

	public Bruh(World world) {
		super(world);
	}

	public Bruh(World world, double x, double y, double z, Block block) {
		super(world, x, y, z, block);
	}

	public Bruh(World world, double x, double y, double z, Block block, int meta) {
		super(world, x, y, z, block, meta);
	}

	@Override
	public void onUpdate() {
		Block block = this.func_145805_f();
		if (block == null || block.getMaterial() == Material.air) {
			this.setDead();
			return;
		}

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		if (this.field_145812_b++ == 0) {
			int bx = MathHelper.floor_double(this.posX);
			int by = MathHelper.floor_double(this.posY);
			int bz = MathHelper.floor_double(this.posZ);
			if (this.worldObj.getBlock(bx, by, bz) == block) {
				this.worldObj.setBlockToAir(bx, by, bz);
			} else if (!this.worldObj.isRemote) {
				this.setDead();
				return;
			}
		}

		this.motionY -= 0.03999999910593033D;
		this.moveEntity(this.motionX, this.motionY, this.motionZ);

		if (!this.worldObj.isRemote) {
			int ix = MathHelper.floor_double(this.posX);
			int iy = MathHelper.floor_double(this.posY);
			int iz = MathHelper.floor_double(this.posZ);

			if (!this.onGround) {
				if ((this.field_145812_b > 100 && (iy < 1 || iy > 256)) || this.field_145812_b > 600) {
					if (this.field_145813_c) {
						this.entityDropItem(new ItemStack(block, 1, block.damageDropped(this.field_145814_a)), 0.0F);
					}
					this.setDead();
				}
			} else {
				Block groundBlock = this.worldObj.getBlock(ix, iy, iz);
				int belowY = MathHelper.floor_double(this.posY - 0.009999999776482582D);
				if (this.worldObj.isAirBlock(ix, belowY, iz) && BlockFalling.func_149831_e(this.worldObj, ix, belowY, iz)) {
					this.onGround = false;
					return;
				}

				this.motionX *= 0.699999988079071D;
				this.motionZ *= 0.699999988079071D;
				this.motionY *= -0.5D;

				if (groundBlock != Blocks.piston_extension) {
					this.setDead();
					if (block instanceof BlockFallingLeafia) {
						((BlockFallingLeafia) block).blockLanded(this.worldObj, new BlockPos(ix, iy, iz), block, this.field_145814_a, this, this.rand);
					}
				}
			}
		}

		this.motionX *= 0.9800000190734863D;
		this.motionY *= 0.9800000190734863D;
		this.motionZ *= 0.9800000190734863D;
	}
}
