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
public class EvPulleyRender extends TileEntitySpecialRenderer {
	private static HFRWavefrontObject mdl;
	public static final ResourceLocation concrete = new ResourceLocation("hbm:textures/blocks/concrete_colored_ext.machine.png");
	public static final ResourceLocation plug = ElevatorRender.resource("elevator_cable");
	public static final ResourceLocation motor = ElevatorRender.resource("motor");

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = ElevatorRender.model("pulley");
		}
		return mdl;
	}

	@SideOnly(Side.CLIENT)
	public static class EvPulleyItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -1.0D, 0.0D);
			GL11.glScaled(3.0D, 3.0D, 3.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(0.35D, 0.35D, 0.35D);
		}

		@Override
		public void renderCommon() {
			HFRWavefrontObject model = getModel();
			GL11.glDisable(GL11.GL_CULL_FACE);
			Minecraft.getMinecraft().getTextureManager().bindTexture(concrete);
			model.renderPart("Floor");
			Minecraft.getMinecraft().getTextureManager().bindTexture(plug);
			model.renderPart("Inlet");

			Minecraft.getMinecraft().getTextureManager().bindTexture(motor);
			model.renderPart("Motor");
			Minecraft.getMinecraft().getTextureManager().bindTexture(ElevatorRender.support);
			model.renderPart("Support");
			model.renderPart("Pulley");
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof EvPulleyTE)) return;
		EvPulleyTE te = (EvPulleyTE) tile;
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
		bindTexture(concrete);
		model.renderPart("Floor");
		bindTexture(plug);
		model.renderPart("Inlet");

		bindTexture(motor);
		model.renderPart("Motor");
		bindTexture(ElevatorRender.support);
		model.renderPart("Support");
		model.renderPart("Pulley");
		LeafiaGls.disableTexture2D();
		LeafiaGls.color(0, 0, 0);
		model.renderPart("Rope");
		LeafiaGls.enableTexture2D();
		LeafiaGls.color(1, 1, 1);
		LeafiaGls.popMatrix();
	}
}
