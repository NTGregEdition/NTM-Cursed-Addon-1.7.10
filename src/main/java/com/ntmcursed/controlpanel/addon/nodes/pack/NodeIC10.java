package com.ntmcursed.controlpanel.addon.nodes.pack;

import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.NodeButton;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.ic10.IC10;
import com.ntmcursed.controlpanel.ic10.IC10State;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueComposite;
import net.minecraft.nbt.NBTTagCompound;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class NodeIC10 extends Node {

	public Control ctrl;
	public ArrayList<ArrayList<Object>> instructions = new ArrayList<ArrayList<Object>>();
	public IC10State state;
	public NodeButton editButton;

	public NodeIC10(float x, float y, Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;
		this.instructions.add(new ArrayList<Object>());
		this.state = new IC10State(this);
		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.COMPOSITE, new DataValueComposite()));
		this.editButton = new NodeButton("Edit Code", this, otherElements.size());
		this.otherElements.add(this.editButton);
		this.inputs.add(new NodeConnection("Input", this, inputs.size(), true, DataType.COMPOSITE, new DataValueComposite()));
		evalCache = new DataValue[1];
		recalcSize();
	}

	public NodeIC10(float x, float y) {
		this(x, y, null);
	}

	public void resetState() {
		this.state = new IC10State(this);
	}

	@Override
	public DataValue evaluate(int idx) {
		if (!cacheValid) {
			cacheValid = true;
			state.update();
			evalCache[0] = state.output;
		}
		return evalCache[0];
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorComposite;
	}

	@Override
	public String getDisplayName() {
		return "IC10";
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_ic10");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < instructions.size(); i++) {
			if (i > 0) sb.append('\n');
			sb.append(IC10.lineToString(instructions.get(i)));
		}
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			GZIPOutputStream gos = new GZIPOutputStream(baos);
			gos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
			gos.close();
			tag.setByteArray("instructions", baos.toByteArray());
		} catch (IOException e) {
			e.printStackTrace();
		}
		tag.setTag("state", state.serialize());
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		if (sys != null && sys.parent != null) {
			this.ctrl = sys.parent;
		}
		instructions.clear();
		if (tag.hasKey("instructions")) {
			byte[] data = tag.getByteArray("instructions");
			try {
				ByteArrayInputStream bais = new ByteArrayInputStream(data);
				GZIPInputStream gis = new GZIPInputStream(bais);
				ByteArrayOutputStream out = new ByteArrayOutputStream();
				byte[] buffer = new byte[4096];
				int read;
				while ((read = gis.read(buffer)) != -1) {
					out.write(buffer, 0, read);
				}
				gis.close();
				String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
				String[] lines = text.split("\n", -1);
				for (String line : lines) {
					instructions.add(IC10.parseLine(line));
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		if (instructions.isEmpty()) {
			instructions.add(new ArrayList<Object>());
		}
		state = new IC10State(this);
		if (tag.hasKey("state")) {
			state.deserialize(tag.getCompoundTag("state"));
		}
		super.readFromNBT(tag, sys);
	}
}
