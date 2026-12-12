package com.ntmcursed.contents.building.doors.special.reactor_door;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.DoorDecl;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.building.doors.AddonDoorGeneric;
import com.ntmcursed.dev.math.FiaMatrix;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Arrays;
import java.util.List;

public class ReactorDoorBlock extends AddonDoorGeneric implements ITooltipProvider {

	public ReactorDoorBlock(Material material, DoorDecl type, boolean isRadResistant, String name) {
		super(material, type, isRadResistant, name);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return meta >= 12 ? new ReactorDoorTE() : null;
	}

	private boolean tryPaintFromStack(World world, ReactorDoorTE door, int coreX, int coreY, int coreZ, int hitX, int hitY, int hitZ, ItemStack stack) {
		if (stack == null || !(stack.getItem() instanceof ItemBlock)) return false;
		Block block = ((ItemBlock) stack.getItem()).field_150939_a;
		if (block == null || block.getRenderType() != 0) return false;

		if (world.isRemote) return true;
		int coreMeta = world.getBlockMetadata(coreX, coreY, coreZ);
		ForgeDirection dir = ForgeDirection.getOrientation(coreMeta - 10);
		Vec3 coreVec = Vec3.createVectorHelper(coreX, coreY, coreZ);
		Vec3 lookVec = Vec3.createVectorHelper(coreX + dir.offsetX, coreY + dir.offsetY, coreZ + dir.offsetZ);
		FiaMatrix mat = new FiaMatrix(coreVec, lookVec).toObjectSpace(new FiaMatrix(Vec3.createVectorHelper(hitX, hitY, hitZ)));

		if (mat.getX() < 1.0D) {
			door.skinA = block;
			door.metaA = stack.getItemDamage();
		} else {
			door.skinB = block;
			door.metaB = stack.getItemDamage();
		}
		door.markDirty();
		door.generateSyncPacket().__sendToAffectedClients();
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (player.isSneaking()) {
			ItemStack held = player.getHeldItem();
			if (held != null && held.getItem() instanceof ItemBlock) {
				int[] core = findCore(world, x, y, z);
				if (core != null) {
					TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
					if (te instanceof ReactorDoorTE && tryPaintFromStack(world, (ReactorDoorTE) te, core[0], core[1], core[2], x, y, z, held)) {
						return true;
					}
				}
			}
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		if (tool == ToolType.SCREWDRIVER && player.isSneaking()) {
			int[] core = this.findCore(world, x, y, z);
			if (core == null) return false;
			TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
			if (!(te instanceof ReactorDoorTE)) return false;
			ReactorDoorTE door = (ReactorDoorTE) te;

			// 1.7.10 has no offhand: allow adjacent hotbar slot block for screwdriver painting, otherwise cycle skins
			int nextSlot = (player.inventory.currentItem + 1) % 9;
			ItemStack adjacent = player.inventory.getStackInSlot(nextSlot);
			if (tryPaintFromStack(world, door, core[0], core[1], core[2], x, y, z, adjacent)) {
				return true;
			}
			if (door.getDoorType() != null && door.getDoorType().hasSkins()) {
				if (world.isRemote) return true;
				door.cycleSkinIndex();
				return true;
			}
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		tooltip.addAll(Arrays.asList(I18nUtil.resolveKey("tile.reactor_door.paint").split("\\$")));
	}
}
