package com.ntmcursed.contents.bomb.missile.customnuke.entity;

import com.hbm.blocks.bomb.NukeCustom;
import com.hbm.entity.missile.EntityMissileTier0;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.ntmcursed.contents.bomb.missile.AirburstLogic;
import com.ntmcursed.init.Wave4CombatRegistrar;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Flight entity for {@link com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem}.
 */
public class CustomNukeMissileEntity extends EntityMissileTier0 {
	public float tnt;
	public float nuke;
	public float hydro;
	public float amat;
	public float dirty;
	public float schrab;
	public float euph;
	public boolean payloadInitialized = false;

	public CustomNukeMissileEntity(World world) {
		super(world);
	}

	public CustomNukeMissileEntity(World world, float x, float y, float z, int tx, int tz) {
		super(world, x, y, z, tx, tz);
	}

	public CustomNukeMissileEntity(
			World world,
			float x,
			float y,
			float z,
			int tx,
			int tz,
			float tnt,
			float nuke,
			float hydro,
			float amat,
			float dirty,
			float schrab,
			float euph
	) {
		super(world, x, y, z, tx, tz);
		setPayload(tnt, nuke, hydro, amat, dirty, schrab, euph);
	}

	public void setPayload(float tnt, float nuke, float hydro, float amat, float dirty, float schrab, float euph) {
		this.tnt = tnt;
		this.nuke = nuke;
		this.hydro = hydro;
		this.amat = amat;
		this.dirty = dirty;
		this.schrab = schrab;
		this.euph = euph;
		this.payloadInitialized = true;
	}

	public boolean shouldDetonateInAir() {
		return (nuke > 0.0F || tnt >= 75.0F) && schrab <= 0.0F && euph <= 0.0F;
	}

	public boolean interactABMissile() {
		if (tnt >= 75.0F || nuke > 0.0F) {
			return true;
		}
		onMissileImpact(AirburstLogic.generateFakeMOP(this));
		return false;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!this.worldObj.isRemote && !this.isDead) {
			AirburstLogic.checkAirburst(this);
		}
	}

	@Override
	protected void killMissile() {
		if (!this.isDead) {
			this.setDead();
			if (interactABMissile()) {
				ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 5.0F, true, false, true);
				ExplosionLarge.spawnShrapnelShower(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 15, 0.075D);
				ExplosionLarge.spawnMissileDebris(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 0.25D, getDebris(), getDebrisRareDrop());
			}
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		this.tnt = nbt.getFloat("custom_tnt");
		this.nuke = nbt.getFloat("custom_nuke");
		this.hydro = nbt.getFloat("custom_hydro");
		this.amat = nbt.getFloat("custom_amat");
		this.dirty = nbt.getFloat("custom_dirty");
		this.schrab = nbt.getFloat("custom_schrab");
		this.euph = nbt.getFloat("custom_euph");
		this.payloadInitialized = nbt.getBoolean("payload_init");
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setFloat("custom_tnt", this.tnt);
		nbt.setFloat("custom_nuke", this.nuke);
		nbt.setFloat("custom_hydro", this.hydro);
		nbt.setFloat("custom_amat", this.amat);
		nbt.setFloat("custom_dirty", this.dirty);
		nbt.setFloat("custom_schrab", this.schrab);
		nbt.setFloat("custom_euph", this.euph);
		nbt.setBoolean("payload_init", this.payloadInitialized);
	}

	@Override
	public ItemStack getMissileItemForInfo() {
		return new ItemStack(Wave4CombatRegistrar.missile_customnuke);
	}

	@Override
	public void onMissileImpact(MovingObjectPosition mop) {
		this.setDead();
		NukeCustom.explodeCustom(
				this.worldObj,
				this.posX,
				this.posY,
				this.posZ,
				this.tnt,
				this.nuke,
				this.hydro,
				this.amat,
				this.dirty,
				this.schrab,
				this.euph
		);
	}

	@Override
	public ItemStack getDebrisRareDrop() {
		return new ItemStack(ModItems.circuit, 3, EnumCircuitType.CONTROLLER_ADVANCED.ordinal());
	}
}
