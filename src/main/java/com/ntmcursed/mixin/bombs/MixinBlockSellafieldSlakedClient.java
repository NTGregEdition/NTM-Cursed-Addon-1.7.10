package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.generic.BlockSellafieldSlaked;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;

@SideOnly(Side.CLIENT)
@Mixin(value = BlockSellafieldSlaked.class, remap = false)
public class MixinBlockSellafieldSlakedClient {
	@Inject(method = {"colorMultiplier", "func_149720_d"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onColorMultiplier(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
		int meta = world.getBlockMetadata(x, y, z);
		cir.setReturnValue(Color.HSBtoRGB(0.0F, 0.0F, 1.0F - (float) Math.pow(Math.min(meta, 9) / 11.0F, 0.75D)));
	}
}
