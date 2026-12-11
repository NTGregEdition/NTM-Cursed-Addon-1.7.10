package com.ntmcursed.mixin.network;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.ItemFluidIcon;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.unsorted.fluids.FluidIconOverlays;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds two-pass icon overlay rendering for addon fluid icons (such as isotope lime/orange badges) in 1.7.10.
 */
@SideOnly(Side.CLIENT)
@Mixin(value = ItemFluidIcon.class, remap = false)
public abstract class MixinItemFluidIcon extends Item {

	@Unique
	@SideOnly(Side.CLIENT)
	private IIcon[] ntmcursed$overlayIcons;

	@Override
	public boolean requiresMultipleRenderPasses() {
		return true;
	}

	@Override
	public int getRenderPasses(int metadata) {
		FluidType ft = Fluids.fromID(metadata);
		return FluidIconOverlays.getOverlay(ft) != null ? 2 : 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		super.registerIcons(reg);
		ntmcursed$overlayIcons = new IIcon[FluidIconOverlays.OVERLAYS.size()];
		for (int i = 0; i < FluidIconOverlays.OVERLAYS.size(); i++) {
			ntmcursed$overlayIcons[i] = reg.registerIcon(
				CursedAddon.MODID + ":" + FluidIconOverlays.PREFIX + FluidIconOverlays.OVERLAYS.get(i)
			);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
		if (pass == 1 && ntmcursed$overlayIcons != null) {
			String overlay = FluidIconOverlays.getOverlay(Fluids.fromID(meta));
			if (overlay != null) {
				int idx = FluidIconOverlays.OVERLAYS.indexOf(overlay);
				if (idx >= 0 && idx < ntmcursed$overlayIcons.length) {
					return ntmcursed$overlayIcons[idx];
				}
			}
		}
		return this.itemIcon;
	}

	@Inject(method = {"getColorFromItemStack", "func_82790_a"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void ntmcursed$onGetColorFromItemStack(ItemStack stack, int pass, CallbackInfoReturnable<Integer> cir) {
		if (pass > 0) {
			cir.setReturnValue(0xFFFFFF);
		}
	}
}
