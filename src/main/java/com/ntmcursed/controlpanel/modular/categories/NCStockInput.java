package com.ntmcursed.controlpanel.modular.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.LinkedHashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class NCStockInput implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		if ("Event Data".equals(s2)) {
			Map<String, DataValue> vars = new LinkedHashMap<String, DataValue>(editor.currentEvent.vars);
			if (editor.sendEvents == null) {
				vars.put("to index", new DataValueFloat(0));
			} else {
				vars.put("tag", new DataValueString(""));
				vars.put("from index", new DataValueFloat(0));
			}
			return new NodeInput(x, y, "Event Data").setVars(vars);
		} else if ("Get Variable".equals(s2)) {
			return new NodeGetVar(x, y, editor.currentSystem.parent);
		} else if ("Query Block".equals(s2)) {
			return new NodeQueryBlock(x, y, editor.currentSystem.parent);
		} else if ("Redstone Input".equals(s2)) {
			return new NodeRedstoneInput(x, y, editor.currentSystem.parent);
		}
		return null;
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Event Data");
		list.addItems("Get Variable");
		list.addItems("Query Block");
		list.addItems("Redstone Input");
	}
}
