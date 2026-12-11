package com.ntmcursed.controlpanel.instruments;

import com.ntmcursed.controlpanel.ControlRegistry;
import com.ntmcursed.controlpanel.instruments.types.drawing.Drawing;
import com.ntmcursed.controlpanel.instruments.types.graph.Graph;
import com.ntmcursed.controlpanel.instruments.types.lever.LeverHorizontal;
import com.ntmcursed.controlpanel.instruments.types.lever.LeverVertical;
import com.ntmcursed.controlpanel.instruments.types.meters.horizontal.MeterHorizontal;
import com.ntmcursed.controlpanel.instruments.types.meters.vertical.MeterVertical;
import com.ntmcursed.controlpanel.instruments.types.nixie.NixieDisplay;
import com.ntmcursed.controlpanel.instruments.types.rbmk.RBMKDisplay;
import com.ntmcursed.controlpanel.instruments.types.starbound.LargeButton;
import com.ntmcursed.controlpanel.instruments.types.starbound.LargeSwitch;
import com.ntmcursed.controlpanel.instruments.types.textindicator.TextIndicator;

public class AddonInstrumentRegister {

	public static void register() {
		ControlRegistry.register(new NixieDisplay("Nixie Tube", "leafia_nixie", null));
		ControlRegistry.register(new LargeSwitch("Large Switch", "leafia_sbswitch", null));
		ControlRegistry.register(new LargeButton("Large Button", "leafia_sbbutton", null));
		ControlRegistry.register(new TextIndicator("Text Indicator", "leafia_textindicator", null));
		ControlRegistry.register(new RBMKDisplay("RBMK Display", "leafia_rbmk", null));
		ControlRegistry.register(new Graph("Graph", "leafia_graph", null));
		ControlRegistry.register(new MeterHorizontal("Horizontal Meter", "leafia_meter_h", null));
		ControlRegistry.register(new MeterVertical("Vertical Meter", "leafia_meter_v", null));
		ControlRegistry.register(new Drawing("Boxed Label", "leafia_drawing_box", null));
		ControlRegistry.register(new LeverHorizontal("Horizontal Lever", "leafia_lever_h", null));
		ControlRegistry.register(new LeverVertical("Vertical Lever", "leafia_lever_v", null));
	}
}
