package com.ntmcursed.contents.building.catwalk.railing;

import com.hbm.blocks.ICustomBlockHighlight;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

public abstract class CatwalkRailingBase extends AddonBlockBase implements ICustomItemBlockProvider, ICustomBlockHighlight {

	public static int renderID = 0;

	public static final int MASK_POS_X = 0b1;
	public static final int MASK_POS_Z = 0b10;
	public static final int MASK_NEG_X = 0b100;
	public static final int MASK_NEG_Z = 0b1000;
	public static final int MASK_S_DIR_SHIFT = 4;
	public static final int MASK_SLOPED = 0b100_0000;
	public static final int MASK_POS_X_NZ = 0b1_00000000;
	public static final int MASK_POS_X_PZ = 0b10_00000000;
	public static final int MASK_POS_Z_NX = 0b100_00000000;
	public static final int MASK_POS_Z_PX = 0b1000_00000000;
	public static final int MASK_NEG_X_NZ = 0b10000_00000000;
	public static final int MASK_NEG_X_PZ = 0b100000_00000000;
	public static final int MASK_NEG_Z_NX = 0b1000000_00000000;
	public static final int MASK_NEG_Z_PX = 0b10000000_00000000;

	public String spritePath = "";
	public String modelPath = "";

	public CatwalkRailingBase(Material material, String name) {
		super(material, name);
		this.setCreativeTab(MainRegistry.blockTab);
		this.setHardness(2.5F);
		this.setResistance(10.0F);
	}

	public CatwalkRailingBase(Material material, SoundType sound, String name) {
		super(material, sound, name);
		this.setCreativeTab(MainRegistry.blockTab);
		this.setHardness(2.5F);
		this.setResistance(10.0F);
	}

	@Override
	public ItemBlock provideItem() {
		return new CatwalkRailingItem(this);
	}

