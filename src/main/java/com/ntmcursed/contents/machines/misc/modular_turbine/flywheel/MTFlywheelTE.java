package com.ntmcursed.contents.machines.misc.modular_turbine.flywheel;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.init.LeafiaDamageSource;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public class MTFlywheelTE extends ModularTurbineComponentTE {
	public interface ClientLocalPlayerChecker {
		boolean isLocalPlayer(Entity entity);
	}

	public static volatile ClientLocalPlayerChecker clientLocalPlayerChecker = null;

	@Override
	public boolean canUpdate() {
		return true;
	}

	public void grindEntity(Entity entity, double damage) {
		if (core == null || worldObj == null) {
			return;
		}
		if (entity instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) entity;
			if (player.capabilities.isCreativeMode) {
				return;
			}
		}
		Block blockType = getBlockType();
		if (blockType instanceof ModularTurbineBlockBase) {
			ModularTurbineBlockBase base = (ModularTurbineBlockBase) blockType;
			ForgeDirection facing = ModularTurbineBlockBase.getAssemblyFacingFromMeta(getBlockMetadata());
			if (facing == ForgeDirection.UNKNOWN) {
				return;
			}
			int sy = yCoord + base.shaftHeight();
			Vec3 s = Vec3.createVectorHelper(xCoord + 0.5D, sy + 0.5D, zCoord + 0.5D);
			FiaMatrix mat = new FiaMatrix(s, s.addVector(facing.offsetX, facing.offsetY, facing.offsetZ));
			FiaMatrix offset = mat.toObjectSpace(new FiaMatrix(Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ)));
			double mul = -1.0D;
			if (facing == ForgeDirection.SOUTH || facing == ForgeDirection.WEST) {
				mul *= -1.0D;
			}
			mat = mat.rotateZ(core.getVisualDeltaAngle() * mul);
			FiaMatrix newPos = mat.travel(offset);

			int bpx = MathHelper.floor_double(newPos.getX());
			int bpy = MathHelper.floor_double(newPos.getY());
			int bpz = MathHelper.floor_double(newPos.getZ());
			int hpy = MathHelper.floor_double(newPos.getY() + entity.getEyeHeight());
			boolean grind = false;
			Block bpBlock = worldObj.getBlock(bpx, bpy, bpz);
			if (!(bpBlock instanceof ModularTurbineBlockBase)) {
				if (bpBlock.getMaterial().isSolid()) {
					grind = true;
				}
			} else if (entity instanceof EntityLivingBase) {
				Block hpBlock = worldObj.getBlock(bpx, hpy, bpz);
				if (hpBlock.isNormalCube()) {
					grind = true;
				}
			}

			if (!grind) {
				entity.setPosition(newPos.getX(), newPos.getY(), newPos.getZ());
			}

			if (core.rps > 8.0D) {
				grind = true;
			}
			if (!grind) {
				return;
			}

			if (!worldObj.isRemote && damage > 0.0D) {
				if (entity instanceof EntityLivingBase) {
					EntityLivingBase living = (EntityLivingBase) entity;
					living.attackEntityFrom(LeafiaDamageSource.flywheel, (float) damage);
					if (!living.isEntityAlive()) {
						NBTTagCompound vdat = new NBTTagCompound();
						vdat.setString("type", "giblets");
						vdat.setInteger("ent", living.getEntityId());
						vdat.setInteger("cDiv", 5);
						PacketThreading.createAllAroundThreadedPacket(
							new AuxParticlePacketNT(vdat, living.posX, living.posY + living.height * 0.5D, living.posZ),
							new NetworkRegistry.TargetPoint(living.dimension, living.posX, living.posY + living.height * 0.5D, living.posZ, 150)
						);
						worldObj.playSoundEffect(living.posX, living.posY, living.posZ, "mob.zombie.woodbreak", 2.0F, 0.95F + worldObj.rand.nextFloat() * 0.2F);
						living.setDead();
					}
				} else if (entity instanceof EntityItem && damage >= 5.0D) {
					EntityItem item = (EntityItem) entity;
					ItemStack stack = item.getEntityItem();
					if (stack == null) {
						return;
					}
					RecipesCommon.ComparableStack comp = (new RecipesCommon.ComparableStack(stack)).makeSingular();
					ItemStack sta = ShredderRecipes.shredderRecipes.get(comp);
					if (sta == null) {
						comp.meta = 32767;
						sta = ShredderRecipes.shredderRecipes.get(comp);
					}
					if (sta != null && sta.getItem() != ModItems.dust) {
						int count = sta.stackSize * stack.stackSize;
						int max = sta.getMaxStackSize();
						int iteration = (int) Math.ceil(count / (double) max);
						for (int i = 0; i < iteration; i++) {
							ItemStack stk = new ItemStack(sta.getItem(), 1, sta.getItemDamage());
							stk.stackSize = (i == iteration - 1) ? Math.floorMod(count - 1, max) + 1 : max;
							worldObj.spawnEntityInWorld(new EntityItem(worldObj, item.posX, item.posY, item.posZ, stk));
						}
						item.setDead();
					}
				}
			}
		}
	}

	public void local$grindEntity(Entity entity, double damage) {
		ClientLocalPlayerChecker checker = clientLocalPlayerChecker;
		if (checker != null && checker.isLocalPlayer(entity)) {
			grindEntity(entity, damage);
		}
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) {
			return;
		}
		Block blockType = getBlockType();
		if (blockType instanceof ModularTurbineBlockBase) {
			ModularTurbineBlockBase base = (ModularTurbineBlockBase) blockType;
			int hurtDiameter = base.size() / 2 * 2 + 1;
			if (core != null && core.rps >= 0.005D) {
				double damage = Math.max(0.0D, Math.pow(core.weight, 0.5D) / 2.0D * core.rps);
				ForgeDirection facing = ModularTurbineBlockBase.getAssemblyFacingFromMeta(getBlockMetadata());
				if (facing == ForgeDirection.UNKNOWN) {
					return;
				}
				ForgeDirection side = ModularTurbineBlockBase.rotateY(facing);
				int dx = Math.abs(side.offsetX);
				int dz = Math.abs(side.offsetZ);
				int dfx = Math.abs(facing.offsetX);
				int dfz = Math.abs(facing.offsetZ);
				int sx = xCoord;
				int sy = yCoord + base.shaftHeight();
				int sz = zCoord;
				double hurtRadius = hurtDiameter / 2.0D + 1.0D;
				AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
					sx + 0.5D - hurtRadius * dx - dfx / 2.0D,
					sy + 0.5D - hurtRadius,
					sz + 0.5D - hurtRadius * dz - dfz / 2.0D,
					sx + 0.5D + hurtRadius * dx + dfx / 2.0D,
					sy + 0.5D + hurtRadius,
					sz + 0.5D + hurtRadius * dz + dfz / 2.0D
				);
				List entities = worldObj.getEntitiesWithinAABBExcludingEntity(null, aabb);
				Vec3 s = Vec3.createVectorHelper(sx + 0.5D, sy + 0.5D, sz + 0.5D);
				for (Object obj : entities) {
					Entity entity = (Entity) obj;
					Vec3 p = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
					if (facing.offsetX != 0) {
						p = Vec3.createVectorHelper(s.xCoord, p.yCoord, p.zCoord);
					} else if (facing.offsetZ != 0) {
						p = Vec3.createVectorHelper(p.xCoord, p.yCoord, s.zCoord);
					}
					double threshold = hurtRadius - 1.0D + 0.25D + entity.width / 2.0D;
					if (s.distanceTo(p) < threshold || s.distanceTo(p.addVector(0.0D, entity.height, 0.0D)) < threshold) {
						if (worldObj.isRemote) {
							local$grindEntity(entity, damage);
						} else {
							grindEntity(entity, damage);
						}
					}
				}
			}
		}
	}
}
