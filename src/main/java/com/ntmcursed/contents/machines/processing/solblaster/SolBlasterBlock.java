package com.ntmcursed.contents.machines.processing.solblaster;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public class SolBlasterBlock extends AddonBlockDummyable implements ITooltipProvider {
	public SolBlasterBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName("iron_block");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(15.0F);
		this.setResistance(160.0F);
	}

	@Override
	@SuppressWarnings("rawtypes")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		this.addStandardInfo(stack, player, list, ext);
	}

	@Override
	public int[] getDimensions() {
		return new int[]{2, 0, 1, 1, 1, 1};
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new SolBlasterTE();
		} else if (meta >= extra) {
			return new TileEntityProxyCombo(true, false, false);
		}
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		x += dir.offsetX * o;
		z += dir.offsetZ * o;
		MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{4, -3, 0, 0, 0, 0}, this, dir);
		makeExtra(world, x + 1, y, z + 1);
		makeExtra(world, x + 1, y, z - 1);
		makeExtra(world, x - 1, y, z + 1);
		makeExtra(world, x - 1, y, z - 1);
	}

	@Override
	protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
		x += dir.offsetX * o;
		z += dir.offsetZ * o;
		if (!MultiblockHandlerXR.checkSpace(world, x, y, z, new int[]{4, -3, 0, 0, 0, 0}, x, y, z, dir)) {
			return false;
		}
		return MultiblockHandlerXR.checkSpace(world, x, y, z, getDimensions(), x, y, z, dir);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		}
		if (!player.isSneaking()) {
			int[] core = findCore(world, x, y, z);
			if (core == null) {
				return false;
			}
			FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, core[0], core[1], core[2]);
			return true;
		}
		return false;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		world.func_147453_f(x, y, z, this);
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		int[] core = findCore(world, x, y, z);
		if (core != null) {
			TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
			if (te instanceof SolBlasterTE) {
				SolBlasterTE sol = (SolBlasterTE) te;
				int power = 0;
				for (int i = 5; i < 20; i++) {
					if (SolBlasterRecipes.isValidInput(sol.slots[i])) {
						power++;
					}
				}
				return power;
			}
		}
		return 0;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		int[] core = findCore(world, x, y, z);
		if (core != null) {
			TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
			if (te instanceof SolBlasterTE) {
				((SolBlasterTE) te).updateRedstonePower(x, y, z);
			}
		}
		super.onNeighborBlockChange(world, x, y, z, neighbor);
	}
}
