package com.ntmcursed.contents.nonmachines.storage.items;

import com.hbm.util.Tuple.Pair;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrate;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class CrateLabelRender extends TileEntitySpecialRenderer {

	protected static final float SURFACE_OFFSET = 0.5015F;
	private static final RenderItem ITEM_RENDERER = new RenderItem();

	static {
		ITEM_RENDERER.zLevel = 0.0F;
	}

	private static boolean hasAnyLabel(IMixinTileEntityCrate mixin) {
		if (!mixin.leafia$upperLabel().isEmpty()) return true;
		if (!mixin.leafia$middleLabel().isEmpty()) return true;
		if (!mixin.leafia$lowerLabel().isEmpty()) return true;
		if (mixin.leafia$icon().getKey() != null) return true;
		String[] vert = mixin.leafia$verticalLabels();
		for (String s : vert) {
			if (s != null && !s.isEmpty()) return true;
		}
		return false;
	}

	private void renderTxt(double x, double y, double z, float rx, float ry, float rz, float yoffset, int alignment, float scale, String text, boolean vertical) {
		if (text == null || text.isEmpty()) return;
		GL11.glPushMatrix();
		if (vertical) yoffset = -yoffset;
		GL11.glTranslated(x + 0.5F, y + 0.5F, z + 0.5F);
		GL11.glRotatef(rx, 1F, 0F, 0F);
		GL11.glRotatef(ry, 0F, 1F, 0F);
		GL11.glRotatef(rz, 0F, 0F, 1F);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		float prevLx = OpenGlHelper.lastBrightnessX;
		float prevLy = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		GL11.glTranslated(SURFACE_OFFSET, yoffset, 0F);

		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		int width = font.getStringWidth(text);
		int height = font.FONT_HEIGHT - 1;
		float pix = 1F / 7F / 16F;
		float f3 = pix * scale;
		if (!vertical) {
			GL11.glScalef(f3, -f3, f3);
		} else {
			GL11.glScalef(-f3, f3, -f3);
		}
		GL11.glNormal3f(0.0F, 0.0F, -1.0F);
		GL11.glRotatef(90F, 0F, 1F, 0F);
		font.drawString(text, -width / 2, -height / 2 * alignment, 0xFFFFFF);

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLx, prevLy);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDepthMask(true);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
	}

	private void renderIconFace(double x, double y, double z, float rot, ItemStack stack) {
		Minecraft mc = Minecraft.getMinecraft();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5F, y + 0.5F, z + 0.5F);
		GL11.glRotatef(rot, 0F, 1F, 0F);
		GL11.glTranslated(SURFACE_OFFSET + 0.001F, 0F, 0F);
		GL11.glRotatef(90F, 0F, 1F, 0F);
		float s = 0.5F / 16.0F;
		GL11.glScalef(s, -s, 0.001F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		float prevLx = OpenGlHelper.lastBrightnessX;
		float prevLy = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		ITEM_RENDERER.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, -8, -8);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLx, prevLy);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (!(te instanceof IMixinTileEntityCrate)) return;
		IMixinTileEntityCrate mixin = (IMixinTileEntityCrate) te;
		if (!hasAnyLabel(mixin)) return;

		String labelUpper = mixin.leafia$upperLabel();
		String labelMiddle = mixin.leafia$middleLabel();
		Pair<Item, Integer> iconPair = mixin.leafia$icon();
		Item labelIcon = iconPair.getKey();
		int labelMeta = iconPair.getValue() != null ? iconPair.getValue() : 0;
		String labelLower = mixin.leafia$lowerLabel();
		String[] labelVertical = mixin.leafia$verticalLabels();

		float middleScale = 3F;
		if (labelMiddle.length() == 3) middleScale = 4F;
		else if (labelMiddle.length() < 3) middleScale = 5F;

		float offs = 0.5F - (1F / 16F * 0.75F) / 2F;
		ItemStack iconStack = labelIcon != null ? new ItemStack(labelIcon, 1, Math.max(labelMeta, 0)) : null;

		int orientation = 0;
		for (int rot = 0; rot < 358; rot += 90) {
			renderTxt(x, y, z, 0F, rot, 0F, offs * 0.8F, 0, 1.25F, labelUpper, false);
			if (iconStack == null) {
				renderTxt(x, y, z, 0F, rot, 0F, 0F, 1, middleScale, labelMiddle, false);
			} else {
				renderIconFace(x, y, z, rot, iconStack);
			}
			renderTxt(x, y, z, 0F, rot, 0F, -offs * 0.8F, 2, 1.25F, labelLower, false);

			String vert = orientation < labelVertical.length ? labelVertical[orientation] : "";
			renderTxt(x, y, z, 0F, rot, 90F, -offs * 0.8F, 2, 1.25F, vert, true);
			renderTxt(x, y, z, 0F, rot, -90F, -offs * 0.8F, 2, 1.25F, vert, true);
			orientation++;
		}
	}
}
