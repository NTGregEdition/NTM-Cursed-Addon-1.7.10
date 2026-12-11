package com.ntmcursed.controlpanel.addon.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.addon.nodes.NodeGraphAdd;
import com.ntmcursed.controlpanel.addon.nodes.NodeSounder;
import com.ntmcursed.controlpanel.addon.nodes.ror.NodeRoRSender;
import com.ntmcursed.controlpanel.instruments.types.graph.Graph;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class NCLeafiaOutput implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		World world = (editor.currentSystem.parent != null && editor.currentSystem.parent.panel != null && editor.currentSystem.parent.panel.parent != null)
				? editor.currentSystem.parent.panel.parent.getControlWorld() : null;
		switch (s2) {
			case "Play Sound":
				return new NodeSounder(x, y);
			case "Transmit RoR":
				return new NodeRoRSender(x, y, world);
			case "Graph Add":
				return new NodeGraphAdd(x, y, editor.currentSystem.parent);
			default:
				return null;
		}
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Play Sound");
		list.addItems("Transmit RoR");
		if (editor.currentSystem != null && editor.currentSystem.parent instanceof Graph) {
			list.addItems("Graph Add");
		}
	}
}
