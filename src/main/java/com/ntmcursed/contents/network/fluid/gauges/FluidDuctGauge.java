package com.ntmcursed.contents.network.fluid.gauges;

import api.hbm.block.IToolable.ToolType;
import com.hbm.blocks.ILookOverlay;
import com.hbm.items.tool.ItemTooling;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.network.fluid.FluidDuctEquipmentBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

public class FluidDuctGauge extends FluidDuctEquipmentBase {

	public FluidDuctGauge(Material materialIn, String s) {
		super(materialIn, s);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new FluidDuctGaugeTE();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof FluidDuctGaugeTE)) {
			return;
		}
		TileEntityPipeBaseNT duct = (TileEntityPipeBaseNT) te;
		FluidDuctGaugeTE gauge = (FluidDuctGaugeTE) te;
		List<String> text = new ArrayList<String>();
		text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
		text.add(gauge.fillPerSec + "mB/s");
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}

	@SideOnly(Side.CLIENT)
	private void openGui(TileEntity te) {
		if (te instanceof FluidDuctGaugeTE) {
			Minecraft.getMinecraft().displayGuiScreen(new FluidDuctGaugeGUI((FluidDuctGaugeTE) te));
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() instanceof ItemTooling) {
			// Check screwdriver via ItemTooling / ModItems.screwdriver
			if (held.getItem() == com.hbm.items.ModItems.screwdriver || held.getItem() == com.hbm.items.ModItems.screwdriver_desh) {
				if (world.isRemote) {
					openGui(world.getTileEntity(x, y, z));
				}
				return true;
			}
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}
}
