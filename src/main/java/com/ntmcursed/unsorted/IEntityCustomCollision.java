package com.ntmcursed.unsorted;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Implemented by entities (such as ElevatorEntity) that contribute dynamic collision boxes
 * during World.getCollidingBoundingBoxes queries.
 */
public interface IEntityCustomCollision {
	List<AxisAlignedBB> getCollisionBoxes(World world, Entity collider, AxisAlignedBB queryBox);
}
