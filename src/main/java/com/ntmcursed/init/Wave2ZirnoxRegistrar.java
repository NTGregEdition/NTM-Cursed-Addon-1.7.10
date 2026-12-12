package com.ntmcursed.init;

import com.hbm.items.block.ItemBlockBase;
import com.ntmcursed.contents.control.battery.AddonEnumBatteryPack;
import com.ntmcursed.contents.machines.heat.rtheater.HeaterRTGBlock;
import com.ntmcursed.contents.machines.heat.rtheater.HeaterRTGRender;
import com.ntmcursed.contents.machines.heat.rtheater.HeaterRTGTE;
import com.ntmcursed.init.recipes.AddonAnvilRecipes;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

/**
 * Registrar for LCA Wave 2A ZIRNOX UI/Mixins, HeaterRTG, Battery Packs, and Anvil Recipes.
 */
public final class Wave2ZirnoxRegistrar {

	public static Block heater_rt = new HeaterRTGBlock(Material.iron, "heater_rt");

	private Wave2ZirnoxRegistrar() { }

	public static void preInit() {
		GameRegistry.registerBlock(heater_rt, ItemBlockBase.class, heater_rt.getUnlocalizedName());
		GameRegistry.registerTileEntity(HeaterRTGTE.class, "leafia_heater_rt");
		AddonEnumBatteryPack.init();
	}

	public static void init() {
		AddonAnvilRecipes.registerListener();
	}

	public static void postInit() {
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		HeaterRTGRender render = new HeaterRTGRender();
		ClientRegistry.bindTileEntitySpecialRenderer(HeaterRTGTE.class, render);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(heater_rt), render.getRenderer());
	}
}
