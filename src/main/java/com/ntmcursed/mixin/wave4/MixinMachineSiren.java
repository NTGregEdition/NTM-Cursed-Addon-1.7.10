package com.ntmcursed.mixin.wave4;

import com.hbm.blocks.machine.MachineSiren;
import com.ntmcursed.interfaces.network.ISirenSoundAccess;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MachineSiren.class, remap = false)
public abstract class MixinMachineSiren extends BlockContainer {

	protected MixinMachineSiren(Material material) {
		super(material);
	}

	@Inject(method = {"onBlockActivated", "func_149727_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$blockSpeakerGuiActivation(
			World world,
			int x,
			int y,
			int z,
			EntityPlayer player,
			int side,
			float hitX,
			float hitY,
			float hitZ,
			CallbackInfoReturnable<Boolean> cir) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof ISirenSoundAccess && ((ISirenSoundAccess) te).ntmcursed$speakerMode()) {
			cir.setReturnValue(Boolean.FALSE);
		}
	}
}
