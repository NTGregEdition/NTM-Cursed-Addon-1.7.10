package com.ntmcursed.contents.machines.misc.modular_turbine.ports;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator7x7;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MTPort7x7Inline extends MTSeparator7x7 implements IMTPortBlock {
	public MTPort7x7Inline(String s) {
		super(s);
	}

	@Override
	public DirPos[] getConPos(int x, int y, int z, ForgeDirection facing) {
		int sy = y + shaftHeight();
		return new DirPos[]{
			new DirPos(x + facing.offsetX, sy, z + facing.offsetZ, facing),
			new DirPos(x - facing.offsetX, sy, z - facing.offsetZ, facing.getOpposite())
		};
	}

	@Override
	public TurbineComponentType componentType() {
		return TurbineComponentType.INLINE_PORT;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) return new MTComponentPortTE();
		if (meta >= extra) return new TileEntityProxyCombo(false, false, true);
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		makeExtra(world, x, y + shaftHeight(), z);
	}
}
