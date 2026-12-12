package com.ntmcursed.contents.machines.processing.mixingvat;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.processing.mixingvat.proxy.MixingVatProxy;
import com.ntmcursed.dev.LeafiaDebug;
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

/** Multiblock Mixing Vat for dissolving solid nuclear fuel pellets into molten salt coolant. */
public class MixingVatBlock extends AddonBlockDummyable implements ITooltipProvider {
	public MixingVatBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/lftr/pipe_silver");
	}

	@Override
	public int[] getDimensions() {
		return new int[]{1, 0, 2, 0, 0, 1};
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new MixingVatTE();
		} else if (meta >= extra) {
			return new MixingVatProxy();
		}
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection back, int o) {
		super.fillSpace(world, x, y, z, back, o);
		ForgeDirection front = back.getOpposite();
		ForgeDirection right = front.getRotation(ForgeDirection.UP);
		BlockPos pos = new BlockPos(x, y, z);
		LeafiaDebug.debugPos(world, pos.offset(front), 2, 0x0000FF, "Front");
		LeafiaDebug.debugPos(world, pos.offset(right), 2, 0xFF0000, "Right");
		this.makeExtra(world, pos.offset(right));
		this.makeExtra(world, pos.offset(front, 2));
		this.makeExtra(world, pos.offset(front, 2).offset(right));
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return !player.isSneaking();
		}
		if (!player.isSneaking()) {
			int[] core = this.findCore(world, x, y, z);
			if (core == null) {
				return false;
			}
			FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, core[0], core[1], core[2]);
			return true;
		}
		return false;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addWIP(tooltip);
	}
}
