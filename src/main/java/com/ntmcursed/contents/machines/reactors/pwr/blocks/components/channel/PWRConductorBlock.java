package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.List;

public class PWRConductorBlock extends AddonBlockBase implements ITooltipProvider, PWRComponentBlock {
	@SideOnly(Side.CLIENT)
	private IIcon endIcon;

	public PWRConductorBlock() {
		super(Material.iron, "lwr_conductor");
		this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_conductor_side");
		this.setStepSound(Wave2PwrCoreRegistrar.PWR.soundTypePWRTube);
		this.setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_conductor_side");
		this.endIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_channel_top");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return (side == 0 || side == 1) ? this.endIcon : this.blockIcon;
	}

	@Override
	public void onBlockAdded(final World world, final int x, final int y, final int z) {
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
	public boolean shouldRenderOnGUI() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		MachineTooltip.addBoiler(tooltip);
		this.addStandardInfo(stack, player, tooltip, ext);
		MachineTooltip.addUpdate(tooltip, "tile.reactor_conductor.name", "tile.reactor_computer.name");
	}

	@Override
	public boolean tileEntityShouldCreate(World world, BlockPos pos) {
		return false;
	}
}
