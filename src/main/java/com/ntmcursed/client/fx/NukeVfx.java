// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import com.hbm.entity.effect.EntityNukeTorex;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Camera shake, blur, bloom and knockback of every NTM nuclear explosion, started the moment the shockwave reaches the player.
 * Amplitudes, ranges and durations are the four overlapping shakes of Leafia's torex renderer.
 */
final class NukeVfx {

	private static final Set<EntityNukeTorex> REACHED = Collections.newSetFromMap(new WeakHashMap<EntityNukeTorex, Boolean>());

	private NukeVfx() { }

	static void clear() {
		REACHED.clear();
	}

	/** Once per client tick: finds torex clouds whose shockwave just arrived. */
	static void tick(Minecraft mc) {

		@SuppressWarnings("unchecked")
		List<Entity> entities = mc.theWorld.loadedEntityList;

		for(int i = 0; i < entities.size(); i++) {

			Entity entity = entities.get(i);
			if(!(entity instanceof EntityNukeTorex)) continue;

			EntityNukeTorex torex = (EntityNukeTorex) entity;
			if(!torex.didPlaySound || !REACHED.add(torex)) continue;

			shockwave(mc.thePlayer, torex);
		}
	}

	private static void shockwave(EntityPlayer player, EntityNukeTorex torex) {

		double amplitude = torex.getScale() * 100.0D;
		double x = Math.floor(torex.posX) + 0.5D;
		double y = Math.floor(torex.posY) + 0.5D;
		double z = Math.floor(torex.posZ) + 0.5D;

		if(amplitude > 48.0D) {
			shake("simple", 8.0D * amplitude / 100.0D, amplitude * 12.0D, 24.0F, 0.5F, 4.0F, x, y, z);
			shake("smooth", 15.0D * amplitude / 100.0D, amplitude * 5.0D, 12.0F, 1.8F, 8.0F, x, y, z);
			shake("smooth", 30.0D * amplitude / 100.0D, amplitude * 4.0D, 2.0F, 1.5F, 3.5F, x, y, z);
			shake("smooth", 60.0D * amplitude / 100.0D, amplitude * 4.0D, 0.5F, 0.5F, 2.0F, x, y, z);
		}

		double dx = player.posX - torex.posX;
		double dy = player.posY + player.getEyeHeight() - torex.posY;
		double dz = player.posZ - torex.posZ;
		double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if(dist < 1.0E-4D) return;

		float force = (float) Math.pow(Math.pow(Math.max(amplitude - dist * 0.5D, 0.0D) / amplitude, 2) * amplitude, 0.9D) / 4.0F;
		player.motionX += dx / dist * force;
		player.motionY += dy / dist * force;
		player.motionZ += dz / dist * force;
	}

	/** Starts one shake through the same argument syntax the shake packet uses, so it goes through the same camera shake code. */
	private static void shake(String type, double duration, double range, float intensity, float curve, float speed, double x, double y, double z) {
		Shakecam.add(x, y, z, new String[] {
				"type=" + type,
				"duration=" + (float) duration,
				"range=" + (float) range,
				"intensity=" + intensity,
				"curve=" + curve,
				"speed=" + speed
		});
	}
}
