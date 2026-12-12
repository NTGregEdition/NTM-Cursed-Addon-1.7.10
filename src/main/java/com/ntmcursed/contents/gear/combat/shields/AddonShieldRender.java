package com.ntmcursed.contents.gear.combat.shields;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave4CombatRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 3D {@link IItemRenderer} for addon shields with lazy OBJ loading.
 */
@SideOnly(Side.CLIENT)
public class AddonShieldRender implements IItemRenderer {
	private static final ResourceLocation KMS_MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/items/shields/shield_kms.obj");
	private static final ResourceLocation STANDARD_MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/items/shields/test.obj");
	private static HFRWavefrontObject mdlKms;
	private static HFRWavefrontObject mdlStandard;

	private final ResourceLocation tex;

	public AddonShieldRender(ResourceLocation texture) {
		this.tex = texture;
	}

	private static HFRWavefrontObject getKmsModel() {
		if (mdlKms == null) {
			mdlKms = new HFRWavefrontObject(KMS_MODEL_LOC);
		}
		return mdlKms;
	}

	private static HFRWavefrontObject getStandardModel() {
		if (mdlStandard == null) {
			mdlStandard = new HFRWavefrontObject(STANDARD_MODEL_LOC);
		}
		return mdlStandard;
	}

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		switch (type) {
			case ENTITY:
			case EQUIPPED:
			case EQUIPPED_FIRST_PERSON:
			case INVENTORY:
				return true;
			default:
				return false;
		}
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		return type == ItemRenderType.ENTITY
				&& (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_ALPHA_TEST);

		boolean blocking = false;
		if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			EntityPlayer local = Minecraft.getMinecraft().thePlayer;
			blocking = local != null && local.isBlocking();
		} else if (type == ItemRenderType.EQUIPPED && data.length > 1 && data[1] instanceof EntityPlayer) {
			blocking = ((EntityPlayer) data[1]).isBlocking();
		}

		switch (type) {
			case INVENTORY:
				RenderHelper.enableGUIStandardItemLighting();
				GL11.glTranslated(8.0D, 8.0D, 0.0D);
				GL11.glRotated(-18.0D, 1.0D, 0.0D, 0.0D);
				GL11.glRotated(-25.0D, 0.0D, 1.0D, 0.0D);
				GL11.glScaled(10.0D, -10.0D, -10.0D);
				break;
			case ENTITY:
				GL11.glTranslated(0.0D, 0.35D, 0.0D);
				GL11.glScaled(0.65D, 0.65D, 0.65D);
				break;
			case EQUIPPED:
				GL11.glTranslated(0.55D, 0.35D, 0.55D);
				if (blocking) {
					GL11.glRotated(45.0D, 0.0D, 1.0D, 0.0D);
					GL11.glTranslated(0.0D, 0.05D, -0.2D);
				} else {
					GL11.glRotated(-65.0D, 0.0D, 1.0D, 0.0D);
					GL11.glRotated(15.0D, 1.0D, 0.0D, 0.0D);
				}
				GL11.glScaled(0.75D, 0.75D, 0.75D);
				break;
			case EQUIPPED_FIRST_PERSON:
				if (blocking) {
					GL11.glTranslated(0.35D, 0.55D, 0.15D);
					GL11.glRotated(-100.0D, 0.0D, 1.0D, 0.0D);
					GL11.glRotated(-12.0D, 0.0D, 0.0D, 1.0D);
				} else {
					GL11.glTranslated(0.65D, 0.25D, 0.35D);
					GL11.glRotated(-125.0D, 0.0D, 1.0D, 0.0D);
					GL11.glRotated(-15.0D, 0.0D, 0.0D, 1.0D);
				}
				GL11.glScaled(0.85D, 0.85D, 0.85D);
				break;
			default:
				break;
		}

		GL11.glDisable(GL11.GL_CULL_FACE);
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		if (item.getItem() == Wave4CombatRegistrar.mysticite_shield || item.getItem() == Wave4CombatRegistrar.fissite_shield) {
			getKmsModel().renderAll();
		} else {
			getStandardModel().renderAll();
		}
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}
}
