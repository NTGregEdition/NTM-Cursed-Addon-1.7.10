package com.ntmcursed.mixin.zirnox;

import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.hooks.zirnox.ZirnoxHooksClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(value = TileEntityReactorZirnox.class, priority = 1100, remap = false)
public abstract class MixinTileEntityReactorZirnoxClient {

	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, require = 1)
	private void zirnox2$onProvideGUI(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if (!CursedConfig.disableAddonZIRNOX) {
			cir.setReturnValue(ZirnoxHooksClient.provideGUI(player, (TileEntityReactorZirnox) (Object) this));
		}
	}
}
