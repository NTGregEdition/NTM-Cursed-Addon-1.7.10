package com.ntmcursed.mixin.building;

import com.hbm.blocks.generic.BlockSpeedy;
import com.ntmcursed.hooks.building.SpeedyAsphaltHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = BlockSpeedy.class, remap = false)
public abstract class MixinBlockSpeedy extends Block {

	protected MixinBlockSpeedy(Material material) {
		super(material);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (SpeedyAsphaltHooks.onAsphaltActivated(this, world, x, y, z, player, side, hitX, hitY, hitZ)) {
			return true;
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Inject(method = "onPlayerStep", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$onOnPlayerStep(World world, int x, int y, int z, EntityPlayer player, CallbackInfo ci) {
		if (SpeedyAsphaltHooks.isPlainAsphalt(this)) {
			ci.cancel();
		}
	}

	@SideOnly(Side.CLIENT)
	@Inject(method = "addInformation", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$onAddInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext, CallbackInfo ci) {
		if (SpeedyAsphaltHooks.isPlainAsphalt(this)) {
			ci.cancel();
		}
	}
}
