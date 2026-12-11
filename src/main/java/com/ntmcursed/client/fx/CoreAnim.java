// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import com.ntmcursed.dfc.DfcCoreState;

import net.minecraft.util.MathHelper;

/** Client-side animation of one core: the Eye of Harmony light angle and the instability ring of the final phase. Ticked once per client tick. */
public final class CoreAnim {

	private static final int CORE_EYE_OF_HARMONY = 2;

	public float angle;
	public final float lightRotateSpeed = 15.0F / 20.0F;
	public float ringSpin = 360.0F / 20.0F;
	public float ringAngle;
	public float ringAlpha;

	void tick(DfcCoreState s) {

		if(s.temperature > 100.0D && s.coreType == CORE_EYE_OF_HARMONY) {
			angle += lightRotateSpeed;
			if(angle > 360.0F) angle -= 360.0F;
		}

		ringSpin = 360.0F / 20.0F;
		boolean finalPhase = s.collapsing > 0.0D && DfcCoreState.COUNTDOWN_SECONDS - s.collapsing * DfcCoreState.COUNTDOWN_SECONDS <= DfcCoreState.FINAL_PHASE_SECONDS;

		if(s.collapsing > 0.95D) {
			double percent = (s.collapsing - 0.95D) / 0.05D;
			ringSpin += 10800.0F / 20.0F * (float) percent;
		}

		ringAlpha = MathHelper.clamp_float(ringAlpha + (finalPhase ? 0.025F : -0.025F), 0.0F, 1.0F);
		ringAngle = (ringAngle + ringSpin) % 360.0F;
	}
}
