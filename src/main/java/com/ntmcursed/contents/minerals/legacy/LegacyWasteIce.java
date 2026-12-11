package com.ntmcursed.contents.minerals.legacy;

import com.hbm.hazard.HazardSystem;
import com.ntmcursed.CursedAddon;
import net.minecraft.block.BlockIce;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class LegacyWasteIce extends BlockIce {

	public LegacyWasteIce(String s) {
		super();
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":contamination/waste_ice");
		this.setStepSound(soundTypeGlass);
		this.setHarvestLevel("pickaxe", -1);
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			HazardSystem.applyHazards(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)), (EntityLivingBase) entity);
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			HazardSystem.applyHazards(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)), (EntityLivingBase) entity);
		}
	}
}
