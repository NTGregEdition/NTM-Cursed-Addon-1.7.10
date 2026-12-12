package com.ntmcursed.contents.machines.powercores.ams.base;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.machine.MachineTooltip;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/** Multiblock AMC Base core generating power from fusion fuel and catalysts. */
public class AMSBaseBlock extends AddonBlockDummyable implements ITooltipProvider {

	public AMSBaseBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName("iron_block");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addCore(tooltip);
		MachineTooltip.addGenerator(tooltip);
		tooltip.add("Yeah I DO know spectrometers don't generate power.");
		tooltip.add("Just shut up.");
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 1, 0, 1, 1, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new AMSBaseTE();
		} else if (meta >= 6) {
			return new TileEntityProxyCombo(true, true, true);
		}
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		x -= dir.offsetX;
		z -= dir.offsetZ;
		makeExtra(world, x, y, z);
		makeExtra(world, x + 1, y, z);
		makeExtra(world, x - 1, y, z);
		makeExtra(world, x, y, z + 1);
		makeExtra(world, x, y, z - 1);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		}
		if (!player.isSneaking()) {
			int[] pos = this.findCore(world, x, y, z);
			if (pos == null) {
				return false;
			}
			FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, pos[0], pos[1], pos[2]);
			return true;
		}
		return false;
	}
}
