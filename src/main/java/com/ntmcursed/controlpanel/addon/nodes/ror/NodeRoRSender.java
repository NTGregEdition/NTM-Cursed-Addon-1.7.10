package com.ntmcursed.controlpanel.addon.nodes.ror;

import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.NodeOutput;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Map;

public class NodeRoRSender extends NodeOutput {

	World world;

	public NodeRoRSender(float x, float y, World world) {
		super(x, y);
		this.world = world;
		inputs.add(new NodeConnection("Frequency", this, inputs.size(), true, DataType.STRING, new DataValueString("")));
		inputs.add(new NodeConnection("Signal", this, inputs.size(), true, DataType.STRING, new DataValueString("")));
		recalcSize();
		evalCache = new DataValue[1];
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorOutput;
	}

	@Override
	public String getDisplayName() {
		return "Transmit RoR";
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_ror_sender");
		return super.writeToNBT(tag, sys);
	}

	@Override
	public boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> positions) {
		DataValue freq = inputs.get(0).evaluate();
		DataValue signal = inputs.get(1).evaluate();
		World targetWorld = world != null ? world : from.getControlWorld();
		if (signal != null && freq != null && targetWorld != null) {
			String s = signal.toString();
			if (signal instanceof DataValueFloat) {
				s = Integer.toString((int) signal.getNumber());
			}
			RTTYSystem.broadcast(targetWorld, freq.toString(), s);
		}
		return false;
	}
}
