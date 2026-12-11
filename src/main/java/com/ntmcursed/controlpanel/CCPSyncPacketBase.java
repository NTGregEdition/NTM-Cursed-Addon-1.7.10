package com.ntmcursed.controlpanel;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacketEncoder;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public abstract class CCPSyncPacketBase implements LeafiaCustomPacketEncoder {
	public BlockPos pos;
	public int idx;
	public Control instrument;
	public World world;

	public CCPSyncPacketBase() {
	}

	public CCPSyncPacketBase(BlockPos pos, int idx) {
		this.pos = pos;
		this.idx = idx;
	}

	@Override
	public void encode(LeafiaBuf buf) {
		buf.writeVec3i(pos);
		buf.writeShort(idx);
	}

	protected void readHeader(LeafiaBuf buf) {
		pos = buf.readPos();
		idx = buf.readShort();
	}

	protected Control resolveControl() {
		world = CursedAddon.proxy.getClientWorld();
		if (world == null || pos == null) {
			return null;
		}
		TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (te instanceof TileEntityControlPanel) {
			TileEntityControlPanel ccp = (TileEntityControlPanel) te;
			if (idx >= 0 && idx < ccp.panel.controls.size()) {
				instrument = ccp.panel.controls.get(idx);
				return instrument;
			}
		}
		return null;
	}
}
