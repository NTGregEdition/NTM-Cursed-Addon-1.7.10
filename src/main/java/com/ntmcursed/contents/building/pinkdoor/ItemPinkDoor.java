package com.ntmcursed.contents.building.pinkdoor;

import com.hbm.items.tool.ItemModDoor;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave1ERegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class ItemPinkDoor extends ItemModDoor {

	public ItemPinkDoor(String name) {
		super();
		this.setUnlocalizedName(name);
		this.setTextureName(CursedAddon.MODID + ":leafia/door_nuke");
		this.setCreativeTab(MainRegistry.blockTab);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (side != 1) {
			return false;
		}
		int ty = y + 1;
		Block doorBlock = Wave1ERegistrar.door_fuckoff_block;
		if (doorBlock == null) {
			return false;
		}
		if (player.canPlayerEdit(x, ty, z, side, stack)
				&& player.canPlayerEdit(x, ty + 1, z, side, stack)
				&& doorBlock.canPlaceBlockAt(world, x, ty, z)) {
			int dir = MathHelper.floor_double((double) ((player.rotationYaw + 180.0F) * 4.0F / 360.0F) - 0.5D) & 3;
			placeDoorBlock(world, x, ty, z, dir, doorBlock);
			world.playSoundEffect(
					x + 0.5D, ty + 0.5D, z + 0.5D,
					doorBlock.stepSound.func_150496_b(),
					(doorBlock.stepSound.getVolume() + 1.0F) / 2.0F,
					doorBlock.stepSound.getPitch() * 0.8F
			);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			return true;
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		list.add(EnumChatFormatting.DARK_GREEN + "[" + I18nUtil.resolveKey("trait.nuclearbomb") + "]" + EnumChatFormatting.RESET);
		list.add(" " + EnumChatFormatting.YELLOW + I18nUtil.resolveKey("desc.radius", "220"));
		list.add(EnumChatFormatting.DARK_GREEN + "[" + I18nUtil.resolveKey("trait.fallout") + "]" + EnumChatFormatting.RESET);
		list.add(" " + EnumChatFormatting.YELLOW + I18nUtil.resolveKey("desc.radius", "???"));
	}
}
