package com.ntmcursed.contents.network.computers.cable;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import java.util.List;

/**
 * Full-block enclosed OpenComputers cable, optionally radiation-shielded.
 */
public class ComputerCableBlock extends AddonBlockBase implements ITileEntityProvider, IRadResistantBlock, ITooltipProvider {

	private final boolean radSealed;

	public ComputerCableBlock(Material m, String s, boolean radSealed, String tex) {
		super(m, s);
		this.radSealed = radSealed;
		this.setBlockTextureName(CursedAddon.MODID + ":" + tex);
		this.setCreativeTab(MainRegistry.machineTab);
		this.isBlockContainer = true;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new ComputerCableTE();
	}

	@Override
	public int getResistance() {
		return radSealed ? 100 : 0;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		if (radSealed && ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
		super.onBlockAdded(world, x, y, z);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (radSealed && ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		if (radSealed) {
			tooltip.add(EnumChatFormatting.DARK_GREEN + "[" + I18nUtil.resolveKey("trait.radshield") + "]");
		}
		float hardness = this.getExplosionResistance(null);
		if (hardness > 50.0F) {
			tooltip.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.blastres", hardness));
		}
	}
}
