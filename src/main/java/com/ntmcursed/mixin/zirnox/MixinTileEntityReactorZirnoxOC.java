package com.ntmcursed.mixin.zirnox;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.interfaces.zirnox.IMixinTileEntityReactorZIRNOX;
import cpw.mods.fml.common.Optional;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityReactorZirnox.class, priority = 1100, remap = false)
public abstract class MixinTileEntityReactorZirnoxOC {

	@Shadow
	public FluidTank water;
	@Shadow
	public FluidTank steam;
	@Shadow
	public FluidTank carbonDioxide;

	@Shadow
	@Optional.Method(modid = "OpenComputers")
	public abstract Object[] getWater(Context context, Arguments args);

	@Shadow
	@Optional.Method(modid = "OpenComputers")
	public abstract Object[] getSteam(Context context, Arguments args);

	@Shadow
	@Optional.Method(modid = "OpenComputers")
	public abstract Object[] getCarbonDioxide(Context context, Arguments args);

	@Inject(method = "getTemp", at = @At("HEAD"), cancellable = true)
	@Optional.Method(modid = "OpenComputers")
	private void zirnox2$onGetTemp(Context context, Arguments args, CallbackInfoReturnable<Object[]> cir) {
		if (!CursedConfig.disableAddonZIRNOX) {
			IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
			cir.setReturnValue(new Object[]{access.zirnox2$getHullTemp()});
		}
	}

	@Inject(method = "getPressure", at = @At("HEAD"), cancellable = true)
	@Optional.Method(modid = "OpenComputers")
	private void zirnox2$onGetPressure(Context context, Arguments args, CallbackInfoReturnable<Object[]> cir) {
		if (!CursedConfig.disableAddonZIRNOX) {
			IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
			cir.setReturnValue(new Object[]{access.zirnox2$getPressure()});
		}
	}

	@Inject(method = "getInfo", at = @At("HEAD"), cancellable = true)
	@Optional.Method(modid = "OpenComputers")
	private void zirnox2$onGetInfo(Context context, Arguments args, CallbackInfoReturnable<Object[]> cir) {
		if (!CursedConfig.disableAddonZIRNOX) {
			IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
			cir.setReturnValue(new Object[]{
					access.zirnox2$getHullTemp(),
					access.zirnox2$getPressure(),
					water.getFill(),
					steam.getFill(),
					carbonDioxide.getFill(),
					access.zirnox2$getRods()
			});
		}
	}

	@Unique
	@Optional.Method(modid = "OpenComputers")
	private Object[] zirnox2$setControl(Context context, Arguments args) {
		IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
		byte target = (byte) Math.max(0, Math.min(100, args.checkInteger(0)));
		access.zirnox2$setRodsTarget(target);
		return new Object[]{target};
	}

	@Unique
	@Optional.Method(modid = "OpenComputers")
	private Object[] zirnox2$getControl() {
		IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
		return new Object[]{access.zirnox2$getRods()};
	}

	@Inject(method = "methods", at = @At("HEAD"), cancellable = true)
	@Optional.Method(modid = "OpenComputers")
	private void zirnox2$onMethods(CallbackInfoReturnable<String[]> cir) {
		if (!CursedConfig.disableAddonZIRNOX) {
			cir.setReturnValue(new String[]{
					"getTemp",
					"getPressure",
					"getWater",
					"getSteam",
					"getCarbonDioxide",
					"getControl",
					"getInfo",
					"setControl"
			});
		}
	}

	@Inject(method = "invoke", at = @At("HEAD"), cancellable = true)
	@Optional.Method(modid = "OpenComputers")
	private void zirnox2$onInvoke(String method, Context context, Arguments args, CallbackInfoReturnable<Object[]> cir) {
		if (CursedConfig.disableAddonZIRNOX) {
			return;
		}
		if ("getTemp".equals(method)) {
			IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
			cir.setReturnValue(new Object[]{access.zirnox2$getHullTemp()});
		} else if ("getPressure".equals(method)) {
			IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
			cir.setReturnValue(new Object[]{access.zirnox2$getPressure()});
		} else if ("getWater".equals(method)) {
			cir.setReturnValue(getWater(context, args));
		} else if ("getSteam".equals(method)) {
			cir.setReturnValue(getSteam(context, args));
		} else if ("getCarbonDioxide".equals(method)) {
			cir.setReturnValue(getCarbonDioxide(context, args));
		} else if ("getControl".equals(method)) {
			cir.setReturnValue(zirnox2$getControl());
		} else if ("setControl".equals(method)) {
			cir.setReturnValue(zirnox2$setControl(context, args));
		} else if ("getInfo".equals(method)) {
			IMixinTileEntityReactorZIRNOX access = (IMixinTileEntityReactorZIRNOX) (Object) this;
			cir.setReturnValue(new Object[]{
					access.zirnox2$getHullTemp(),
					access.zirnox2$getPressure(),
					water.getFill(),
					steam.getFill(),
					carbonDioxide.getFill(),
					access.zirnox2$getRods()
			});
		}
	}
}
