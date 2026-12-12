package com.ntmcursed.contents.machines.reactors.pwr.blocks;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonRadResistantBlockBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.hooks.pwr.PWRHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

public class PWRReflectorBlock extends AddonRadResistantBlockBase implements ITooltipProvider {
	public PWRReflectorBlock() {
		super(Material.iron, Block.soundTypeMetal, "lwr_reflector");
		this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_reflector");
		this.setCreativeTab(MainRegistry.machineTab);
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
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		this.addStandardInfo(stack, player, tooltip, ext);
		PWRHooks.addRadShieldTooltip(this, tooltip);
	}
}
