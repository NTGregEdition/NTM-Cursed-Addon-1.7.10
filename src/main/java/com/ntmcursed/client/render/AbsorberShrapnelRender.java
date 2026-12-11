// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.render;

import org.lwjgl.opengl.GL11;

import com.hbm.main.ResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.debris.AbsorberShrapnelEntity;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Tumbling absorber shrapnel, drawn with the original addon's shrapnel models on the absorber's texture. */
public class AbsorberShrapnelRender extends Render {

	// The coloured-vertex core model does not parse here; the original addon ships a plain variant of it
	private static final HFRWavefrontObject CORE = model("core_novertcolor");
	private static final HFRWavefrontObject BEAM = model("framebeam");
	private static final HFRWavefrontObject CABLE = model("framecable");
	private static final HFRWavefrontObject CORNER = model("framecorner");
	private static final HFRWavefrontObject FRONT = model("framefront");

	private static HFRWavefrontObject model(String name) {
		return new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/dfc_receiver_shrapnels/" + name + ".obj"));
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {

		AbsorberShrapnelEntity debris = (AbsorberShrapnelEntity) entity;

		GL11.glPushMatrix();
		GL11.glTranslated(x, y + 0.125D, z);
		// The entity id gives each piece its own orientation
		GL11.glRotatef(debris.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(debris.lastRot + (debris.rot - debris.lastRot) * partialTicks, 1.0F, 1.0F, 1.0F);

		bindTexture(ResourceManager.dfc_receiver_tex);

		switch(debris.getType()) {
		case CABLE:
			CABLE.renderAll();
			break;
		case CORE:
			GL11.glShadeModel(GL11.GL_SMOOTH);
			CORE.renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
			break;
		case CORNER:
			CORNER.renderAll();
			break;
		case FRONT:
			FRONT.renderAll();
			break;
		case BEAM:
			BEAM.renderAll();
			break;
		}

		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return ResourceManager.dfc_receiver_tex;
	}
}
