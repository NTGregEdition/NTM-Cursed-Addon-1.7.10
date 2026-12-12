package com.ntmcursed.contents.machines.reactors.lftr.components.control;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.S_Face;
import com.hbm.render.loader.S_GroupObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.model.obj.TextureCoordinate;
import net.minecraftforge.client.model.obj.Vertex;
import org.lwjgl.opengl.GL11;

/** ISBRH rendering {@code msr_control_extension.obj} along X, Y, or Z axis with top/side icons. */
@SideOnly(Side.CLIENT)
public class MSRControlExtensionRender implements ISimpleBlockRenderingHandler {
	private static HFRWavefrontObject model;

	private static HFRWavefrontObject getModel() {
		if (model == null) {
			model = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/lftr/msr_control_extension.obj"));
		}
		return model;
	}

	private static void renderTransformedObj(
			IIcon topIcon,
			IIcon sideIcon,
			Tessellator tess,
			int axis,
			double offsetX,
			double offsetY,
			double offsetZ,
			boolean shade
	) {
		HFRWavefrontObject obj = getModel();
		for (S_GroupObject group : obj.groupObjects) {
			IIcon icon = "Top".equals(group.name) ? topIcon : sideIcon;
			if (icon == null) {
				continue;
			}
			for (S_Face face : group.faces) {
				if (face.vertices == null || face.vertices.length == 0) {
					continue;
				}
				Vertex n = face.faceNormal != null ? face.faceNormal : face.calculateFaceNormal();
				float nx = n.x;
				float ny = n.y;
				float nz = n.z;
				if (axis == 4) {
					// Y -> +X (90 deg around Z: (x, y, z) -> (y, -x, z))
					float rx = ny;
					float ry = -nx;
					nx = rx;
					ny = ry;
				} else if (axis == 8) {
					// Y -> +Z (90 deg around X: (x, y, z) -> (x, -z, y))
					float ry = -nz;
					float rz = ny;
					ny = ry;
					nz = rz;
				}
				tess.setNormal(nx, ny, nz);
				if (shade) {
					float light = (ny + 0.7F) * 0.9F - Math.abs(nx) * 0.1F + Math.abs(nz) * 0.1F;
					if (light < 0.45F) {
						light = 0.45F;
					} else if (light > 1.0F) {
						light = 1.0F;
					}
					tess.setColorOpaque_F(light, light, light);
				}
				for (int i = 0; i < face.vertices.length; i++) {
					Vertex v = face.vertices[i];
					double cx = v.x - 0.5D;
					double cy = v.y - 0.5D;
					double cz = v.z - 0.5D;
					if (axis == 4) {
						double rx = cy;
						double ry = -cx;
						cx = rx;
						cy = ry;
					} else if (axis == 8) {
						double ry = -cz;
						double rz = cy;
						cy = ry;
						cz = rz;
					}
					double vx = cx + 0.5D + offsetX;
					double vy = cy + 0.5D + offsetY;
					double vz = cz + 0.5D + offsetZ;
					TextureCoordinate tc = (face.textureCoordinates != null && i < face.textureCoordinates.length)
						? face.textureCoordinates[i] : null;
					double u = tc != null ? icon.getInterpolatedU(tc.u * 16.0D) : icon.getMinU();
					double vv = tc != null ? icon.getInterpolatedV((1.0F - tc.v) * 16.0D) : icon.getMinV();
					tess.addVertexWithUV(vx, vy, vz, u, vv);
					if (i % 3 == 2 && face.vertices.length == 3) {
						tess.addVertexWithUV(vx, vy, vz, u, vv);
					}
				}
			}
		}
	}

	@Override
	public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
		GL11.glPushMatrix();
		Tessellator tess = Tessellator.instance;
		IIcon sideIcon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(2, meta);
		IIcon topIcon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, meta);
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		tess.startDrawingQuads();
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
		renderTransformedObj(topIcon, sideIcon, tess, 0, 0.0D, 0.0D, 0.0D, true);
		tess.draw();
		GL11.glPopMatrix();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		Tessellator tess = Tessellator.instance;
		int meta = world.getBlockMetadata(x, y, z);
		int axis = meta & 12;
		IIcon sideIcon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(axis == 0 ? 2 : 0, meta);
		IIcon topIcon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(axis == 4 ? 4 : (axis == 8 ? 2 : 0), meta);
		tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
		renderTransformedObj(topIcon, sideIcon, tess, axis, x, y, z, true);
		return true;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return true;
	}

	@Override
	public int getRenderId() {
		return MSRControlExtension.renderID;
	}
}
