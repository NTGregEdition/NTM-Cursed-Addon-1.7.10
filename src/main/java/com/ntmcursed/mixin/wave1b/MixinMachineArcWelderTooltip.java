package com.ntmcursed.mixin.wave1b;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.MachineArcWelder;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(value = MachineArcWelder.class, remap = false)
public abstract class MixinMachineArcWelderTooltip extends BlockDummyable implements ITooltipProvider {
	public MixinMachineArcWelderTooltip(Material material) {
		super(material);
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("tile.machine_arc_welder.warn"));
	}
}
