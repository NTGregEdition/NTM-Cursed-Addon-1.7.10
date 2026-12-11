package com.ntmcursed.controlpanel.modular;

import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.nodes.Node;
import net.minecraft.nbt.NBTTagCompound;

public interface INodeLoader {
	Node nodeFromNBT(NBTTagCompound tag, NodeSystem sys);
}
