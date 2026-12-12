package com.ntmcursed.mixin.wave4.client;

import com.hbm.render.util.DiamondPronter;
import com.hbm.render.util.EnumSymbol;
import com.ntmcursed.hooks.wave4.Wave4ClientHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@SideOnly(Side.CLIENT)
@Mixin(value = DiamondPronter.class, remap = false)
public class MixinDiamondPronter {

	@Shadow
	@Final
	private static ResourceLocation texture;

	/**
	 * @author ntmleafia
	 * @reason render multi-digit hazard values
	 */
	@Overwrite
	public static void pront(int poison, int flammability, int reactivity, EnumSymbol symbol) {
		Wave4ClientHooks.prontDiamond(poison, flammability, reactivity, symbol, texture);
	}
}
