package com.ntmcursed.dfc.item;

import java.lang.reflect.Field;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Thrown into a collapsing core; see CoreHazards. Like the addon's item it makes its own entity invulnerable every tick. */
public class ItemCrucifix extends Item {

	/** Entity.invulnerable has no setter in 1.7.10, so it is written directly; null when the field could not be found. */
	private static Field invulnerable = findInvulnerable();

	private final boolean survival;

	private static Field findInvulnerable() {
		for(String name : new String[] {"invulnerable", "field_83001_bz"}) {
			try {
				Field field = Entity.class.getDeclaredField(name);
				if(field.getType() != boolean.class) continue;
				field.setAccessible(true);
				return field;
			} catch(Exception ignored) { }
		}
		return null;
	}

	private static void makeInvulnerable(EntityItem entity) {

		if(invulnerable == null || entity.isEntityInvulnerable()) return;

		try {
			invulnerable.setBoolean(entity, true);
			if(!entity.isEntityInvulnerable()) {
				// Not the flag the game reads, so leave the entity as it was and stop trying
				invulnerable.setBoolean(entity, false);
				invulnerable = null;
			}
		} catch(Exception ex) {
			invulnerable = null;
		}
	}

	public ItemCrucifix(boolean survival) {
		this.survival = survival;
		setMaxStackSize(1);
	}

	@Override
	public boolean onEntityItemUpdate(EntityItem entity) {
		if(!entity.isDead) makeInvulnerable(entity);
		return false;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(survival ? "desc.crucifix.survival" : "desc.crucifix.tool"));
		if(survival) list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("desc.crucifix.chance"));
		list.add(EnumChatFormatting.RED + StatCollector.translateToLocal("desc.crucifix.boosters"));
	}
}
