package com.ntmcursed.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.items.machine.ItemCatalyst;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.CoreStats;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Shows the melt damage the reworked core writes into a catalyst's "damage" tag. */
@Mixin(value = ItemCatalyst.class, remap = false)
public abstract class MixinItemCatalyst extends Item {

	@Override
	public boolean showDurabilityBar(ItemStack stack) {
		return false; // CatalystBarRender draws the tinted bar itself
	}

	@Override
	public double getDurabilityForDisplay(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		return tag == null ? 0.0D : tag.getDouble("damage") / 100.0D;
	}

	@Inject(method = {"addInformation", "func_77624_a"}, at = @At("HEAD"), cancellable = true, remap = false)
	@SuppressWarnings({"unchecked", "rawtypes"})
	private void dfc$tooltip(ItemStack stack, EntityPlayer player, List list, boolean advanced, CallbackInfo ci) {

		if(CursedConfig.disableAddonDFC) return;
		CoreStats.Catalyst stats = CoreStats.catalyst(stack);
		if(stats == null) return;
		ci.cancel();

		list.add(EnumChatFormatting.GOLD + StatCollector.translateToLocal("desc.catalyst.melting") + " " + EnumChatFormatting.DARK_GRAY + stats.melting + "\u00B0C");
		list.add(StatCollector.translateToLocal("desc.catalyst.energy") + "           " + (stats.powerMod >= 1.0F ? EnumChatFormatting.GREEN + "+" : EnumChatFormatting.RED) + (Math.round(stats.powerMod * 1000) * .10 - 100) + "%");
		list.add(StatCollector.translateToLocal("desc.catalyst.heat") + "               " + (stats.heatMod > 1.0F ? EnumChatFormatting.RED + "+" : EnumChatFormatting.GREEN) + (Math.round(stats.heatMod * 1000) * .10 - 100) + "%");
		list.add(StatCollector.translateToLocal("desc.catalyst.fuel") + "               " + (stats.fuelMod > 1.0F ? EnumChatFormatting.RED + "+" : EnumChatFormatting.GREEN) + (Math.round(stats.fuelMod * 1000) * .10 - 100) + "%");
		list.add("");
		list.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal("desc.catalyst.required"));
	}
}
