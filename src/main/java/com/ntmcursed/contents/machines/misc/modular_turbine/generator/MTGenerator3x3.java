package com.ntmcursed.contents.machines.misc.modular_turbine.generator;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class MTGenerator3x3 extends MTGeneratorBase {
	public MTGenerator3x3(String s) {
		super(s);
	}

	@Override
	public int shaftHeight() {
		return 1;
	}

	@Override
	public TurbineComponentType componentType() {
		return TurbineComponentType.GENERATOR;
	}

	@Override
	public int[] canConnectTo() {
		return new int[0];
	}

	@Override
	public int size() {
		return 3;
	}

	@Override
	public double weight() {
		return 0.1;
	}

	@Override
	public int[] getDimensions() {
		return new int[]{ 2, 0, 1, 1, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) return new ModularTurbineComponentTE();
		if (meta >= extra) return new TileEntityProxyCombo(false, false, true);
		return null;
	}

	@Override
	public double generatorPower() {
		return 5;
	}
}
