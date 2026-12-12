package com.ntmcursed.contents.machines.reactors.lftr.components.control;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.machine.MachineTooltip;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

/** LFTR Control Rod housing block pointing into adjacent reaction chambers. */
public class MSRControlBlock extends BlockContainer implements ILookOverlay, IRadResistantBlock, ITooltipProvider, IToolable {
	public static int renderID = 0;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	@SideOnly(Side.CLIENT)
	private IIcon iconSide;

	public MSRControlBlock(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/msr/msr_control_side");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.iconTop = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_control_top");
		this.iconSide = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_control_side");
		this.blockIcon = this.iconSide;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		int meta = world.getBlockMetadata(x, y, z);
		return getIconForFacing(side, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return getIconForFacing(side, meta);
	}

	@SideOnly(Side.CLIENT)
	private IIcon getIconForFacing(int side, int meta) {
		if (meta < 0 || meta >= 6) {
			meta = 0;
		}
		if (side == meta || side == ForgeDirection.OPPOSITES[meta]) {
			return iconTop;
		}
		return iconSide;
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
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int towardsPlacer = BlockPistonBase.determineOrientation(world, x, y, z, placer);
		int facing = ForgeDirection.OPPOSITES[towardsPlacer];
		world.setBlockMetadataWithNotify(x, y, z, facing, 2);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new MSRControlTE();
	}

	@Override
	public int getRenderType() {
		return renderID;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof MSRControlTE) {
			MSRControlTE control = (MSRControlTE) te;
			List<String> texts = new ArrayList<String>();
			texts.add(I18nUtil.resolveKey("tile.msr_control.insertion", String.format("%01.2f", control.insertion)));
			ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
		}
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (!(entity instanceof MSRControlTE)) {
			return true;
		}
		MSRControlTE control = (MSRControlTE) entity;
		if (tool == ToolType.SCREWDRIVER) {
			if (!world.isRemote) {
				double ogPos = control.targetInsertion;
				if (player.isSneaking()) {
					control.targetInsertion = Math.min(control.targetInsertion + 0.25D, control.length);
				} else {
					control.targetInsertion = Math.max(control.targetInsertion - 0.25D, 0.0D);
				}
				if (control.targetInsertion == ogPos) {
					return false;
				}
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:block.lockOpen", 0.5F, 1.0F);
			}
			return true;
		}
		return false;
	}
}
