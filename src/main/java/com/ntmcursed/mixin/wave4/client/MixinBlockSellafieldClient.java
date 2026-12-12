package com.ntmcursed.mixin.wave4.client;

import com.hbm.blocks.generic.BlockSellafield;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.ntmcursed.hooks.wave4.Wave4ClientHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = BlockSellafield.class, remap = false)
public class MixinBlockSellafieldClient {

	@Unique
	private int leafia$mutatorIndex = 0;

	@Inject(method = {"registerBlockIcons", "func_149651_a"}, at = @At("HEAD"), require = 1)
	private void leafia$resetSellafieldMutatorIndex(IIconRegister reg, CallbackInfo ci) {
		this.leafia$mutatorIndex = 0;
	}

	@Redirect(
		method = {"registerBlockIcons", "func_149651_a"},
		at = @At(
			value = "NEW",
			target = "(IIII)Lcom/hbm/render/icon/RGBMutatorInterpolatedComponentRemap;",
			remap = false
		),
		require = 1
	)
	private RGBMutatorInterpolatedComponentRemap leafia$shiftSellafieldColors(
			int sourceMin,
			int sourceMax,
			int targetMin,
			int targetMax) {
		int level = Math.min(BlockSellafield.SELLAFITE_LEVELS - 1, this.leafia$mutatorIndex / BlockSellafield.TEXTURE_VARIANTS);
		this.leafia$mutatorIndex++;
		double norm = (level + 1) / (double) BlockSellafield.SELLAFITE_LEVELS;
		int shiftedMin = Wave4ClientHooks.transformSellafieldColor(targetMin, norm * 0.85D);
		int shiftedMax = Wave4ClientHooks.transformSellafieldColor(targetMax, norm * 0.35D);
		return new RGBMutatorInterpolatedComponentRemap(sourceMin, sourceMax, shiftedMin, shiftedMax);
	}
}
