package com.ntmcursed.contents.machines.misc.heatex;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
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

/**
 * Multiblock Coolant Heat Exchanger converting LFTR molten salt or NTMF coolants into heated secondary coolant.
 */
public class CoolantHeatexBlock extends AddonBlockDummyable implements ITooltipProvider {

	public CoolantHeatexBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_heatex");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addBoiler(tooltip);
		MachineTooltip.addCondenser(tooltip);
		tooltip.add("Yes, yes, I know this is just a sloppy recolor.");
		tooltip.add("I can't fucking make the texture for a new model ok?");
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

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new CoolantHeatexTE();
		} else if (meta >= 6) {
			return new TileEntityProxyCombo().fluid().power();
		}
		return null;
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 2, 0, 1, 1, 3, 3 };
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);

		x = x + dir.offsetX * o;
		z = z + dir.offsetZ * o;

		ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

		this.makeExtra(world, x + rot.offsetX * 3, y + 1, z + rot.offsetZ * 3);
		this.makeExtra(world, x - rot.offsetX * 3, y + 1, z - rot.offsetZ * 3);
		this.makeExtra(world, x + dir.offsetX + rot.offsetX, y + 1, z + dir.offsetZ + rot.offsetZ);
		this.makeExtra(world, x + dir.offsetX - rot.offsetX, y + 1, z + dir.offsetZ - rot.offsetZ);
		this.makeExtra(world, x - dir.offsetX + rot.offsetX, y + 1, z - dir.offsetZ + rot.offsetZ);
		this.makeExtra(world, x - dir.offsetX - rot.offsetX, y + 1, z - dir.offsetZ - rot.offsetZ);
	}
}
