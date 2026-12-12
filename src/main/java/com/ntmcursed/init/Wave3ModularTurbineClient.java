package com.ntmcursed.init;

import com.ntmcursed.contents.machines.misc.modular_turbine.MTClientHelper;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentRender;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreRender;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

/** Client-only registration helper for Wave 3E Modular Turbines. */
@SideOnly(Side.CLIENT)
public final class Wave3ModularTurbineClient {
	private Wave3ModularTurbineClient() { }

	public static void init() {
		MTClientHelper.init();

		ClientRegistry.bindTileEntitySpecialRenderer(MTCoreTE.class, new MTCoreRender());
		ClientRegistry.bindTileEntitySpecialRenderer(ModularTurbineComponentTE.class, new ModularTurbineComponentRender());

		ModularTurbineComponentRender.ModularTurbineComponentItemRender componentItemRender =
			new ModularTurbineComponentRender.ModularTurbineComponentItemRender();
		for (ModularTurbineBlockBase block : ModularTurbineBlockBase.ALL_COMPONENTS_FOR_RENDER) {
			Item item = Item.getItemFromBlock(block);
			if (item != null) {
				MinecraftForgeClient.registerItemRenderer(item, componentItemRender);
			}
		}

		Item coreItem = Item.getItemFromBlock(Wave3ModularTurbineRegistrar.core);
		if (coreItem != null) {
			MinecraftForgeClient.registerItemRenderer(coreItem, new MTCoreRender.MTCoreItemRender());
		}
	}
}
