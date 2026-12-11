package com.ntmcursed.contents.building.light;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import com.hbm.blocks.BlockDummyable;
import com.ntmcursed.init.Wave1ERegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class LightTE extends TileEntity implements IEnergyReceiverMK2 {

	private static final long CONSUMPTION = 1L;
	private static final long INTERVAL = 5L;
	private static final long MAX_POWER = CONSUMPTION * 2L;

	public long power = 0L;
	private boolean isLoaded = true;
	private int timer = 0;

	private void trySubscribe(World world, int x, int y, int z, ForgeDirection dir) {
		Nodespace.PowerNode node = Nodespace.getNode(world, x, y, z);
		if (node != null && node.hasValidNet()) {
			node.net.addReceiver(this);
		}
	}

	public void updateLightEmitters(int bx, int by, int bz, boolean emit) {
		int curY = by;
		for (int i = 0; i < LightEmitter.LIGHT_RANGE; i++) {
			curY--;
			if (curY < 0) break;
			Block b = worldObj.getBlock(bx, curY, bz);
			if (b.getMaterial() == Material.air) {
				if (emit) {
					if (b != Wave1ERegistrar.lightEmitter) {
						worldObj.setBlock(bx, curY, bz, Wave1ERegistrar.lightEmitter, 0, 2);
					}
				} else if (b == Wave1ERegistrar.lightEmitter) {
					worldObj.setBlock(bx, curY, bz, Blocks.air, 0, 2);
				}
			} else {
				break;
			}
		}
	}

	public void clearAllEmitters(int meta) {
		updateLightEmitters(xCoord, yCoord, zCoord, false);
		if (meta <= 13) {
			updateLightEmitters(xCoord + 1, yCoord, zCoord, false);
			updateLightEmitters(xCoord - 1, yCoord, zCoord, false);
		} else {
			updateLightEmitters(xCoord, yCoord, zCoord + 1, false);
			updateLightEmitters(xCoord, yCoord, zCoord - 1, false);
		}
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) return;
		Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
		if (!(block instanceof LightBlock)) return;

		int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
		trySubscribe(worldObj, xCoord, yCoord + 1, zCoord, ForgeDirection.UP);
		int p1x, p1z, p2x, p2z;
		if (meta <= 13) {
			trySubscribe(worldObj, xCoord + 1, yCoord + 1, zCoord, ForgeDirection.UP);
			trySubscribe(worldObj, xCoord - 1, yCoord + 1, zCoord, ForgeDirection.UP);
			p1x = xCoord + 1; p1z = zCoord;
			p2x = xCoord - 1; p2z = zCoord;
		} else {
			trySubscribe(worldObj, xCoord, yCoord + 1, zCoord + 1, ForgeDirection.UP);
			trySubscribe(worldObj, xCoord, yCoord + 1, zCoord - 1, ForgeDirection.UP);
			p1x = xCoord; p1z = zCoord + 1;
			p2x = xCoord; p2z = zCoord - 1;
		}

		boolean isLit = block == Wave1ERegistrar.lightLit;
		boolean shouldBeLit = power > 0L;
		timer++;
		if (timer > INTERVAL) {
			timer = 0;
			power = Math.max(power - CONSUMPTION, 0L);
		}

		if (shouldBeLit != isLit) {
			LightBlock chosen = (LightBlock) (shouldBeLit ? Wave1ERegistrar.lightLit : Wave1ERegistrar.lightUnlit);
			BlockDummyable.safeRem = true;
			try {
				worldObj.setBlock(xCoord, yCoord, zCoord, chosen, meta, 2);
				this.validate();
				worldObj.setTileEntity(xCoord, yCoord, zCoord, this);
				chosen.fillSpace(worldObj, xCoord, yCoord, zCoord, ForgeDirection.getOrientation(meta - BlockDummyable.offset), chosen.getOffset());
			} finally {
				BlockDummyable.safeRem = false;
			}
			updateLightEmitters(xCoord, yCoord, zCoord, shouldBeLit);
			updateLightEmitters(p1x, yCoord, p1z, shouldBeLit);
			updateLightEmitters(p2x, yCoord, p2z, shouldBeLit);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		power = compound.getLong("power");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setLong("power", power);
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public void setPower(long l) {
		power = l;
	}

	@Override
	public long getMaxPower() {
		return MAX_POWER;
	}

	@Override
	public boolean isLoaded() {
		return isLoaded;
	}

	@Override
	public void onChunkUnload() {
		super.onChunkUnload();
		isLoaded = false;
	}

	@Override
	public void invalidate() {
		super.invalidate();
		isLoaded = false;
	}
}
