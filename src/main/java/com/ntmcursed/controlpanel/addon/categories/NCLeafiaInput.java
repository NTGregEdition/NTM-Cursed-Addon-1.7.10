package com.ntmcursed.controlpanel.addon.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.addon.nodes.NodeBulkQuery;
import com.ntmcursed.controlpanel.addon.nodes.NodeGraphBounds;
import com.ntmcursed.controlpanel.addon.nodes.ror.NodeRoRReceiver;
import com.ntmcursed.controlpanel.instruments.types.graph.Graph;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class NCLeafiaInput implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		World world = (editor.currentSystem.parent != null && editor.currentSystem.parent.panel != null && editor.currentSystem.parent.panel.parent != null)
				? editor.currentSystem.parent.panel.parent.getControlWorld() : null;
		switch (s2) {
			case "Bulk Query":
				return new NodeBulkQuery(x, y, editor.currentSystem.parent);
			case "Receive RoR":
				return new NodeRoRReceiver(x, y, world);
			case "Graph Bounds":
				return new NodeGraphBounds(x, y, editor.currentSystem.parent);
			default:
				return null;
		}
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Bulk Query");
		list.addItems("Receive RoR");
		if (editor.currentSystem != null && editor.currentSystem.parent instanceof Graph) {
			list.addItems("Graph Bounds");
		}
	}
}
