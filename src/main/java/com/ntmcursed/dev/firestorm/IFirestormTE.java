package com.ntmcursed.dev.firestorm;

import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.tileentity.IRepairable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;

public interface IFirestormTE extends IRepairable {
	void catchFire();
	boolean isDestroyed();

	default boolean canCatchFire() {
		return !isDestroyed();
	}

	@Override
	default boolean isDamaged() {
		return false;
	}

	@Override
	default List<AStack> getRepairMaterials() {
		return Collections.emptyList();
	}

	@Override
	default void repair(EntityPlayer player) {}

	@Override
	default void tryExtinguish(World world, int x, int y, int z, EnumExtinguishType type) {}
}
