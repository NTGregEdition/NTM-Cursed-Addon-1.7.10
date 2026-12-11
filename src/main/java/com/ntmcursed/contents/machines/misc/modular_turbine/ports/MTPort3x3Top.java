package com.ntmcursed.contents.machines.misc.modular_turbine.ports;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator3x3;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MTPort3x3Top extends MTSeparator3x3 implements IMTPortBlock {
	public MTPort3x3Top(String s) {
		super(s);
	}

	@Override
	public DirPos[] getConPos(int x, int y, int z, ForgeDirection facing) {
		return new DirPos[]{
			new DirPos(x, y + 3, z, ForgeDirection.UP)
		};
	}

	@Override
	public TurbineComponentType componentType() {
		return TurbineComponentType.PORT;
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
		makeExtra(world, x, y + 2, z);
	}
}
