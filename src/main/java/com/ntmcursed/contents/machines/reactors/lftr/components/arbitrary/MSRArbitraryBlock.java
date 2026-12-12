package com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.items.tool.ItemTooling;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;

/** LFTR Arbitrary Block mimicking any full-cube block (graphite, PWR reflector, rad shield) while conducting salt fuel. */
public class MSRArbitraryBlock extends BlockMachineBase implements ITooltipProvider, ILookOverlay, IToolable {
	public MSRArbitraryBlock(Material mat, String s) {
		super(mat, -1);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/msr/msr_element_base");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		addStandardInfo(stack, player, tooltip, ext);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new MSRArbitraryTE();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (!(entity instanceof MSRArbitraryTE)) {
			return false;
		}
		MSRArbitraryTE element = (MSRArbitraryTE) entity;
		ItemStack held = player.getHeldItem();
		if (held == null) {
			return false;
		}
		if (element.slots[0] == null) {
			if (held.getItem() instanceof ItemBlock) {
				if (held.getItem() instanceof ItemTooling) {
					return false;
				}
				Block placedBlock = Block.getBlockFromItem(held.getItem());
				if (placedBlock == null || placedBlock.getRenderType() != 0) {
					return false;
				}
				ItemStack copy = held.copy();
				copy.stackSize = 1;
				element.slots[0] = copy;
				if (world.isRemote) {
					return true;
				}
				if (!player.capabilities.isCreativeMode) {
					held.stackSize--;
					if (held.stackSize <= 0) {
						player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
					}
					player.inventoryContainer.detectAndSendChanges();
				}
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:item.upgradePlug", 1.0F, 1.0F);
				entity.markDirty();
				return true;
			}
			return false;
		}
		return false;
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		if (tool != ToolType.SCREWDRIVER) {
			return false;
		}
		TileEntity entity = world.getTileEntity(x, y, z);
		if (!(entity instanceof MSRArbitraryTE)) {
			return false;
		}
		MSRArbitraryTE element = (MSRArbitraryTE) entity;
		ItemStack stack = element.slots[0];
		if (stack == null) {
			return false;
		}
		element.slots[0] = null;
		if (world.isRemote) {
			return true;
		}
		EntityItem drop = new EntityItem(world, player.posX, player.posY + 0.5D, player.posZ, stack.copy());
		drop.delayBeforeCanPickup = 0;
		world.spawnEntityInWorld(drop);
		ItemStack held = player.getHeldItem();
		if (held != null) {
			held.damageItem(1, player);
		}
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:block.lockHang", 0.85F, 1.0F);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:block.pipePlaced", 0.65F, 0.8F);
		entity.markDirty();
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!world.isRemote) {
			TileEntity entity = world.getTileEntity(x, y, z);
			if (entity instanceof MSRArbitraryTE) {
				MSRArbitraryTE te = (MSRArbitraryTE) entity;
				if (te.slots[0] != null) {
					EntityItem item = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, te.slots[0].copy());
					world.spawnEntityInWorld(item);
					te.slots[0] = null;
				}
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (!(entity instanceof MSRArbitraryTE)) {
			return;
		}
		List<String> texts = new ArrayList<String>();
		MSRArbitraryTE element = (MSRArbitraryTE) entity;

		ItemStack stack = element.slots[0];
		if (stack == null) {
			texts.add("Empty");
		} else {
			texts.add(stack.getDisplayName());
			stack.getItem().addInformation(stack, Minecraft.getMinecraft().thePlayer, texts, false);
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
