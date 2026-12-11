package com.ntmcursed.mixin.building;

import api.hbm.block.IToolable;
import com.hbm.blocks.generic.BlockStorageCrate;
import com.ntmcursed.hooks.building.CrateLabelHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = BlockStorageCrate.class, remap = false)
public abstract class MixinBlockStorageCrate extends BlockContainer implements IToolable {

	protected MixinBlockStorageCrate(Material material) {
		super(material);
	}

	@Inject(method = {"onBlockActivated", "func_149727_a"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$yieldToScrewdriver(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player != null ? player.getHeldItem() : null;
		if (held != null && CrateLabelHooks.sideToHorizontalIndex(side) >= 0
				&& CrateLabelHooks.isLabelableCrate((Block) (Object) this)
				&& ToolType.getType(held) == ToolType.SCREWDRIVER) {
			cir.setReturnValue(false);
		}
	}

	@SideOnly(Side.CLIENT)
	@Inject(method = "addInformation", at = @At("HEAD"), remap = false, require = 1)
	private void leafia$onAddInformation(ItemStack stack, EntityPlayer player, List list, boolean ext, CallbackInfo ci) {
		CrateLabelHooks.addCrateTooltip((Block) (Object) this, stack, list);
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		return CrateLabelHooks.onCrateScrew((Block) (Object) this, world, player, x, y, z, side, tool);
	}
}
