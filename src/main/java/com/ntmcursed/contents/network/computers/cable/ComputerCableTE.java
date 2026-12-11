package com.ntmcursed.contents.network.computers.cable;

import cpw.mods.fml.common.Optional;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.tileentity.TileEntity;

/**
 * Enclosed OpenComputers cable passthrough component.
 */
@Optional.InterfaceList({
	@Optional.Interface(iface = "li.cil.oc.api.network.SimpleComponent", modid = "OpenComputers")
})
public class ComputerCableTE extends TileEntity implements SimpleComponent {

	@Override
	@Optional.Method(modid = "OpenComputers")
	public String getComponentName() {
		return "dummy_enclosed_cable";
	}
}
