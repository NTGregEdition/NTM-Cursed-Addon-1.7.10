package com.ntmcursed.contents.debug.rbmk_jet;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class DebugRBMKJetEmitter extends AddonBlockBase {
	public static volatile ClientEmitter clientEmitter = null;

	public interface ClientEmitter {
		void emit(World world, int x, int y, int z);
	}

	public DebugRBMKJetEmitter(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer playerIn, int side, float hitX, float hitY, float hitZ) {
		if (worldIn.isRemote && clientEmitter != null) {
			clientEmitter.emit(worldIn, x, y, z);
		}
		return true;
	}
}
