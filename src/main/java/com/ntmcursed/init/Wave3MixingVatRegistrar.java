package com.ntmcursed.init;

import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatBlock;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatRenderNeo;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatTE;
import com.ntmcursed.contents.machines.processing.mixingvat.proxy.MixingVatProxy;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

/** Registrar for Wave 3A Mixing Vat block, tile entities, and client renderers. */
public final class Wave3MixingVatRegistrar {

	public static Block mixingvat;

	private static boolean preInitialized = false;
	private static boolean initialized = false;
	private static boolean postInitialized = false;
	private static boolean clientInitialized = false;

	private Wave3MixingVatRegistrar() {
	}

	public static void preInit() {
		if (preInitialized) {
			return;
		}
		preInitialized = true;

		mixingvat = new MixingVatBlock(Material.iron, "mixingvat")
				.setHardness(5.0F)
				.setResistance(10.0F)
				.setCreativeTab(MainRegistry.machineTab);

		GameRegistry.registerBlock(mixingvat, ItemBlockBase.class, "mixingvat");

		GameRegistry.registerTileEntity(MixingVatTE.class, "mixing_vat_te");
		GameRegistry.registerTileEntity(MixingVatProxy.class, "mixing_vat_proxy_te");
	}

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;
		// Note: ass.leafia.ff_mixer is commented out in upstream AddonAssemblerRecipes.
	}

	public static void postInit() {
		if (postInitialized) {
			return;
		}
		postInitialized = true;
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInitialized) {
			return;
		}
		clientInitialized = true;

		ClientRegistry.bindTileEntitySpecialRenderer(MixingVatTE.class, new MixingVatRenderNeo());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(mixingvat), new MixingVatRenderNeo.MixingVatItemRenderNeo());
	}
}
