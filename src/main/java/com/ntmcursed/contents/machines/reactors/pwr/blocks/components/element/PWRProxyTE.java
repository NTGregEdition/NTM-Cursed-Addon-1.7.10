package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element;

import com.hbm.tileentity.TileEntityProxyInventory;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;

public class PWRProxyTE extends TileEntityProxyInventory {
	@Override
	public TileEntity getTE() {
		if (worldObj == null) return null;
		for (int i = yCoord + 1; i < 256; i++) {
			Block block = worldObj.getBlock(xCoord, i, zCoord);
			if (block instanceof PWRElementBlock) {
				if (worldObj.getBlockMetadata(xCoord, i, zCoord) == 0) {
					return worldObj.getTileEntity(xCoord, i, zCoord);
				}
			} else {
				break;
			}
		}
		return null;
	}
}
