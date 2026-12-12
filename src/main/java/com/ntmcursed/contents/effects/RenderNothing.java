package com.ntmcursed.contents.effects;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
public class RenderNothing extends Render {
	public RenderNothing() {
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
	}

	@Override
	public void doRenderShadowAndFire(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
	}

	@Override
	@Nullable
	protected ResourceLocation getEntityTexture(Entity entity) {
		return null;
	}
}
