package com.ntmcursed.contents.machines.misc.heatex;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave3HeatexRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * TESR and item renderer for {@link CoolantHeatexBlock} reusing HBM's condenser model with custom texture.
 */
@SideOnly(Side.CLIENT)
public class CoolantHeatexRender extends TileEntitySpecialRenderer implements IItemRendererProvider {

	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/lftr/condenser.png");

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (!(te instanceof CoolantHeatexTE)) {
			return;
		}
		CoolantHeatexTE heatex = (CoolantHeatexTE) te;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);

		switch (heatex.getBlockMetadata() - 10) {
			case 2: GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F); break;
			case 4: GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F); break;
			case 3: GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F); break;
			case 5: GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F); break;
			default: break;
		}

		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(tex);
		ResourceManager.condenser.renderPart("Condenser");

		float rot = heatex.lastSpin + (heatex.spin - heatex.lastSpin) * partialTicks;

		GL11.glPushMatrix();
		GL11.glTranslated(0.0D, 1.5D, 0.0D);
		GL11.glRotatef(rot, 1.0F, 0.0F, 0.0F);
		GL11.glTranslated(0.0D, -1.5D, 0.0D);
		ResourceManager.condenser.renderPart("Fan1");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslated(0.0D, 1.5D, 0.0D);
		GL11.glRotatef(rot, -1.0F, 0.0F, 0.0F);
		GL11.glTranslated(0.0D, -1.5D, 0.0D);
		ResourceManager.condenser.renderPart("Fan2");
		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);

		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}

	@Override
	public Item getItemForRenderer() {
		return Item.getItemFromBlock(Wave3HeatexRegistrar.coolant_heatex);
	}

	@Override
	public IItemRenderer getRenderer() {
		return new CoolantHeatexItemRender();
	}

	public static class CoolantHeatexItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(-1.0D, -1.0D, 0.0D);
			GL11.glScaled(2.75D, 2.75D, 2.75D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.75D, 0.75D, 0.75D);
			GL11.glTranslated(0.5D, 0.0D, 0.0D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			ResourceManager.condenser.renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}
}
