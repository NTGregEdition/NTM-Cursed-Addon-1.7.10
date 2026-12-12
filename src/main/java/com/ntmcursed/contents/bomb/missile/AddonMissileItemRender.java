package com.ntmcursed.contents.bomb.missile;

import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.render.item.ItemRenderMissileGeneric;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave4CombatRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.function.Consumer;

/**
 * Client-side missile model/renderer registry for addon missiles.
 */
@SideOnly(Side.CLIENT)
public final class AddonMissileItemRender {
	public static final HashMap<ComparableStack, Consumer<TextureManager>> renderers = ItemRenderMissileGeneric.renderers;
	public static final ResourceLocation neonc_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/missileneonc.png");
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "models/leafia/missileneon_mini_upscaled.obj");
	private static IModelCustom neonc_mdl;

	private AddonMissileItemRender() {
	}

	public static IModelCustom getModel() {
		if (neonc_mdl == null) {
			neonc_mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return neonc_mdl;
	}

	public static void init() {
		if (Wave4CombatRegistrar.missile_customnuke != null) {
			renderers.put(new ComparableStack(Wave4CombatRegistrar.missile_customnuke), new Consumer<TextureManager>() {
				@Override
				public void accept(TextureManager texMgr) {
					GL11.glShadeModel(GL11.GL_SMOOTH);
					texMgr.bindTexture(neonc_tex);
					getModel().renderAll();
					GL11.glShadeModel(GL11.GL_FLAT);
				}
			});
		}
	}
}
