package com.ntmcursed.contents.machines.elevators;

import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EvPulley extends AddonBlockDummyable {
	public EvPulley(Material materialIn, String s) {
		super(materialIn, s);
		setBlockTextureName("hbm:block_steel");
		setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	public int[] getDimensions() {
		return new int[]{0, 0, 1, 1, 1, 1};
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta >= 12) {
			return new EvPulleyTE();
		} else if (meta >= extra) {
			return new TileEntityProxyCombo(false, true, false);
		}
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		ForgeDirection d = dir.getRotation(ForgeDirection.UP);
		this.makeExtra(world, x + dir.offsetX * o - d.offsetX, y, z + dir.offsetZ * o - d.offsetZ);
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}
}
