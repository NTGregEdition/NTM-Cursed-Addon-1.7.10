package com.ntmcursed.contents.machines.misc.modular_turbine.ports;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator9x9;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MTPort9x9Side extends MTSeparator9x9 implements IMTPortBlock {
	public MTPort9x9Side(String s) {
		super(s);
	}

	@Override
	public DirPos[] getConPos(int x, int y, int z, ForgeDirection facing) {
		ForgeDirection rot = ModularTurbineBlockBase.rotateY(facing);
		return new DirPos[]{
			new DirPos(x + rot.offsetX * 5, y, z + rot.offsetZ * 5, rot),
			new DirPos(x - rot.offsetX * 5, y, z - rot.offsetZ * 5, rot.getOpposite())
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
		ForgeDirection rot = ModularTurbineBlockBase.rotateY(dir);
		makeExtra(world, x + rot.offsetX * 4, y, z + rot.offsetZ * 4);
		makeExtra(world, x - rot.offsetX * 4, y, z - rot.offsetZ * 4);
	}
}
