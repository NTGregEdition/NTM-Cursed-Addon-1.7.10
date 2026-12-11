package com.ntmcursed.controlpanel.client;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;

@SideOnly(Side.CLIENT)
public final class ControlPanelModels {

	public static final ResourceLocation white = new ResourceLocation(CursedAddon.MODID, "textures/misc/white.png");
	public static final ResourceLocation control_panel_custom_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/misc/control_panel.png");
	public static final ResourceLocation control_panel_front_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/control_panel_front.png");

	public static final ResourceLocation ctrl_button_push_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/button_push.png");
	public static final ResourceLocation ctrl_button_emergency_push_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/button_emergency_push.png");
	public static final ResourceLocation ctrl_button_encased_push_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/button_encased_push.png");
	public static final ResourceLocation ctrl_switch_toggle_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/switch_toggle.png");
	public static final ResourceLocation ctrl_switch_rotary_toggle_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/switch_rotary_toggle.png");
	public static final ResourceLocation ctrl_display_seven_seg_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/display_7seg.png");
	public static final ResourceLocation ctrl_slider_vertical_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/slider_vertical.png");
	public static final ResourceLocation ctrl_knob_control_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/knob_control.png");
	public static final ResourceLocation ctrl_dial_square_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/dial_square.png");
	public static final ResourceLocation ctrl_dial_large_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/dial_large.png");

	public static final ResourceLocation ctrl_button_push_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/button_push_gui.png");
	public static final ResourceLocation ctrl_button_emergency_push_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/button_emergency_push_gui.png");
	public static final ResourceLocation ctrl_button_encased_push_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/button_encased_push_gui.png");
	public static final ResourceLocation ctrl_switch_toggle_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/switch_toggle_gui.png");
	public static final ResourceLocation ctrl_switch_rotary_toggle_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/switch_rotary_toggle_gui.png");
	public static final ResourceLocation ctrl_display_seven_seg_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/display_7seg_gui.png");
	public static final ResourceLocation ctrl_indicator_lamp_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/indicator_lamp_gui.png");
	public static final ResourceLocation ctrl_slider_vertical_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/slider_vertical_gui.png");
	public static final ResourceLocation ctrl_knob_control_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/knob_control_gui.png");
	public static final ResourceLocation ctrl_dial_square_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/dial_square_gui.png");
	public static final ResourceLocation ctrl_dial_large_gui_tex = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/dial_large_gui.png");

	public static IModelCustom control_panel_custom;
	public static IModelCustom control_panel_front;
	public static IModelCustom ctrl_button_push;
	public static IModelCustom ctrl_button_emergency_push;
	public static IModelCustom ctrl_button_encased_push;
	public static IModelCustom ctrl_switch_toggle;
	public static IModelCustom ctrl_switch_rotary_toggle;
	public static IModelCustom ctrl_display_seven_seg;
	public static IModelCustom ctrl_indicator_lamp;
	public static IModelCustom ctrl_slider_vertical;
	public static IModelCustom ctrl_knob_control;
	public static IModelCustom ctrl_dial_square;
	public static IModelCustom ctrl_dial_large;

	private static boolean initialized = false;

	private ControlPanelModels() {
	}

	private static IModelCustom loadVbo(String path) {
		return new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, path)).asVBO();
	}

	public static void init() {
		if (initialized) return;
		initialized = true;
		control_panel_custom = loadVbo("models/control_panel/control_panel_custom.obj");
		control_panel_front = loadVbo("models/control_panel/control_panel_front.obj");
		ctrl_button_push = loadVbo("models/control_panel/button_push.obj");
		ctrl_button_emergency_push = loadVbo("models/control_panel/button_emergency_push.obj");
		ctrl_button_encased_push = loadVbo("models/control_panel/button_encased_push.obj");
		ctrl_switch_toggle = loadVbo("models/control_panel/switch_toggle.obj");
		ctrl_switch_rotary_toggle = loadVbo("models/control_panel/switch_rotary_toggle.obj");
		ctrl_display_seven_seg = loadVbo("models/control_panel/display_seven_seg.obj");
		ctrl_indicator_lamp = loadVbo("models/control_panel/indicator_lamp.obj");
		ctrl_slider_vertical = loadVbo("models/control_panel/slider_vertical.obj");
		ctrl_knob_control = loadVbo("models/control_panel/knob_control.obj");
		ctrl_dial_square = loadVbo("models/control_panel/dial_square.obj");
		ctrl_dial_large = loadVbo("models/control_panel/dial_large.obj");
	}
}
