package com.ntmcursed.meteor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.block.CursedBlocks;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

/** Meteor protection beacon. Looks like a small standing torch; the lit variant is only ever created by the tile entity. */
public class DiverterBlock extends BlockContainer implements ITooltipProvider, ILookOverlay {

	/** Id of the block rendering handler ({@code DiverterRender}); allocated here so the block can report it on both sides. */
	public static int renderID = RenderingRegistry.getNextAvailableRenderId();

	private final boolean isOn;

	@SideOnly(Side.CLIENT)
	private IIcon iconItem;

	public DiverterBlock(boolean isOn) {
		super(Material.rock);
		this.isOn = isOn;
		this.setBlockBounds(0.4F, 0.0F, 0.4F, 0.6F, 0.6F, 0.6F);
		this.setHardness(1.5F);
		this.setHarvestLevel("pickaxe", 0);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(isOn ? "ntmcursed:leafia/diverter_on" : "ntmcursed:leafia/diverter_off");
		this.iconItem = reg.registerIcon("ntmcursed:leafia/diverter_icon");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}

	/** Texture the torch model is drawn with. */
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon() {
		return blockIcon;
	}

	/** Flat sprite used for the item, Cursed's {@code diverter_icon}. */
	@SideOnly(Side.CLIENT)
	public IIcon getItemIcon() {
		return iconItem;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new DiverterTE();
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		if(world.isRemote || !(placer instanceof EntityPlayer)) return;
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof DiverterTE) ((DiverterTE) te).placerName = ((EntityPlayer) placer).getCommandSenderName();
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	/** Drawn with Cursed's torch model by {@code DiverterRender}. */
	@Override
	public int getRenderType() {
		return renderID;
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return Item.getItemFromBlock(CursedBlocks.diverter_unlit);
	}

	@Override
	public Item getItem(World world, int x, int y, int z) {
		return Item.getItemFromBlock(CursedBlocks.diverter_unlit);
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		addStandardInfo(stack, player, list, ext);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {

		TileEntity te = world.getTileEntity(x, y, z);
		if(!(te instanceof DiverterTE)) return;
		DiverterTE diverter = (DiverterTE) te;

		List<String> text = new ArrayList<String>();
		int color = 0x55FF55;

		if(diverter.isError) {
			color = 0xFF0000;
			text.add("&[" + color + "&]Error");
		} else if(diverter.timeRemaining > 0) {
			color = 0xFF0000;
			long secs = diverter.timeRemaining / 20;
			String formatted = String.format("%01d:%02d:%02d", secs / 3600, (secs / 60) % 60, secs % 60);
			text.add("&[" + color + "&]" + I18nUtil.resolveKey("tile.meteor_diverter.message.inactive"));
			text.add(I18nUtil.resolveKey("tile.meteor_diverter.message.time", formatted));
		} else {
			text.add("&[" + color + "&]" + I18nUtil.resolveKey("tile.meteor_diverter.message.active"));
		}

		text.add(I18nUtil.resolveKey("tile.meteor_diverter.placer", diverter.placerName));
		ILookOverlay.printGeneric(event, getLocalizedName(), 0x00FFFF, 0x004040, text);
	}

	/** Whether a working beacon stands within the configured number of chunks around this chunk. */
	@SuppressWarnings("unchecked")
	public static boolean isProtected(World world, int ccX, int ccZ) {

		int radius = CursedConfig.meteorDiverterProtectionRadius;

		for(int cx = ccX - radius; cx <= ccX + radius; cx++) {
			for(int cz = ccZ - radius; cz <= ccZ + radius; cz++) {
				Chunk chunk = world.getChunkFromChunkCoords(cx, cz);
				for(Object o : chunk.chunkTileEntityMap.values()) {
					if(o instanceof DiverterTE && !((TileEntity) o).isInvalid() && ((DiverterTE) o).timeRemaining <= 0) return true;
				}
			}
		}

		return false;
	}

	/** Used by the block registration to tell the two variants apart. */
	public static boolean isDiverter(Block block) {
		return block == CursedBlocks.diverter || block == CursedBlocks.diverter_unlit;
	}
}
