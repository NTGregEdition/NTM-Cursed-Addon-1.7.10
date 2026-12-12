package com.ntmcursed.mixin.wave4;

import com.hbm.util.ContaminationUtil;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = ContaminationUtil.class, remap = false)
public abstract class MixinContaminationUtil {

	/**
	 * @author ntmleafia
	 * @reason radiation unit classification and received radiation line
	 */
	@Overwrite
	public static void printGeigerData(EntityPlayer player) {
		Wave4Hooks.printGeigerData(player);
	}
}
