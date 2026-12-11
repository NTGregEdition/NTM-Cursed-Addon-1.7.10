// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.debris;

import com.hbm.entity.projectile.EntityDebrisBase;
import com.ntmcursed.dfc.item.CursedItems;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Piece of a burst absorber lying around until someone picks it up; the five kinds rebuild an absorber when crafted together. */
public class AbsorberShrapnelEntity extends EntityDebrisBase {

	public enum DebrisType { CABLE, CORE, CORNER, FRONT, BEAM }

	private static final int WATCHER_TYPE = 20;
	private static final int LIFETIME = 24 * 3600 * 20;

	public AbsorberShrapnelEntity(World world) {
		super(world);
	}

	public AbsorberShrapnelEntity(World world, double x, double y, double z, DebrisType type) {
		super(world);
		this.setPosition(x, y, z);
		this.setType(type);
	}

	public void setType(DebrisType type) {
		this.dataWatcher.updateObject(WATCHER_TYPE, type.ordinal());
	}

	public DebrisType getType() {
		DebrisType[] types = DebrisType.values();
		return types[Math.abs(this.dataWatcher.getWatchableObjectInt(WATCHER_TYPE)) % types.length];
	}

	private Item item() {
		switch(getType()) {
		case CABLE: return CursedItems.dfcsh_cable;
		case CORE: return CursedItems.dfcsh_core;
		case CORNER: return CursedItems.dfcsh_corner;
		case FRONT: return CursedItems.dfcsh_front;
		default: return CursedItems.dfcsh_beam;
		}
	}

	@Override
	public boolean interactFirst(EntityPlayer player) {

		if(!this.worldObj.isRemote && !this.isDead) {
			if(player.inventory.addItemStackToInventory(new ItemStack(item()))) this.setDead();
			player.inventoryContainer.detectAndSendChanges();
		}

		return false;
	}

	@Override
	public void onUpdate() {

		if(!this.hasSizeSet) {
			this.setSize(0.45F, 0.3F);
			this.hasSizeSet = true;
		}

		if(!this.worldObj.isRemote && this.ticksExisted > getLifetime() + this.getEntityId() % 50) this.setDead();

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		this.motionY -= 0.04D;
		this.moveEntity(this.motionX, this.motionY, this.motionZ);

		this.lastRot = this.rot;

		if(this.onGround) {
			this.motionX *= 0.85D;
			this.motionZ *= 0.85D;
			this.motionY *= -0.5D;
		} else {
			this.rot += 10.0F;

			if(this.rot >= 360.0F) {
				this.rot -= 360.0F;
				this.lastRot -= 360.0F;
			}
		}
	}

	@Override
	protected int getLifetime() {
		return LIFETIME;
	}
}
