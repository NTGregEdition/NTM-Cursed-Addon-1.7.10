package com.ntmcursed.contents.machines.reactors.lftr.components.ejector;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

/** LFTR Fuel Ejector outputting molten salt fuel toward its facing direction. */
public class MSREjectorBlock extends BlockContainer implements ITooltipProvider, IRadResistantBlock, ILookOverlay {
	@SideOnly(Side.CLIENT)
	private IIcon iconFront;
	@SideOnly(Side.CLIENT)
	private IIcon iconSide;

	public MSREjectorBlock(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/msr/msr_fuel_ejector");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.iconFront = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_fuel_ejector");
		this.iconSide = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_element");
		this.blockIcon = this.iconFront;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		int facing = world.getBlockMetadata(x, y, z);
		return side == facing ? iconFront : iconSide;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int facing = meta == 0 ? 3 : meta;
		return side == facing ? iconFront : iconSide;
	}

	@Override
	public int getResistance() {
		return 100;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		if (ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
		super.onBlockAdded(world, x, y, z);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		addStandardInfo(stack, player, tooltip, ext);
		tooltip.add(EnumChatFormatting.DARK_GREEN + "[" + I18nUtil.resolveKey("trait.radshield") + "]");
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new MSREjectorTE();
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int facing = BlockPistonBase.determineOrientation(world, x, y, z, placer);
		world.setBlockMetadataWithNotify(x, y, z, facing, 2);
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		List<String> texts = new ArrayList<String>();
		MSRTEBase.appendPrintHook(texts, world, new BlockPos(x, y, z));
		LeafiaGls.pushMatrix();
		LeafiaGls.scale(0.5);
		ScaledResolution resolution = event.resolution;
		LeafiaGls.translate(resolution.getScaledHeight_double(), resolution.getScaledHeight_double() / 2.0D, 0.0D);
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
		LeafiaGls.popMatrix();
	}
}
