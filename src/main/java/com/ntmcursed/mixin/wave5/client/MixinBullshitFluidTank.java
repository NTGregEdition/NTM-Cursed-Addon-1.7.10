package com.ntmcursed.mixin.wave5.client;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.ntmcursed.CursedConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Guarded client-only novelty unit display for {@link FluidTank#renderTankInfo}.
 */
@SideOnly(Side.CLIENT)
@Mixin(value = FluidTank.class, remap = false)
public class MixinBullshitFluidTank {

	@Shadow
	protected int fluid;

	@Shadow
	protected int maxFluid;

	@Redirect(
		method = "renderTankInfo",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
			ordinal = 1,
			remap = false
		),
		remap = false,
		require = 1
	)
	@SuppressWarnings({"unchecked", "rawtypes"})
	private boolean leafia$bullshitTankVolume(List list, Object original) {
		if (!CursedConfig.bullshitUnits) {
			return list.add(original);
		}
		return list.add((int) (this.fluid / 1000.0D * 9.54406631763D) + "/" + (int) (this.maxFluid / 1000.0D * 9.54406631763D) + "house");
	}
}
