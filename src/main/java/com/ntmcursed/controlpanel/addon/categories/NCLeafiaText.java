package com.ntmcursed.controlpanel.addon.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeAddString;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeFormat;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeSIPfx;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeSubString;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NCLeafiaText implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		switch (s2) {
			case "String Add":
				return new NodeAddString(x, y);
			case "Format":
				return new NodeFormat(x, y);
			case "SIPfx":
				return new NodeSIPfx(x, y);
			case "Substring":
				return new NodeSubString(x, y);
			default:
				return null;
		}
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("String Add");
		list.addItems("Format");
		list.addItems("SIPfx");
		list.addItems("Substring");
	}
}
