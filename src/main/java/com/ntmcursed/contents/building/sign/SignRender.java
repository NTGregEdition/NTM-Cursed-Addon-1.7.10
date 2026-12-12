package com.ntmcursed.contents.building.sign;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class SignRender extends TileEntitySpecialRenderer {

	public static class SignItemRender implements IItemRenderer {
		@Override
		public boolean handleRenderType(ItemStack item, ItemRenderType type) {
			return type == ItemRenderType.ENTITY || type == ItemRenderType.EQUIPPED
					|| type == ItemRenderType.EQUIPPED_FIRST_PERSON || type == ItemRenderType.INVENTORY;
		}

		@Override
		public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
			return type == ItemRenderType.ENTITY
					&& (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
		}

		@Override
		public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			String letter = SignBlock.letterForMeta(stack.getItemDamage());
			boolean prevUnicode = font.getUnicodeFlag();
			font.setUnicodeFlag(false);
			int width = font.getStringWidth(letter);

			GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
			GL11.glPushMatrix();
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glDisable(GL11.GL_CULL_FACE);

			if (type == ItemRenderType.INVENTORY) {
				GL11.glTranslated(8.0D, 8.0D, 1.0D);
				GL11.glScaled(1.6D, 1.6D, 1.0D);
				GL11.glTranslated(-width / 2.0D, -4.0D, 0.0D);
			} else {
				if (type != ItemRenderType.ENTITY) {
					GL11.glTranslated(0.5D, 0.5D, 0.5D);
				} else {
					GL11.glTranslated(0.0D, 0.25D, 0.0D);
				}
				double s = 1.0D / 14.0D;
				GL11.glScaled(-s, -s, s);
				GL11.glTranslated(-width / 2.0D, -4.0D, 0.0D);
			}

			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			GL11.glTranslated(-0.25D, 0.0D, 0.0D);
			font.drawString(letter, 0, 0, 0xFFFFFF);
			GL11.glTranslated(0.5D, 0.0D, 0.0D);
			font.drawString(letter, 0, 0, 0xFFFFFF);

			GL11.glPopMatrix();
			GL11.glPopAttrib();
			font.setUnicodeFlag(prevUnicode);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (!(te instanceof SignTE)) return;
		SignTE sign = (SignTE) te;
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;

		float angle;
		switch (te.getBlockMetadata()) {
			case 3: angle = 180.0F; break; // SOUTH
			case 4: angle = 90.0F; break;  // WEST
			case 5: angle = -90.0F; break; // EAST
			case 2:                        // NORTH
			default: angle = 0.0F; break;
		}

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glRotatef(angle, 0.0F, 1.0F, 0.0F);
		GL11.glTranslated(0.0D, 0.5D, 0.495D);
		GL11.glScaled(1.0D / 7.0D, 1.0D / 7.0D, 1.0D / 7.0D);
		GL11.glScaled(-1.0D, -1.0D, 1.0D);

		String s = sign.letter;
		boolean prevUnicode = font.getUnicodeFlag();
		font.setUnicodeFlag(false);
		int width = font.getStringWidth(s);
		int rgb = sign.getColorRGB();

		GL11.glTranslated(-width / 2.0F - 0.25F, 0.0D, 0.0D);
		font.drawString(s, 0, 0, rgb);
		GL11.glTranslated(0.5D, 0.0D, 0.0D);
		font.drawString(s, 0, 0, rgb);

		font.setUnicodeFlag(prevUnicode);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}
}
