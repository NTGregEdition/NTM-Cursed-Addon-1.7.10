package com.ntmcursed.contents.machines.reactors.lftr.components.control;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.generic.BlockPipe;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.machine.MachineTooltip;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/** LFTR Control Rod Extension tube determining maximum rod insertion travel. */
public class MSRControlExtension extends BlockPipe implements ITooltipProvider {
	public static int renderID = 0;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;

	public MSRControlExtension(Material mat, String s) {
		super(mat, CursedAddon.MODID + ":leafia/msr/msr_control_extension", 0);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/msr/msr_control_extension");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_control_extension");
		this.iconTop = reg.registerIcon(CursedAddon.MODID + ":leafia/msr/msr_control_top");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int axis = meta & 12;
		if (axis == 4) {
			return (side == 4 || side == 5) ? iconTop : blockIcon;
		}
		if (axis == 8) {
			return (side == 2 || side == 3) ? iconTop : blockIcon;
		}
		return (side == 0 || side == 1) ? iconTop : blockIcon;
	}

	@Override
	public int getRenderType() {
		return renderID;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		addStandardInfo(stack, player, tooltip, ext);
	}

	/** Checks whether block metadata axis matches {@code dir}. */
	public static boolean matchesDirection(int meta, ForgeDirection dir) {
		int axis = meta & 12;
		if (axis == 4) {
			return dir == ForgeDirection.EAST || dir == ForgeDirection.WEST;
		}
		if (axis == 8) {
			return dir == ForgeDirection.NORTH || dir == ForgeDirection.SOUTH;
		}
		return dir == ForgeDirection.UP || dir == ForgeDirection.DOWN;
	}

	private void applyBounds(int meta) {
		int axis = meta & 12;
		float min = 2.0F / 16.0F;
		float max = 14.0F / 16.0F;
		if (axis == 4) {
			this.setBlockBounds(0.0F, min, min, 1.0F, max, max);
		} else if (axis == 8) {
			this.setBlockBounds(min, min, 0.0F, max, max, 1.0F);
		} else {
			this.setBlockBounds(min, 0.0F, min, max, 1.0F, max);
		}
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		applyBounds(world.getBlockMetadata(x, y, z));
	}

	@Override
	public void setBlockBoundsForItemRender() {
		applyBounds(0);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(
			x + this.minX, y + this.minY, z + this.minZ,
			x + this.maxX, y + this.maxY, z + this.maxZ
		);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		return getCollisionBoundingBoxFromPool(world, x, y, z);
	}
}
