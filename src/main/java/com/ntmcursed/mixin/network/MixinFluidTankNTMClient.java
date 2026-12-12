package com.ntmcursed.mixin.network;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.ntmcursed.hooks.network.NetworkHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-only tooltip hook for {@link FluidTank#renderTankInfo}.
 */
@SideOnly(Side.CLIENT)
@Mixin(value = FluidTank.class, remap = false)
public class MixinFluidTankNTMClient {

	@Shadow
	protected FluidType type;

	@Inject(
		method = "renderTankInfo",
		at = @At(value = "INVOKE", target = "Lcom/hbm/inventory/fluid/FluidType;addInfo(Ljava/util/List;)V", remap = false),
		remap = false,
		require = 1
	)
	private void ntmcursed$onRenderTankInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, CallbackInfo ci) {
		NetworkHooks.onTankInfoRendered(this.type);
	}
}
