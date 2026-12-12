package com.ntmcursed.mixin.wave5.client;

import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.util.BobMathUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.unsorted.BullshitInDavenportIowa;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Guarded client-only novelty unit display for {@link GuiInfoContainer#drawElectricityInfo}.
 */
@SideOnly(Side.CLIENT)
@Mixin(value = GuiInfoContainer.class, remap = false)
public class MixinBullshitGuiInfoContainer {

	@Inject(method = "drawElectricityInfo", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$bullshitElectricityInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, long power, long maxPower, CallbackInfo ci) {
		if (!CursedConfig.bullshitUnits) {
			return;
		}
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			gui.drawInfo(mouseX, mouseY, new String[] {
					BobMathUtil.getShortNumber((long) BullshitInDavenportIowa.HEToCn(power))
							+ "/" + BobMathUtil.getShortNumber((long) BullshitInDavenportIowa.HEToCn(maxPower)) + "corn"
			});
		}
		ci.cancel();
	}
}
