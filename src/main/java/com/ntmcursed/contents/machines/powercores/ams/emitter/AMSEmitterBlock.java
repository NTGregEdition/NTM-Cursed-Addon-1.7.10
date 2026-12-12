package com.ntmcursed.contents.machines.powercores.ams.emitter;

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

/** Multiblock AMC Emitter mounted above the AMC Base. */
public class AMSEmitterBlock extends AddonBlockDummyable implements ITooltipProvider {

	public AMSEmitterBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName("iron_block");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 5, 0, 2, 2, 2, 2 };
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new AMSEmitterTE();
		} else if (meta >= 6) {
			return new TileEntityProxyCombo(true, true, true);
		}
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		makeExtra(world, x, y + 5, z);
		makeExtra(world, x + 1, y + 5, z);
		makeExtra(world, x - 1, y + 5, z);
		makeExtra(world, x, y + 5, z + 1);
		makeExtra(world, x, y + 5, z - 1);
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
