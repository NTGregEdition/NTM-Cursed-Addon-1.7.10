package com.ntmcursed.contents.debug.circle_test;

import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreBlock;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.math.FiaMatrix.RotationOrder;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class CircleTestBlock extends AddonBlockBase {
	public CircleTestBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer playerIn, int side, float hitX, float hitY, float hitZ) {
		if (!worldIn.isRemote) {
			Map<BlockPos, MetaBlock> states = new HashMap<BlockPos, MetaBlock>();
			APRCoreBlock.generateTorus(new BlockPos(x, y, z), 6.0D, states);
			for (Entry<BlockPos, MetaBlock> entry : states.entrySet()) {
				BlockPos p = entry.getKey();
				MetaBlock mb = entry.getValue();
				worldIn.setBlock(p.getX(), p.getY(), p.getZ(), mb.block, mb.meta, 3);
			}
		}
		return true;
	}

	public static void generateCircle(World world, BlockPos pos, double radius, Block block, int meta) {
		double subdivs = Math.floor(radius * 2.0D * Math.PI / 4.0D);
		if (subdivs <= 0.0D) {
			return;
		}
		FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(0.5D, 0.5D, 0.5D));
		for (int i = 0; i <= subdivs; i++) {
			double ratio = i / subdivs;
			Vec3 offset = mat.rotate(RotationOrder.XYZ, 0.0D, ratio * 90.0D, 0.0D).translate(0.0D, 0.0D, -radius + 0.25D).position;
			int ox = MathHelper.floor_double(offset.xCoord);
			int oz = MathHelper.floor_double(offset.zCoord);
			world.setBlock(pos.getX() + ox, pos.getY(), pos.getZ() + oz, block, meta, 3);
			world.setBlock(pos.getX() - ox, pos.getY(), pos.getZ() + oz, block, meta, 3);
			world.setBlock(pos.getX() + ox, pos.getY(), pos.getZ() - oz, block, meta, 3);
			world.setBlock(pos.getX() - ox, pos.getY(), pos.getZ() - oz, block, meta, 3);
		}
	}
}
