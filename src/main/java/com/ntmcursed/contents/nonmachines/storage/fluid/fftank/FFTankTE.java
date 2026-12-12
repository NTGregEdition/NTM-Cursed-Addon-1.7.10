package com.ntmcursed.contents.nonmachines.storage.fluid.fftank;

import api.hbm.fluidmk2.FluidNode;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.fluids.FluidTank;

/**
 * Tile entity for {@link FFTankBlock}.
 */
public class FFTankTE extends TileEntityMachineBase {

	protected static final int[] slots_top = new int[]{2};
	protected static final int[] slots_bottom = new int[]{3, 5};
	protected static final int[] slots_side = new int[]{4};

	protected FluidNode node;
	protected FluidType lastType;
	public FluidTank tank;
	public com.hbm.inventory.fluid.tank.FluidTank tankNew;
	private AxisAlignedBB bb = null;

	public FFTankTE() {
		super(6);
		this.tank = new FluidTank(0);
		this.tankNew = new com.hbm.inventory.fluid.tank.FluidTank(Fluids.NONE, 0);
	}

	public FFTankTE(int cap) {
		super(6);
		this.tank = new FluidTank(cap);
		this.tankNew = new com.hbm.inventory.fluid.tank.FluidTank(Fluids.NONE, cap);
	}

	@Override
	public String getName() {
		return "tile.ff_tank.name";
	}

	@Override
	public void updateEntity() {
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
				xCoord - 1,
				yCoord,
				zCoord - 1,
				xCoord + 2,
				yCoord + 3,
				zCoord + 2
			);
		}
		return bb;
	}
}