	@Override
	public int getRenderType() {
		return renderID;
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
		this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":decoration/catwalks/railings/" + spritePath);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return MASK_POS_X | MASK_POS_Z | MASK_NEG_X | MASK_NEG_Z;
	}

	public boolean tryAddRailing(World world, int x, int y, int z, float hitX, float hitZ) {
		if (!(world.getBlock(x, y, z) instanceof CatwalkRailingBase)) {
			return false;
		}
		int meta = world.getBlockMetadata(x, y, z);
		float hx = hitX - 0.5F;
		float hz = hitZ - 0.5F;
		int bit;
		if (Math.abs(hx) >= Math.abs(hz)) {
			bit = hx >= 0.0F ? MASK_POS_X : MASK_NEG_X;
		} else {
			bit = hz >= 0.0F ? MASK_POS_Z : MASK_NEG_Z;
		}
		if ((meta & bit) == 0) {
			world.setBlockMetadataWithNotify(x, y, z, meta | bit, 3);
			return true;
		}
		return false;
	}

	private static boolean hasBit(int meta, ForgeDirection dir) {
		switch (dir) {
			case NORTH: return (meta & MASK_NEG_Z) != 0;
			case SOUTH: return (meta & MASK_POS_Z) != 0;
			case WEST:  return (meta & MASK_NEG_X) != 0;
			case EAST:  return (meta & MASK_POS_X) != 0;
			default:    return false;
		}
	}

	private static final ForgeDirection[] HORIZONTALS = new ForgeDirection[] {
			ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST
	};

	@Override
	@SuppressWarnings("unchecked")
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBox, List collidingBoxes, Entity entity) {
		int meta = world.getBlockMetadata(x, y, z);
		if (meta == 0) {
			super.addCollisionBoxesToList(world, x, y, z, entityBox, collidingBoxes, entity);
			return;
		}
		for (ForgeDirection face : HORIZONTALS) {
			if (hasBit(meta, face)) {
				AxisAlignedBB aabb = LeafiaUtil.createAABBLayer(face, 0.5D / 16.0D, 0.0D, 1.0D).offset(x, y, z);
				if (aabb.intersectsWith(entityBox)) {
					collidingBoxes.add(aabb);
				}
			}
		}
	}

	@Override
	public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 start, Vec3 end) {
		int meta = world.getBlockMetadata(x, y, z);
		MovingObjectPosition finalResult = null;
		double bestDist = Double.MAX_VALUE;
		for (ForgeDirection face : HORIZONTALS) {
			if (hasBit(meta, face)) {
				AxisAlignedBB aabb = LeafiaUtil.createAABBLayer(face, 0.5D / 16.0D, 0.0D, 1.0D).offset(x, y, z);
				MovingObjectPosition result = aabb.calculateIntercept(start, end);
				if (result != null && result.typeOfHit != MovingObjectPosition.MovingObjectType.MISS) {
					double d = result.hitVec.distanceTo(start);
					if (d < bestDist) {
						bestDist = d;
						finalResult = result;
					}
				}
			}
		}
		if (finalResult != null) {
			return new MovingObjectPosition(x, y, z, finalResult.sideHit, finalResult.hitVec);
		}
		return null;
	}

	@Override
	public boolean shouldDrawHighlight(World world, int x, int y, int z) {
		if (!(world.getBlock(x, y, z) instanceof CatwalkRailingBase)) return false;
		return world.getBlockMetadata(x, y, z) != 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void drawHighlight(DrawBlockHighlightEvent event, World world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) return;
		int meta = world.getBlockMetadata(x, y, z);
		float exp = 0.002F;
		double dx = event.player.lastTickPosX + (event.player.posX - event.player.lastTickPosX) * event.partialTicks;
		double dy = event.player.lastTickPosY + (event.player.posY - event.player.lastTickPosY) * event.partialTicks;
		double dz = event.player.lastTickPosZ + (event.player.posZ - event.player.lastTickPosZ) * event.partialTicks;

		List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
		for (ForgeDirection face : HORIZONTALS) {
			if (hasBit(meta, face)) {
				boxes.add(LeafiaUtil.createAABBLayer(face, 0.5D / 16.0D, 0.0D, 1.0D));
			}
		}

		ICustomBlockHighlight.setup();
		for (AxisAlignedBB local : boxes) {
			AxisAlignedBB bb = local.expand(exp, exp, exp).offset(x - dx, y - dy, z - dz);
			RenderGlobal.drawOutlinedBoundingBox(bb, -1);
		}
		ICustomBlockHighlight.cleanup();
	}

	private static boolean hasArm(IBlockAccess world, int x, int y, int z, int armMask) {
		if (!(world.getBlock(x, y, z) instanceof CatwalkRailingBase)) return false;
		return (world.getBlockMetadata(x, y, z) & armMask) != 0;
	}

	public static int getDiagonalMask(IBlockAccess world, int x, int y, int z) {
		int mask = 0;
		if (hasArm(world, x,     y, z - 1, MASK_POS_X) || hasArm(world, x + 1, y, z - 1, MASK_NEG_X)) mask |= MASK_POS_X_NZ;
		if (hasArm(world, x,     y, z + 1, MASK_POS_X) || hasArm(world, x + 1, y, z + 1, MASK_NEG_X)) mask |= MASK_POS_X_PZ;
		if (hasArm(world, x - 1, y, z,     MASK_POS_Z) || hasArm(world, x - 1, y, z + 1, MASK_NEG_Z)) mask |= MASK_POS_Z_NX;
		if (hasArm(world, x + 1, y, z,     MASK_POS_Z) || hasArm(world, x + 1, y, z + 1, MASK_NEG_Z)) mask |= MASK_POS_Z_PX;
		if (hasArm(world, x,     y, z - 1, MASK_NEG_X) || hasArm(world, x - 1, y, z - 1, MASK_POS_X)) mask |= MASK_NEG_X_NZ;
		if (hasArm(world, x,     y, z + 1, MASK_NEG_X) || hasArm(world, x - 1, y, z + 1, MASK_POS_X)) mask |= MASK_NEG_X_PZ;
		if (hasArm(world, x - 1, y, z,     MASK_NEG_Z) || hasArm(world, x - 1, y, z - 1, MASK_POS_Z)) mask |= MASK_NEG_Z_NX;
		if (hasArm(world, x + 1, y, z,     MASK_NEG_Z) || hasArm(world, x + 1, y, z - 1, MASK_POS_Z)) mask |= MASK_NEG_Z_PX;
		return mask;
	}

	public static class CatwalkRailingItem extends ItemBlock {
		public CatwalkRailingItem(Block block) {
			super(block);
		}

		@Override
		public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
			Block existing = world.getBlock(x, y, z);
			if (existing instanceof CatwalkRailingBase && hitX > 0.0F && hitX < 1.0F && hitZ > 0.0F && hitZ < 1.0F && side >= 2 && side <= 5) {
				if (stack.stackSize > 0 && player.canPlayerEdit(x, y, z, side, stack)) {
					if (side == 4 || side == 5) { // X faces
						hitX = 1.0F - hitX;
						if (Math.abs(hitZ - 0.5F) > 0.15F) hitX = 0.5F;
					} else { // Z faces (side 2 or 3)
						hitZ = 1.0F - hitZ;
						if (Math.abs(hitX - 0.5F) > 0.15F) hitZ = 0.5F;
					}
					CatwalkRailingBase base = (CatwalkRailingBase) existing;
					if (base.tryAddRailing(world, x, y, z, hitX, hitZ)) {
						if (!player.capabilities.isCreativeMode) {
							stack.stackSize--;
						}
						world.playSoundEffect(
								x + 0.5D, y + 0.5D, z + 0.5D,
								existing.stepSound.func_150496_b(),
								(existing.stepSound.getVolume() + 1.0F) / 2.0F,
								existing.stepSound.getPitch() * 0.8F
						);
						return true;
					}
					return false;
				}
			}
			return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
		}
	}
}
