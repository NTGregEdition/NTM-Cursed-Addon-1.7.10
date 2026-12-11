package com.ntmcursed.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.block.CursedBlocks;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * Machine tags the addon puts on every DFC block (and the tungsten crate's description): multiblock and modular for the components, power generator for absorbers, heat exchanger for the exchanger,
 * the stabilizer's description and the core tag on the core. 1.7.10 NTM has no tooltip hook on these blocks, so they are added when the tooltip is built.
 */
public final class DfcTooltips {

	@SubscribeEvent
	public void onTooltip(ItemTooltipEvent event) {

		if(CursedConfig.disableAddonDFC) return;

		ItemStack stack = event.itemStack;
		if(stack == null) return;

		Block block = Block.getBlockFromItem(stack.getItem());
		if(block == null || block == Blocks.air) return;

		List<String> lines = lines(block);
		if(lines == null) return;

		// Right below the item name, where the addon's addInformation runs
		event.toolTip.addAll(Math.min(1, event.toolTip.size()), lines);
	}

	private static List<String> lines(Block block) {

		List<String> lines = new ArrayList<String>();

		if(block == ModBlocks.dfc_core) {
			lines.add(EnumChatFormatting.GRAY + "< " + I18nUtil.resolveKey("trait._machine.multiblock") + " >" + EnumChatFormatting.GREEN + " -" + I18nUtil.resolveKey("trait._machine.modular")
					+ EnumChatFormatting.RED + " -" + I18nUtil.resolveKey("trait._machine.multiblock.core"));
			return lines;
		}

		// Leafia's crate mixin adds this line to the tungsten crate (the one the spark recipes run in)
		if(block == ModBlocks.crate_tungsten) {
			lines.add(EnumChatFormatting.RED + I18nUtil.resolveKey("tile.crate_tungsten.desc"));
			return lines;
		}

		boolean receiver = block == ModBlocks.dfc_receiver || block == CursedBlocks.dfc_reinforced;
		boolean component = receiver || block == ModBlocks.dfc_emitter || block == ModBlocks.dfc_injector || block == ModBlocks.dfc_stabilizer
				|| block == CursedBlocks.dfc_exchanger || block == CursedBlocks.dfc_cemitter || block == CursedBlocks.dfc_pulser;
		if(!component) return null;

		lines.add(EnumChatFormatting.GRAY + "< " + I18nUtil.resolveKey("trait._machine.multiblock") + " >" + EnumChatFormatting.GREEN + " -" + I18nUtil.resolveKey("trait._machine.modular"));

		if(receiver) lines.add(EnumChatFormatting.AQUA + "< " + I18nUtil.resolveKey("trait._machine.power") + " >");
		else if(block == CursedBlocks.dfc_exchanger) lines.add(EnumChatFormatting.GOLD + "< " + I18nUtil.resolveKey("trait._machine.steam") + " >");
		else if(block == ModBlocks.dfc_stabilizer) lines.addAll(Arrays.asList(I18nUtil.resolveKey("tile.dfc_stabilizer.desc").split("\\$")));

		return lines;
	}
}
