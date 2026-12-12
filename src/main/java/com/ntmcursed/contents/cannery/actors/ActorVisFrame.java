package com.ntmcursed.contents.cannery.actors;

import com.hbm.wiaj.JarScript;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ActorVisFrame extends ActorVisBase {
	final float scale;

	public ActorVisFrame(JarScript script, int x, int y, int z, int color) {
		this(script, x, y, z, color, 1.0F);
	}

	public ActorVisFrame(JarScript script, int x, int y, int z, int color, float scale) {
		super(script, x, y, z, color);
		this.scale = scale;
	}

	@Override
	public void renderContents() {
		Tessellator tes = Tessellator.instance;
		LeafiaGls.disableTexture2D();
		float offs = (1.0F - scale) / 2.0F;
		LeafiaGls.translate(offs, offs, offs);
		LeafiaGls.scale(scale, scale, scale);

		tes.startDrawing(GL11.GL_LINES);
		tes.setColorRGBA((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, 255);

		tes.addVertex(0, 0, 0);
		tes.addVertex(1, 0, 0);
		tes.addVertex(0, 1, 0);
		tes.addVertex(1, 1, 0);
		tes.addVertex(0, 0, 1);
		tes.addVertex(1, 0, 1);
		tes.addVertex(0, 1, 1);
		tes.addVertex(1, 1, 1);

		tes.addVertex(0, 0, 0);
		tes.addVertex(0, 1, 0);
		tes.addVertex(1, 0, 0);
		tes.addVertex(1, 1, 0);
		tes.addVertex(0, 0, 1);
		tes.addVertex(0, 1, 1);
		tes.addVertex(1, 0, 1);
		tes.addVertex(1, 1, 1);

		tes.addVertex(0, 0, 0);
		tes.addVertex(0, 0, 1);
		tes.addVertex(1, 0, 0);
		tes.addVertex(1, 0, 1);
		tes.addVertex(0, 1, 0);
		tes.addVertex(0, 1, 1);
		tes.addVertex(1, 1, 0);
		tes.addVertex(1, 1, 1);

		tes.draw();
	}
}
