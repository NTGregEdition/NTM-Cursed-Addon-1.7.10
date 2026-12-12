package com.ntmcursed.mixin.wave4.client;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.WasteEarth;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(value = WasteEarth.class, remap = false)
public abstract class MixinWasteEarthClient extends Block {

	@Shadow
	private IIcon iconTop;

	@Shadow
	private IIcon iconBottom;

	@Unique
	private IIcon[] leafia$topIcons;

	@Unique
	private IIcon[] leafia$sideIcons;

	@Unique
	private IIcon[] leafia$bottomIcons;

	protected MixinWasteEarthClient(Material material) {
		super(material);
	}

	@Inject(method = {"registerBlockIcons", "func_149651_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$registerWasteGrassIcons(IIconRegister reg, CallbackInfo ci) {
		if ((Object) this == ModBlocks.waste_earth) {
			this.leafia$topIcons = new IIcon[7];
			this.leafia$sideIcons = new IIcon[7];
			this.leafia$bottomIcons = new IIcon[7];
			for (int i = 0; i <= 6; i++) {
				this.leafia$topIcons[i] = reg.registerIcon(CursedAddon.MODID + ":contamination/grass/waste_grass_top_" + i);
				this.leafia$sideIcons[i] = reg.registerIcon(CursedAddon.MODID + ":contamination/grass/waste_grass_side_" + i);
				this.leafia$bottomIcons[i] = reg.registerIcon(CursedAddon.MODID + ":contamination/dirt/waste_dirt_" + i);
			}
			this.iconTop = this.leafia$topIcons[0];
			this.iconBottom = this.leafia$bottomIcons[0];
			this.blockIcon = this.leafia$sideIcons[0];
			ci.cancel();
		}
	}

	@Inject(method = {"getIcon", "func_149691_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$getWasteGrassIcon(int side, int meta, CallbackInfoReturnable<IIcon> cir) {
		if ((Object) this == ModBlocks.waste_earth && this.leafia$topIcons != null) {
			int idx = (meta < 0 || meta > 6) ? 0 : meta;
			if (side == 1) {
				cir.setReturnValue(this.leafia$topIcons[idx]);
			} else if (side == 0) {
				cir.setReturnValue(this.leafia$bottomIcons[idx]);
			} else {
				cir.setReturnValue(this.leafia$sideIcons[idx]);
			}
		}
	}
}
