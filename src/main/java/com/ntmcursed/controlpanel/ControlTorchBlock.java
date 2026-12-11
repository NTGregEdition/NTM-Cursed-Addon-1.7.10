package com.ntmcursed.controlpanel;

import com.hbm.main.MainRegistry;
import com.ntmcursed.dfc.block.CursedBlocks;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class ControlTorchBlock extends BlockTorch implements ITileEntityProvider {

	public static int renderID = RenderingRegistry.getNextAvailableRenderId();

	private final boolean isOn;

	@SideOnly(Side.CLIENT)
	private IIcon iconItem;

	public ControlTorchBlock(boolean isOn) {
		super();
		this.isOn = isOn;
		this.isBlockContainer = true;
		this.setHardness(0.0F);
		this.setStepSound(soundTypeWood);
		this.setLightLevel(isOn ? 0.5F : 0.0F);
		this.setBlockName("control_torch");
		this.setCreativeTab(isOn ? null : MainRegistry.machineTab);
	}

	public boolean isOn() {
		return isOn;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(isOn ? "ntmcursed:radio/radio_torch_on" : "ntmcursed:radio/radio_torch_off");
		this.iconItem = reg.registerIcon("ntmcursed:radio/radio_torch_icon");
	}

	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon() {
		return blockIcon;
	}

	@SideOnly(Side.CLIENT)
	public IIcon getItemIcon() {
		return iconItem;
	}

	@Override
	public int getRenderType() {
		return renderID;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new ControlTorchTE(isOn);
	}

	@Override
	public int tickRate(World world) {
		return 2;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		if (world.getBlockMetadata(x, y, z) == 0) {
			super.onBlockAdded(world, x, y, z);
		}
		if (this.isOn) {
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				world.notifyBlocksOfNeighborChange(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, this);
			}
		}
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (this.isOn) {
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				world.notifyBlocksOfNeighborChange(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, this);
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		if (!this.isOn) {
			return 0;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (meta == 5 && side == 1) return 0;
		if (meta == 3 && side == 3) return 0;
		if (meta == 4 && side == 2) return 0;
		if (meta == 1 && side == 5) return 0;
		if (meta == 2 && side == 4) return 0;
		return 15;
	}

	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
		return side == 0 ? this.isProvidingWeakPower(world, x, y, z, side) : 0;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(CursedBlocks.control_torch_unlit);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return Item.getItemFromBlock(CursedBlocks.control_torch_unlit);
	}

	@Override
	public boolean isAssociatedBlock(Block other) {
		return other == CursedBlocks.control_torch || other == CursedBlocks.control_torch_unlit;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		if (this.isOn) {
			int meta = world.getBlockMetadata(x, y, z);
			double d0 = (double) x + 0.5D + (double) (rand.nextFloat() - 0.5F) * 0.2D;
			double d1 = (double) y + 0.7D + (double) (rand.nextFloat() - 0.5F) * 0.2D;
			double d2 = (double) z + 0.5D + (double) (rand.nextFloat() - 0.5F) * 0.2D;
			double d3 = 0.22D;
			double d4 = 0.27D;

			if (meta == 1) {
				world.spawnParticle("reddust", d0 - d4, d1 + d3, d2, 0.0D, 0.0D, 0.0D);
			} else if (meta == 2) {
				world.spawnParticle("reddust", d0 + d4, d1 + d3, d2, 0.0D, 0.0D, 0.0D);
			} else if (meta == 3) {
				world.spawnParticle("reddust", d0, d1 + d3, d2 - d4, 0.0D, 0.0D, 0.0D);
			} else if (meta == 4) {
				world.spawnParticle("reddust", d0, d1 + d3, d2 + d4, 0.0D, 0.0D, 0.0D);
			} else {
				world.spawnParticle("reddust", d0, d1, d2, 0.0D, 0.0D, 0.0D);
			}
		}
	}
}
