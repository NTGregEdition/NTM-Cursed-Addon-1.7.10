package com.ntmcursed.mixin.building;

import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateDesh;
import com.hbm.tileentity.machine.storage.TileEntityCrateIron;
import com.hbm.tileentity.machine.storage.TileEntityCrateSteel;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.ntmcursed.hooks.building.CrateLabelHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
		value = {
				TileEntityCrateIron.class,
				TileEntityCrateSteel.class,
				TileEntityCrateDesh.class,
				TileEntityCrateTungsten.class
		},
		remap = false
)
public abstract class MixinTileEntityCrateLabelGuis extends TileEntityCrateBase {

	protected MixinTileEntityCrateLabelGuis(int count) {
		super(count);
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$onProvideContainer(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if (id >= CrateLabelHooks.GUI_ID_BASE && id < CrateLabelHooks.GUI_ID_BASE + 4) {
			cir.setReturnValue(CrateLabelHooks.provideContainer(id, player, (TileEntityCrateBase) (Object) this));
			cir.cancel();
		}
	}

	@SideOnly(Side.CLIENT)
	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$onProvideGUI(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if (id >= CrateLabelHooks.GUI_ID_BASE && id < CrateLabelHooks.GUI_ID_BASE + 4) {
			cir.setReturnValue(CrateLabelHooks.provideGUI(id, player, world, x, y, z, (TileEntityCrateBase) (Object) this));
			cir.cancel();
		}
	}
}
