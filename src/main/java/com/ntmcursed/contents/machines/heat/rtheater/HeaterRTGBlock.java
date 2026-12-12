package com.ntmcursed.contents.machines.heat.rtheater;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

public class HeaterRTGBlock extends AddonBlockDummyable implements ITooltipProvider, ILookOverlay {

	public HeaterRTGBlock(Material mat, String s) {
		super(mat, s);
		this.setBlockTextureName("iron_block");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new HeaterRTGTE();
		}

		if (hasExtra(meta) && meta - extra > 1) {
			return new TileEntityProxyCombo(true, false, false);
		}

		if (hasExtra(meta)) {
			return new TileEntityProxyCombo().heatSource();
		}

		return null;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		}
		if (!player.isSneaking()) {
			int[] core = findCore(world, x, y, z);
			if (core == null) {
				return false;
			}
			FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, core[0], core[1], core[2]);
			return true;
		}
		return false;
	}

	@Override
	public int[] getDimensions() {
		return new int[]{1, 0, 1, 1, 1, 1};
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);

		x = x + dir.offsetX * o;
		z = z + dir.offsetZ * o;

		this.makeExtra(world, x + 1, y, z);
		this.makeExtra(world, x - 1, y, z);
		this.makeExtra(world, x, y, z + 1);
		this.makeExtra(world, x, y, z - 1);
		this.makeExtra(world, x, y + 1, z);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("rawtypes")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		this.addStandardInfo(stack, player, list, ext);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(Pre event, World world, int x, int y, int z) {
		int[] p = this.findCore(world, x, y, z);
		if (p == null) {
			return;
		}

		TileEntity te = world.getTileEntity(p[0], p[1], p[2]);
		if (!(te instanceof HeaterRTGTE)) {
			return;
		}

		HeaterRTGTE heater = (HeaterRTGTE) te;

		List<String> text = new ArrayList<String>();
		text.add(String.format("%,d", heater.heatEnergy) + " TU");
		text.add("\u00a7c<- \u00a7r" + String.format("%,d", heater.heatGen) + " TU/t");

		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}
}
