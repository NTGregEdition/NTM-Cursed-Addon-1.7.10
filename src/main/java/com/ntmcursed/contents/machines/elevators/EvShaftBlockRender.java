package com.ntmcursed.contents.machines.elevators;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.S_Face;
import com.hbm.render.loader.S_GroupObject;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.model.obj.TextureCoordinate;
import net.minecraftforge.client.model.obj.Vertex;

/**
 * 1.7.10 ISimpleBlockRenderingHandler for {@link EvShaftNeo} using {@code elevator_shaft.obj}.
 */
@SideOnly(Side.CLIENT)
public class EvShaftBlockRender implements ISimpleBlockRenderingHandler {
	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = ElevatorRender.model("elevator_shaft");
		}
		return mdl;
	}

	@Override
	public int getRenderId() {
		return EvShaftNeo.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return true;
	}

	@Override
	public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
		Tessellator tess = Tessellator.instance;
		IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, meta);
		if (icon == null) return;

		tess.startDrawingQuads();
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
		// Center elevator_shaft.obj (beam sits at x ~ 0.9, z ~ -0.375..1.375) nicely inside the 1x1 block inventory slot.
		emitRotatedModel(tess, icon, 1, -0.9D, -0.5D, -0.5D);
		tess.draw();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		int meta = world.getBlockMetadata(x, y, z) & 3;
		IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, meta);
		if (icon == null) return false;

		Tessellator tess = Tessellator.instance;
		tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		emitRotatedModel(tess, icon, meta, x, y, z);
		return true;
	}

	private static void emitRotatedModel(Tessellator tess, IIcon icon, int meta, double ox, double oy, double oz) {
		HFRWavefrontObject model = getModel();
		for (int g = 0; g < model.groupObjects.size(); g++) {
			S_GroupObject group = model.groupObjects.get(g);
			for (int f = 0; f < group.faces.size(); f++) {
				S_Face face = group.faces.get(f);
				if (face.vertices == null || face.vertices.length < 3) continue;

				Vertex n = face.faceNormal != null ? face.faceNormal : face.calculateFaceNormal();
				float rnx = n.x;
				float rny = n.y;
				float rnz = n.z;
				switch (meta & 3) {
					case 0: // SOUTH: Ry(+90) -> x'=z, z'=-x
						rnx = n.z;
						rnz = -n.x;
						break;
					case 1: // WEST: Ry(0)
						break;
					case 2: // NORTH: Ry(-90) -> x'=-z, z'=x
						rnx = -n.z;
						rnz = n.x;
						break;
					case 3: // EAST: Ry(180) -> x'=-x, z'=-z
						rnx = -n.x;
						rnz = -n.z;
						break;
					default:
						break;
				}
				float shade = 1.0F;
				if (rny < -0.5F) shade = 0.5F;
				else if (Math.abs(rnx) > 0.5F) shade = 0.6F;
				else if (Math.abs(rnz) > 0.5F) shade = 0.8F;
				tess.setColorOpaque_F(shade, shade, shade);
				tess.setNormal(rnx, rny, rnz);

				int count = face.vertices.length;
				for (int i = 0; i < count; i++) {
					emitVertex(tess, icon, face, i, meta, ox, oy, oz);
					if (count == 3 && i == 2) {
						// World renderer Tessellator is always in GL_QUADS mode; pad triangle faces.
						emitVertex(tess, icon, face, 2, meta, ox, oy, oz);
					}
				}
			}
		}
	}

	private static void emitVertex(Tessellator tess, IIcon icon, S_Face face, int idx, int meta, double ox, double oy, double oz) {
		Vertex v = face.vertices[idx];
		double dx = v.x - 0.5D;
		double dz = v.z - 0.5D;
		double rx;
		double rz;
		switch (meta & 3) {
			case 0: // SOUTH: Ry(+90)
				rx = 0.5D + dz;
				rz = 0.5D - dx;
				break;
			case 1: // WEST: Ry(0)
				rx = v.x;
				rz = v.z;
				break;
			case 2: // NORTH: Ry(-90)
				rx = 0.5D - dz;
				rz = 0.5D + dx;
				break;
			case 3: // EAST: Ry(180)
			default:
				rx = 0.5D - dx;
				rz = 0.5D - dz;
				break;
		}
		float u = 0.0F;
		float tv = 0.0F;
		if (face.textureCoordinates != null && idx < face.textureCoordinates.length && face.textureCoordinates[idx] != null) {
			TextureCoordinate tc = face.textureCoordinates[idx];
			u = tc.u;
			tv = tc.v;
		}
		tess.addVertexWithUV(ox + rx, oy + v.y, oz + rz, icon.getInterpolatedU(u * 16.0D), icon.getInterpolatedV(tv * 16.0D));
	}
}
