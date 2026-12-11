package com.ntmcursed.contents.machines.reactors.pwr.debris;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity.DebrisType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class PWRDebrisItem extends Item {

	public final DebrisType type;
	final String typeNameKey;
	public boolean canBeCraftedBack = true;

	public PWRDebrisItem(String s, DebrisType type) {
		this.setUnlocalizedName(s);
		this.type = type;
		this.typeNameKey = s.replace("lwr_", "item.lwrdebris.");
		switch (type) {
			case SHRAPNEL:
				this.setTextureName("hbm:debris_shrapnel");
				break;
			case CONCRETE:
				this.setTextureName("hbm:debris_concrete");
				break;
			default:
				this.setTextureName("hbm:debris_metal");
				break;
		}
	}

	public PWRDebrisItem disableCrafting() {
		this.canBeCraftedBack = false;
		return this;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemStackDisplayName(ItemStack stack) {
		String typename = I18nUtil.resolveKey(typeNameKey);
		String itemNameKey = super.getItemStackDisplayName(stack);
		NBTTagCompound nbt = stack.getTagCompound();
		int meta = 0;
		if (nbt != null) {
			itemNameKey = nbt.getString("block");
			meta = nbt.getInteger("meta");
		}
		Block block = PWRMeshedWreck.resolveBlock(itemNameKey);
		String itemName = itemNameKey;
		if (block != null) {
			Item blockItem = Item.getItemFromBlock(block);
			if (blockItem != null) {
				try {
					itemName = new ItemStack(blockItem, 1, meta).getDisplayName();
				} catch (Throwable ignored) {
					itemName = block.getLocalizedName();
				}
			} else {
				itemName = block.getLocalizedName();
			}
		}
		String mainKey = "item.lwrdebris.conjunctive";
		if (itemName.toLowerCase().contains(I18nUtil.resolveKey("item.lwrdebris.conjunctive.switch").toLowerCase())) {
			mainKey = mainKey + ".alt";
		}
		return I18nUtil.resolveKey(mainKey).replace("{type}", typename).replace("{block}", itemName);
	}
}
