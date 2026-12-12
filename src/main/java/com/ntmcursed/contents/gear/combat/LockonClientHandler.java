package com.ntmcursed.contents.gear.combat;

import com.hbm.util.EntityDamageUtil;
import com.ntmcursed.contents.gear.ILockonWeapon;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.net.CursedSoundNames;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Client-only lock-on target acquisition and beep handler.
 */
@SideOnly(Side.CLIENT)
public final class LockonClientHandler {
	public static Entity target = null;
	public static boolean locked = false;
	public static int timer = 0;

	private LockonClientHandler() {
	}

	@SuppressWarnings("unchecked")
	public static void handleLockon(EntityPlayer player, World world) {
		if (player == null || world == null) {
			target = null;
			timer = 0;
			locked = false;
			return;
		}
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof ILockonWeapon) {
			ILockonWeapon weapon = (ILockonWeapon) stack.getItem();
			if (weapon.freezeTick(stack)) {
				return;
			}
			if (weapon.canLockon(stack)) {
				Vec3 plrVec = EntityDamageUtil.getPosition(player);
				Vec3 look = player.getLook(1.0F);
				Vec3 lookTarget = Vec3.createVectorHelper(
						plrVec.xCoord + look.xCoord,
						plrVec.yCoord + look.yCoord,
						plrVec.zCoord + look.zCoord
				);
				FiaMatrix face = new FiaMatrix(plrVec, lookTarget);

				Entity closest = null;
				Entity pivot = (target != null) ? target : player;
				Vec3 pivotVec = (pivot == player)
						? EntityDamageUtil.getPosition(player)
						: Vec3.createVectorHelper(pivot.posX, pivot.posY + pivot.getEyeHeight(), pivot.posZ);
				FiaMatrix pivotRelative = face.toObjectSpace(new FiaMatrix(pivotVec));
				double closestDist = Double.MAX_VALUE;
				boolean currentValid = false;
				double maxInclination = weapon.maxInclination(stack);

				List<Object> entities = world.loadedEntityList;
				for (int i = 0; i < entities.size(); i++) {
					Object obj = entities.get(i);
					if (!(obj instanceof Entity)) {
						continue;
					}
					Entity entity = (Entity) obj;
					if (entity == player || entity.isDead) {
						continue;
					}
					Vec3 tgtVec = Vec3.createVectorHelper(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
					FiaMatrix relative = face.toObjectSpace(new FiaMatrix(tgtVec));
					if (relative.getZ() < 0.0D) {
						double depth = -relative.getZ();
						double x = relative.getX() / depth;
						double y = relative.getY() / depth;
						if (Math.abs(x) <= maxInclination && Math.abs(y) <= maxInclination) {
							MovingObjectPosition res = world.rayTraceBlocks(
									Vec3.createVectorHelper(plrVec.xCoord, plrVec.yCoord, plrVec.zCoord),
									Vec3.createVectorHelper(tgtVec.xCoord, tgtVec.yCoord, tgtVec.zCoord)
							);
							if (res != null && res.typeOfHit != MovingObjectType.MISS) {
								continue;
							}
							if (entity == target) {
								currentValid = true;
							}
							double dist = tgtVec.distanceTo(face.translate(pivotRelative.getX(), pivotRelative.getY(), -depth).position);
							if (dist < closestDist) {
								closestDist = dist;
								closest = entity;
							}
						}
					}
				}

				if (!currentValid) {
					target = closest;
					timer = 0;
					locked = false;
				}

				if (target != null) {
					if (timer % 2 == 0) {
						int t = timer / 2;
						if (t < 8) {
							if (t % 2 == 0) {
								beep(player, world, CursedSoundNames.LOCKON0);
							}
						} else if (t < 16) {
							beep(player, world, CursedSoundNames.LOCKON1);
						} else if (t == 16) {
							locked = true;
							beep(player, world, CursedSoundNames.LOCKON2);
						}
					}
					timer++;
				}
				return;
			}
		}
		target = null;
		timer = 0;
		locked = false;
	}

	public static void beep(EntityPlayer player, World world, String soundName) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == player && world != null) {
			world.playSound(player.posX, player.posY, player.posZ, soundName, 0.5F, 1.0F, false);
		}
	}
}
