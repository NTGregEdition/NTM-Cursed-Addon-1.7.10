package com.ntmcursed.contents.machines.reactors.pwr.blocks;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonRadResistantBlockBase;
import com.ntmcursed.hooks.pwr.PWRHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

public class PWRHullBlock extends AddonRadResistantBlockBase implements ITooltipProvider {
	public PWRHullBlock() {
		super(Material.iron, "lwr_casing");
		this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_casing");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setStepSound(Block.soundTypeMetal);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		PWRHooks.onRadResistantAdded(world, x, y, z);
		super.onBlockAdded(world, x, y, z);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		PWRHooks.onRadResistantBreak(world, x, y, z);
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("rawtypes")
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		this.addStandardInfo(stack, player, tooltip, ext);
		PWRHooks.addRadShieldTooltip(this, tooltip);
	}
}
