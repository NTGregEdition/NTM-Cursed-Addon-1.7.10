package com.ntmcursed.dfc.block;

import com.hbm.blocks.machine.CoreComponent;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;

import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** An absorber that never overheats: MixinTileEntityCoreReceiver only builds up stress on NTM's own absorber block. */
public class BlockReinforcedAbsorber extends CoreComponent {

	public BlockReinforcedAbsorber() {
		super(Material.iron);
		setHardness(5.0F);
		setResistance(50.0F);
		setCreativeTab(MainRegistry.machineTab);
		setBlockTextureName("hbm:dfc_receiver");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityCoreReceiver();
	}
}
