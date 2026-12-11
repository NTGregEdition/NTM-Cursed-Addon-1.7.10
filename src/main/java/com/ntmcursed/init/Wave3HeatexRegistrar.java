package com.ntmcursed.init;

import com.hbm.items.block.ItemBlockBase;
import com.ntmcursed.contents.machines.misc.heatex.CoolantHeatexBlock;
import com.ntmcursed.contents.machines.misc.heatex.CoolantHeatexRender;
import com.ntmcursed.contents.machines.misc.heatex.CoolantHeatexTE;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

/**
 * Registrar for Wave 3B Coolant Heat Exchanger block, tile entity, and client renderers.
 */
public final class Wave3HeatexRegistrar {

	public static Block coolant_heatex;

	private Wave3HeatexRegistrar() {
	}

	public static void preInit() {
		coolant_heatex = new CoolantHeatexBlock(Material.iron, "coolant_heatex");
		GameRegistry.registerBlock(coolant_heatex, ItemBlockBase.class, "coolant_heatex");
		GameRegistry.registerTileEntity(CoolantHeatexTE.class, "coolant_heatex_te");
	}

	public static void init() {
	}

	public static void postInit() {
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		CoolantHeatexRender render = new CoolantHeatexRender();
		ClientRegistry.bindTileEntitySpecialRenderer(CoolantHeatexTE.class, render);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(coolant_heatex), render.getRenderer());
	}
}
