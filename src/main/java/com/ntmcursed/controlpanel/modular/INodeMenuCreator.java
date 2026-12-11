package com.ntmcursed.controlpanel.modular;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public interface INodeMenuCreator {
	Node selectItem(String s2, float x, float y, SubElementNodeEditor editor);

	void addItems(ItemList list, float x, float y, SubElementNodeEditor editor);
}
