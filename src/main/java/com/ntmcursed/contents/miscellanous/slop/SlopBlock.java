package com.ntmcursed.contents.miscellanous.slop;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.List;

public class SlopBlock extends BlockMachineBase implements ITooltipProvider {
	@SideOnly(Side.CLIENT)
	private IIcon frontIcon;
	@SideOnly(Side.CLIENT)
	private IIcon casingIcon;

	public SlopBlock(Material materialIn, String s) {
		super(materialIn, 0);
		this.rotatable = true;
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.frontIcon = reg.registerIcon(CursedAddon.MODID + ":slop_reactor");
		this.casingIcon = reg.registerIcon(CursedAddon.MODID + ":slop_reactor_casing");
		this.blockIcon = this.casingIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int front = (meta == 0) ? 3 : meta;
		return (side == front) ? this.frontIcon : this.casingIcon;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new SlopTE();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		}
		if (!player.isSneaking()) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof SlopTE) {
				SlopTE slop = (SlopTE) te;
				if (slop.checkFormed(true)) {
					FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, x, y, z);
					return true;
				}
			}
			return true;
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("rawtypes")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		this.addStandardInfo(stack, player, list, ext);
	}
}
