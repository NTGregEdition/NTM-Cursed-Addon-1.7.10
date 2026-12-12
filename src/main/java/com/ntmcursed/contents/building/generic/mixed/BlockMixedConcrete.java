package com.ntmcursed.contents.building.generic.mixed;

import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockConcreteColored;
import com.hbm.main.MainRegistry;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Consolidated mixed concrete block backed by {@link MixedConcreteTE} and a split-face ISBRH,
 * replacing LCA's 231 individual block variants.
 */
public class BlockMixedConcrete extends BlockContainer implements IToolable {

	public static int renderID = 0;

	public static final String[] PALETTE = new String[] {
			"brick_concrete",
			"brick_concrete_mossy",
			"brick_concrete_cracked",
			"brick_concrete_broken",
			"brick_ducrete",
			"concrete",
			"concrete_black",
			"concrete_red",
			"concrete_green",
			"concrete_brown",
			"concrete_blue",
			"concrete_purple",
			"concrete_cyan",
			"concrete_silver",
			"concrete_gray",
			"concrete_pink",
			"concrete_lime",
			"concrete_yellow",
			"concrete_light_blue",
			"concrete_magenta",
			"concrete_orange",
			"concrete_white"
	};

	private static final String[] DYE_TEXTURE_SUFFIX = new String[] {
			"black", "red", "green", "brown", "blue", "purple", "cyan", "silver",
			"gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
	};

	private static final ThreadLocal<int[]> LAST_HARVESTED_PAIR = new ThreadLocal<int[]>();

	@SideOnly(Side.CLIENT)
	private IIcon[] paletteIcons;

	public BlockMixedConcrete(String name) {
		super(Material.rock);
		this.setBlockName(name);
		this.setBlockTextureName("hbm:concrete");
		this.setHarvestLevel("pickaxe", 0);
		this.setHardness(15.0F);
		this.setResistance(84.0F * 5.0F / 3.0F);
		this.setCreativeTab(MainRegistry.blockTab);
	}

	public static int clampPaletteIndex(int index) {
		if (index < 0 || index >= PALETTE.length) return 0;
		return index;
	}

	public static int indexForName(String texName) {
		if (texName != null) {
			for (int i = 0; i < PALETTE.length; i++) {
				if (PALETTE[i].equals(texName)) return i;
			}
		}
		return -1;
	}

	public static int indexForStack(ItemStack stack) {
		if (stack == null || !(stack.getItem() instanceof ItemBlock)) return -1;
		Block block = ((ItemBlock) stack.getItem()).field_150939_a;
		if (block == ModBlocks.brick_concrete) return 0;
		if (block == ModBlocks.brick_concrete_mossy) return 1;
		if (block == ModBlocks.brick_concrete_cracked) return 2;
		if (block == ModBlocks.brick_concrete_broken) return 3;
		if (block == ModBlocks.brick_ducrete) return 4;
		if (block == ModBlocks.concrete) return 5;
		if (block == ModBlocks.concrete_colored) {
			int dyeMeta = BlockConcreteColored.func_150031_c(stack.getItemDamage());
			if (dyeMeta >= 0 && dyeMeta < DYE_TEXTURE_SUFFIX.length) {
				return 6 + dyeMeta;
			}
		}
		return -1;
	}

	public static int[] pairFromStack(ItemStack stack) {
		int a = 0;
		int b = 5;
		if (stack != null && stack.hasTagCompound()) {
			NBTTagCompound nbt = stack.getTagCompound();
			if (nbt.hasKey("texA")) {
				int idx = indexForName(nbt.getString("texA"));
				if (idx >= 0) a = idx;
			} else if (nbt.hasKey("indexA")) {
				a = clampPaletteIndex(nbt.getInteger("indexA"));
			}
			if (nbt.hasKey("texB")) {
				int idx = indexForName(nbt.getString("texB"));
				if (idx >= 0) b = idx;
			} else if (nbt.hasKey("indexB")) {
				b = clampPaletteIndex(nbt.getInteger("indexB"));
			}
		}
		return new int[] { a, b };
	}

	public static ItemStack stackWithPair(Block block, int indexA, int indexB) {
		ItemStack stack = new ItemStack(block, 1, 0);
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setString("texA", PALETTE[clampPaletteIndex(indexA)]);
		nbt.setString("texB", PALETTE[clampPaletteIndex(indexB)]);
		stack.setTagCompound(nbt);
		return stack;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new MixedConcreteTE();
	}

