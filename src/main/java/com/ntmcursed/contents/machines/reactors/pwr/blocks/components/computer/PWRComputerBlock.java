package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.computer;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.blocks.blockbase.AddonRadResistantBlockBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.hooks.pwr.PWRHooks;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.List;

public class PWRComputerBlock extends AddonRadResistantBlockBase implements ITooltipProvider, PWRComponentBlock, ITileEntityProvider {
	public PWRComputerBlock() {
		super(Material.iron, Block.soundTypeMetal, "lwr_signal");
		this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_control_port");
		this.setCreativeTab(MainRegistry.machineTab);
		this.isBlockContainer = true;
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

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new PWRComputerTE();
	}

	@Override
	public boolean tileEntityShouldCreate(World world, BlockPos pos) {
		return true;
	}

	@Override
	public void onBlockAdded(final World world, final int x, final int y, final int z) {
		PWRHooks.onRadResistantAdded(world, x, y, z);
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					BlockPos pos = new BlockPos(x, y, z);
					beginDiagnosis(world, pos, pos);
				}
			});
		}
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		PWRHooks.onRadResistantBreak(world, x, y, z);
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}
}
