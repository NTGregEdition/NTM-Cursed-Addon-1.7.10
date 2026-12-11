package com.ntmcursed.controlpanel;

import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlPanelUpdatePacket.VarUpdate;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector4f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ControlPanel {

	public IControllable parent;
	public List<Control> controls = new ArrayList<Control>();
	public List<VarUpdate> changedVars = new ArrayList<VarUpdate>();
	public Map<String, DataValue> globalVars = new LinkedHashMap<String, DataValue>();
	public Map<String, DataValue> globalVarsPrev = new LinkedHashMap<String, DataValue>();

	@SideOnly(Side.CLIENT)
	public Matrix4f transform;
	@SideOnly(Side.CLIENT)
	public Matrix4f inv_transform;

	public float height;
	public float angle; // RADIANS
	public float a_off;
	public float b_off;
	public float c_off;
	public float d_off;

	public ControlPanel(IControllable parent, float height, float angle, float a_off, float b_off, float c_off, float d_off) {
		this.parent = parent;
		this.height = height;
		this.angle = angle;
		this.a_off = a_off;
		this.b_off = b_off;
		this.c_off = c_off;
		this.d_off = d_off;
	}

	@SideOnly(Side.CLIENT)
	public ControlPanel setTransform(Matrix4f transform) {
		this.transform = transform;
		inv_transform = new Matrix4f();
		Matrix4f.invert(transform, inv_transform);
		return this;
	}

	@SideOnly(Side.CLIENT)
	public void render() {
		for (Control c : controls) {
			float width = c.getSize()[0];
			float length = c.getSize()[1];
			GL11.glPushMatrix();
			GL11.glTranslatef(((width > 1 ? Math.abs(1 - width) / 2 : (width - 1) / 2)), 0, ((length > 1) ? Math.abs(1 - length) / 2 : (length - 1) / 2));
			c.render();
			GL11.glPopMatrix();
		}
	}

	public void update() {
		World w = parent.getControlWorld();
		if (w != null && !w.isRemote) {
			changedVars.clear();
			crossCheckVars(-1, globalVars, globalVarsPrev);
			for (int i = 0; i < controls.size(); i++) {
				Control c = controls.get(i);
				crossCheckVars(i, c.vars, c.varsPrev);
			}
		}
	}

	public void crossCheckVars(int idx, Map<String, DataValue> vars, Map<String, DataValue> varsPrev) {
		for (String s : vars.keySet()) {
			if (!varsPrev.containsKey(s)) {
				changedVars.add(new VarUpdate(idx, s, vars.get(s).copy()));
			}
		}
		for (String s : varsPrev.keySet()) {
			if (!vars.containsKey(s)) {
				changedVars.add(new VarUpdate(idx, s, null));
			} else if (!varsPrev.get(s).equals(vars.get(s))) {
				changedVars.add(new VarUpdate(idx, s, vars.get(s).copy()));
			}
		}
		varsPrev.clear();
		for (Entry<String, DataValue> entry : vars.entrySet()) {
			varsPrev.put(entry.getKey(), entry.getValue().copy());
		}
	}

	public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
		NBTTagCompound globalVars = new NBTTagCompound();
		for (Entry<String, DataValue> e : this.globalVars.entrySet()) {
			globalVars.setTag(e.getKey(), e.getValue().writeToNBT());
		}

		NBTTagCompound controls = new NBTTagCompound();
		for (int i = 0; i < this.controls.size(); i++) {
			controls.setTag("control" + i, this.controls.get(i).writeToNBT(new NBTTagCompound()));
		}

		nbt.setTag("globalvars", globalVars);
		nbt.setTag("controls", controls);
		nbt.setFloat("height", height);
		nbt.setFloat("angle", angle);
		nbt.setFloat("a_offset", a_off);
		nbt.setFloat("b_offset", b_off);
		nbt.setFloat("c_offset", c_off);
		nbt.setFloat("d_offset", d_off);
		return nbt;
	}

	@SuppressWarnings("unchecked")
	public void readFromNBT(NBTTagCompound tag) {
		this.globalVars.clear();
		this.controls.clear();
		NBTTagCompound globalVars = tag.getCompoundTag("globalvars");
		for (String k : (Set<String>) globalVars.func_150296_c()) {
			NBTBase base = globalVars.getTag(k);
			DataValue val = DataValue.newFromNBT(base);
			if (val != null) {
				this.globalVars.put(k, val);
			}
		}

		NBTTagCompound controls = tag.getCompoundTag("controls");
		for (int i = 0; i < controls.func_150296_c().size(); i++) {
			NBTTagCompound ct = controls.getCompoundTag("control" + i);
			this.controls.add(readControl(ct));
		}

		height = tag.getFloat("height");
		angle = tag.getFloat("angle");
		a_off = tag.getFloat("a_offset");
		b_off = tag.getFloat("b_offset");
		c_off = tag.getFloat("c_offset");
		d_off = tag.getFloat("d_offset");
	}

	public Control readControl(NBTTagCompound tag) {
		String registryName = tag.getString("name");
		Control control = ControlRegistry.getNew(registryName, this);
		if (control == null) {
			return new UnknownControl(this, tag);
		}

		try {
			control.applyConfigs(readControlDataMap(tag.getCompoundTag("configs"), "config", registryName));
			control.readFromNBT(tag);
		} catch (Exception x) {
			MainRegistry.logger.error("Failed to deserialize control '{}', preserving raw NBT placeholder", registryName, x);
			return new UnknownControl(this, tag);
		}
		return control;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, DataValue> readControlDataMap(NBTTagCompound tag, String kind, String registryName) {
		Map<String, DataValue> values = new LinkedHashMap<String, DataValue>();
		for (String key : (Set<String>) tag.func_150296_c()) {
			DataValue value = DataValue.newFromNBT(tag.getTag(key));
			if (value == null) {
				throw new IllegalStateException("Failed to deserialize " + kind + " '" + key + "' for control '" + registryName + "'");
			}
			values.put(key, value);
		}
		return values;
	}

	public Control cloneControl(Control source) {
		return readControl(source.writeToNBT(new NBTTagCompound()));
	}

	public void receiveEvent(BlockPos from, ControlEvent evt) {
		TileEntityControlPanel redstonePanel = parent instanceof TileEntityControlPanel ? (TileEntityControlPanel) parent : null;
		if (redstonePanel != null) {
			redstonePanel.beginRedstoneOutputCollection();
		}
		try {
			for (Control c : controls) {
				String tag = "";
				int fromIndex = -1;
				int i = 0;
				for (Entry<String, BlockPos> entry : c.taggedLinks.entrySet()) {
					if (entry.getValue().equals(from)) {
						tag = entry.getKey();
						fromIndex = i;
						break;
					}
					i++;
				}
				if (fromIndex != -1 || parent.getControlPos().equals(from)) {
					evt.setVar("tag", tag);
					evt.setVar("from index", fromIndex);
					c.receiveEvent(evt);
				}
			}
		} finally {
			if (redstonePanel != null) {
				redstonePanel.finishRedstoneOutputCollection();
			}
		}
	}

	public void receiveDirectEvent(Control control, ControlEvent evt) {
		if (control == null) {
			return;
		}
		TileEntityControlPanel redstonePanel = parent instanceof TileEntityControlPanel ? (TileEntityControlPanel) parent : null;
		if (redstonePanel != null) {
			redstonePanel.beginRedstoneOutputCollection();
		}
		try {
			evt.setVar("tag", "");
			control.receiveEvent(evt);
		} finally {
			if (redstonePanel != null) {
				redstonePanel.finishRedstoneOutputCollection();
			}
		}
	}

	public DataValue getVar(String name) {
		DataValue val = globalVars.get(name);
		return val != null ? val : new DataValueFloat(0);
	}

	@SideOnly(Side.CLIENT)
	public Control getSelectedControl(Vec3 pos, Vec3 direction) {
		if (inv_transform == null) return null;
		BlockPos blockPos = parent.getControlPos();
		Vector4f localPos = new Vector4f((float) pos.xCoord - blockPos.getX(), (float) pos.yCoord - blockPos.getY(), (float) pos.zCoord - blockPos.getZ(), 1);
		Vector4f localDir = new Vector4f((float) direction.xCoord, (float) direction.yCoord, (float) direction.zCoord, 0);

		Matrix4f.transform(inv_transform, localPos, localPos);
		Matrix4f.transform(inv_transform, localDir, localDir);
		Vec3 start = Vec3.createVectorHelper(localPos.x, localPos.y, localPos.z);
		localDir.scale(5.5F);
		Vec3 end = Vec3.createVectorHelper(localPos.x + localDir.x, localPos.y + localDir.y, localPos.z + localDir.z);
		double dist = Double.MAX_VALUE;
		Control ctrl = null;
		for (Control c : controls) {
			AxisAlignedBB bb = c.getBoundingBox();
			if (bb != null) {
				MovingObjectPosition r = bb.calculateIntercept(start, end);
				if (r != null && r.typeOfHit != MovingObjectType.MISS) {
					double newDist = r.hitVec.squareDistanceTo(start);
					if (newDist < dist) {
						dist = newDist;
						ctrl = c;
					}
				}
			}
		}
		return ctrl;
	}

	public static float getSlopeHeightFromZ(float z, float height, float angle) {
		double halfH = 0.5 * Math.tan(angle);
		return (float) ((height - halfH) + Math.tan(angle) * z);
	}
}
