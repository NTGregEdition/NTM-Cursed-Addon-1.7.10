package com.ntmcursed.contents.bomb.missile.customnuke.entity;

import com.ntmcursed.contents.bomb.missile.AddonMissileItemRender;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 entity renderer for {@link CustomNukeMissileEntity}.
 */
@SideOnly(Side.CLIENT)
public class CustomNukeMissileEntityRender extends Render {
	@Override
	public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslatef((float) x, (float) y, (float) z);
		float yaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F;
		float pitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
		GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(pitch, 0.0F, 0.0F, 1.0F);
		GL11.glRotatef(yaw, 0.0F, -1.0F, 0.0F);

		switch (entity.getDataWatcher().getWatchableObjectByte(3)) {
			case 2: GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F); break;
			case 4: GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F); break;
			case 3: GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F); break;
			case 5: GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F); break;
			default: break;
		}

		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(AddonMissileItemRender.neonc_tex);
		AddonMissileItemRender.getModel().renderAll();
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return AddonMissileItemRender.neonc_tex;
	}
}
