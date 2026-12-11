package com.ntmcursed.controlpanel.instruments.types.lever;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.instruments.AddonControlType;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.nodes.NodeMath.Operation;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class LeverBase extends Control {

	float curLevel = 50F;
	static final float increment = 200F / 7F;

	public LeverBase(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("position", new DataValueFloat(50F));
	}

	@Override
	public ControlType getControlType() {
		return AddonControlType.LEVER;
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("ctrl_press");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return AddonInstrumentModels.lever;
	}

	@Override
	public void receiveEvent(ControlEvent evt) {
		if ("tick".equals(evt.name) && panel != null && panel.parent != null) {
			World world = panel.parent.getControlWorld();
			if (world != null && !world.isRemote) {
				vars.put("position", new DataValueFloat(Math.max(Math.min(vars.get("position").getNumber(), 100), 0)));
				float tgtLevel = vars.get("position").getNumber();
				float delta = tgtLevel - curLevel;
				float difference = Math.abs(delta);
				if (difference > 0) {
					if (difference <= increment) {
						curLevel = tgtLevel;
					} else {
						curLevel += Math.signum(delta) * increment;
					}
				}
				BlockPos pos = panel.parent.getControlPos();
				CCPLeverSyncPacket packet = new CCPLeverSyncPacket(pos, panel.controls.indexOf(this), curLevel);
				LeafiaCustomPacket.__start(packet).__sendToAllAround(world.provider.dimensionId, pos, 256);
			}
		}
		super.receiveEvent(evt);
	}

	public static class CCPLeverSyncPacket extends CCPSyncPacketBase {
		float level = 0;

		public CCPLeverSyncPacket() {
		}

		public CCPLeverSyncPacket(BlockPos pos, int idx, float level) {
			super(pos, idx);
			this.level = level;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			super.encode(buf);
			buf.writeFloat(level);
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final BlockPos targetPos = buf.readPos();
			final int targetIdx = buf.readShort();
			final float level = buf.readFloat();
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					Control instrument = resolveControl(targetPos, targetIdx);
					if (instrument instanceof LeverBase) {
						((LeverBase) instrument).curLevel = level;
					}
				}
			};
		}
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
		NodeSystem ctrl_press = new NodeSystem(this);
		{
			Map<String, DataValue> evVars = receiveEvents.isEmpty()
					? new HashMap<String, DataValue>()
					: new HashMap<String, DataValue>(receiveEvents.get(0).vars);
			evVars.put("from index", new DataValueFloat(0));
			NodeInput node0 = new NodeInput(170, 100, "Event Data").setVars(evVars);
			ctrl_press.addNode(node0);
			NodeGetVar node1 = new NodeGetVar(170, 150, this).setData("position", false);
			ctrl_press.addNode(node1);
			NodeConditional node2 = new NodeConditional(230, 110);
			if (node0.outputs.size() > 1) {
				node2.inputs.get(0).setData(node0, 1, true);
			} else {
				node2.inputs.get(0).setData(node0, 0, true);
			}
			node2.inputs.get(1).setDefault(new DataValueFloat(-10F));
			node2.inputs.get(2).setDefault(new DataValueFloat(10F));
			ctrl_press.addNode(node2);
			NodeMath node3 = new NodeMath(290, 130).setData(Operation.ADD);
			node3.inputs.get(0).setData(node2, 0, true);
			node3.inputs.get(1).setData(node1, 0, true);
			ctrl_press.addNode(node3);
			NodeSetVar node5 = new NodeSetVar(350, 130, this).setData("position", false);
			node5.inputs.get(0).setData(node3, 0, true);
			ctrl_press.addNode(node5);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
	}
}
