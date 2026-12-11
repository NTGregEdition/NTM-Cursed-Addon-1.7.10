package com.ntmcursed.dfc.block;

import com.hbm.main.MainRegistry;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TileExchanger;
import com.ntmcursed.dfc.tile.TilePulser;

import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Pulser, exchanger and creative cemitter: drawn by DfcComponentRender, metadata is the facing, opens its GUI on right click. */
public class BlockDfcPart extends BlockContainer {

	public enum Kind {
		PULSER, EXCHANGER, CEMITTER
	}

	private final Kind kind;

	public BlockDfcPart(Kind kind) {
		super(Material.iron);
		this.kind = kind;
		setHardness(5.0F);
		setResistance(50.0F);
		setCreativeTab(MainRegistry.machineTab);
		// Only the break particles use this icon; the block itself is the addon's OBJ model
		setBlockTextureName("hbm:dfc_receiver");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		switch(kind) {
		case PULSER: return new TilePulser();
		case EXCHANGER: return new TileExchanger();
		default: return new TileCEmitter();
		}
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

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, BlockPistonBase.determineOrientation(world, x, y, z, placer), 2);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {

		if(world.isRemote) return true;
		if(player.isSneaking()) return false;

		FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {

		TileEntity te = world.getTileEntity(x, y, z);

		if(te instanceof TileExchanger && !world.isRemote) {
			ItemStack stack = ((TileExchanger) te).getStackInSlot(0);
			if(stack != null) world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack));
		}

		super.breakBlock(world, x, y, z, block, meta);
	}
}
