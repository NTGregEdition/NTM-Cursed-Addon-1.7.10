package com.ntmcursed.contents.machines.reactors.apr.blocks.outlet;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import com.ntmcursed.dev.machine.MachineTooltip;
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

public class APRPowerOutletBlock extends AddonBlockContainer implements ITooltipProvider {

	@SideOnly(Side.CLIENT)
	private IIcon outletIcon;
	@SideOnly(Side.CLIENT)
	private IIcon sideIcon;

	public APRPowerOutletBlock(Material m, String s) {
		super(m, s);
		setStepSound(soundTypeMetal);
		setCreativeTab(MainRegistry.controlTab);
		setBlockTextureName(CursedAddon.MODID + ":apr/apr_outlet");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.outletIcon = reg.registerIcon(CursedAddon.MODID + ":apr/apr_outlet");
		this.sideIcon = reg.registerIcon(CursedAddon.MODID + ":apr/apr_plating_dark");
		this.blockIcon = this.outletIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (side == 0 || side == 1) {
			return this.outletIcon != null ? this.outletIcon : this.blockIcon;
		}
		return this.sideIcon != null ? this.sideIcon : this.blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		MachineTooltip.addMultiblock(list);
		addStandardInfo(stack, player, list, ext);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new APRPowerOutletTE();
	}
}
