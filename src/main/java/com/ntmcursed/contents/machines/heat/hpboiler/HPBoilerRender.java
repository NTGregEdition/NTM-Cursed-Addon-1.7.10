package com.ntmcursed.contents.machines.heat.hpboiler;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class HPBoilerRender extends TileEntitySpecialRenderer {
	public static final HFRWavefrontObject mdl = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ntmf/ngf_hpboiler/boiler.obj"));
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ntmf/ngf_hpboiler/boiler.png");

	public static class HPBoilerItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.5D, 0.0D);
			GL11.glScaled(3.0D, 3.0D, 3.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.65D, 0.65D, 0.65D);
		}

		@Override
		public void renderCommon() {
			GL11.glDisable(GL11.GL_CULL_FACE);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			mdl.renderAll();
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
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
		}
		bindTexture(tex);
		mdl.renderAll();
		GL11.glPopMatrix();
	}
}
