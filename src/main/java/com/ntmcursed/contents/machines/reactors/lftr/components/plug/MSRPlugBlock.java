package com.ntmcursed.contents.machines.reactors.lftr.components.plug;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

/** LFTR Fuel Plug accepting molten salt coolant on its front port and melting out through the bottom at 4000C. */
public class MSRPlugBlock extends BlockMachineBase implements ILookOverlay, IRadResistantBlock, ITooltipProvider {
	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	@SideOnly(Side.CLIENT)
	private IIcon iconBottom;
	@SideOnly(Side.CLIENT)
	private IIcon iconFront;
	@SideOnly(Side.CLIENT)
	private IIcon iconSide;

	public MSRPlugBlock(Material materialIn, String s) {
		super(materialIn, -1);
		this.rotatable = true;
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/msr/msr_fuel_inserter");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.iconTop = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_element");
		this.iconBottom = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_fuel_hatch");
		this.iconFront = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_fuel_inserter");
		this.iconSide = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_element_side");
		this.blockIcon = this.iconFront;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (side == 1) {
			return iconTop;
		}
		if (side == 0) {
			return iconBottom;
		}
		int front = meta == 0 ? 3 : meta;
		return side == front ? iconFront : iconSide;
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
		return new MSRPlugTE();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
			FluidType ntmf = identifier.getType(world, x, y, z, stack);
			if (ntmf == null || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
				return false;
			}
			if (!world.isRemote) {
				TileEntity te = world.getTileEntity(x, y, z);
				if (te instanceof MSRPlugTE) {
					((MSRPlugTE) te).setType(ntmf);
				}
			}
			return true;
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		List<String> texts = new ArrayList<String>();
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof MSRPlugTE) {
			MSRPlugTE plug = (MSRPlugTE) te;
			texts.add("&[" + plug.inputType.getColor() + "&]" + plug.inputType.getLocalizedName());
			if (plug.molten) {
				texts.add(EnumChatFormatting.DARK_RED + I18nUtil.resolveKey("tile.msr_plug.molten"));
			}
		}
		MSRTEBase.appendPrintHook(texts, world, new BlockPos(x, y, z));
		LeafiaGls.pushMatrix();
		LeafiaGls.scale(0.5);
		ScaledResolution resolution = event.resolution;
		LeafiaGls.translate(resolution.getScaledHeight_double(), resolution.getScaledHeight_double() / 2.0D, 0.0D);
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
		LeafiaGls.popMatrix();
	}
}
