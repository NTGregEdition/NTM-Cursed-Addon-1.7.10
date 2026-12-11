package com.ntmcursed.passive;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.llib.math.MathLeafia;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

/**
 * World-space debug highlight & lock-on overlay renderer (1.7.10 client-only).
 */
@SideOnly(Side.CLIENT)
public class TopRender {
	public interface LockonStateProvider {
		Entity getTarget();
		int getTimer();
	}

	/**
	 * Hook populated when ILockonWeapon is ported in later waves.
	 */
	public static LockonStateProvider lockonStateProvider = null;

	public static void main(RenderWorldLastEvent evt) {
		EntityLivingBase entity = Minecraft.getMinecraft().renderViewEntity;
		if (entity == null) {
			return;
		}
		float partialTicks = evt.partialTicks;
		double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double) partialTicks;
		double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double) partialTicks;
		double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double) partialTicks;
		Vec3 viewPos = Vec3.createVectorHelper(x, y, z);
		Highlight.render(viewPos);
		renderLockon(viewPos, entity);
	}

	private static Vec3 vecAdd(Vec3 a, Vec3 b) {
		return Vec3.createVectorHelper(a.xCoord + b.xCoord, a.yCoord + b.yCoord, a.zCoord + b.zCoord);
	}

	private static Vec3 vecAdd(Vec3 a, double dx, double dy, double dz) {
		return Vec3.createVectorHelper(a.xCoord + dx, a.yCoord + dy, a.zCoord + dz);
	}

	private static Vec3 vecSub(Vec3 a, Vec3 b) {
		return Vec3.createVectorHelper(a.xCoord - b.xCoord, a.yCoord - b.yCoord, a.zCoord - b.zCoord);
	}

	private static Vec3 vecScale(Vec3 a, double s) {
		return Vec3.createVectorHelper(a.xCoord * s, a.yCoord * s, a.zCoord * s);
	}

	private static void setBrushColorHex(LeafiaBrush brush, int code) {
		brush.tessellator.setColorRGBA((code >>> 16) & 0xFF, (code >>> 8) & 0xFF, code & 0xFF, 0xFF - (code >>> 24));
	}

	private static void addVertex(LeafiaBrush brush, Vec3 v) {
		brush.addVertex(v.xCoord, v.yCoord, v.zCoord);
	}

	public static Vec3 lerp(Vec3 a, Vec3 b, double factor) {
		return vecAdd(a, vecScale(vecSub(b, a), factor));
	}

	public static void renderLockon(Vec3 pos, Entity entity) {
		if (lockonStateProvider == null) {
			return;
		}
		Entity target = lockonStateProvider.getTarget();
		if (target != null) {
			int timer = lockonStateProvider.getTimer();
			float f1 = ActiveRenderInfo.rotationX;
			float f2 = ActiveRenderInfo.rotationZ;
			float f3 = ActiveRenderInfo.rotationYZ;
			float f4 = ActiveRenderInfo.rotationXY;
			float f5 = ActiveRenderInfo.rotationXZ;
			float scale = 0.4f;
			float gap = 0.3f;
			int col = 0xFFFFFF;
			if (timer / 2 >= 8) {
				col = 0xFFAA00;
				gap = 0.15f;
			}
			if (timer / 2 >= 16) {
				col = 0xFF0000;
				gap = 0;
			}
			Vec3 tgtPos = Vec3.createVectorHelper(target.posX, target.posY + target.getEyeHeight(), target.posZ);
			double sc2 = pos.distanceTo(tgtPos) / 10.0;
			scale *= (float) sc2;
			gap *= (float) sc2;

			Vec3 rd = Vec3.createVectorHelper(-f1 * (scale + gap) - f3 * (scale + gap), -f5 * (scale + gap), -f2 * (scale + gap) - f4 * (scale + gap));
			Vec3 ru = Vec3.createVectorHelper(-f1 * (scale + gap) + f3 * (scale + gap), f5 * (scale + gap), -f2 * (scale + gap) + f4 * (scale + gap));
			Vec3 lu = Vec3.createVectorHelper(f1 * (scale + gap) + f3 * (scale + gap), f5 * (scale + gap), f2 * (scale + gap) + f4 * (scale + gap));
			Vec3 ld = Vec3.createVectorHelper(f1 * (scale + gap) - f3 * (scale + gap), -f5 * (scale + gap), f2 * (scale + gap) - f4 * (scale + gap));

			double fac = 0.5 - (gap / (gap + scale)) / 2.0;
			Vec3 rd_ld = lerp(rd, ld, fac);
			Vec3 rd_ru = lerp(rd, ru, fac);

			Vec3 ru_lu = lerp(ru, lu, fac);
			Vec3 ru_rd = lerp(ru, rd, fac);

			Vec3 lu_ru = lerp(lu, ru, fac);
			Vec3 lu_ld = lerp(lu, ld, fac);

			Vec3 ld_rd = lerp(ld, rd, fac);
			Vec3 ld_lu = lerp(ld, lu, fac);

			Vec3 newPos = vecSub(tgtPos, pos);
			LeafiaGls._push();
			{
				LeafiaGls.resetEffects();
				LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
				LeafiaGls.disableTexture2D();
				LeafiaBrush brush = LeafiaGls.Tools.getBrush();
				brush.startDrawing(GL11.GL_LINES);
				setBrushColorHex(brush, col);
				brush.addVertex(newPos.xCoord + rd.xCoord, newPos.yCoord + rd.yCoord, newPos.zCoord + rd.zCoord);
				brush.addVertex(newPos.xCoord + rd_ld.xCoord, newPos.yCoord + rd_ld.yCoord, newPos.zCoord + rd_ld.zCoord);
				brush.addVertex(newPos.xCoord + rd.xCoord, newPos.yCoord + rd.yCoord, newPos.zCoord + rd.zCoord);
				brush.addVertex(newPos.xCoord + rd_ru.xCoord, newPos.yCoord + rd_ru.yCoord, newPos.zCoord + rd_ru.zCoord);

				brush.addVertex(newPos.xCoord + ru.xCoord, newPos.yCoord + ru.yCoord, newPos.zCoord + ru.zCoord);
				brush.addVertex(newPos.xCoord + ru_lu.xCoord, newPos.yCoord + ru_lu.yCoord, newPos.zCoord + ru_lu.zCoord);
				brush.addVertex(newPos.xCoord + ru.xCoord, newPos.yCoord + ru.yCoord, newPos.zCoord + ru.zCoord);
				brush.addVertex(newPos.xCoord + ru_rd.xCoord, newPos.yCoord + ru_rd.yCoord, newPos.zCoord + ru_rd.zCoord);

				brush.addVertex(newPos.xCoord + lu.xCoord, newPos.yCoord + lu.yCoord, newPos.zCoord + lu.zCoord);
				brush.addVertex(newPos.xCoord + lu_ru.xCoord, newPos.yCoord + lu_ru.yCoord, newPos.zCoord + lu_ru.zCoord);
				brush.addVertex(newPos.xCoord + lu.xCoord, newPos.yCoord + lu.yCoord, newPos.zCoord + lu.zCoord);
				brush.addVertex(newPos.xCoord + lu_ld.xCoord, newPos.yCoord + lu_ld.yCoord, newPos.zCoord + lu_ld.zCoord);

				brush.addVertex(newPos.xCoord + ld.xCoord, newPos.yCoord + ld.yCoord, newPos.zCoord + ld.zCoord);
				brush.addVertex(newPos.xCoord + ld_rd.xCoord, newPos.yCoord + ld_rd.yCoord, newPos.zCoord + ld_rd.zCoord);
				brush.addVertex(newPos.xCoord + ld.xCoord, newPos.yCoord + ld.yCoord, newPos.zCoord + ld.zCoord);
				brush.addVertex(newPos.xCoord + ld_lu.xCoord, newPos.yCoord + ld_lu.yCoord, newPos.zCoord + ld_lu.zCoord);
				brush.draw();
				setBrushColorHex(brush, 0xFFFFFF);
				LeafiaGls.enableTexture2D();
			}
			LeafiaGls._pop();
			LeafiaGls.enableTexture2D();
		}
	}

	@SideOnly(Side.CLIENT)
	public static class Highlight {
		public static final LeafiaSet<Highlight> instances = new LeafiaSet<>();
		static int t0 = 0;

		static void cleanup() {
			int t1 = MathLeafia.getTime32s();
			int dT = MathLeafia.getTimeDifference32s(t0, t1);
			t0 = t1;
			for (Highlight instance : instances) {
				if (instance.lifetime >= 0) {
					instance.lifetime -= dT / 1000f;
					if (instance.lifetime <= 0) {
						instances.remove(instance);
					}
				}
			}
		}

		static void render(final Vec3 pos) {
			cleanup();
			if (instances.isEmpty()) {
				return;
			}
			LeafiaGls.inStack(new Runnable() {
				@Override
				public void run() {
					LeafiaGls.resetEffects();
					LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
					LeafiaGls.disableTexture2D();
					LeafiaBrush brush = LeafiaGls.Tools.getBrush();
					final FontRenderer font = LeafiaGls.Tools.getFontRenderer();
					LeafiaGls.setGradient(true);
					brush.startDrawing(GL11.GL_LINES);
					for (Highlight highlight : instances) {
						highlight.draw(pos, Vec3.createVectorHelper(0, 0, -1), Vec3.createVectorHelper(0, 1, 0));
						highlight.draw(pos, Vec3.createVectorHelper(1, 0, 0), Vec3.createVectorHelper(0, 1, 0));
						highlight.draw(pos, Vec3.createVectorHelper(0, -1, 0), Vec3.createVectorHelper(0, 0, -1));
						if (highlight.ray.lengthVector() <= highlight.size.lengthVector()) {
							setBrushColorHex(brush, highlight.colorTop);
							Vec3 start = vecSub(highlight.center, pos);
							addVertex(brush, start);
							addVertex(brush, vecAdd(start, highlight.ray));
						}
					}
					brush.draw();
					LeafiaGls.setGradient(false);
					Tessellator.instance.setColorRGBA(255, 255, 255, 255);
					LeafiaGls.enableTexture2D();
					try {
						for (final Highlight highlight : instances) {
							if (highlight.label.length > 0) {
								LeafiaGls.inLocalSpace(new Runnable() {
									@Override
									public void run() {
										Vec3 labelPos = vecSub(vecAdd(highlight.center, vecScale(highlight.ray, 0.41421)), pos);
										LeafiaGls.translate(labelPos);
										LeafiaGls.Util3D.rotateToCamera();
										LeafiaGls.scale(-1, -1, 1);
										LeafiaGls.scale(1 / 16d / 2 * highlight.textSize);
										int lineHeight = 9;
										for (int i = 0; i < highlight.label.length; i++) {
											LeafiaGls.pushMatrix();
											double offset = (i - (highlight.label.length - 1) / 2d) * lineHeight;
											String line = highlight.label[i].toString();
											LeafiaGls.translate(-font.getStringWidth(line) / 2d, -7 / 2d + offset, 0);
											font.drawString(line, 0, 0, highlight.colorTop & 0xFFFFFF);
											LeafiaGls.popMatrix();
										}
									}
								});
							}
						}
					} catch (NullPointerException ex) {
						LeafiaDebug.debugLog(Minecraft.getMinecraft().theWorld, ex.getMessage());
					}
					Tessellator.instance.setColorRGBA(255, 255, 255, 255);
				}
			});
			LeafiaGls.enableTexture2D();
		}

		public Vec3 center;
		public Vec3 size = Vec3.createVectorHelper(1, 1, 1);
		public Vec3 ray = Vec3.createVectorHelper(0, 0, 0);
		public float lifetime = -1;
		public int color = 0x00FFFFFF;
		public int colorTop = 0x00FFFFFF;
		public Object[] label = new Object[0];
		public double textSize = 1;

		public Highlight() {
			center = Vec3.createVectorHelper(0, 0, 0);
		}

		public Highlight(BlockPos pos) {
			center = Vec3.createVectorHelper(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
		}

		public Highlight(Vec3 vec) {
			center = vec;
		}

		public Highlight setBlock(BlockPos pos) {
			center = Vec3.createVectorHelper(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
			size = Vec3.createVectorHelper(1, 1, 1);
			return this;
		}

		public Highlight setArea(Vec3 pointA, Vec3 pointB) {
			Vec3 min = Vec3.createVectorHelper(Math.min(pointA.xCoord, pointB.xCoord), Math.min(pointA.yCoord, pointB.yCoord), Math.min(pointA.zCoord, pointB.zCoord));
			Vec3 max = Vec3.createVectorHelper(Math.max(pointA.xCoord, pointB.xCoord), Math.max(pointA.yCoord, pointB.yCoord), Math.max(pointA.zCoord, pointB.zCoord));
			size = vecSub(max, min);
			center = vecAdd(min, vecScale(size, 0.5));
			return this;
		}

		public Highlight setArea(BlockPos posA, BlockPos posB) {
			setArea(
				Vec3.createVectorHelper(posA.getX(), posA.getY(), posA.getZ()),
				Vec3.createVectorHelper(posB.getX(), posB.getY(), posB.getZ())
			);
			size = vecAdd(size, 1, 1, 1);
			center = vecAdd(center, 0.5, 0.5, 0.5);
			return this;
		}

		public Highlight setLabel(Object... newLabel) {
			label = newLabel;
			return this;
		}

		public Highlight setColor(int color) {
			this.color = color;
			this.colorTop = color;
			return this;
		}

		public Highlight setLifetime(float lifetime) {
			this.lifetime = lifetime;
			return this;
		}

		public Highlight show() {
			instances.add(this);
			return this;
		}

		public Highlight hide() {
			instances.remove(this);
			return this;
		}

		public Highlight setVisibility(boolean visibility) {
			if (visibility) show();
			else hide();
			return this;
		}

		public boolean getVisibility() {
			return instances.contains(this);
		}

		void draw(Vec3 viewPos, Vec3 lookVector, Vec3 upVector) { // Front as *negative Z*
			Vec3 rightVector = lookVector.crossProduct(upVector);
			LeafiaBrush brush = LeafiaBrush.instance;
			for (int bits = 0b00; bits <= 0b11; bits++) {
				int dx = (bits >> 1) * 2 - 1;
				int dy = (bits & 1) * 2 - 1;
				for (int dz = -1; dz <= 1; dz += 2) {
					Vec3 vector = vecAdd(vecAdd(vecScale(rightVector, dx), vecScale(upVector, dy)), vecScale(lookVector, dz));
					setBrushColorHex(brush, (vector.yCoord > 0) ? colorTop : color);
					addVertex(brush, vecSub(vecAdd(center, vector.xCoord * size.xCoord / 2.0, vector.yCoord * size.yCoord / 2.0, vector.zCoord * size.zCoord / 2.0), viewPos));
				}
				if (ray.lengthVector() > size.lengthVector()) {
					for (int dz = -1; dz <= 1; dz += 2) {
						Vec3 vector = vecAdd(vecAdd(vecScale(rightVector, dx), vecScale(upVector, dy)), vecScale(lookVector, dz));
						setBrushColorHex(brush, colorTop);
						addVertex(brush, vecSub(vecAdd(center, vector.xCoord * size.xCoord / 2.0, vector.yCoord * size.yCoord / 2.0, vector.zCoord * size.zCoord / 2.0), viewPos));
						addVertex(brush, vecAdd(vecSub(center, viewPos), ray));
					}
				}
			}
		}
	}
}
