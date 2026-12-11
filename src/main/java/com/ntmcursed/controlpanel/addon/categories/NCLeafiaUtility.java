package com.ntmcursed.controlpanel.addon.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.addon.nodes.utility.*;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class NCLeafiaUtility implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		World world = (editor.currentSystem.parent != null && editor.currentSystem.parent.panel != null && editor.currentSystem.parent.panel.parent != null)
				? editor.currentSystem.parent.panel.parent.getControlWorld() : null;
		switch (s2) {
			case "Cache":
				return new NodeCache(x, y);
			case "Clock":
				return new NodeClock(x, y);
			case "Text to Number":
				return new NodeParseFloat(x, y);
			case "RNG":
				return new NodeRNG(x, y, world);
			case "Decimal RNG":
				return new NodeRNGDecimal(x, y, world);
			case "Summarizer":
				return new NodeSummarizer(x, y);
			default:
				return null;
		}
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Cache");
		list.addItems("Clock");
		list.addItems("Text to Number");
		list.addItems("RNG");
		list.addItems("Decimal RNG");
		list.addItems("Summarizer");
	}
}
