package com.ntmcursed.contents.machines.processing.mixingvat;

import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.llib.math.LeafiaColor;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TESR and item renderer for {@link MixingVatBlock} using lazy-loaded {@code ngf_vat/vat.obj}. */
@SideOnly(Side.CLIENT)
public class MixingVatRenderNeo extends TileEntitySpecialRenderer {

	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ff/ngf_vat/vat.obj");
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ff/ngf_vat/vat.png");
	public static final ResourceLocation blade = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ff/ngf_vat/blade.png");
	public static final ResourceLocation rsc = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ff/ngf_vat/fluid.png");

	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return mdl;
	}

	public static class MixingVatItemRenderNeo extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -1.5D, 0.0D);
			GL11.glScaled(4.8D, 4.8D, 4.8D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(1.5D, 1.5D, 1.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			HFRWavefrontObject model = getModel();
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			model.renderPart("Body");
			model.renderPart("Frame");
			Minecraft.getMinecraft().getTextureManager().bindTexture(blade);
			model.renderPart("Spinner");
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof MixingVatTE)) {
			return;
		}
		MixingVatTE te = (MixingVatTE) tile;
		HFRWavefrontObject model = getModel();

		LeafiaGls.pushMatrix();
		LeafiaGls.enableLighting();
		LeafiaGls.enableCull();
		LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - BlockDummyable.offset) {
			case 2:
				LeafiaGls.rotate(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				LeafiaGls.rotate(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 3:
				LeafiaGls.rotate(0.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
				LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F);
				break;
			default:
				break;
		}
		LeafiaGls.translate(0.5D, 0.0D, -1.0D);

		bindTexture(tex);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		model.renderPart("Body");
		GL11.glShadeModel(GL11.GL_FLAT);

		Block above = te.getWorldObj().getBlock(te.xCoord, te.yCoord + 2, te.zCoord);
		if (above.isOpaqueCube() && above.getMaterial() != Material.air) {
			model.renderPart("Frame");
		}

		bindTexture(blade);
		LeafiaGls.pushMatrix();
		float rot = te.prevRot + (te.mixerRot - te.prevRot) * partialTicks;
		LeafiaGls.translate(0.0D, 0.0D, -0.5D);
		LeafiaGls.rotate(-rot, 0.0F, 1.0F, 0.0F);
		LeafiaGls.translate(0.0D, 0.0D, 0.5D);
		model.renderPart("Spinner");
		LeafiaGls.popMatrix();

		LeafiaGls._push();
		LeafiaGls.pushMatrix();
		GL11.glAlphaFunc(GL11.GL_ALWAYS, 0.0F);
		LeafiaGls.enableBlend();
		LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
		bindTexture(rsc);
		float level = 1.0F;
		LeafiaColor color;
		if (!te.nuclearMode) {
			color = new LeafiaColor();
		} else {
			float cap0 = Math.max(1, te.tankNc0.getCapacity());
			float cap1 = Math.max(1, te.tankNc1.getCapacity());
			level = Math.max(te.tankNc0.getFluidAmount() / cap0, te.tankNc1.getFluidAmount() / cap1);
			FluidType ntmf = te.inputTypeNc != null ? te.inputTypeNc : Fluids.NONE;
			color = new LeafiaColor(ntmf.getColor());
		}
		if (level > 0.0F) {
			LeafiaGls.color(color.getRed(), color.getGreen(), color.getBlue());
			LeafiaGls.translate(0.0D, 1.12171D * (1.0D - level), 0.0D);
			LeafiaGls.scale(1.0F, level, 1.0F);
			model.renderPart("Fluid");
		}
		LeafiaGls.popMatrix();
		LeafiaGls._pop();

		LeafiaGls.color(1.0F, 1.0F, 1.0F);
		LeafiaGls.popMatrix();
	}
}
