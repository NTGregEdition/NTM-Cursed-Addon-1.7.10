package com.ntmcursed.contents.bomb.missile.customnuke;

import com.ntmcursed.contents.bomb.missile.AddonMissileItemRender;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 item renderer for the Custom Nuke Missile.
 */
@SideOnly(Side.CLIENT)
public class CustomNukeMissileItemRender implements IItemRenderer {
	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		switch (type) {
			case ENTITY:
			case EQUIPPED:
			case EQUIPPED_FIRST_PERSON:
			case INVENTORY:
				return true;
			default:
				return false;
		}
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		return helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		GL11.glPushMatrix();

		double guiScale = 4.0D / 1.4F;
		double guiOffset = 10.75D;

		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glEnable(GL11.GL_ALPHA_TEST);

		switch (type) {
			case EQUIPPED: {
				double s = 0.15D;
				GL11.glTranslated(0.5D, -0.25D, 0.0D);
				GL11.glScaled(s, s, s);
				GL11.glScaled(guiScale, guiScale, guiScale);
				break;
			}
			case EQUIPPED_FIRST_PERSON: {
				double heldScale = 0.1D;
				GL11.glTranslated(0.5D, 0.25D, 0.0D);
				GL11.glScaled(heldScale, heldScale, heldScale);
				GL11.glScaled(guiScale, guiScale, guiScale);
				break;
			}
			case ENTITY: {
				double s2 = 0.15D;
				GL11.glScaled(s2, s2, s2);
				break;
			}
			case INVENTORY: {
				RenderHelper.enableGUIStandardItemLighting();
				GL11.glScaled(guiScale, guiScale, guiScale);
				GL11.glRotated(135.0D, 0.0D, 0.0D, 1.0D);
				GL11.glRotatef((float) (System.currentTimeMillis() / 15L % 360L), 0.0F, 1.0F, 0.0F);
				GL11.glTranslated(0.0D, -16.0D + guiOffset, 0.0D);
				break;
			}
			default:
				break;
		}

		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().renderEngine.bindTexture(AddonMissileItemRender.neonc_tex);
		AddonMissileItemRender.getModel().renderAll();
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}
}
