package com.ntmcursed.mixin.wave4;

import com.hbm.items.ModItems;
import com.hbm.items.tool.WeaponSpecial;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = WeaponSpecial.class, remap = false)
public class MixinWeaponSpecial {

	@Inject(
		method = {"onItemUse", "func_77648_a"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;func_147480_a(IIIZ)Z",
			ordinal = 0,
			remap = false
		),
		require = 1
	)
	private void leafia$onShimmerSledgeUse(
			ItemStack stack,
			EntityPlayer player,
			World world,
			int x,
			int y,
			int z,
			int side,
			float hitX,
			float hitY,
			float hitZ,
			CallbackInfoReturnable<Boolean> cir) {
		Wave4Hooks.onShimmerSledgeDestroyBlock(player, world, x, y, z);
	}

	@SideOnly(Side.CLIENT)
	@Inject(method = {"addInformation", "func_77624_a"}, at = @At("HEAD"), require = 1)
	@SuppressWarnings("unchecked")
	private void leafia$onAddInformation(ItemStack stack, EntityPlayer player, List list, boolean ext, CallbackInfo ci) {
		if (stack != null && stack.getItem() == ModItems.shimmer_sledge) {
			list.add("Nate dont break that control panel!");
		}
	}
}
