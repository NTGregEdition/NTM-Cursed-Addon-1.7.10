package com.ntmcursed.mixin.wave4;

import com.hbm.interfaces.IHoldableWeapon;
import com.hbm.items.tool.ItemLaserDetonator;
import com.ntmcursed.contents.gear.IADSWeapon;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import com.ntmcursed.interfaces.wave4.IMixinItemLaserDetonator;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = ItemLaserDetonator.class, remap = false)
public abstract class MixinItemLaserDetonator extends Item implements IMixinItemLaserDetonator, IHoldableWeapon, IADSWeapon {

	@Unique
	private boolean leafia$lastKeyDown = false;

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
		if (world != null && world.isRemote) {
			this.leafia$lastKeyDown = Wave4Hooks.pollLaserDetonatorClient(this.leafia$lastKeyDown);
		}
	}

	@SideOnly(Side.CLIENT)
	@Inject(method = {"addInformation", "func_77624_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	@SuppressWarnings("unchecked")
	private void leafia$onAddInformation(ItemStack stack, EntityPlayer player, List list, boolean ext, CallbackInfo ci) {
		list.add("Aim & click to detonate!");
		list.add(Wave4Hooks.resolveKeyOrDefault("item.detonator_laser.desc2", "Also can be used to indicate on multiplayer."));
		ci.cancel();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public float getADS() {
		return Wave4Hooks.getLaserDetonatorADS();
	}

	@Override
	public void leafia$doDetonate(World world, EntityPlayer player, boolean detonate) {
		Wave4Hooks.doLaserDetonate(world, player, detonate);
	}

	@Inject(method = {"onItemRightClick", "func_77659_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onItemRightClick(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		leafia$doDetonate(world, player, true);
		cir.setReturnValue(stack);
	}
}