	@Override
	public int getRenderType() {
		return renderID;
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int dir = BlockPistonBase.determineOrientation(world, x, y, z, placer);
		world.setBlockMetadataWithNotify(x, y, z, dir, 2);
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof MixedConcreteTE) {
			MixedConcreteTE mte = (MixedConcreteTE) te;
			int[] pair = pairFromStack(stack);
			mte.indexA = pair[0];
			mte.indexB = pair[1];
			mte.markDirty();
			if (!world.isRemote) {
				LeafiaPacket._start(mte).__write(0, mte.indexA).__write(1, mte.indexB).__sendToAffectedClients();
			}
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack held = player.getHeldItem();
		int idx = indexForStack(held);
		if (idx >= 0) {
			if (world.isRemote) return true;
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof MixedConcreteTE) {
				MixedConcreteTE mte = (MixedConcreteTE) te;
				int facing = world.getBlockMetadata(x, y, z);
				if (player.isSneaking() || side == facing) {
					mte.indexA = idx;
				} else {
					mte.indexB = idx;
				}
				mte.markDirty();
				world.markBlockForUpdate(x, y, z);
				LeafiaPacket._start(mte).__write(0, mte.indexA).__write(1, mte.indexB).__sendToAffectedClients();
				return true;
			}
		}
		if (held != null && held.getItem() instanceof ItemDye) {
			if (world.isRemote) return true;
			int dyeIdx = 6 + BlockConcreteColored.func_150031_c(held.getItemDamage());
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof MixedConcreteTE) {
				MixedConcreteTE mte = (MixedConcreteTE) te;
				int facing = world.getBlockMetadata(x, y, z);
				if (player.isSneaking() || side == facing) {
					mte.indexA = clampPaletteIndex(dyeIdx);
				} else {
					mte.indexB = clampPaletteIndex(dyeIdx);
				}
				mte.markDirty();
				world.markBlockForUpdate(x, y, z);
				LeafiaPacket._start(mte).__write(0, mte.indexA).__write(1, mte.indexB).__sendToAffectedClients();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		if (tool != ToolType.SCREWDRIVER) return false;
		if (world.isRemote) return true;
		if (player.isSneaking()) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof MixedConcreteTE) {
				MixedConcreteTE mte = (MixedConcreteTE) te;
				int tmp = mte.indexA;
				mte.indexA = mte.indexB;
				mte.indexB = tmp;
				mte.markDirty();
				world.markBlockForUpdate(x, y, z);
				LeafiaPacket._start(mte).__write(0, mte.indexA).__write(1, mte.indexB).__sendToAffectedClients();
				return true;
			}
			return false;
		}
		int nextMeta = (world.getBlockMetadata(x, y, z) + 1) % 6;
		world.setBlockMetadataWithNotify(x, y, z, nextMeta, 3);
		return true;
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		super.harvestBlock(world, player, x, y, z, meta);
		LAST_HARVESTED_PAIR.remove();
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		if (willHarvest) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof MixedConcreteTE) {
				MixedConcreteTE mte = (MixedConcreteTE) te;
				LAST_HARVESTED_PAIR.set(new int[] { mte.indexA, mte.indexB });
			}
		}
		return super.removedByPlayer(world, player, x, y, z, willHarvest);
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		int[] pair = LAST_HARVESTED_PAIR.get();
		if (pair == null) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof MixedConcreteTE) {
				pair = new int[] { ((MixedConcreteTE) te).indexA, ((MixedConcreteTE) te).indexB };
			}
		}
		if (pair != null) {
			drops.add(stackWithPair(this, pair[0], pair[1]));
		} else {
			drops.add(stackWithPair(this, 0, 5));
		}
		return drops;
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof MixedConcreteTE) {
			MixedConcreteTE mte = (MixedConcreteTE) te;
			return stackWithPair(this, mte.indexA, mte.indexB);
		}
		return stackWithPair(this, 0, 5);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		list.add(stackWithPair(this, 0, 5)); // brick_concrete / raw concrete
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		paletteIcons = new IIcon[PALETTE.length];
		for (int i = 0; i < PALETTE.length; i++) {
			paletteIcons[i] = reg.registerIcon("hbm:" + PALETTE[i]);
		}
		this.blockIcon = paletteIcons[5];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (paletteIcons != null && paletteIcons.length > 5) {
			return side == meta ? paletteIcons[0] : paletteIcons[5];
		}
		return this.blockIcon;
	}

	@SideOnly(Side.CLIENT)
	public IIcon getPaletteIcon(int index) {
		if (paletteIcons == null || paletteIcons.length == 0) return this.blockIcon;
		return paletteIcons[clampPaletteIndex(index)];
	}
}
