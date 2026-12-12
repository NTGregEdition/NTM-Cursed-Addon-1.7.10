package com.ntmcursed.contents.control.fuel.nuclearfuel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/**
 * 1.7.10 {@link IItemRenderer} port of Leafia's procedural nuclear fuel rod renderer.
 * Extrudes the underlying fuel item texture into a rod core + purity badge, overlays
 * the glass casing (or special rod sprite), and renders an additive heat glow on overheat.
 */
@SideOnly(Side.CLIENT)
public class LeafiaRodRender implements IItemRenderer {

	private enum Face {
		NORMAL,
		BEHIND,
		LEFT,
		TOP,
		RIGHT,
		BOTTOM
	}

	private static class Brush {
		static final double PIX = 0.0625;
		final Tessellator tess;
		final IIcon texture;
		int pL, pD, pR, pU;
		int bL, bD, bR, bU;
		boolean drawingRod = true;

		Brush(Tessellator tess, IIcon texture) {
			this.tess = tess;
			this.texture = texture;
		}

		void set(int x, int y, int w, int h) {
			if (!drawingRod) {
				y--;
			}
			pL = x;
			pU = y;
			pR = x + w;
			pD = y + h;
			if (drawingRod) {
				if (pU > 10) pU--; else pU++;
				if (pD > 10) pD--; else pD++;
			}
		}

		void setBrush(int x, int y, int w, int h) {
			bL = x;
			bU = y;
			bR = x + w;
			bD = y + h;
		}

		void updateBrush() {
			bL = pL;
			bU = pU;
			bR = pR;
			bD = pD;
			if (!drawingRod) {
				bU++;
				bD++;
			}
		}

		void addVertex(int vx, int vy, float tx, float ty, float z) {
			tess.addVertexWithUV(vx * PIX, (16 - vy) * PIX, (z / 2.0F - 0.5F) * PIX, tx, ty);
		}

		void paint(Face face) {
			float texL, texR, texD, texU;
			switch (face) {
				case NORMAL:
					texL = texture.getInterpolatedU(bL);
					texR = texture.getInterpolatedU(bR);
					texU = texture.getInterpolatedV(bU);
					texD = texture.getInterpolatedV(bD);
					tess.setNormal(0.0F, 0.0F, 1.0F);
					addVertex(pL, pD, texL, texD, 1);
					addVertex(pR, pD, texR, texD, 1);
					addVertex(pR, pU, texR, texU, 1);
					addVertex(pL, pU, texL, texU, 1);
					break;
				case BEHIND:
					texL = texture.getInterpolatedU(bL);
					texR = texture.getInterpolatedU(bR);
					texU = texture.getInterpolatedV(bU);
					texD = texture.getInterpolatedV(bD);
					tess.setNormal(0.0F, 0.0F, -1.0F);
					addVertex(pR, pD, texR, texD, -1);
					addVertex(pL, pD, texL, texD, -1);
					addVertex(pL, pU, texL, texU, -1);
					addVertex(pR, pU, texR, texU, -1);
					break;
				case TOP:
					texL = texture.getInterpolatedU(bL);
					texR = texture.getInterpolatedU(bR);
					texU = texture.getInterpolatedV(bU);
					texD = texture.getInterpolatedV(bU + 1);
					tess.setNormal(0.0F, 1.0F, 0.0F);
					addVertex(pL, pU, texL, texD, 1);
					addVertex(pR, pU, texR, texD, 1);
					addVertex(pR, pU, texR, texU, -1);
					addVertex(pL, pU, texL, texU, -1);
					break;
				case BOTTOM:
					texL = texture.getInterpolatedU(bL);
					texR = texture.getInterpolatedU(bR);
					texU = texture.getInterpolatedV(bD - 1);
					texD = texture.getInterpolatedV(bD);
					tess.setNormal(0.0F, -1.0F, 0.0F);
					addVertex(pL, pD, texL, texD, -1);
					addVertex(pR, pD, texR, texD, -1);
					addVertex(pR, pD, texR, texU, 1);
					addVertex(pL, pD, texL, texU, 1);
					break;
				case LEFT:
					texL = texture.getInterpolatedU(bL);
					texR = texture.getInterpolatedU(bL + 1);
					texU = texture.getInterpolatedV(bU);
					texD = texture.getInterpolatedV(bD);
					tess.setNormal(-1.0F, 0.0F, 0.0F);
					addVertex(pL, pD, texL, texD, -1);
					addVertex(pL, pD, texR, texD, 1);
					addVertex(pL, pU, texR, texU, 1);
					addVertex(pL, pU, texL, texU, -1);
					break;
				case RIGHT:
					texL = texture.getInterpolatedU(bR - 1);
					texR = texture.getInterpolatedU(bR);
					texU = texture.getInterpolatedV(bU);
					texD = texture.getInterpolatedV(bD);
					tess.setNormal(1.0F, 0.0F, 0.0F);
					addVertex(pR, pD, texL, texD, 1);
					addVertex(pR, pD, texR, texD, -1);
					addVertex(pR, pU, texR, texU, -1);
					addVertex(pR, pU, texL, texU, 1);
					break;
			}
		}
	}

