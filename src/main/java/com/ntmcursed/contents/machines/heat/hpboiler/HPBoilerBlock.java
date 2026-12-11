package com.ntmcursed.contents.machines.heat.hpboiler;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public class HPBoilerBlock extends AddonBlockDummyable implements ITooltipProvider {
	public HPBoilerBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName("iron_block");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}

	@Override
	@SuppressWarnings("rawtypes")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		this.addStandardInfo(stack, player, list, ext);
	}

	@Override
	public int[] getDimensions() {
		return new int[]{3, 0, 1, 1, 1, 1};
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new HPBoilerTE();
		} else if (meta >= extra) {
			return new TileEntityProxyCombo(false, false, true);
		}
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		x = x + dir.offsetX * o;
		z = z + dir.offsetZ * o;
		ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
		this.makeExtra(world, x + rot.offsetX, y + 1, z + rot.offsetZ);
		this.makeExtra(world, x - rot.offsetX, y + 1, z - rot.offsetZ);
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
}
