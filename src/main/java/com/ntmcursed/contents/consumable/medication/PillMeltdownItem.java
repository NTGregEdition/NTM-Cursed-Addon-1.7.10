package com.ntmcursed.contents.consumable.medication;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.potion.HbmPotion;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.consumable.AddonFoodBaked;
import com.ntmcursed.init.LeafiaDamageSource;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;

public class PillMeltdownItem extends AddonFoodBaked {
	public PillMeltdownItem(String s) {
		super(s, 0, false);
		setAlwaysEdible();
	}

	@Override
	public void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			NBTTagCompound entityData = player.getEntityData();
			NBTTagCompound tag = entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
			if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
				entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, tag);
			}
			if (!tag.hasKey("pillMeltdownCooldown")) {
				tag.setInteger("pillMeltdownCooldown", 59 * 60 * 20);
				player.addPotionEffect(new PotionEffect(HbmPotion.mutation.id, 180 * 20, 0));
				HbmLivingProps.setRadiation(player, 0.0F);
			} else {
				player.attackEntityFrom(LeafiaDamageSource.pillMeltdown, player.getMaxHealth());
				if (player.getHealth() > 0.0F) {
					player.setHealth(0.0F);
					player.onDeath(LeafiaDamageSource.pillMeltdown);
				}
				ConfettiUtil.gib(player);
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		list.addAll(Arrays.asList(I18nUtil.resolveKey("item.pill_meltdown.desc").split("\\$")));
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return 10;
	}
}
