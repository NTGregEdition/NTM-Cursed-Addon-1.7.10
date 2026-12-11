package com.ntmcursed.contents.machines.misc.wind_turbines.medium;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.misc.wind_turbines.WindTurbineTEBase;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.llib.math.SIPfx;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WindTurbineMediumBlock extends AddonBlockDummyable implements ILookOverlay, ITooltipProvider {
	public WindTurbineMediumBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName("iron_block");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}

	@Override
	public int[] getDimensions() {
		return new int[]{6, 0, 0, 0, 0, 0};
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new WindTurbineMediumTE();
		}
		return null;
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		MachineTooltip.addGenerator(list);
		this.addStandardInfo(stack, player, list, ext);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
		for (int cx = -1; cx <= 1; cx++) {
			for (int cz = -1; cz <= 1; cz++) {
				Chunk chunk = worldIn.getChunkFromBlockCoords(x + cx * 16, z + cz * 16);
				@SuppressWarnings("unchecked")
				Map<?, TileEntity> map = chunk.chunkTileEntityMap;
				for (TileEntity te : map.values()) {
					if (te instanceof WindTurbineTEBase) {
						return false;
					}
				}
			}
		}
		return super.canPlaceBlockAt(worldIn, x, y, z);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int[] core = this.findCore(world, x, y, z);
		if (core == null) {
			return false;
		}
		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (!(te instanceof WindTurbineTEBase)) {
			return false;
		}
		WindTurbineTEBase turbine = (WindTurbineTEBase) te;
		int slot = player.inventory.currentItem;
		for (int outSlot = 0; outSlot < player.inventory.mainInventory.length; outSlot++) {
			if (turbine.lube.loadTank(slot, outSlot, player.inventory.mainInventory)) {
				if (!world.isRemote) {
					player.inventoryContainer.detectAndSendChanges();
				}
				return true;
			}
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(Pre evt, World world, int x, int y, int z) {
		int[] core = this.findCore(world, x, y, z);
		if (core == null) {
			return;
		}
		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (!(te instanceof WindTurbineTEBase)) {
			return;
		}
		WindTurbineTEBase turbine = (WindTurbineTEBase) te;
		List<String> text = new ArrayList<String>();
		text.add(EnumChatFormatting.YELLOW + "-- " + EnumChatFormatting.RESET + turbine.lube.getTankType().getLocalizedName() + ": " + turbine.lube.getFill() + "/" + turbine.lube.getMaxFill() + "mB");
		text.add(EnumChatFormatting.RED + "<- " + EnumChatFormatting.RESET + SIPfx.auto(turbine.getPower()) + "HE");
		if (turbine.obstructed) {
			text.add("&[" + (BobMathUtil.getBlink() ? 0xFF0000 : 0xFFFF00) + "&]" + I18nUtil.resolveKey("tile.wind_turbine.obstructed"));
		}
		ILookOverlay.printGeneric(evt, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}
}
