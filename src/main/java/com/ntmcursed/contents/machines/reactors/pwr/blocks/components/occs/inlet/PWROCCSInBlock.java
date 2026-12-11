package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.occs.inlet;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.blocks.blockbase.AddonRadResistantBlockBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.hooks.pwr.PWRHooks;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

public class PWROCCSInBlock extends AddonRadResistantBlockBase implements ITooltipProvider, ITileEntityProvider, PWRComponentBlock, ILookOverlay {
	public PWROCCSInBlock() {
		super(Material.iron, Block.soundTypeMetal, "lwr_occs_in");
		this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_occs_in");
		this.setCreativeTab(MainRegistry.machineTab);
		this.isBlockContainer = true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		this.addStandardInfo(stack, player, tooltip, ext);
		PWRHooks.addRadShieldTooltip(this, tooltip);
	}

	@Override
	public void onBlockAdded(final World world, final int x, final int y, final int z) {
		PWRHooks.onRadResistantAdded(world, x, y, z);
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					BlockPos pos = new BlockPos(x, y, z);
					beginDiagnosis(world, pos, pos);
				}
			});
		}
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		PWRHooks.onRadResistantBreak(world, x, y, z);
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}

	@Override
	public boolean tileEntityShouldCreate(World world, BlockPos pos) {
		return true;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new PWROCCSInTE();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (!(entity instanceof PWROCCSInTE)) {
			return;
		}
		PWROCCSInTE te = (PWROCCSInTE) entity;
		List<String> texts = new ArrayList<String>();

		PWRData data = te.getLinkedCoreDiagnosis();
		if (data != null) {
			texts.add(EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET + data.tanks[5].getTankType().getLocalizedName() + ": " + data.tanks[5].getFill() + "/" + data.tanks[5].getMaxFill() + "mB");
		}

		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
	}
}
