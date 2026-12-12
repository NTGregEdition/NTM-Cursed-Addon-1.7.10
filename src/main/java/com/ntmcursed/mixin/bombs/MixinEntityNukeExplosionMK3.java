package com.ntmcursed.mixin.bombs;

import com.hbm.entity.logic.EntityExplosionChunkloading;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK3.ATEntry;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.entity.projectile.EntityZirnoxDebris;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.database.FolkvangrJammers;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(value = EntityNukeExplosionMK3.class, remap = false)
public abstract class MixinEntityNukeExplosionMK3 extends EntityExplosionChunkloading {
	@Shadow
	public int extType;
	@Shadow
	public boolean did;
	@Shadow
	public boolean waste;
	@Shadow
	public int age;

	protected MixinEntityNukeExplosionMK3(World world) {
		super(world);
	}

	@Inject(method = {"onUpdate", "func_70071_h_"}, at = @At("HEAD"), cancellable = true, require = 1)
	@SuppressWarnings("unchecked")
	private void leafia$onOnUpdate(CallbackInfo ci) {
		if (!this.worldObj.isRemote) {
			if (!this.did && !this.waste && this.extType == 0) {
				super.onUpdate();
				EntityNukeFolkvangr folkvangr = new EntityNukeFolkvangr(
						this.worldObj,
						Vec3.createVectorHelper(this.posX, this.posY, this.posZ),
						null
				);
				this.worldObj.spawnEntityInWorld(folkvangr);
				this.setDead();
				ci.cancel();
				return;
			}
			if (this.extType == 1) {
				double radius = this.age;
				List<Entity> entities = this.worldObj.getEntitiesWithinAABB(
						Entity.class,
						AxisAlignedBB.getBoundingBox(
								this.posX - radius, this.posY - radius, this.posZ - radius,
								this.posX + radius, this.posY + radius, this.posZ + radius
						)
				);
				for (Entity entity : entities) {
					double dist = Vec3.createVectorHelper(this.posX - entity.posX, this.posY - entity.posY, this.posZ - entity.posZ).lengthVector();
					if (dist > radius) continue;
					if (entity instanceof EntityRBMKDebris) {
						if (((EntityRBMKDebris) entity).getType() == EntityRBMKDebris.DebrisType.FUEL) {
							entity.setDead();
						}
					} else if (entity instanceof EntityZirnoxDebris) {
						if (((EntityZirnoxDebris) entity).getType() == EntityZirnoxDebris.DebrisType.ELEMENT) {
							entity.setDead();
						}
					}
				}
			}
		}
	}

	@Inject(
			method = "statFacFleija",
			at = @At(value = "INVOKE", target = "Lcom/hbm/entity/logic/EntityNukeExplosionMK3;setDead()V", remap = false),
			require = 0
	)
	private static void leafia$onStatFacFleijaDev(World world, double x, double y, double z, int r, CallbackInfoReturnable<EntityNukeExplosionMK3> cir) {
		leafia$recordJammer(world, x, y, z);
	}

	@Inject(
			method = "statFacFleija",
			at = @At(value = "INVOKE", target = "Lcom/hbm/entity/logic/EntityNukeExplosionMK3;func_70106_y()V", remap = false),
			require = 0
	)
	private static void leafia$onStatFacFleijaSrg(World world, double x, double y, double z, int r, CallbackInfoReturnable<EntityNukeExplosionMK3> cir) {
		leafia$recordJammer(world, x, y, z);
	}

	@Unique
	private static void leafia$recordJammer(World world, double x, double y, double z) {
		if (world == null) return;
		long now = world.getTotalWorldTime();
		int dim = world.provider.dimensionId;
		for (Map.Entry<ATEntry, Long> entry : EntityNukeExplosionMK3.at.entrySet()) {
			if (entry.getValue() != null && entry.getValue().longValue() < now) continue;
			ATEntry atEntry = entry.getKey();
			if (atEntry != null && atEntry.dim == dim) {
				double dist = Vec3.createVectorHelper(x - atEntry.x, y - atEntry.y, z - atEntry.z).lengthVector();
				if (dist < 300.0D) {
					FolkvangrJammers.lastJam = new BlockPos(atEntry.x, atEntry.y, atEntry.z);
					break;
				}
			}
		}
	}
}
