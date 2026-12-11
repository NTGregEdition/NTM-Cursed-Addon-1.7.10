package com.ntmcursed.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.hbm.blocks.machine.CoreCore;
import com.ntmcursed.CursedConfig;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** The core has no collision box, so entities can fall into it and be torn apart by the meltdown. */
@Mixin(value = CoreCore.class, remap = false)
public abstract class MixinCoreCore extends BlockContainer {

	protected MixinCoreCore(Material material) {
		super(material);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return !CursedConfig.disableAddonDFC ? null : super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}
}
