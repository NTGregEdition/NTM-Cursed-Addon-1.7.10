package com.ntmcursed.contents.debug.fluid_voider;

import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

import java.util.ArrayList;
import java.util.List;

public class VoiderBlock extends AddonBlockContainer implements ILookOverlay {
	public VoiderBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new VoiderTE();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(Pre event, World world, int x, int y, int z) {
		List<String> texts = new ArrayList<String>();
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof VoiderTE) {
			VoiderTE voider = (VoiderTE) te;
			texts.add(EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET
					+ voider.buffer.getTankType().getLocalizedName() + ": "
					+ voider.buffer.getFill() + "/" + voider.buffer.getMaxFill() + "mB");
		}
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFFFF55, 0x3F3F15, texts);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
			FluidType type = identifier.getType(world, x, y, z, stack);
			if (!world.isRemote) {
				TileEntity te = world.getTileEntity(x, y, z);
				if (te instanceof VoiderTE) {
					((VoiderTE) te).buffer.setTankType(type);
				}
			}
			return true;
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}
}
