package com.ntmcursed.controlpanel.addon.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeDropdown;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.NodeOutput;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.net.CursedSoundNames;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeSounder extends NodeOutput {

	public NodeSnd snd = NodeSnd.BUTTON_ACCEPT;

	public enum NodeSnd {
		BUTTON_ACCEPT(CursedSoundNames.BUTTON_YES),
		BUTTON_DENY(CursedSoundNames.BUTTON_NO),
		BUTTON(CursedSoundNames.SB_WALL_BUTTON),
		CLICK_ACCEPT("gui.button.press"),
		CLICK_INVALID(CursedSoundNames.UI_BUTTON_INVALID),
		KEYPAD(CursedSoundNames.UI_BUTTON_KEYPAD),
		ARMED("hbm:weapon.fstbmbStart"),
		TIMER("hbm:weapon.fstbmbPing"),
		BLEEP("hbm:item.techBleep"),
		POP("hbm:item.techBoop"),
		SHUTDOWN("hbm:block.shutdown"),
		AZ_5(CursedSoundNames.AZ5);

		final String soundName;

		NodeSnd(String soundName) {
			this.soundName = soundName;
		}

		static NodeSnd getByName(String s) {
			for (NodeSnd value : NodeSnd.values()) {
				if (value.name().equals(s)) return value;
			}
			return null;
		}
	}

	public NodeSounder(float x, float y) {
		super(x, y);
		NodeDropdown sounds = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				NodeSnd selected = NodeSnd.getByName(s);
				if (selected != null) {
					snd = selected;
				}
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return snd.name();
			}
		});
		String[] list = new String[NodeSnd.values().length];
		for (int i = 0; i < list.length; i++) {
			list[i] = NodeSnd.values()[i].name();
		}
		Arrays.sort(list);
		sounds.list.addItems(list);
		otherElements.add(sounds);
		this.inputs.add(new NodeConnection("Volume", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0.5F)));
		this.inputs.add(new NodeConnection("Pitch", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(1)));
		recalcSize();
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		NodeSnd loaded = NodeSnd.getByName(tag.getString("sound"));
		if (loaded != null) {
			this.snd = loaded;
		}
		super.readFromNBT(tag, sys);
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "sounder");
		tag.setString("sound", snd.name());
		return super.writeToNBT(tag, sys);
	}

	@Override
	public DataValue evaluate(int idx) {
		return null;
	}

	@Override
	public boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> positions) {
		World world = from.getControlWorld();
		if (world == null) return false;

		float volume = MathHelper.clamp_float(inputs.get(0).evaluate().getNumber(), 0.0F, 10.0F);
		float pitch = MathHelper.clamp_float(inputs.get(1).evaluate().getNumber(), 0.5F, 2.0F);
		BlockPos pos = from.getControlPos();
		world.playSoundEffect(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, snd.soundName, volume, pitch);
		return false;
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorOutput;
	}

	@Override
	public String getDisplayName() {
		return "Play Sound";
	}
}
