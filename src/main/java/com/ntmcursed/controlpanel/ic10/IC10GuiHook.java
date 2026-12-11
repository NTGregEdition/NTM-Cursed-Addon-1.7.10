package com.ntmcursed.controlpanel.ic10;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.GuiControlEditHook;
import com.ntmcursed.controlpanel.NodeElement;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.Map;
import java.util.WeakHashMap;

@SideOnly(Side.CLIENT)
public class IC10GuiHook implements GuiControlEditHook {

	public static class IC10Screens {
		public SubElementIC10Editor editor;
		public SubElementIC10Funcs funcs;
		public SubElementIC10Examples examples;
		public SubElementIC10Warning warning;
	}

	private static final Map<GuiControlEdit, IC10Screens> SCREENS = new WeakHashMap<GuiControlEdit, IC10Screens>();

	public static IC10Screens get(GuiControlEdit gui) {
		return SCREENS.get(gui);
	}

	@Override
	public void onInitGui(GuiControlEdit gui) {
		IC10Screens screens = new IC10Screens();
		screens.editor = new SubElementIC10Editor(gui);
		screens.funcs = new SubElementIC10Funcs(gui);
		screens.examples = new SubElementIC10Examples(gui);
		screens.warning = new SubElementIC10Warning(gui);
		screens.editor.initGui();
		screens.funcs.initGui();
		screens.examples.initGui();
		screens.warning.initGui();
		SCREENS.put(gui, screens);
	}

	@Override
	public void onHandleMouseInput(GuiControlEdit gui) {
		// GuiControlEdit dispatches handleMouseInput() directly to the top SubElement on subElementStack.
	}

	@Override
	public void onNodeElementPressed(GuiControlEdit gui, NodeElement element) {
		if (element == null || !(element.parent instanceof NodeIC10)) {
			return;
		}
		NodeIC10 node = (NodeIC10) element.parent;
		if (element == node.editButton) {
			IC10Screens screens = get(gui);
			if (screens != null && screens.editor != null) {
				screens.editor.openNode(node);
				gui.pushElement(screens.editor);
			}
		}
	}
}
