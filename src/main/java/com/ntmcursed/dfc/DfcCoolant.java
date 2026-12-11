package com.ntmcursed.dfc;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.ntmcursed.dfc.block.CursedBlocks;

import net.minecraft.world.World;

public final class DfcCoolant {

	private DfcCoolant() { }

	/** Moves one tick of coolant into the output tank. @return false when the input is empty or not a supported coolant */
	public static boolean consume(FluidTank in, FluidTank out) {

		FluidType type = in.getTankType();
		int amount;
		if(type == Fluids.CRYOGEL) amount = 20;
		else if(type == Fluids.PERFLUOROMETHYL_COLD) amount = 2000;
		else return false;

		if(in.getFill() < amount) return false;

		in.setFill(in.getFill() - amount);
		out.setFill(Math.min(out.getMaxFill(), out.getFill() + amount));
		return true;
	}

	public static void meltdown(World world, int x, int y, int z) {
		world.setBlock(x, y, z, CursedBlocks.fluid_osmiridium);
	}

	/** The hot fluid a coolant turns into, or null if the fluid is no DFC coolant. */
	public static FluidType hotOf(FluidType cold) {
		if(cold == Fluids.CRYOGEL) return CursedFluids.pyrogel;
		if(cold == Fluids.PERFLUOROMETHYL_COLD) return Fluids.PERFLUOROMETHYL_HOT;
		return null;
	}
}
