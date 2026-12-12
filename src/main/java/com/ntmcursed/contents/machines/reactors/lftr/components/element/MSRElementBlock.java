package com.ntmcursed.contents.machines.reactors.lftr.components.element;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

/** LFTR Reaction Chamber block housing reacting molten salt fuel. */
public class MSRElementBlock extends BlockContainer implements ILookOverlay, ITooltipProvider {
	public MSRElementBlock(Material m, String s) {
		super(m);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/msr/msr_element");
		this.setHarvestLevel("pickaxe", 0);
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		MachineTooltip.addNuclear(tooltip);
		addStandardInfo(stack, player, tooltip, ext);
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new MSRElementTE();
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
