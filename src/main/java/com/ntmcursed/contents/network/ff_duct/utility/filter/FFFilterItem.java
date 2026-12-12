package com.ntmcursed.contents.network.ff_duct.utility.filter;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import java.util.List;

/**
 * Custom ItemBlock for {@link FFFilterBlock} allowing right-click cycling of MSR isotope filters.
 */
public class FFFilterItem extends ItemBlock {

	public FFFilterItem(Block block) {
		super(block);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (stack != null && stack.hasTagCompound()) {
			NBTTagCompound compound = stack.getTagCompound();
			if (compound != null && compound.hasKey("filter")) {
				return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
			}
		}
		return false;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote && stack != null) {
			NBTTagCompound compound = stack.getTagCompound();
			if (compound == null) {
				compound = new NBTTagCompound();
			}
			int index = -1;
			if (compound.hasKey("filter")) {
				String filter = compound.getString("filter");
				try {
					index = MSRFuel.valueOf(filter).ordinal();
				} catch (IllegalArgumentException ignored) {
				}
			}
			index++;
			MSRFuel[] values = MSRFuel.values();
			if (index >= values.length) {
				index = 0;
			}
			String name = values[index].name();
			compound.setString("filter", name);
			stack.setTagCompound(compound);
			player.inventoryContainer.detectAndSendChanges();
			player.addChatMessage(
				new ChatComponentTranslation("tile.ff_filter.message", new ChatComponentTranslation("tile.msr.fuel." + name))
					.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE))
			);
		}
		return super.onItemRightClick(stack, world, player);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		if (stack != null && stack.hasTagCompound()) {
			NBTTagCompound compound = stack.getTagCompound();
			if (compound != null && compound.hasKey("filter")) {
				String filter = compound.getString("filter");
				try {
					MSRFuel fuel = MSRFuel.valueOf(filter);
					tooltip.add(EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("tile.ff_filter.filter", I18nUtil.resolveKey("tile.msr.fuel." + fuel.name())));
				} catch (IllegalArgumentException ignored) {
					tooltip.add(EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("tile.ff_filter.filter", EnumChatFormatting.RED + "[ERROR]"));
				}
			}
		}
		super.addInformation(stack, player, tooltip, advanced);
	}
}
