package com.ntmcursed.contents.machines.elevators.car.chips;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.List;

public class EvChipItem extends AddonItemBase {
	final String res;
	private final String descKey;

	public EvChipItem(String s, String tex, String descKey) {
		super(s, tex);
		this.res = s.substring(3);
		this.descKey = descKey;
		this.setMaxStackSize(1);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean flag) {
		if (descKey != null) {
			tooltip.addAll(Arrays.asList(I18nUtil.resolveKey(descKey).split("\\$")));
		}
		super.addInformation(stack, player, tooltip, flag);
	}

	public EvChipBase getController(ElevatorEntity entity) {
		if (res.endsWith("s6")) return new EvChipS6(entity);
		if (res.endsWith("skylift")) return new EvChipSkylift(entity);
		return null;
	}

	public String getChipId() {
		return res;
	}
}
