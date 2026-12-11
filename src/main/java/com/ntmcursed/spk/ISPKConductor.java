package com.ntmcursed.spk;

import com.hbm.lib.Library;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;

import net.minecraft.tileentity.TileEntity;

public interface ISPKConductor extends ISPKConnector {

	default SPKNode createNode() {
		TileEntity tile = (TileEntity) this;
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		return new SPKNode(new BlockPos(x, y, z)).setConnections(
				new DirPos(x + 1, y, z, Library.POS_X),
				new DirPos(x - 1, y, z, Library.NEG_X),
				new DirPos(x, y + 1, z, Library.POS_Y),
				new DirPos(x, y - 1, z, Library.NEG_Y),
				new DirPos(x, y, z + 1, Library.POS_Z),
				new DirPos(x, y, z - 1, Library.NEG_Z));
	}
}
