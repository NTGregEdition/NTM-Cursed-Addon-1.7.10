package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import com.ntmcursed.contents.machines.reactors.rbmk.columns.realersim.RBMKRealerSimBlock;
import com.ntmcursed.contents.machines.reactors.rbmk.columns.realersim.RBMKRealerSimTE;
import com.ntmcursed.contents.machines.reactors.rbmk.debris.RBMKDebrisSmoke;
import com.ntmcursed.contents.machines.reactors.rbmk.debris.RBMKDebrisSmokeTE;
import com.ntmcursed.database.ReactorTiers;
import com.ntmcursed.hooks.rbmk.RBMKRenderHooks;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

public final class Wave1CRegistrar {

	public static final Block rbmk_rod_realersim = new RBMKRealerSimBlock(false, "rbmk_rod_realersim", "rbmk_element_realersim")
		.setHardness(15.0F)
		.setResistance(100.0F)
		.setCreativeTab(MainRegistry.machineTab);

	public static final Block rbmk_rod_realersim_mod = new RBMKRealerSimBlock(true, "rbmk_rod_realersim_mod", "rbmk_element_realersim_mod")
		.setHardness(5.0F)
		.setResistance(100.0F)
		.setCreativeTab(MainRegistry.machineTab);

	public static final Block pribris_smoke = new RBMKDebrisSmoke("pribris_smoke");

	private Wave1CRegistrar() {
	}

	public static void preInit() {
		GameRegistry.registerBlock(rbmk_rod_realersim, ItemBlockBase.class, rbmk_rod_realersim.getUnlocalizedName());
		GameRegistry.registerBlock(rbmk_rod_realersim_mod, ItemBlockBase.class, rbmk_rod_realersim_mod.getUnlocalizedName());
		GameRegistry.registerBlock(pribris_smoke, pribris_smoke.getUnlocalizedName());

		GameRegistry.registerTileEntity(RBMKRealerSimTE.class, "rbmk_realer_sim_te");
		GameRegistry.registerTileEntity(RBMKDebrisSmokeTE.class, "pribris_smoke_te");
	}

	public static void init() {
		GameRegistry.addRecipe(new ShapedOreRecipe(
			new ItemStack(rbmk_rod_realersim, 1),
			"ZCZ", "ZRZ", "ZCZ",
			'C', OreDictManager.STEEL.shell(),
			'R', ModBlocks.rbmk_blank,
			'Z', OreDictManager.ZR.nugget()
		));
		GameRegistry.addRecipe(new ShapedOreRecipe(
			new ItemStack(rbmk_rod_realersim_mod, 1),
			"BGB", "GRG", "BGB",
			'G', OreDictManager.GRAPHITE.block(),
			'R', rbmk_rod_realersim,
			'B', OreDictManager.GRAPHITE.ingot()
		));
	}

	public static void postInit() {
		ReactorTiers.addToTier("rbmk", rbmk_rod_realersim, rbmk_rod_realersim_mod);
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		RBMKRenderHooks.initClient();
	}
}
