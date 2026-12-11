package com.ntmcursed.contents.network.ff_duct;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Radiation-sealed full-block Forge Fluid duct.
 */
public class FFDuctRadShielded extends FFDuctBase implements IRadResistantBlock, ILookOverlay, ITooltipProvider {

	public FFDuctRadShielded(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":fluid_duct_solid_sealed");
		this.setCreativeTab(MainRegistry.templateTab);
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
	public void breakBlock(World world, int x, int y, int z, net.minecraft.block.Block block, int meta) {
		if (ChunkRadiationManager.proxy instanceof ChunkRadiationHandlerNT) {
			ChunkRadiationHandlerNT.markChunkForRebuild(world, x, y, z);
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof FFDuctTE)) {
			return;
		}
		FFDuctTE duct = (FFDuctTE) te;
		List<String> text = new ArrayList<String>();
		String[] desc = I18nUtil.resolveKey("tile.ff_duct.desc").split("\\$");
		for (String s : desc) {
			text.add(EnumChatFormatting.GRAY + s);
		}
		text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0x00FF00, 0x004000, text);
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		tooltip.add(EnumChatFormatting.DARK_GREEN + "[" + I18nUtil.resolveKey("trait.radshield") + "]");
		float hardness = this.getExplosionResistance(null);
		if (hardness > 50.0F) {
			tooltip.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.blastres", hardness));
		}
	}
}
