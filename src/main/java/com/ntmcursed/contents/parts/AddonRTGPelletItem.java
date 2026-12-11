package com.ntmcursed.contents.parts;

import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.items.machine.ItemRTGPelletDepleted.DepletedRTGMaterial;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;

public class AddonRTGPelletItem extends ItemRTGPellet {
	public static final Field decayItemPtr;

	static {
		try {
			decayItemPtr = ItemRTGPellet.class.getDeclaredField("decayItem");
			decayItemPtr.setAccessible(true);
		} catch (NoSuchFieldException e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	public AddonRTGPelletItem(int heatIn, String s) {
		super(heatIn);
		this.setUnlocalizedName(s);
		this.setTextureName(CursedAddon.MODID + ":" + s);
	}

	public AddonRTGPelletItem setDecays(Item item, long halflife, int halflifes) {
		super.setDecays(DepletedRTGMaterial.MERCURY, halflife * (long) halflifes);
		ItemStack product = new ItemStack(item, 1, 0);
		try {
			decayItemPtr.set(this, product);
		} catch (IllegalAccessException e) {
			throw new LeafiaDevFlaw(e);
		}
		return this;
	}
}
