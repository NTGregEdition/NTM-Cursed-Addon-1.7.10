package com.ntmcursed.contents.machines.heat.rtheater;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave2ZirnoxRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class HeaterRTGRender extends TileEntitySpecialRenderer implements IItemRendererProvider {

	public static final ResourceLocation heater_radiothermal_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/radiothermal.png");

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);

		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(heater_radiothermal_tex);
		ResourceManager.heater_oilburner.renderAll();
		GL11.glShadeModel(GL11.GL_FLAT);

		GL11.glPopMatrix();
	}

	@Override
	public Item getItemForRenderer() {
		return Item.getItemFromBlock(Wave2ZirnoxRegistrar.heater_rt);
	}

	@Override
	public IItemRenderer getRenderer() {
		return new HeaterRTGItemRender();
	}

	public static class HeaterRTGItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -1.5D, 0.0D);
			GL11.glScaled(3.25D, 3.25D, 3.25D);
		}

		@Override
		public void renderCommon() {
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(heater_radiothermal_tex);
			ResourceManager.heater_oilburner.renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}
}
