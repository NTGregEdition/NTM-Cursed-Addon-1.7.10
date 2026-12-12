package com.ntmcursed.mixin.wave4.client;

import com.hbm.render.item.ItemRenderDetonatorLaser;
import com.ntmcursed.hooks.wave4.Wave4ClientHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@SideOnly(Side.CLIENT)
@Mixin(value = ItemRenderDetonatorLaser.class, remap = false)
public abstract class MixinItemRenderDetonatorLaser implements IItemRenderer {

	/**
	 * @author ntmleafia
	 * @reason ADS pose support
	 */
	@Overwrite
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		Wave4ClientHooks.renderLaserDetonator(type);
	}
}
