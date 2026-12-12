package com.ntmcursed.contents.machines.elevators;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EvBufferRender extends TileEntitySpecialRenderer {
	private static HFRWavefrontObject mdl;
	public static final ResourceLocation tex = ElevatorRender.resource("buffer");
	static final double globalScale = 6.0D / 8.375D;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = ElevatorRender.model("buffer");
		}
		return mdl;
	}

	@SideOnly(Side.CLIENT)
	public static class EvBufferItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -4.0D, 0.0D);
			GL11.glScaled(2.2D, 2.2D, 2.2D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.25D, 0.25D, 0.25D);
		}

		@Override
		public void renderCommon() {
			GL11.glDisable(GL11.GL_CULL_FACE);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			getModel().renderAll();
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof EvBufferTE)) return;
		EvBufferTE te = (EvBufferTE) tile;
		HFRWavefrontObject model = getModel();

		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - 10) {
			case 2:
				GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 3:
				GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				break;
			default:
				break;
		}
		LeafiaGls.scale(globalScale);
		double shrinkLength = 0.0D;
		if (te.elevator != null) {
			double targetY = te.elevator.posY - 0.25D;
			shrinkLength = Math.max(((te.yCoord + 8.375D * globalScale) - targetY) / globalScale, 0.0D);
		}
		bindTexture(tex);
		model.renderPart("Base");
		float length = (float) Math.max(4.0D - shrinkLength, -0.375D * globalScale);
		float scale = (length + 0.375F) / 4.375F;
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(0.0D, length - 4.0F, 0.0D);
		model.renderPart("Move");
		LeafiaGls.popMatrix();
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(0.0D, 3.625F * (1.0F - scale), 0.0D);
		LeafiaGls.scale(1.0D, scale, 1.0D);
		model.renderPart("Scale");
		LeafiaGls.popMatrix();
		LeafiaGls.popMatrix();
	}
}
