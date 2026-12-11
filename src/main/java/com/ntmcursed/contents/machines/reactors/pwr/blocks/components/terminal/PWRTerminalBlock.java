package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentEntity;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.hooks.pwr.PWRHooks;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.List;

public class PWRTerminalBlock extends BlockMachineBase implements ITooltipProvider, PWRComponentBlock, IRadResistantBlock {
	private final String variantName;
	@SideOnly(Side.CLIENT)
	private IIcon frontIcon;
	@SideOnly(Side.CLIENT)
	private IIcon sideIcon;

	public PWRTerminalBlock(String s) {
		super(Material.iron, 0);
		this.rotatable = true;
		this.variantName = s;
		this.setBlockName("lwr_terminal");
		if ("reactor_hatch".equals(s)) {
			this.setBlockTextureName(CursedAddon.MODID + ":pwr/reactor_hatch");
		} else if ("reactor_hatch_alt".equals(s)) {
			this.setBlockTextureName(CursedAddon.MODID + ":pwr/reactor_hatch_alt");
		} else {
			this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_controller");
		}
		this.setStepSound(Block.soundTypeMetal);
		this.setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if ("reactor_hatch".equals(variantName)) {
			this.frontIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/reactor_hatch");
			this.sideIcon = reg.registerIcon("hbm:brick_concrete");
		} else if ("reactor_hatch_alt".equals(variantName)) {
			this.frontIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/reactor_hatch_alt");
			this.sideIcon = reg.registerIcon("hbm:brick_concrete");
		} else {
			this.frontIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_controller");
			this.sideIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_casing_blank");
		}
		this.blockIcon = this.frontIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int front = (meta < 2 || meta > 5) ? 3 : meta;
		return (side == front) ? this.frontIcon : this.sideIcon;
	}

	@Override
	public int getResistance() {
		return 100;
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
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		this.addStandardInfo(stack, player, tooltip, ext);
		PWRHooks.addRadShieldTooltip(this, tooltip);
		MachineTooltip.addUpdate(tooltip, "tile.reactor_hatch.name");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new PWRTerminalTE();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		PWRComponentEntity entity = getPWR(world, new BlockPos(x, y, z));
		if (entity instanceof PWRTerminalTE) {
			PWRTerminalTE terminal = (PWRTerminalTE) entity;
			PWRData core = terminal.getLinkedCoreDiagnosis();
			if (core != null) {
				if (!world.isRemote) {
					terminal.onPlayerValidate(player);
					if (core.corePos != null) {
						TileEntity coreTe = world.getTileEntity(core.corePos.getX(), core.corePos.getY(), core.corePos.getZ());
						if (coreTe instanceof com.ntmcursed.dev.container_utility.LeafiaPacketReceiver) {
							((com.ntmcursed.dev.container_utility.LeafiaPacketReceiver) coreTe).onPlayerValidate(player);
						}
					}
					FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, x, y, z);
				}
				return true;
			}
		}
		return false;
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean tileEntityShouldCreate(World world, BlockPos pos) {
		return true;
	}
}
