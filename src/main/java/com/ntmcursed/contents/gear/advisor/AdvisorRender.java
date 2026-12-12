package com.ntmcursed.contents.gear.advisor;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.llib.math.LeafiaColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class AdvisorRender extends ItemRenderBase {
	private static final String BASE_PATH = "textures/_integrated/items/advisor/";
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "advisor.obj");
	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation HTA = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "hta.png");
	private static final ResourceLocation SOLAR = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "solar.png");
	private static final ResourceLocation SPEAKER = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "speaker.png");
	private static final ResourceLocation LOGO = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "logo.png");
	private static final LeafiaColor HINGE = new LeafiaColor(0.4D, 0.4D, 0.4D);
	private static final LeafiaColor INSTRUMENT = new LeafiaColor(0.75D, 0.75D, 0.75D);

	private static HFRWavefrontObject mdl;
	private ItemRenderType currentType = ItemRenderType.EQUIPPED;

	private static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return mdl;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		this.currentType = type;
		super.renderItem(type, item, data);
	}

	@Override
	public void renderInventory() {
		GL11.glTranslated(0.0D, -1.0D, 0.0D);
		GL11.glScaled(18.0D, 18.0D, 18.0D);
	}

	@Override
	public void renderNonInv() {
		GL11.glScaled(3.0D, 3.0D, 3.0D);
		GL11.glTranslated(0.0D, 0.25D, 0.0D);
	}

	@Override
	public void renderCommonWithStack(ItemStack item) {
		HFRWavefrontObject model = getModel();
		ResourceLocation baseTex = ControlPanelModels.control_panel_custom_tex;

		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glTranslated(-0.5D, 0.0D, 0.47D);

		// BASE
		bindTexture(baseTex);
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		model.renderPart("base");
		bindTexture(SOLID);
		setColor(HINGE);
		model.renderPart("hingeBase");
		GL11.glColor3f(0.0F, 0.0F, 0.0F);
		model.renderPart("screen");
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		bindTexture(LOGO);
		model.renderPart("logo");
		bindTexture(SOLAR);
		model.renderPart("solar");

		if (item != null && item.hasTagCompound() && item.getTagCompound().getBoolean("open")
				&& currentType != ItemRenderType.INVENTORY) {
			GL11.glTranslated(0.6875D, 0.0625D, 0.0D);
			GL11.glRotated(180.0D, 0.0D, 0.0D, 1.0D);
			GL11.glTranslated(-0.6875D, -0.0625D, 0.0D);
		}

		// COVER
		bindTexture(baseTex);
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		model.renderPart("cover");
		bindTexture(SOLID);
		setColor(HINGE);
		model.renderPart("hingeCover");
		GL11.glColor3f(0.0F, 0.0F, 0.0F);
		model.renderPart("antenna");
		setColor(INSTRUMENT);
		model.renderPart("instrument");
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		bindTexture(SPEAKER);
		model.renderPart("speakers");
		model.renderPart("speakersIn");
		bindTexture(HTA);
		model.renderPart("hta");

		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}

	public static void setColor(LeafiaColor color) {
		GL11.glColor3d(color.getRed(), color.getGreen(), color.getBlue());
	}

	public static void bindTexture(ResourceLocation loc) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
	}
}
