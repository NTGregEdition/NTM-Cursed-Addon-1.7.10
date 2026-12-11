package com.ntmcursed.controlpanel.ic10;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Instruction;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Type;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueComposite;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class IC10State {

	public static final int register_sp = -1;
	public static final int register_ra = -2;

	public final NodeIC10 node;

	public int line = 0;
	public int yield = 0;
	public String error = null;
	public boolean compiled = false;

	public Object[] stack = new Object[CursedConfig.ic10maxstack];
	public Map<Integer, Object> register = new HashMap<Integer, Object>();
	public Map<String, Object> labels = new HashMap<String, Object>();
	public Map<String, String> aliases = new HashMap<String, String>();
	public DataValueComposite output = new DataValueComposite();
	public Map<String, String> pulseQueue = new HashMap<String, String>();

	public IC10State(NodeIC10 node) {
		this.node = node;
		this.register.put(register_sp, 0D);
		this.register.put(register_ra, 0D);
	}

	@Nullable
	public World getControlWorld() {
		if (node.ctrl != null && node.ctrl.panel != null && node.ctrl.panel.parent != null) {
			return node.ctrl.panel.parent.getControlWorld();
		}
		return null;
	}

	@Nullable
	public BlockPos getControlPos() {
		if (node.ctrl != null && node.ctrl.panel != null && node.ctrl.panel.parent != null) {
			return node.ctrl.panel.parent.getControlPos();
		}
		return null;
	}

	private static void writeObjectTag(NBTTagCompound target, String key, Object value) {
		if (value instanceof Double) {
			target.setTag(key, new NBTTagDouble((Double) value));
		} else if (value instanceof Integer) {
			target.setTag(key, new NBTTagInt((Integer) value));
		} else if (value instanceof Number) {
			target.setTag(key, new NBTTagDouble(((Number) value).doubleValue()));
		} else if (value instanceof String) {
			target.setTag(key, new NBTTagString((String) value));
		}
	}

	@Nullable
	private static Object readObjectTag(NBTTagCompound source, String key) {
		NBTBase base = source.getTag(key);
		if (base instanceof NBTTagDouble) {
			return ((NBTTagDouble) base).func_150286_g();
		} else if (base instanceof NBTTagInt) {
			return ((NBTTagInt) base).func_150287_d();
		} else if (base instanceof NBTTagString) {
			return ((NBTTagString) base).func_150285_a_();
		}
		return null;
	}

	public NBTTagCompound serialize() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setInteger("line", line);
		tag.setInteger("yield", yield);
		if (error != null) {
			tag.setString("error", error);
		}
		tag.setBoolean("compiled", compiled);

		NBTTagCompound regs = new NBTTagCompound();
		for (Entry<Integer, Object> entry : register.entrySet()) {
			writeObjectTag(regs, Integer.toString(entry.getKey()), entry.getValue());
		}
		tag.setTag("regs", regs);

		NBTTagCompound stacks = new NBTTagCompound();
		for (int i = 0; i < stack.length; i++) {
			if (stack[i] != null) {
				writeObjectTag(stacks, Integer.toString(i), stack[i]);
			}
		}
		tag.setTag("stacks", stacks);

		NBTTagCompound lbls = new NBTTagCompound();
		for (Entry<String, Object> entry : labels.entrySet()) {
			writeObjectTag(lbls, entry.getKey(), entry.getValue());
		}
		tag.setTag("labels", lbls);

		NBTTagCompound aliasTag = new NBTTagCompound();
		for (Entry<String, String> entry : aliases.entrySet()) {
			aliasTag.setString(entry.getKey(), entry.getValue());
		}
		tag.setTag("aliases", aliasTag);

		tag.setTag("output", output.writeToNBT());

		NBTTagCompound pulse = new NBTTagCompound();
		for (Entry<String, String> entry : pulseQueue.entrySet()) {
			pulse.setString(entry.getKey(), entry.getValue());
		}
		tag.setTag("pulseQueue", pulse);
		return tag;
	}

	@SuppressWarnings("unchecked")
	public void deserialize(NBTTagCompound tag) {
		line = tag.getInteger("line");
		yield = tag.getInteger("yield");
		error = tag.hasKey("error") ? tag.getString("error") : null;
		compiled = tag.getBoolean("compiled");

		register.clear();
		register.put(register_sp, 0D);
		register.put(register_ra, 0D);
		NBTTagCompound regs = tag.getCompoundTag("regs");
		for (String key : (Set<String>) regs.func_150296_c()) {
			Integer idx = tonumber(key);
			Object val = readObjectTag(regs, key);
			if (idx != null && val != null) {
				register.put(idx, val);
			}
		}

		stack = new Object[CursedConfig.ic10maxstack];
		NBTTagCompound stacks = tag.getCompoundTag("stacks");
		for (String key : (Set<String>) stacks.func_150296_c()) {
			Integer idx = tonumber(key);
			Object val = readObjectTag(stacks, key);
			if (idx != null && idx >= 0 && idx < stack.length && val != null) {
				stack[idx] = val;
			}
		}

		labels.clear();
		NBTTagCompound lbls = tag.getCompoundTag("labels");
		for (String key : (Set<String>) lbls.func_150296_c()) {
			Object val = readObjectTag(lbls, key);
			if (val != null) {
				labels.put(key, val);
			}
		}

		aliases.clear();
		NBTTagCompound aliasTag = tag.getCompoundTag("aliases");
		for (String key : (Set<String>) aliasTag.func_150296_c()) {
			aliases.put(key, aliasTag.getString(key));
		}

		output = new DataValueComposite();
		if (tag.hasKey("output")) {
			output.readFromNBT(tag.getCompoundTag("output"));
		}

		pulseQueue.clear();
		NBTTagCompound pulse = tag.getCompoundTag("pulseQueue");
		for (String s : (Set<String>) pulse.func_150296_c()) {
			pulseQueue.put(s, pulse.getString(s));
		}
	}

	public void setRegister(int index, Object value) {
		if (index < -2 || index > CursedConfig.ic10maxregisters + 1) {
			error = "OutOfRegisterBounds";
		} else {
			register.put(index, value);
		}
	}

	public int getRegisterIndex(String str) {
		if (labels.containsKey(str)) {
			error = "IncorrectVariable";
			return 0;
		}
		String out = aliases.containsKey(str) ? aliases.get(str) : str;
		if (out.equals("sp")) return register_sp;
		if (out.equals("ra")) return register_ra;
		if (out.startsWith("r")) {
			Integer index = tonumber(out.substring(1));
			if (index == null) {
				error = "IncorrectVariable";
				return 0;
			} else if (index < 0 || index > CursedConfig.ic10maxregisters) {
				error = "OutOfRegisterBounds";
				return 0;
			}
			return index;
		} else {
			error = "IncorrectVariable";
			return 0;
		}
	}

	public Object getValue(String str) {
		if (labels.containsKey(str)) return labels.get(str);
		String out = aliases.get(str);
		if (out == null) return str;
		if (out.equals("sp")) return register.get(register_sp);
		if (out.equals("ra")) return register.get(register_ra);
		if (out.startsWith("r")) {
			Integer index = tonumber(out.substring(1));
			if (index == null) {
				error = "IncorrectVariable";
			} else if (index < 0 || index > CursedConfig.ic10maxregisters) {
				error = "OutOfRegisterBounds";
			}
		} else {
			return str;
		}
		return "";
	}

	public double getNumber(String str) {
		Object object = getValue(str);
		if (object instanceof Number) {
			return ((Number) object).doubleValue();
		} else if (object instanceof String) {
			String s = (String) object;
			Object v = s;
			if (labels.containsKey(s)) v = labels.get(s);
			if (aliases.containsKey(s)) s = aliases.get(s);
			if (s.equals("ra")) {
				v = register.get(register_ra);
			} else if (s.equals("sp")) {
				v = register.get(register_sp);
			} else if (s.startsWith("r")) {
				Integer idx = tonumber(s.substring(1));
				if (idx != null && idx >= 0 && idx <= CursedConfig.ic10maxregisters) {
					v = register.containsKey(idx) ? register.get(idx) : 0D;
				}
			}
			if (v instanceof String) {
				Double d = tonumberd((String) v);
				if (d == null) error = "IncorrectVariable";
				else return d;
			} else if (v instanceof Number) {
				return ((Number) v).doubleValue();
			} else {
				error = "IncorrectVariable";
			}
			return 0;
		} else {
			throw new LeafiaDevFlaw("what");
		}
	}

	public String input(String key) {
		DataValue value = node.inputs.get(0).evaluate();
		if (value instanceof DataValueComposite) {
			return ((DataValueComposite) value).getValueOf(key);
		}
		return "";
	}

	public void output(String key, String value) {
		output.setValueOf(key, value);
	}

	@Nullable
	static Integer tonumber(String s) {
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException ignored) {
			return null;
		}
	}

	@Nullable
	static Double tonumberd(String s) {
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException ignored) {
			return null;
		}
	}

	public static Object parseConstant(String s) {
		if (s.equals("ra")) return "ra";
		if (s.equals("sp")) return "sp";
		if (s.startsWith("r")) {
			Integer idx = tonumber(s.substring(1));
			if (idx != null && idx >= 0 && idx <= CursedConfig.ic10maxregisters) {
				return s;
			}
		}
		if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
			return s.substring(1, s.length() - 1);
		}
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public Object parseValue(String s) {
		if (labels.containsKey(s)) return labels.get(s);
		if (aliases.containsKey(s)) s = aliases.get(s);
		if (s.equals("ra")) return register.get(register_ra);
		if (s.equals("sp")) return register.get(register_sp);
		if (s.startsWith("r")) {
			Integer idx = tonumber(s.substring(1));
			if (idx != null && idx >= 0 && idx <= CursedConfig.ic10maxregisters) {
				return register.containsKey(idx) ? register.get(idx) : "";
			}
		}
		if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
			return s.substring(1, s.length() - 1);
		}
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	void compile() {
		compiled = true;
		int ln = 0;
		for (ArrayList<Object> insn : node.instructions) {
			int args = 0;
			String mode = null;
			String name = null;
			for (Object o : insn) {
				if (o instanceof String) {
					String s = (String) o;
					if (s.equals("#")) break;
					args++;
					if (args == 1) {
						if (s.length() >= 2 && s.endsWith(":")) {
							String lbl = s.substring(0, s.length() - 1);
							if (!labels.containsKey(lbl)) {
								labels.put(lbl, ln);
							}
							break;
						} else if (s.equals("define")) {
							mode = "labels";
						} else if (s.equals("alias")) {
							mode = "aliases";
						}
					} else if (mode != null) {
						if (args == 2) {
							name = s;
						} else if (args == 3) {
							Object value = parseConstant(s);
							if (value == null) {
								error = "CompileError";
								return;
							}
							if (mode.equals("labels")) {
								labels.put(name, value);
							} else if (mode.equals("aliases")) {
								aliases.put(name, s);
							}
						}
					} else {
						break;
					}
				}
			}
			ln++;
		}
	}

	public void update() {
		if (!compiled) {
			compile();
		}
		if (error != null) return;

		for (Entry<String, String> entry : pulseQueue.entrySet()) {
			output.setValueOf(entry.getKey(), entry.getValue());
		}
		pulseQueue.clear();

		if (yield > 0) {
			yield--;
			if (yield > 0) {
				return;
			}
		}

		for (int i = 0; i < 128; i++) {
			if (yield > 0) break;
			if (line < 0 || line >= node.instructions.size()) {
				error = "OutOfInstructions";
				return;
			}
			ArrayList<Object> insn = node.instructions.get(line);
			line++;
			int args = 0;
			IC10Instruction insnType = null;
			Object[] pack = null;
			for (Object o : insn) {
				if (o instanceof String) {
					String s = (String) o;
					if (s.equals("#")) break;
					args++;
					if (args == 1) {
						if (s.endsWith(":")) break;
						if (s.equals("define")) break;
						insnType = IC10.instructions.get(s);
						if (insnType == null) {
							error = "UnrecognizedInstruction";
							return;
						}
						pack = new Object[insnType.args.size()];
					} else {
						if (args - 2 >= insnType.args.size()) {
							error = "IncorrectArgumentCount";
							return;
						}
						Object value = s;
						IC10Type argType = insnType.args.get(args - 2).type;
						if (argType != IC10Type.REGISTER && argType != IC10Type.NAME) {
							value = parseValue(s);
							if (value == null) {
								error = "IncorrectVariable";
								return;
							}
							if (argType == IC10Type.NUMBER || argType == IC10Type.INTEGER) {
								if (value instanceof String) {
									String vs = (String) value;
									if (vs.isEmpty()) {
										value = 0D;
									} else {
										try {
											value = Double.parseDouble(vs);
										} catch (NumberFormatException e) {
											error = "IncorrectVariable";
											return;
										}
									}
								}
								if (argType == IC10Type.INTEGER) {
									if (value instanceof Double) {
										Double vd = (Double) value;
										if (vd.intValue() != vd.doubleValue()) {
											error = "IncorrectVariable";
											return;
										}
										value = vd.intValue();
									}
								}
							}
						} else if (argType == IC10Type.REGISTER) {
							value = getRegisterIndex(s);
							if (error != null) return;
						}
						if (argType == IC10Type.NAME || argType == IC10Type.STRING) {
							if (!(value instanceof String)) {
								value = value.toString();
							}
						}
						if (value instanceof Integer && argType == IC10Type.NUMBER) {
							value = ((Integer) value).doubleValue();
						}
						pack[args - 2] = value;
					}
				}
			}
			if (insnType != null) {
				if (args - 2 < insnType.args.size() - 1) {
					error = "IncorrectArgumentCount";
					return;
				}
				try {
					insnType.function.accept(this, pack);
				} catch (Exception e) {
					error = "InternalError (See minecraft logs)";
					System.out.println("IC10 ERROR: " + e.getMessage());
					System.out.println("\tInstruction: " + IC10.instructionNames.get(insnType));
					System.out.println("\tLine: " + (line - 1));
					if (pack != null) {
						for (Object object : pack) {
							System.out.println(object + " (" + (object != null ? object.getClass().getSimpleName() : "null") + ")");
						}
					}
					e.printStackTrace();
					return;
				}
			}
		}
	}
}
