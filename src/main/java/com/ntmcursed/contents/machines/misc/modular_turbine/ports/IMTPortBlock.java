package com.ntmcursed.contents.machines.misc.modular_turbine.ports;

import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraftforge.common.util.ForgeDirection;

public interface IMTPortBlock {
	DirPos[] getConPos(int x, int y, int z, ForgeDirection facing);
}
