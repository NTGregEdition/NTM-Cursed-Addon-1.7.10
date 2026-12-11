package com.ntmcursed.controlpanel;

import api.hbm.block.IToolable;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.IPersistentNBT;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Random;

public class BlockControlPanel extends BlockContainer implements IToolable {

	public BlockControlPanelType panelType = BlockControlPanelType.CUSTOM_PANEL;

	public BlockControlPanel(Material materialIn) {
		super(materialIn);
		this.setHardness(3.5F);
		this.setResistance(30.0F);
		this.setBlockName("control_panel_custom");
		this.setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		TileEntityControlPanel te = new TileEntityControlPanel();
		te.panelType = this.panelType;
		te.panel = new ControlPanel(te, 0.25F, (float) Math.toRadians(20), 0, 0, 0.25F, 0);
		return te;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		int up = (side == 1) ? 1 : 0;
		int down = (side == 0) ? 1 : 0;
		return (up << 3) | (down << 2);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int i = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		ForgeDirection facing;
		switch (i) {
			case 0:
				facing = ForgeDirection.NORTH;
				break;
			case 1:
				facing = ForgeDirection.EAST;
				break;
			case 2:
				facing = ForgeDirection.SOUTH;
				break;
			default:
				facing = ForgeDirection.WEST;
				break;
		}
		int prevMeta = world.getBlockMetadata(x, y, z) & 0xC;
		int newMeta = prevMeta | ((facing.ordinal() - 2) & 3);
		world.setBlockMetadataWithNotify(x, y, z, newMeta, 2);

		IPersistentNBT.restoreData(world, x, y, z, stack);

		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
			panelTe.markDirty();
			if (world.isRemote) {
				panelTe.updateTransform();
			} else {
				panelTe.onPanelRestoredFromItem();
			}
		}
	}

	@Override
	public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
		if (!player.capabilities.isCreativeMode) {
			harvesters.set(player);
			this.dropBlockAsItem(world, x, y, z, meta, 0);
			harvesters.set(null);
		}
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
		return IPersistentNBT.getDrops(world, x, y, z, this);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	private static boolean isScrewdriver(ItemStack stack) {
		return stack != null && (stack.getItem() == ModItems.screwdriver || stack.getItem() == ModItems.screwdriver_desh);
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		if (tool != ToolType.SCREWDRIVER || !player.isSneaking()) {
			return false;
		}
		int nextSlot = (player.inventory.currentItem + 1) % 9;
		ItemStack nextStack = player.inventory.getStackInSlot(nextSlot);
		if (nextStack != null) {
			if (!(nextStack.getItem() instanceof ItemBlock)) {
				return false;
			}
			Block skinBlock = Block.getBlockFromItem(nextStack.getItem());
			if (skinBlock == null || skinBlock.getRenderType() != 0 || skinBlock instanceof BlockControlPanel) {
				return false;
			}
		}
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityControlPanel) {
				TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
				if (nextStack == null) {
					panelTe.setSkin(null, 0);
				} else {
					Block skinBlock = Block.getBlockFromItem(nextStack.getItem());
					panelTe.setSkin(skinBlock, nextStack.getItemDamage());
				}
				panelTe.markDirty();
				panelTe.sendSkinPackets();
			}
		}
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack held = player.getHeldItem();
		if (!world.isRemote) {
			if (isScrewdriver(held)) {
				player.openGui(CursedAddon.instance, 0, world, x, y, z);
				return true;
			}
			return true;
		} else {
			if (!isScrewdriver(held)) {
				TileEntity te = world.getTileEntity(x, y, z);
				if (te instanceof TileEntityControlPanel) {
					TileEntityControlPanel control = (TileEntityControlPanel) te;
					control.updateTransform();
					Vec3 eye = player.getPosition(1.0F);
					Control ctrl = control.panel.getSelectedControl(eye, player.getLook(1.0F));
					if (ctrl != null) {
						ControlEvent evt = ControlEvent.newEvent("ctrl_press");
						evt.setVar("isSneaking", new DataValueFloat(player.isSneaking()));
						NBTTagCompound dat = evt.writeToNBT(new NBTTagCompound());
						dat.setInteger("click_control", ctrl.panel.controls.indexOf(ctrl));
						PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(dat, x, y, z));
						return true;
					}
				}
			}
			return true;
		}
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			ForgeDirection outDir = ForgeDirection.getOrientation(side).getOpposite();
			if (outDir != ForgeDirection.UNKNOWN) {
				return ((TileEntityControlPanel) te).getWeakRedstoneOutput(outDir);
			}
		}
		return 0;
	}

	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			ForgeDirection outDir = ForgeDirection.getOrientation(side).getOpposite();
			if (outDir != ForgeDirection.UNKNOWN) {
				return ((TileEntityControlPanel) te).getStrongRedstoneOutput(outDir);
			}
		}
		return 0;
	}

	@Override
	public boolean getWeakChanges(IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
		super.onNeighborBlockChange(world, x, y, z, neighborBlock);
		refreshRedstoneState(world, x, y, z);
	}

	@Override
	public void onNeighborChange(IBlockAccess world, int x, int y, int z, int tileX, int tileY, int tileZ) {
		super.onNeighborChange(world, x, y, z, tileX, tileY, tileZ);
		if (world instanceof World) {
			refreshRedstoneState((World) world, x, y, z);
		}
	}

	private static void refreshRedstoneState(World world, int x, int y, int z) {
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityControlPanel) {
				((TileEntityControlPanel) te).captureRedstoneInputChanges();
			}
		}
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			AxisAlignedBB aabb = ((TileEntityControlPanel) te).getBoundingBox(world.getBlockMetadata(x, y, z));
			if (aabb != null) {
				this.setBlockBounds((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ, (float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ);
				return;
			}
		}
		this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			AxisAlignedBB aabb = ((TileEntityControlPanel) te).getBoundingBox(world.getBlockMetadata(x, y, z));
			if (aabb != null) {
				return aabb.getOffsetBoundingBox(x, y, z);
			}
		}
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			AxisAlignedBB aabb = ((TileEntityControlPanel) te).getBoundingBox(world.getBlockMetadata(x, y, z));
			if (aabb != null) {
				return aabb.getOffsetBoundingBox(x, y, z);
			}
		}
		return super.getSelectedBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = Blocks.iron_block.getIcon(0, 0);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return Blocks.iron_block.getIcon(side, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof TileEntityControlPanel) {
			TileEntityControlPanel panel = (TileEntityControlPanel) te;
			if (panel.getSkin() != null) {
				IIcon skinIcon = panel.getSkin().getIcon(side, panel.getSkinMeta());
				if (skinIcon != null) {
					return skinIcon;
				}
			}
		}
		return Blocks.iron_block.getIcon(side, 0);
	}
}
