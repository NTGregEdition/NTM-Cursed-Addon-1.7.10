package com.ntmcursed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.DfcRecipes;
import com.ntmcursed.spk.ISPKReceiver;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Lets the DFC beam run the spark recipes, chance-based like Leafia's extended algorithm. */
@Mixin(value = TileEntityCrateTungsten.class, remap = false)
public abstract class MixinTileEntityCrateTungsten extends TileEntityCrateBase implements ISPKReceiver {

	@Shadow private int heatTimer;
	@Shadow public abstract void addEnergy(World world, int x, int y, int z, long energy, ForgeDirection dir);

	@Unique private long dfc$spk;

	protected MixinTileEntityCrateTungsten(int count) {
		super(count);
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void dfc$subscribeSpk(CallbackInfo ci) {
		if(CursedConfig.disableAddonDFC || worldObj == null || worldObj.isRemote) return;
		for(ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
			trySubscribeSPK(worldObj, xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ, dir);
	}

	@Override
	public long transferSPK(long power, boolean simulate) {
		if(!simulate) {
			addEnergy(worldObj, xCoord, yCoord, zCoord, power, ForgeDirection.UNKNOWN);
			dfc$spk = power;
		}
		return 0L;
	}

	@Override
	public long getSPK() {
		return dfc$spk;
	}

	@Override
	public void setSPK(long power) {
		dfc$spk = power;
	}

	@Override
	public long getMaxSPK() {
		return Long.MAX_VALUE;
	}

	@Inject(method = "addEnergy", at = @At("HEAD"), cancellable = true)
	private void dfc$sparkRecipes(World world, int x, int y, int z, long energy, ForgeDirection dir, CallbackInfo ci) {
		if(CursedConfig.disableAddonDFC) return;
		ci.cancel();
		heatTimer = 5;
		World activeWorld = world != null ? world : worldObj;
		boolean changed = false;

		for(int i = 0; i < slots.length; i++) {
			ItemStack stack = slots[i];
			if(stack == null) continue;

			ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(stack);

			long flux = DfcRecipes.getRequiredFlux(stack);
			long required = (long) (flux * 0.9D);
			if(flux >= 0 && energy > required && activeWorld != null
					&& 0.001D > stack.stackSize * activeWorld.rand.nextDouble() * ((double) required / (double) energy)) {
				ItemStack sparked = DfcRecipes.getOutput(stack);
				if(sparked != null) result = sparked;
			}

			if(stack.getItem() == ModItems.crucible && stack.getItemDamage() > 0 && energy > 10000000L)
				result = new ItemStack(ModItems.crucible, 1, 0);

			int size = stack.stackSize;
			if(result != null && result.stackSize * size <= result.getMaxStackSize()) {
				slots[i] = result.copy();
				slots[i].stackSize *= size;
				changed = true;
			}
		}

		dfc$spk = energy;
		if(changed && activeWorld != null && !activeWorld.isRemote) {
			markDirty();
		}
	}
}
