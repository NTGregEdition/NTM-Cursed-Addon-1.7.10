// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import java.util.Random;

import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.tile.TilePulser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.world.World;

/** Particles of a pulser whose detonation is charging: flares around it and, near the end, glints in front of it. */
public final class PulserFx {

	/** The glints start six seconds before the detonation fires. */
	private static final int GLINT_START_TICKS = 20 * (30 - 6);

	private PulserFx() { }

	public static void tick(TilePulser pulser) {

		DfcAim aim = pulser.dfcAim();
		if(!pulser.isOn || aim.core == null) return;

		DfcCoreState state = ((IDfcCore) aim.core).dfcState();
		if(!state.detonation) return;

		World world = pulser.getWorldObj();
		Random rand = world.rand;
		EffectRenderer fx = Minecraft.getMinecraft().effectRenderer;
		double x = pulser.xCoord + 0.5D;
		double y = pulser.yCoord + 0.5D;
		double z = pulser.zCoord + 0.5D;

		int flares = 2 + rand.nextInt(5);
		for(int i = 0; i < flares; i++) {
			fx.addEffect(new ParticlePulserOvercharge(world, x + (rand.nextDouble() - 0.5D) * 1.1D, y + (rand.nextDouble() - 0.5D) * 1.1D, z + (rand.nextDouble() - 0.5D) * 1.1D));
		}

		if(state.detonationTimer < GLINT_START_TICKS) return;

		int glints = 1 + rand.nextInt(3);
		for(int i = 0; i < glints; i++) {
			fx.addEffect(new ParticlePulserCharge(world, x + aim.dirX, y + aim.dirY, z + aim.dirZ));
		}
	}
}
