package com.ntmcursed.contents.network.pipe_amat.charger;

import com.hbm.blocks.ILookOverlay;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

public class AmatDuctChargerBlock extends AddonBlockContainer implements ILookOverlay {

	public AmatDuctChargerBlock(Material m, String s) {
		super(m, s);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
		this.setCreativeTab(MainRegistry.controlTab);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new AmatDuctChargerTE();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof AmatDuctChargerTE)) {
			return;
		}
		AmatDuctChargerTE charger = (AmatDuctChargerTE) te;
		List<String> text = new ArrayList<String>();
		text.add("&[" + charger.getType().getColor() + "&]" + charger.getType().getLocalizedName());
		text.add(I18nUtil.resolveKey("tile.amat_duct.power", charger.getPower() + " HE"));
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
			if (!world.isRemote) {
				TileEntity te = world.getTileEntity(x, y, z);
				if (te instanceof AmatDuctChargerTE) {
					((AmatDuctChargerTE) te).setType(identifier.getType(world, x, y, z, stack));
				}
			}
			return true;
		}
		return false;
	}
}
