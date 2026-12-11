package com.ntmcursed.client.render;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

/** The addon's own OBJ models and textures, copied from the original addon. Client only; loaded when the renderers are registered. */
public final class DfcModels {

	public static final HFRWavefrontObject BOOSTER = model("models/leafia/dfc_rotatable/booster.obj");
	public static final HFRWavefrontObject ABSORBER = model("models/leafia/dfc_rotatable/absorber.obj");
	public static final HFRWavefrontObject REINFORCED = model("models/leafia/dfc_rotatable/reinforced.obj");
	public static final HFRWavefrontObject INJECTOR = model("models/leafia/dfc_rotatable/injector.obj");
	public static final HFRWavefrontObject STABILIZER = model("models/leafia/dfc_rotatable/stabilizer.obj");
	public static final HFRWavefrontObject EXCHANGER = model("models/leafia/dfc_rotatable/exchanger.obj");
	public static final HFRWavefrontObject PULSER = model("models/leafia/dfc_rotatable/pulser.obj");

	public static final HFRWavefrontObject INSTABILITY_RING = model("models/leafia/ecr_instability_ring.obj");
	public static final HFRWavefrontObject[] DEFORMED_SPHERE = new HFRWavefrontObject[10];

	public static final ResourceLocation TEX_CEMITTER = texture("textures/models/leafia/dfc/core_cemitter.png");
	public static final ResourceLocation TEX_CEMITTER_E = texture("textures/models/leafia/dfc/core_cemitter_e.png");
	public static final ResourceLocation TEX_EMITTER_E = texture("textures/models/leafia/dfc/core_emitter_e.png");
	public static final ResourceLocation TEX_INJECTOR_E = texture("textures/models/leafia/dfc/core_injector_e.png");
	public static final ResourceLocation TEX_STABILIZER_E = texture("textures/models/leafia/dfc/test_texture64_e.png");
	public static final ResourceLocation TEX_EMITTER = texture("textures/models/leafia/dfc/core_emitter.png");
	public static final ResourceLocation TEX_ABSORBER = texture("textures/models/leafia/dfc/core_receiver.png");
	public static final ResourceLocation TEX_INJECTOR = texture("textures/models/leafia/dfc/core_injector.png");
	public static final ResourceLocation TEX_STABILIZER = texture("textures/models/leafia/dfc/test_texture64.png");
	public static final ResourceLocation TEX_EXCHANGER = texture("textures/models/leafia/dfc/core_exchanger.png");
	public static final ResourceLocation TEX_PULSER = texture("textures/models/leafia/dfc/core_pulser.png");

	public static final ResourceLocation TEX_NOISE = texture("textures/models/leafia/null-noisemap.png");
	public static final ResourceLocation TEX_SOLID = texture("textures/solid.png");
	public static final ResourceLocation TEX_SOLID_EMISSIVE = texture("textures/solid_emissive.png");

	static {
		for(int i = 0; i < DEFORMED_SPHERE.length; i++) DEFORMED_SPHERE[i] = model("models/leafia/deformed_sphere/deform" + i + ".obj");
	}

	private DfcModels() { }

	private static HFRWavefrontObject model(String path) {
		return new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, path));
	}

	private static ResourceLocation texture(String path) {
		return new ResourceLocation(CursedAddon.MODID, path);
	}

	public static void bind(ResourceLocation texture) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
	}
}
