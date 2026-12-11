package com.ntmcursed.contents.building.catwalk.railing;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.S_Face;
import com.hbm.render.loader.S_GroupObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.model.obj.TextureCoordinate;
import net.minecraftforge.client.model.obj.Vertex;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@SideOnly(Side.CLIENT)
public class CatwalkRailingRender implements ISimpleBlockRenderingHandler {

	private static final Map<String, HFRWavefrontObject> MODEL_CACHE = new HashMap<String, HFRWavefrontObject>();

	private static HFRWavefrontObject getModel(CatwalkRailingBase base) {
		HFRWavefrontObject model = MODEL_CACHE.get(base.modelPath);
		if (model == null) {
			model = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/decoration/catwalks/railings/" + base.modelPath + ".obj"));
			MODEL_CACHE.put(base.modelPath, model);
		}
		return model;
	}

	private static boolean hasMask(int mask, int bit) {
		return (mask & bit) != 0;
	}

	private static Set<String> collectParts(int mask) {
		Set<String> parts = new HashSet<String>();
		if (hasMask(mask, CatwalkRailingBase.MASK_POS_X)) {
			parts.add("post_pX");
			if (hasMask(mask, CatwalkRailingBase.MASK_POS_X_PZ)) parts.add("straight_pXpZ");
			else if (hasMask(mask, CatwalkRailingBase.MASK_POS_Z)) parts.add("curve_pXpZ");
			else parts.add("end_pXpZ");

			if (hasMask(mask, CatwalkRailingBase.MASK_POS_X_NZ)) parts.add("straight_pXnZ");
			else if (hasMask(mask, CatwalkRailingBase.MASK_NEG_Z)) parts.add("curve_pXnZ");
			else parts.add("end_pXnZ");
		}
		if (hasMask(mask, CatwalkRailingBase.MASK_NEG_X)) {
			parts.add("post_nX");
			if (hasMask(mask, CatwalkRailingBase.MASK_NEG_X_PZ)) parts.add("straight_nXpZ");
			else if (hasMask(mask, CatwalkRailingBase.MASK_POS_Z)) parts.add("curve_nXpZ");
			else parts.add("end_nXpZ");

			if (hasMask(mask, CatwalkRailingBase.MASK_NEG_X_NZ)) parts.add("straight_nXnZ");
			else if (hasMask(mask, CatwalkRailingBase.MASK_NEG_Z)) parts.add("curve_nXnZ");
			else parts.add("end_nXnZ");
		}
		if (hasMask(mask, CatwalkRailingBase.MASK_POS_Z)) {
			parts.add("post_pZ");
			if (hasMask(mask, CatwalkRailingBase.MASK_POS_Z_PX)) parts.add("straight_pZpX");
			else if (hasMask(mask, CatwalkRailingBase.MASK_POS_X)) parts.add("curve_pXpZ");
			else parts.add("end_pZpX");

			if (hasMask(mask, CatwalkRailingBase.MASK_POS_Z_NX)) parts.add("straight_pZnX");
			else if (hasMask(mask, CatwalkRailingBase.MASK_NEG_X)) parts.add("curve_nXpZ");
			else parts.add("end_pZnX");
		}
		if (hasMask(mask, CatwalkRailingBase.MASK_NEG_Z)) {
			parts.add("post_nZ");
			if (hasMask(mask, CatwalkRailingBase.MASK_NEG_Z_PX)) parts.add("straight_nZpX");
			else if (hasMask(mask, CatwalkRailingBase.MASK_POS_X)) parts.add("curve_pXnZ");
			else parts.add("end_nZpX");

			if (hasMask(mask, CatwalkRailingBase.MASK_NEG_Z_NX)) parts.add("straight_nZnX");
			else if (hasMask(mask, CatwalkRailingBase.MASK_NEG_X)) parts.add("curve_nXnZ");
			else parts.add("end_nZnX");
		}
		return parts;
	}

	@Override
	public int getRenderId() {
		return CatwalkRailingBase.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return false;
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) { }

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		if (!(block instanceof CatwalkRailingBase)) return false;
		CatwalkRailingBase railing = (CatwalkRailingBase) block;
		IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : railing.getIcon(0, 0);
		if (icon == null) return false;

		int meta = world.getBlockMetadata(x, y, z) & 0xF;
		int mask = meta | CatwalkRailingBase.getDiagonalMask(world, x, y, z);
		Set<String> parts = collectParts(mask);
		if (parts.isEmpty()) return false;

		HFRWavefrontObject model = getModel(railing);
		Tessellator tess = Tessellator.instance;
		int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
		tess.setBrightness(brightness);

		double ox = x + 0.5D;
		double oy = y;
		double oz = z + 0.5D;

		for (S_GroupObject group : model.groupObjects) {
			if (!parts.contains(group.name)) continue;
			for (S_Face face : group.faces) {
				if (face.vertices == null || face.vertices.length < 3) continue;
				Vertex n = face.faceNormal != null ? face.faceNormal : face.calculateFaceNormal();
				float shade = directionalShade(n);
				tess.setColorOpaque_F(shade, shade, shade);

				int len = Math.min(face.vertices.length, 4);
				for (int i = 0; i < 4; i++) {
					int vi = i < len ? i : len - 1;
					Vertex v = face.vertices[vi];
					TextureCoordinate tc = (face.textureCoordinates != null && vi < face.textureCoordinates.length)
							? face.textureCoordinates[vi] : null;
					double u = tc != null ? icon.getInterpolatedU(MathHelper.clamp_double(tc.u, 0.0D, 1.0D) * 16.0D) : icon.getMinU();
					double vv = tc != null ? icon.getInterpolatedV(MathHelper.clamp_double(tc.v, 0.0D, 1.0D) * 16.0D) : icon.getMinV();
					tess.addVertexWithUV(ox + v.x, oy + v.y, oz + v.z, u, vv);
				}
			}
		}
		return true;
	}

	private static float directionalShade(Vertex n) {
		if (n == null) return 1.0F;
		float ax = Math.abs(n.x);
		float ay = Math.abs(n.y);
		float az = Math.abs(n.z);
		if (ay >= ax && ay >= az) {
			return n.y < 0.0F ? 0.5F : 1.0F;
		}
		if (az >= ax) {
			return 0.8F;
		}
		return 0.6F;
	}

	public static class RailingItemRender extends ItemRenderBase {
		private final CatwalkRailingBase railing;
		private final ResourceLocation texture;

		public RailingItemRender(CatwalkRailingBase railing) {
			this.railing = railing;
			this.texture = new ResourceLocation(CursedAddon.MODID, "textures/blocks/decoration/catwalks/railings/" + railing.spritePath + ".png");
		}

		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -1.0D, 0.0D);
			GL11.glScaled(7.0D, 7.0D, 7.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(1.5D, 1.5D, 1.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glRotated(180.0D, 0.0D, 1.0D, 0.0D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
			HFRWavefrontObject model = getModel(railing);
			model.renderOnly(
					"curve_nXnZ", "curve_nXpZ", "curve_pXnZ", "curve_pXpZ",
					"post_nX", "post_nZ", "post_pX", "post_pZ"
			);
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}
}
