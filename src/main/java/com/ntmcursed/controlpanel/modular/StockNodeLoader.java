package com.ntmcursed.controlpanel.modular;

import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.nodes.*;
import net.minecraft.nbt.NBTTagCompound;

import java.util.ArrayList;
import java.util.List;

public class StockNodeLoader implements INodeLoader {
	@Override
	public Node nodeFromNBT(NBTTagCompound tag, NodeSystem sys) {
		Node node = null;
		String nodeType = tag.getString("nodeType");
		if ("cancelEvent".equals(nodeType)) {
			node = new NodeCancelEvent(0, 0);
		} else if ("eventBroadcast".equals(nodeType)) {
			NBTTagCompound list = tag.getCompoundTag("itemList");
			List<ControlEvent> l = new ArrayList<ControlEvent>();
			for (int i = 0; i < list.func_150296_c().size(); i++) {
				l.add(ControlEvent.getRegisteredEvent(list.getString("item" + i)));
			}
			node = new NodeEventBroadcast(0, 0, l);
		} else if ("getVar".equals(nodeType)) {
			node = new NodeGetVar(0, 0, sys.parent);
		} else if ("queryBlock".equals(nodeType)) {
			node = new NodeQueryBlock(0, 0, sys.parent);
		} else if ("redstoneInput".equals(nodeType)) {
			node = new NodeRedstoneInput(0, 0, sys.parent);
		} else if ("math".equals(nodeType)) {
			node = new NodeMath(0, 0);
		} else if ("boolean".equals(nodeType)) {
			node = new NodeBoolean(0, 0);
		} else if ("function".equals(nodeType)) {
			node = new NodeFunction(0, 0);
		} else if ("buffer".equals(nodeType)) {
			node = new NodeBuffer(0, 0);
		} else if ("conditional".equals(nodeType)) {
			node = new NodeConditional(0, 0);
		} else if ("setVar".equals(nodeType)) {
			node = new NodeSetVar(0, 0, sys.parent);
		} else if ("redstoneOutput".equals(nodeType)) {
			node = new NodeRedstoneOutput(0, 0);
		} else if ("input".equals(nodeType)) {
			node = new NodeInput(0, 0, "");
		} else if ("composite_read".equals(nodeType)) {
			node = new NodeCompositeRead(0, 0);
		} else if ("composite_write".equals(nodeType)) {
			node = new NodeCompositeWrite(0, 0);
		}
		return node;
	}
}