	private static final Random SHAKE = new Random();

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return type == ItemRenderType.INVENTORY
				|| type == ItemRenderType.EQUIPPED
				|| type == ItemRenderType.EQUIPPED_FIRST_PERSON
				|| type == ItemRenderType.ENTITY;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		if (type == ItemRenderType.ENTITY) {
			return helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING;
		}
		return false;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		if (stack == null || !(stack.getItem() instanceof LeafiaRodItem)) {
			return;
		}
		LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
		Minecraft mc = Minecraft.getMinecraft();
		Tessellator tess = Tessellator.instance;

		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);

		if (type == ItemRenderType.INVENTORY) {
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glEnable(GL11.GL_ALPHA_TEST);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glTranslated(0.0, 16.0, 0.0);
			GL11.glScaled(16.0, -16.0, 16.0);
		} else if (type == ItemRenderType.ENTITY) {
			if (RenderItem.renderInFrame) {
				GL11.glScaled(1.25, 1.25, 1.25);
				GL11.glTranslated(0.0, 0.05, 0.0);
				GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
			}
			GL11.glTranslated(-0.5, -0.25, 0.03125);
		}

		if ("dgomega".equals(rod.functionId)) {
			GL11.glTranslated(SHAKE.nextGaussian() * 0.025, SHAKE.nextGaussian() * 0.025, 0.0);
		}

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		// 1. Procedural fuel core + purity badge
		if (!rod.specialRod && rod.baseItem != null) {
			Item baseItem = rod.baseItem;
			ItemStack subStack = new ItemStack(baseItem, 1, rod.baseMeta);
			IIcon subIcon = subStack.getIconIndex();
			if (subIcon != null) {
				mc.getTextureManager().bindTexture(
						subStack.getItemSpriteNumber() == 0 ? TextureMap.locationBlocksTexture : TextureMap.locationItemsTexture);
				tess.startDrawingQuads();
				Brush brush = new Brush(tess, subIcon);
				drawProceduralRodCore(brush, rod.baseItemType);
				brush.drawingRod = false;
				drawPurityBadge(brush, rod.purity);
				tess.draw();
			}
		}

		// 2. Rod shell / special textured rod sprite
		mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
		IIcon shellIcon = stack.getIconIndex();
		if (shellIcon != null) {
			if (type == ItemRenderType.INVENTORY) {
				drawFlatIcon(tess, shellIcon, 0.0005F);
			} else {
				ItemRenderer.renderItemIn2D(tess,
						shellIcon.getMinU(), shellIcon.getMinV(),
						shellIcon.getMaxU(), shellIcon.getMaxV(),
						shellIcon.getIconWidth(), shellIcon.getIconHeight(),
						0.0625F);
			}
		}

		// 3. Overheat additive glow overlay
		NBTTagCompound tag = stack.getTagCompound();
		if (tag != null && rod.meltingPoint != 0) {
			double heat = tag.getDouble("heat");
			double opacity = (heat - rod.meltingPoint / 2.0) / (rod.meltingPoint / 2.0);
			if (opacity > 0) {
				IIcon overlayIcon = rod.functionId.contains("balefire")
						? LeafiaRodItem.iconOverlayDraconic
						: LeafiaRodItem.iconOverlay;
				if (overlayIcon != null) {
					GL11.glEnable(GL11.GL_BLEND);
					GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
					GL11.glBlendFunc(GL11.GL_DST_COLOR, GL11.GL_ONE);
					GL11.glDisable(GL11.GL_LIGHTING);
					float col = (float) Math.min(opacity, 1.0);
					GL11.glColor4f(col, col, col, col);

					drawFlatIcon(tess, overlayIcon, 0.002F);
					if (type != ItemRenderType.INVENTORY) {
						drawFlatIconBack(tess, overlayIcon, -0.0625F - 0.002F);
					}

					GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
					GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
				}
			}
		}

		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}

	private static void drawFlatIcon(Tessellator tess, IIcon icon, float z) {
		float minU = icon.getMinU();
		float maxU = icon.getMaxU();
		float minV = icon.getMinV();
		float maxV = icon.getMaxV();
		tess.startDrawingQuads();
		tess.setNormal(0.0F, 0.0F, 1.0F);
		tess.addVertexWithUV(0.0, 0.0, z, minU, maxV);
		tess.addVertexWithUV(1.0, 0.0, z, maxU, maxV);
		tess.addVertexWithUV(1.0, 1.0, z, maxU, minV);
		tess.addVertexWithUV(0.0, 1.0, z, minU, minV);
		tess.draw();
	}

	private static void drawFlatIconBack(Tessellator tess, IIcon icon, float z) {
		float minU = icon.getMinU();
		float maxU = icon.getMaxU();
		float minV = icon.getMinV();
		float maxV = icon.getMaxV();
		tess.startDrawingQuads();
		tess.setNormal(0.0F, 0.0F, -1.0F);
		tess.addVertexWithUV(0.0, 1.0, z, minU, minV);
		tess.addVertexWithUV(1.0, 1.0, z, maxU, minV);
		tess.addVertexWithUV(1.0, 0.0, z, maxU, maxV);
		tess.addVertexWithUV(0.0, 0.0, z, minU, maxV);
		tess.draw();
	}

	private static void drawProceduralRodCore(Brush brush, LeafiaRodItem.ItemType type) {
		// Outlines
		// (1) Top
		switch (type) {
			case BILLET:
				brush.setBrush(7, 3, 2, 1);
				break;
			case BONEMEAL:
				brush.setBrush(9, 7, 1, 1);
				break;
			case DEPLETED:
				brush.setBrush(7, 1, 2, 1);
				break;
			default:
				break;
		}
		brush.set(7, 0, 2, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.TOP);
		brush.paint(Face.LEFT);
		brush.paint(Face.RIGHT);

		// (1) Top Left
		switch (type) {
			case BILLET:
				brush.setBrush(4, 4, 1, 1);
				break;
			case DEPLETED:
				brush.setBrush(5, 2, 1, 1);
				break;
			default:
				break;
		}
		brush.set(6, 1, 1, 3);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.TOP);
		brush.pD -= 1;
		brush.paint(Face.LEFT);

		// (1) Top Right
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(11, 4, 1, 1);
		}
		brush.set(9, 1, 1, 3);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.TOP);
		brush.pD -= 1;
		brush.paint(Face.RIGHT);

		// (1) Mid Left
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(2, 7, 1, 1);
		}
		brush.set(6, 7, 1, 5);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.pD -= 1;
		brush.paint(Face.LEFT);

		// (1) Mid Right
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(13, 7, 1, 1);
		}
		brush.set(9, 8, 1, 4);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.pD -= 1;
		brush.paint(Face.RIGHT);

		// (2) Mid Left Shadow
		switch (type) {
			case BILLET:
				brush.setBrush(3, 10, 1, 1);
				break;
			case BONEMEAL:
				brush.setBrush(10, 7, 1, 1);
				break;
			case DEPLETED:
				brush.setBrush(5, 13, 1, 1);
				break;
			default:
				break;
		}
		brush.set(6, 6, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.LEFT);

		// (2) Mid Right Shadow
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(12, 10, 1, 1);
		}
		brush.set(9, 6, 1, 2);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.RIGHT);

		// (2) Bottom Shadow
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(7, 12, 2, 1);
		}
		brush.set(7, 15, 2, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.BOTTOM);
		brush.paint(Face.LEFT);
		brush.paint(Face.RIGHT);

		// (2) Bottom Left Shadow
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(4, 11, 1, 1);
		}
		brush.set(6, 14, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.BOTTOM);
		brush.paint(Face.LEFT);

		// (2) Bottom Right Shadow
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(11, 11, 1, 1);
		}
		brush.set(9, 14, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.BOTTOM);
		brush.paint(Face.RIGHT);

		// Inner cladding
		// (3) Top Upper Highlight
		switch (type) {
			case BILLET:
				brush.setBrush(3, 8, 1, 1);
				break;
			case BONEMEAL:
				brush.setBrush(7, 6, 1, 1);
				break;
			case DEPLETED:
				brush.setBrush(7, 3, 1, 1);
				break;
			default:
				break;
		}
		brush.set(7, 1, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (3) Top Lower Highlight
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(4, 9, 1, 1);
		}
		brush.set(7, 3, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (3) Mid Upper Highlight
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(6, 10, 1, 1);
		}
		brush.set(7, 7, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (3) Mid Lower Highlight
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(7, 10, 1, 1);
		}
		brush.set(7, 11, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (4) Top J-shaped Surface
		switch (type) {
			case BILLET:
				brush.setBrush(4, 7, 1, 1);
				break;
			case BONEMEAL:
				brush.setBrush(7, 7, 1, 1);
				break;
			case DEPLETED:
				brush.setBrush(6, 3, 1, 1);
				break;
			default:
				break;
		}
		brush.set(8, 1, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.set(7, 2, 2, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (4) Mid L Surface
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(4, 8, 1, 1);
		}
		brush.set(7, 6, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (4) Mid R Surface
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(8, 6, 1, 1);
		}
		brush.set(8, 7, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (4) Mid LLL Surface
		brush.set(7, 8, 1, 3);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (4) Bottom Left Surface
		brush.set(7, 14, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (4) Mid R Surface (lower)
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(9, 6, 1, 1);
		}
		brush.set(8, 11, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (5) Top Dark
		switch (type) {
			case BILLET:
				brush.setBrush(5, 10, 1, 1);
				break;
			case BONEMEAL:
				brush.setBrush(8, 7, 1, 1);
				break;
			case DEPLETED:
				brush.setBrush(5, 3, 1, 1);
				break;
			default:
				break;
		}
		brush.set(8, 3, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (5) Mid Upper Dark
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(6, 11, 1, 1);
		}
		brush.set(8, 6, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (5) Mid Middle Dark
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(11, 5, 1, 1);
		}
		brush.set(8, 8, 1, 3);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);

		// (5) Bottom Right Dark
		if (type == LeafiaRodItem.ItemType.BILLET) {
			brush.setBrush(6, 7, 1, 1);
		}
		brush.set(8, 14, 1, 1);
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
	}

	private static void drawPurityBadge(Brush brush, LeafiaRodItem.Purity purity) {
		switch (purity) {
			case RAW:
				break;
			case ISOTOPE:
				brush.set(1, 12, 3, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.TOP); brush.paint(Face.RIGHT); brush.paint(Face.LEFT);
				brush.pR -= 2; brush.updateBrush();
				brush.paint(Face.BOTTOM);
				brush.pR += 2; brush.pL += 2; brush.updateBrush();
				brush.paint(Face.BOTTOM);

				brush.set(1, 15, 3, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.BOTTOM); brush.paint(Face.RIGHT); brush.paint(Face.LEFT);
				brush.pR -= 2; brush.updateBrush();
				brush.paint(Face.TOP);
				brush.pR += 2; brush.pL += 2; brush.updateBrush();
				brush.paint(Face.TOP);

				brush.set(2, 13, 1, 2); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.LEFT); brush.paint(Face.RIGHT);
				break;
			case FUEL:
				brush.set(1, 12, 3, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.TOP); brush.paint(Face.RIGHT);
				brush.pL += 1; brush.updateBrush();
				brush.paint(Face.BOTTOM);

				brush.set(1, 12, 1, 4); brush.updateBrush();
				brush.paint(Face.LEFT); brush.paint(Face.BOTTOM);
				brush.pU += 1; brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.pD -= 2; brush.updateBrush();
				brush.paint(Face.RIGHT);
				brush.pU += 2; brush.pD += 2; brush.updateBrush();
				brush.paint(Face.RIGHT);

				brush.set(2, 14, 1, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.RIGHT); brush.paint(Face.TOP); brush.paint(Face.BOTTOM);
				break;
			case SOURCE:
				brush.set(1, 12, 3, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.TOP); brush.paint(Face.RIGHT);
				brush.pL += 2; brush.updateBrush();
				brush.paint(Face.BOTTOM);
				brush.set(1, 12, 1, 2); brush.updateBrush();
				brush.paint(Face.LEFT); brush.paint(Face.BOTTOM);
				brush.set(1, 13, 2, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND); brush.paint(Face.RIGHT);

				brush.set(1, 15, 3, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.BOTTOM); brush.paint(Face.RIGHT);
				brush.pR -= 2; brush.updateBrush();
				brush.paint(Face.TOP);
				brush.set(3, 14, 1, 2); brush.updateBrush();
				brush.paint(Face.RIGHT); brush.paint(Face.TOP);
				brush.set(2, 14, 2, 1); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND); brush.paint(Face.LEFT);
				break;
			case BREEDER:
				brush.set(1, 12, 2, 2); brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.paint(Face.TOP); brush.paint(Face.RIGHT);
				brush.pL += 1; brush.updateBrush();
				brush.paint(Face.BOTTOM);

				brush.set(1, 12, 1, 4); brush.updateBrush();
				brush.paint(Face.LEFT);
				brush.pU += 2; brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.pD -= 1; brush.updateBrush();
				brush.paint(Face.RIGHT);

				brush.set(1, 15, 3, 1); brush.updateBrush();
				brush.paint(Face.BOTTOM);
				brush.pL += 1; brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND);
				brush.pR -= 1; brush.updateBrush();
				brush.paint(Face.TOP);

				brush.set(3, 14, 1, 2); brush.updateBrush();
				brush.paint(Face.TOP); brush.paint(Face.RIGHT);
				brush.pD -= 1; brush.updateBrush();
				brush.paint(Face.NORMAL); brush.paint(Face.BEHIND); brush.paint(Face.LEFT);
				break;
			case UNSTABLE:
				paintAllFaces(brush, 2, 13, 2, 2);
				paintAllFaces(brush, 1, 12, 1, 1);
				paintAllFaces(brush, 4, 12, 1, 1);
				paintAllFaces(brush, 1, 15, 1, 1);
				paintAllFaces(brush, 4, 15, 1, 1);
				break;
		}
	}

	private static void paintAllFaces(Brush brush, int x, int y, int w, int h) {
		brush.set(x, y, w, h);
		brush.updateBrush();
		brush.paint(Face.NORMAL);
		brush.paint(Face.BEHIND);
		brush.paint(Face.TOP);
		brush.paint(Face.RIGHT);
		brush.paint(Face.BOTTOM);
		brush.paint(Face.LEFT);
	}
}
