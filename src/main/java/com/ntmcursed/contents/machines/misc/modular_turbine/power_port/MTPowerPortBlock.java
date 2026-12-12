package com.ntmcursed.contents.machines.misc.modular_turbine.power_port;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class MTPowerPortBlock extends BlockContainer {
	@SideOnly(Side.CLIENT)
	private IIcon iconPort;
	@SideOnly(Side.CLIENT)
	private IIcon iconConnector;

	public MTPowerPortBlock(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":building/modular_turbine");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":building/modular_turbine");
		this.iconPort = reg.registerIcon(CursedAddon.MODID + ":building/modular_turbine_port");
		this.iconConnector = reg.registerIcon(CursedAddon.MODID + ":building/modular_turbine_connector");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		// Store DOWN (0) as metadata 6 so item rendering (metadata 0) defaults to UP (port on top).
		int face = (meta == 0) ? 1 : (meta == 6 ? 0 : (meta <= 5 ? meta : 1));
		if (side == face) {
			return iconPort;
		}
		if (side == (face ^ 1)) {
			return iconConnector;
		}
		return blockIcon;
	}

	@Override
	public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int dir = BlockPistonBase.determineOrientation(worldIn, x, y, z, placer);
		worldIn.setBlockMetadataWithNotify(x, y, z, dir == 0 ? 6 : dir, 2);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new MTPowerPortTE();
	}
}
