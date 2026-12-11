package com.ntmcursed.controlpanel.addon;

import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.addon.nodes.NodeBulkQuery;
import com.ntmcursed.controlpanel.addon.nodes.NodeGraphAdd;
import com.ntmcursed.controlpanel.addon.nodes.NodeGraphBounds;
import com.ntmcursed.controlpanel.addon.nodes.NodeSounder;
import com.ntmcursed.controlpanel.addon.nodes.bool.NodePulse;
import com.ntmcursed.controlpanel.addon.nodes.bool.NodeSRLatch;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import com.ntmcursed.controlpanel.addon.nodes.ror.NodeRoRReceiver;
import com.ntmcursed.controlpanel.addon.nodes.ror.NodeRoRSender;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeAddString;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeFormat;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeSIPfx;
import com.ntmcursed.controlpanel.addon.nodes.string.NodeSubString;
import com.ntmcursed.controlpanel.addon.nodes.utility.NodeCache;
import com.ntmcursed.controlpanel.addon.nodes.utility.NodeClock;
import com.ntmcursed.controlpanel.addon.nodes.utility.NodeParseFloat;
import com.ntmcursed.controlpanel.addon.nodes.utility.NodeRNG;
import com.ntmcursed.controlpanel.addon.nodes.utility.NodeRNGDecimal;
import com.ntmcursed.controlpanel.addon.nodes.utility.NodeSummarizer;
import com.ntmcursed.controlpanel.modular.INodeLoader;
import com.ntmcursed.controlpanel.nodes.Node;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class AddonNodeLoader implements INodeLoader {
	@Override
	public Node nodeFromNBT(NBTTagCompound tag, NodeSystem nodeSystem) {
		World world = (nodeSystem.parent != null && nodeSystem.parent.panel != null && nodeSystem.parent.panel.parent != null)
				? nodeSystem.parent.panel.parent.getControlWorld() : null;
		switch (tag.getString("nodeType")) {
			case "bulkQuery":
				return new NodeBulkQuery(0, 0, nodeSystem.parent);
			case "leafia_graph":
				return new NodeGraphAdd(0, 0, nodeSystem.parent);
			case "leafia_graph_bounds":
				return new NodeGraphBounds(0, 0, nodeSystem.parent);
			case "sounder":
				return new NodeSounder(0, 0);
			case "leafia_pulse":
				return new NodePulse(0, 0);
			case "leafia_sr_latch":
				return new NodeSRLatch(0, 0);
			case "leafia_ror_receiver":
				return new NodeRoRReceiver(0, 0, world, nodeSystem.parent);
			case "leafia_ror_sender":
				return new NodeRoRSender(0, 0, world);
			case "addString":
				return new NodeAddString(0, 0);
			case "format":
				return new NodeFormat(0, 0);
			case "sipfx":
				return new NodeSIPfx(0, 0);
			case "subString":
				return new NodeSubString(0, 0);
			case "leafia_cache":
				return new NodeCache(0, 0);
			case "leafia_clock":
				return new NodeClock(0, 0);
			case "leafia_parse_float":
				return new NodeParseFloat(0, 0);
			case "leafia_rng":
				return new NodeRNG(0, 0, world, nodeSystem.parent);
			case "leafia_rng_d":
				return new NodeRNGDecimal(0, 0, world, nodeSystem.parent);
			case "leafia_summarizer":
				return new NodeSummarizer(0, 0);
			case "leafia_ic10":
				return new NodeIC10(0, 0, nodeSystem.parent);
			default:
				return null;
		}
	}
}
