package com.ntmcursed.contents.machines.research.amsp.receiver;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.machine.MachineTooltip;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/** Multiblock Anti-Mass Spectrometer Receiver (WIP). */
public class AMSPReceiverBlock extends AddonBlockDummyable implements ITooltipProvider {

	public AMSPReceiverBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setBlockTextureName("iron_block");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addWIP(tooltip);
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 1, 0, 3, 3, 3, 3 };
	}

	@Override
	public int getOffset() {
		return 3;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		int cx = x + dir.offsetX * o;
		int cz = z + dir.offsetZ * o;
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { 2, -2, 3, -2, 3, 3 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { 2, -2, -2, 3, 3, 3 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { 2, -2, 1, 1, 3, -2 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, cx, y, cz, new int[] { 2, -2, 1, 1, -2, 3 }, this, dir);
	}

	@Override
	protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
		int cx = x + dir.offsetX * o;
		int cz = z + dir.offsetZ * o;
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { 2, -2, 3, -2, 3, 3 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { 2, -2, -2, 3, 3, 3 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { 2, -2, 1, 1, 3, -2 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, cx, y, cz, new int[] { 2, -2, 1, 1, -2, 3 }, x, y, z, dir)) {
			return false;
		}
		return super.checkRequirement(world, x, y, z, dir, o);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new AMSPReceiverTE();
		}
		return null;
	}
}
