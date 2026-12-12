package com.ntmcursed.contents.building.sign;

import com.hbm.main.MainRegistry;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Consolidated letter/number wall sign block backed by {@link SignTE} (36 item subtypes). */
public class SignBlock extends BlockContainer implements ICustomItemBlockProvider {

	public static final String LETTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	private static final ThreadLocal<Integer> LAST_HARVESTED_SUBTYPE = new ThreadLocal<Integer>();

	public SignBlock(String name) {
		super(Material.iron);
		this.setBlockName(name);
		this.setBlockTextureName("iron_block");
		this.setHarvestLevel("pickaxe", 0);
		this.setHardness(5.0F);
		this.setCreativeTab(MainRegistry.blockTab);
	}

	public static String letterForMeta(int itemMeta) {
		int idx = Math.floorMod(itemMeta, LETTERS.length());
		return LETTERS.substring(idx, idx + 1);
	}

	public static int metaForLetter(String letter) {
		if (letter != null && !letter.isEmpty()) {
			int idx = LETTERS.indexOf(Character.toUpperCase(letter.charAt(0)));
			if (idx >= 0) return idx;
		}
		return 0;
	}

	@Override
	public ItemBlock provideItem() {
		return new ItemBlockSign(this);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new SignTE();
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
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		switch (meta) {
			case 3: // SOUTH: attached to north wall
				this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.125F);
				break;
			case 4: // WEST: attached to east wall
				this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
				break;
			case 5: // EAST: attached to west wall
				this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, 1.0F, 1.0F);
				break;
			case 2: // NORTH: attached to south wall
			default:
				this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, 1.0F, 1.0F);
				break;
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int dir = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		int meta;
		switch (dir) {
			case 0: meta = 2; break; // player faces SOUTH -> sign faces NORTH
			case 1: meta = 5; break; // player faces WEST  -> sign faces EAST
			case 2: meta = 3; break; // player faces NORTH -> sign faces SOUTH
			case 3: meta = 4; break; // player faces EAST  -> sign faces WEST
			default: meta = 2; break;
		}
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof SignTE) {
			SignTE sign = (SignTE) te;
			sign.letter = letterForMeta(stack.getItemDamage());
			sign.markDirty();
			if (!world.isRemote) {
				sign.sync();
			}
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof ItemDye) {
			if (!world.isRemote) {
				TileEntity te = world.getTileEntity(x, y, z);
				if (te instanceof SignTE) {
					SignTE sign = (SignTE) te;
					sign.colorIndex = MathHelper.clamp_int(stack.getItemDamage(), 0, 15);
					sign.markDirty();
					sign.sync();
				}
			}
			return true;
		}
		return false;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		int meta = world.getBlockMetadata(x, y, z);
		int bx = x, bz = z;
		switch (meta) {
			case 2: bz++; break;
			case 3: bz--; break;
			case 4: bx++; break;
			case 5: bx--; break;
			default: bz++; break;
		}
		if (!world.getBlock(bx, y, bz).getMaterial().isSolid()) {
			int dmg = 0;
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof SignTE) {
				dmg = metaForLetter(((SignTE) te).letter);
			}
			this.dropBlockAsItem(world, x, y, z, dmg, 0);
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		if (willHarvest) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof SignTE) {
				LAST_HARVESTED_SUBTYPE.set(metaForLetter(((SignTE) te).letter));
			}
		}
		return super.removedByPlayer(world, player, x, y, z, willHarvest);
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		super.harvestBlock(world, player, x, y, z, meta);
		LAST_HARVESTED_SUBTYPE.remove();
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		Integer dmg = LAST_HARVESTED_SUBTYPE.get();
		if (dmg == null) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof SignTE) {
				dmg = metaForLetter(((SignTE) te).letter);
			} else {
				dmg = metadata;
			}
		}
		drops.add(new ItemStack(this, 1, Math.floorMod(dmg, LETTERS.length())));
		return drops;
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		TileEntity te = world.getTileEntity(x, y, z);
		int dmg = te instanceof SignTE ? metaForLetter(((SignTE) te).letter) : 0;
		return new ItemStack(this, 1, dmg);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < LETTERS.length(); i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}
}
