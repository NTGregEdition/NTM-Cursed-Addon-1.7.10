package com.ntmcursed.contents.machines.reactors.apr.blocks.core;

import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.SmallBlockPronter;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Map.Entry;

@SideOnly(Side.CLIENT)
public class APRCoreRender extends TileEntitySpecialRenderer {
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(
		CursedAddon.MODID,
		"textures/_integrated/machines/reactors/apr/apr_core_better.obj"
	);
	public static final ResourceLocation tex = new ResourceLocation(
		CursedAddon.MODID,
		"textures/_integrated/machines/reactors/apr/apr_core.png"
	);

	private static HFRWavefrontObject model;

	public static HFRWavefrontObject getModel() {
		if (model == null) {
			model = new HFRWavefrontObject(MODEL_LOC);
		}
		return model;
	}

	public static class APRCoreItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(3.5D, 3.5D, 3.5D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.25D, 0.0D);
			GL11.glScaled(0.75D, 0.75D, 0.75D);
		}

		@Override
		public void renderCommon() {
			HFRWavefrontObject mdl = getModel();
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			mdl.renderPart("Core");
			LeafiaGls.pushMatrix();
			LeafiaGls.rotate(15.0F, 0.0F, 1.0F, 0.0F);
			for (int i = 0; i < 12; i++) {
				LeafiaGls.rotate(30.0F, 0.0F, 1.0F, 0.0F);
				mdl.renderPart("Funnel");
			}
			LeafiaGls.popMatrix();
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	public static double ctrl(double v) {
		return Math.pow((v - 10.0D) / 90.0D, 1.25D);
	}

	@Override
	public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
		if (!(tileEntity instanceof APRCoreTE)) {
			return;
		}
		APRCoreTE te = (APRCoreTE) tileEntity;
		HFRWavefrontObject mdl = getModel();

		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(tex);
		mdl.renderPart("Core");

		float funnelAngle = (float) (60.0D * (ctrl(te.lastControl) + (ctrl(te.control) - ctrl(te.lastControl)) * partialTicks));
		LeafiaGls.pushMatrix();
		LeafiaGls.rotate(15.0F, 0.0F, 1.0F, 0.0F);
		for (int i = 0; i < 12; i++) {
			LeafiaGls.rotate(30.0F, 0.0F, 1.0F, 0.0F);
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(0.0D, -0.25D, -1.44889D);
			LeafiaGls.rotate(-funnelAngle, 1.0F, 0.0F, 0.0F);
			LeafiaGls.translate(0.0D, 0.25D, 1.44889D);
			mdl.renderPart("Funnel");
			LeafiaGls.popMatrix();
		}
		LeafiaGls.popMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
		LeafiaGls.popMatrix();

		if (!te.assembled && !te.mbRequirement.isEmpty()) {
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(x, y, z);
			GL11.glDisable(GL11.GL_LIGHTING);
			this.bindTexture(TextureMap.locationBlocksTexture);
			SmallBlockPronter.startDrawing();
			for (Entry<BlockPos, MetaBlock> entry : te.mbRequirement.entrySet()) {
				MetaBlock mb = entry.getValue();
				Block blk = mb.block;
				if (blk == null || blk.isAir(te.getWorldObj(), entry.getKey().getX(), entry.getKey().getY(), entry.getKey().getZ())) {
					continue;
				}
				SmallBlockPronter.drawSmolBlockAt(
					blk,
					mb.meta,
					entry.getKey().getX() - te.xCoord,
					entry.getKey().getY() - te.yCoord,
					entry.getKey().getZ() - te.zCoord
				);
			}
			SmallBlockPronter.draw();
			LeafiaGls.popMatrix();
		}
	}
}
