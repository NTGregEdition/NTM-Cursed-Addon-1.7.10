package com.ntmcursed.controlpanel.ic10;

import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.tileentity.network.RTTYSystem.RTTYChannel;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.llib.math.MathLeafia;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiConsumer;

public class IC10 {

	public static void init() {
		rebuildInsnTable();
	}

	public enum IC10Type {
		REGISTER, NAME, NUMBER, INTEGER, STRING, ANY
	}

	public static class IC10Argument {
		public final String name;
		public final IC10Type type;

		public IC10Argument(String name, IC10Type type) {
			this.name = name;
			this.type = type;
		}
	}

	public static class IC10Instruction {
		public final List<IC10Argument> args;
		public final BiConsumer<IC10State, Object[]> function;
		public final String[] desc;

		public IC10Instruction(List<IC10Argument> args, BiConsumer<IC10State, Object[]> function, String... desc) {
			this.args = args;
			this.function = function;
			this.desc = desc;
		}
	}

	public static List<IC10Argument> args(Object... a) {
		List<IC10Argument> list = new ArrayList<IC10Argument>();
		for (int i = 0; i + 1 < a.length; i += 2) {
			list.add(new IC10Argument((String) a[i], (IC10Type) a[i + 1]));
		}
		return list;
	}

	public static IC10Instruction make(List<IC10Argument> args, BiConsumer<IC10State, Object[]> function, String... desc) {
		return new IC10Instruction(args, function, desc);
	}

	public static Map<String, Object> map(Object... entries) {
		Map<String, Object> m = new LinkedHashMap<String, Object>();
		for (int i = 0; i + 1 < entries.length; i += 2) {
			m.put((String) entries[i], entries[i + 1]);
		}
		return m;
	}

	public static final Map<String, Object> insn_def;
	public static final Map<String, IC10Instruction> instructions = new LinkedHashMap<String, IC10Instruction>();
	public static final Map<IC10Instruction, String> instructionNames = new HashMap<IC10Instruction, String>();
	public static final Map<IC10Instruction, String> category = new HashMap<IC10Instruction, String>();

	@SuppressWarnings("unchecked")
	private static void iter(Map<String, Object> map, String path) {
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			if (entry.getValue() instanceof Map<?, ?>) {
				iter((Map<String, Object>) entry.getValue(), path.isEmpty() ? entry.getKey() : path + "/" + entry.getKey());
			} else {
				IC10Instruction insn = (IC10Instruction) entry.getValue();
				instructions.put(entry.getKey(), insn);
				instructionNames.put(insn, entry.getKey());
				category.put(insn, path);
			}
		}
	}

	public static void rebuildInsnTable() {
		instructions.clear();
		instructionNames.clear();
		category.clear();
		iter(insn_def, "");
	}

	public static String repeatSpaces(int count) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < count; i++) {
			sb.append(' ');
		}
		return sb.toString();
	}

	public static ArrayList<Object> formatInstruction(ArrayList<Object> insn) {
		boolean isComment = false;
		int needle = 0;
		while (needle < insn.size()) {
			Object obj = insn.get(needle);
			if (isComment) {
				if (obj instanceof Number) {
					obj = repeatSpaces(((Number) obj).intValue());
					insn.set(needle, obj);
				}
				if (needle > 0 && !insn.get(needle - 1).equals("#")) {
					insn.set(needle - 1, insn.get(needle - 1).toString() + obj.toString());
					insn.remove(needle);
				} else {
					needle++;
				}
			} else if (obj.toString().startsWith("#")) {
				isComment = true;
				String str = obj.toString();
				if (str.length() > 1) {
					insn.add(needle + 1, str.substring(1));
					insn.set(needle, "#");
				}
				needle++;
			} else {
				if (obj instanceof String) {
					String s = (String) obj;
					int spaceStart = s.indexOf(' ');
					if (spaceStart != -1) {
						int spaceEnd = spaceStart;
						while (spaceEnd + 1 < s.length() && s.charAt(spaceEnd + 1) == ' ') {
							spaceEnd++;
						}
						int spaces = 1 + spaceEnd - spaceStart;
						String subA = s.substring(0, spaceStart);
						String subB = s.substring(spaceEnd + 1);
						insn.set(needle, subA);
						insn.add(needle + 1, spaces);
						insn.add(needle + 2, subB);
						obj = insn.get(needle);
					}
				}
				if ("".equals(obj) || Integer.valueOf(0).equals(obj)) {
					insn.remove(needle);
				} else {
					if (needle == 0) {
						needle++;
					} else {
						Object prev = insn.get(needle - 1);
						if (prev instanceof Number && obj instanceof Number) {
							insn.set(needle - 1, ((Number) prev).intValue() + ((Number) obj).intValue());
							insn.remove(needle);
						} else if (prev instanceof String && obj instanceof String) {
							insn.set(needle - 1, (String) prev + (String) obj);
							insn.remove(needle);
						} else {
							needle++;
						}
					}
				}
			}
		}
		return insn;
	}

	public static String lineToString(List<Object> insn) {
		StringBuilder builder = new StringBuilder();
		for (Object object : insn) {
			if (object instanceof Number) {
				int count = ((Number) object).intValue();
				for (int i = 0; i < count; i++) {
					builder.append(' ');
				}
			} else if (object instanceof String) {
				builder.append((String) object);
			}
		}
		return builder.toString();
	}

	public static ArrayList<Object> parseLine(String line) {
		ArrayList<Object> list = new ArrayList<Object>();
		if (line != null && !line.isEmpty()) {
			list.add(line);
		}
		return formatInstruction(list);
	}

	public static IC10Instruction define = make(
			args("name", IC10Type.NAME, "num", IC10Type.NUMBER),
			new BiConsumer<IC10State, Object[]>() {
				@Override
				public void accept(IC10State env, Object[] args) {
				}
			},
			"Creates a label that will be replaced",
			"throughout the program with the provided value."
	);

	static boolean equals(Object a, Object b) {
		if (a == null) {
			return b == null;
		}
		if (a instanceof Number && b instanceof String) {
			Double numB = tonumberd((String) b);
			if (numB != null && ((Number) a).doubleValue() == numB.doubleValue()) {
				return true;
			}
		}
		if (a instanceof String && b instanceof Number) {
			Double numA = tonumberd((String) a);
			if (numA != null && ((Number) b).doubleValue() == numA.doubleValue()) {
				return true;
			}
		}
		if (a instanceof Number && b instanceof Number) {
			if (((Number) a).doubleValue() == ((Number) b).doubleValue()) {
				return true;
			}
		}
		return a.equals(b);
	}

	@Nullable
	static Double tonumberd(String s) {
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException ignored) {
			return null;
		}
	}

	private static double asDouble(Object o) {
		return ((Number) o).doubleValue();
	}

	private static int asInt(Object o) {
		return ((Number) o).intValue();
	}

	private static Object readVarValue(DataValue var) {
		if (var == null) return "< ERROR >";
		switch (var.getType()) {
			case ENUM:
				return "< ENUM >";
			case NUMBER:
				return (double) var.getNumber();
			case STRING:
				return var.toString();
			case COMPOSITE:
				return "< PACKED >";
			default:
				return "< ERROR >";
		}
	}

	static {
		insn_def = map(
				"Setup", map(
						"alias", make(
								args("name", IC10Type.NAME, "target", IC10Type.REGISTER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
									}
								},
								"Labels register with name."
						)
				),
				"l", make(
						args("register", IC10Type.REGISTER, "key", IC10Type.STRING),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								String value = env.input((String) args[1]);
								env.setRegister(asInt(args[0]), value);
							}
						},
						"Register = value of key in Input"
				),
				"ln", make(
						args("register", IC10Type.REGISTER, "key", IC10Type.STRING),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								String value = env.input((String) args[1]);
								Double num = tonumberd(value);
								env.setRegister(asInt(args[0]), num != null ? num : -1D);
							}
						},
						"Register = value of key in Input as a number",
						"-1 if invalid"
				),
				"s", make(
						args("key", IC10Type.STRING, "a", IC10Type.STRING),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.output((String) args[0], (String) args[1]);
							}
						},
						"Value of key in Output = a"
				),
				"pulse", make(
						args("key", IC10Type.STRING, "a", IC10Type.STRING, "b", IC10Type.STRING),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.output((String) args[0], (String) args[1]);
								env.pulseQueue.put((String) args[0], (String) args[2]);
							}
						},
						"Value of key in Output = a for 1 tick, then b"
				),
				"Math", map(
						"rand", make(
								args("register", IC10Type.REGISTER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										World w = env.getControlWorld();
										env.setRegister(asInt(args[0]), w != null ? w.rand.nextDouble() : Math.random());
									}
								},
								"Register = A random decimal value between 0 and 1"
						),
						"Operators", map(
								"move", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.ANY),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), args[1]);
											}
										},
										"Register = a"
								),
								"add", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) + asDouble(args[2]));
											}
										},
										"Register = a + b"
								),
								"sub", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) - asDouble(args[2]));
											}
										},
										"Register = a - b"
								),
								"mul", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) * asDouble(args[2]));
											}
										},
										"Register = a * b"
								),
								"div", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) / asDouble(args[2]));
											}
										},
										"Register = a / b"
								),
								"mod", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), MathLeafia.positiveModulo(asDouble(args[1]), asDouble(args[2])));
											}
										},
										"Register = a mod b (positive modulo)"
								),
								"pow", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.pow(asDouble(args[1]), asDouble(args[2])));
											}
										},
										"Register = a ^ b"
								)
						),
						"Advanced", map(
								"sqrt", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.sqrt(asDouble(args[1])));
											}
										},
										"Register = square root of a"
								),
								"exp", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.exp(asDouble(args[1])));
											}
										},
										"Register = exp(a)"
								),
								"log", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.log(asDouble(args[1])));
											}
										},
										"Register = log(a)"
								)
						),
						"Utility", map(
								"max", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.max(asDouble(args[1]), asDouble(args[2])));
											}
										},
										"Register = max of a or b"
								),
								"min", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.min(asDouble(args[1]), asDouble(args[2])));
											}
										},
										"Register = min of a or b"
								),
								"floor", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), (double) (int) Math.floor(asDouble(args[1])));
											}
										},
										"Register = largest integer less than or equal a"
								),
								"ceil", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), (double) (int) Math.ceil(asDouble(args[1])));
											}
										},
										"Register = smallest integer greater than or equal a"
								),
								"round", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), (double) (int) Math.round(asDouble(args[1])));
											}
										},
										"Register = a rounded to nearest integer"
								)
						),
						"Trigonometry", map(
								"sin", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.sin(asDouble(args[1])));
											}
										},
										"Returns the sine of the specified angle (radians)"
								),
								"asin", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.asin(asDouble(args[1])));
											}
										},
										"Returns the angle (radians) whos sine is the specified value"
								),
								"cos", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.cos(asDouble(args[1])));
											}
										},
										"Returns the cosine of the specified angle (radians)"
								),
								"acos", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.acos(asDouble(args[1])));
											}
										},
										"Returns the angle (radians) whos cosine is the specified value"
								),
								"tan", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.tan(asDouble(args[1])));
											}
										},
										"Returns the tangent of the specified angle (radians)"
								),
								"atan", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.atan(asDouble(args[1])));
											}
										},
										"Returns the angle (radians) whos tangent is the specified value"
								),
								"atan2", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), Math.atan2(asDouble(args[1]), asDouble(args[2])));
											}
										},
										"Returns the angle (radians) whose tangent is the",
										"quotient of two specified values: a (y) and b (x)"
								)
						)
				),
				"String", map(
						"concat", make(
								args("register", IC10Type.REGISTER, "a", IC10Type.ANY, "b", IC10Type.ANY),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										env.setRegister(asInt(args[0]), String.valueOf(args[1]) + String.valueOf(args[2]));
									}
								},
								"Register = a + b (as string)"
						),
						"substr", make(
								args("register", IC10Type.REGISTER, "a", IC10Type.ANY, "b", IC10Type.INTEGER, "c", IC10Type.INTEGER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										String s = String.valueOf(args[1]);
										int start = asInt(args[2]);
										int end = asInt(args[3]);
										if (start < 0) start = s.length() - Math.abs(start);
										else start = Math.max(0, start - 1);
										if (end < 0) end = s.length() - Math.abs(end) + 1;
										try {
											s = s.substring(start, end);
										} catch (IndexOutOfBoundsException e) {
											s = "ERROR";
										}
										env.setRegister(asInt(args[0]), s);
									}
								},
								"Register = a substring beginning",
								"at b and ending at c"
						)
				),
				"Conditionals", map(
						"Register", map(
								"seq", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.ANY, "b", IC10Type.ANY),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), IC10.equals(args[1], args[2]) ? 1D : 0D);
											}
										},
										"Register = 1 if a == b, otherwise 0"
								),
								"seqz", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) == 0 ? 1D : 0D);
											}
										},
										"Register = 1 if a == 0, otherwise 0"
								),
								"sne", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.ANY, "b", IC10Type.ANY),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), !IC10.equals(args[1], args[2]) ? 1D : 0D);
											}
										},
										"Register = 1 if a != b, otherwise 0"
								),
								"snez", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) != 0 ? 1D : 0D);
											}
										},
										"Register = 1 if a != 0, otherwise 0"
								),
								"sgt", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) > asDouble(args[2]) ? 1D : 0D);
											}
										},
										"Register = 1 if a > b, otherwise 0"
								),
								"sgtz", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) > 0 ? 1D : 0D);
											}
										},
										"Register = 1 if a > 0, otherwise 0"
								),
								"sge", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) >= asDouble(args[2]) ? 1D : 0D);
											}
										},
										"Register = 1 if a >= b, otherwise 0"
								),
								"sgez", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) >= 0 ? 1D : 0D);
											}
										},
										"Register = 1 if a >= 0, otherwise 0"
								),
								"slt", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) < asDouble(args[2]) ? 1D : 0D);
											}
										},
										"Register = 1 if a < b, otherwise 0"
								),
								"sltz", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) < 0 ? 1D : 0D);
											}
										},
										"Register = 1 if a < 0, otherwise 0"
								),
								"sle", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER, "b", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) <= asDouble(args[2]) ? 1D : 0D);
											}
										},
										"Register = 1 if a <= b, otherwise 0"
								),
								"slez", make(
										args("register", IC10Type.REGISTER, "a", IC10Type.NUMBER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												env.setRegister(asInt(args[0]), asDouble(args[1]) <= 0 ? 1D : 0D);
											}
										},
										"Register = 1 if a <= 0, otherwise 0"
								)
						),
						"Branch", map(
								"beq", make(
										args("a", IC10Type.ANY, "b", IC10Type.ANY, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (IC10.equals(args[0], args[1])) env.line = asInt(args[2]);
											}
										},
										"Branch to line c if a == b"
								),
								"beqz", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) == 0) env.line = asInt(args[1]);
											}
										},
										"Branch to line b if a == 0"
								),
								"bne", make(
										args("a", IC10Type.ANY, "b", IC10Type.ANY, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (!IC10.equals(args[0], args[1])) env.line = asInt(args[2]);
											}
										},
										"Branch to line c if a != b"
								),
								"bnez", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) != 0) env.line = asInt(args[1]);
											}
										},
										"Branch to line b if a != 0"
								),
								"bgt", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) > asDouble(args[1])) env.line = asInt(args[2]);
											}
										},
										"Branch to line c if a > b"
								),
								"bgtz", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) > 0) env.line = asInt(args[1]);
											}
										},
										"Branch to line b if a > 0"
								),
								"bge", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) >= asDouble(args[1])) env.line = asInt(args[2]);
											}
										},
										"Branch to line c if a >= b"
								),
								"bgez", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) >= 0) env.line = asInt(args[1]);
											}
										},
										"Branch to line b if a >= 0"
								),
								"blt", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) < asDouble(args[1])) env.line = asInt(args[2]);
											}
										},
										"Branch to line c if a < b"
								),
								"bltz", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) < 0) env.line = asInt(args[1]);
											}
										},
										"Branch to line b if a < 0"
								),
								"ble", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) <= asDouble(args[1])) env.line = asInt(args[2]);
											}
										},
										"Branch to line c if a <= b"
								),
								"blez", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) <= 0) env.line = asInt(args[1]);
											}
										},
										"Branch to line b if a <= 0"
								)
						),
						"Relative Branch", map(
								"breq", make(
										args("a", IC10Type.ANY, "b", IC10Type.ANY, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (IC10.equals(args[0], args[1])) env.line += asInt(args[2]);
											}
										},
										"Skip c lines if a == b"
								),
								"breqz", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) == 0) env.line += asInt(args[1]);
											}
										},
										"Skip b lines if a == 0"
								),
								"brne", make(
										args("a", IC10Type.ANY, "b", IC10Type.ANY, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (!IC10.equals(args[0], args[1])) env.line += asInt(args[2]);
											}
										},
										"Skip c lines if a != b"
								),
								"brnez", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) != 0) env.line += asInt(args[1]);
											}
										},
										"Skip b lines if a != 0"
								),
								"brgt", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) > asDouble(args[1])) env.line += asInt(args[2]);
											}
										},
										"Skip c lines if a > b"
								),
								"brgtz", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) > 0) env.line += asInt(args[1]);
											}
										},
										"Skip b lines if a > 0"
								),
								"brge", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) >= asDouble(args[1])) env.line += asInt(args[2]);
											}
										},
										"Skip c lines if a >= b"
								),
								"brgez", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) >= 0) env.line += asInt(args[1]);
											}
										},
										"Skip b lines if a >= 0"
								),
								"brlt", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) < asDouble(args[1])) env.line += asInt(args[2]);
											}
										},
										"Skip c lines if a < b"
								),
								"brltz", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) < 0) env.line += asInt(args[1]);
											}
										},
										"Skip b lines if a < 0"
								),
								"brle", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.NUMBER, "c", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) <= asDouble(args[1])) env.line += asInt(args[2]);
											}
										},
										"Skip c lines if a <= b"
								),
								"brlez", make(
										args("a", IC10Type.NUMBER, "b", IC10Type.INTEGER),
										new BiConsumer<IC10State, Object[]>() {
											@Override
											public void accept(IC10State env, Object[] args) {
												if (asDouble(args[0]) <= 0) env.line += asInt(args[1]);
											}
										},
										"Skip b lines if a <= 0"
								)
						)
				),
				"Stack", map(
						"push", make(
								args("a", IC10Type.ANY),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										int sp = (int) env.getNumber("sp");
										if (sp < 0 || sp >= CursedConfig.ic10maxstack || sp >= env.stack.length) {
											env.error = "StackOverflow";
											return;
										}
										env.stack[sp] = args[0];
										env.setRegister(IC10State.register_sp, (double) (sp + 1));
									}
								},
								"Pushes the value of a to the stack at sp and increments sp"
						),
						"pop", make(
								args("reg", IC10Type.REGISTER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										int sp = (int) env.getNumber("sp") - 1;
										env.setRegister(IC10State.register_sp, (double) sp);
										if (sp < 0 || sp >= env.stack.length) {
											env.error = "StackUnderflow";
											return;
										}
										env.setRegister(asInt(args[0]), env.stack[sp]);
									}
								},
								"Register = the value at the top of the stack and decrements sp"
						),
						"peek", make(
								args("reg", IC10Type.REGISTER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										int sp = (int) env.getNumber("sp");
										if (sp < 0 || sp >= env.stack.length) {
											env.error = "StackUnderflow";
											return;
										}
										env.setRegister(asInt(args[0]), env.stack[sp]);
									}
								},
								"Register = the value at the top of the stack"
						)
				),
				"j", make(
						args("a", IC10Type.INTEGER),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.line = asInt(args[0]);
							}
						},
						"Jump execution to line a"
				),
				"jr", make(
						args("a", IC10Type.INTEGER),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.line += asInt(args[0]);
							}
						},
						"Skip execution by a lines"
				),
				"jal", make(
						args("a", IC10Type.INTEGER),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.setRegister(IC10State.register_ra, (double) (env.line + 1));
								env.line = asInt(args[0]);
							}
						},
						"Jump execution to line a and store next line number in ra"
				),
				"yield", make(
						args(),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.yield = 10;
							}
						},
						"Pauses execution for 1 stationeers tick (= half a second)",
						"assuming this node is in the tick event"
				),
				"sleep", make(
						args("a", IC10Type.INTEGER),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							public void accept(IC10State env, Object[] args) {
								env.yield = asInt(args[0]);
							}
						},
						"Pauses execution for a minecraft ticks",
						"assuming this node is in the tick event"
				),
				"Redstone Over Radio", map(
						"lr", make(
								args("register", IC10Type.REGISTER, "frequency", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										World world = env.getControlWorld();
										if (world != null) {
											RTTYChannel chan = RTTYSystem.listen(world, (String) args[1]);
											if (chan != null && chan.signal != null) {
												env.setRegister(asInt(args[0]), String.valueOf(chan.signal));
												return;
											}
										}
										env.setRegister(asInt(args[0]), "");
									}
								},
								"Register = value from RoR signal with",
								"specified frequency (as string)"
						),
						"lnr", make(
								args("register", IC10Type.REGISTER, "frequency", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										World world = env.getControlWorld();
										if (world != null) {
											RTTYChannel chan = RTTYSystem.listen(world, (String) args[1]);
											if (chan != null && chan.signal instanceof String) {
												Double num = tonumberd((String) chan.signal);
												env.setRegister(asInt(args[0]), num != null ? num : -1D);
												return;
											}
										}
										env.setRegister(asInt(args[0]), 0D);
									}
								},
								"Register = value from RoR signal with",
								"specified frequency (as number)"
						),
						"sr", make(
								args("frequency", IC10Type.STRING, "a", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										World world = env.getControlWorld();
										if (world != null) {
											RTTYSystem.broadcast(world, (String) args[0], args[1]);
										}
									}
								},
								"RoR signal with specified frequency",
								"= a (as string)"
						),
						"snr", make(
								args("frequency", IC10Type.STRING, "a", IC10Type.INTEGER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										World world = env.getControlWorld();
										if (world != null) {
											RTTYSystem.broadcast(world, (String) args[0], String.valueOf(args[1]));
										}
									}
								},
								"RoR signal with specified frequency",
								"= a (as number)"
						)
				),
				"Variables", map(
						"llv", make(
								args("register", IC10Type.REGISTER, "name", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										if (env.node.ctrl == null) {
											env.setRegister(asInt(args[0]), "< ERROR >");
											return;
										}
										DataValue var = env.node.ctrl.getVar((String) args[1]);
										env.setRegister(asInt(args[0]), readVarValue(var));
									}
								},
								"Register =",
								"Local variable with specified name"
						),
						"lgv", make(
								args("register", IC10Type.REGISTER, "name", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										if (env.node.ctrl == null) {
											env.setRegister(asInt(args[0]), "< ERROR >");
											return;
										}
										DataValue var = env.node.ctrl.getGlobalVar((String) args[1]);
										env.setRegister(asInt(args[0]), readVarValue(var));
									}
								},
								"Register =",
								"Global variable with specified name"
						),
						"slv", make(
								args("name", IC10Type.STRING, "a", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										if (env.node.ctrl != null) {
											env.node.ctrl.vars.put((String) args[0], new DataValueString((String) args[1]));
										}
									}
								},
								"Local variable with specified name",
								"= a (as string)"
						),
						"snlv", make(
								args("name", IC10Type.STRING, "a", IC10Type.NUMBER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										if (env.node.ctrl != null) {
											env.node.ctrl.vars.put((String) args[0], new DataValueFloat((float) asDouble(args[1])));
										}
									}
								},
								"Local variable with specified name",
								"= a (as number)"
						),
						"sgv", make(
								args("name", IC10Type.STRING, "a", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										if (env.node.ctrl != null && env.node.ctrl.panel != null) {
											env.node.ctrl.panel.globalVars.put((String) args[0], new DataValueString((String) args[1]));
										}
									}
								},
								"Global variable with specified name",
								"= a (as string)"
						),
						"sngv", make(
								args("name", IC10Type.STRING, "a", IC10Type.NUMBER),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										if (env.node.ctrl != null && env.node.ctrl.panel != null) {
											env.node.ctrl.panel.globalVars.put((String) args[0], new DataValueFloat((float) asDouble(args[1])));
										}
									}
								},
								"Global variable with specified name",
								"= a (as number)"
						)
				),
				"print", make(
						args("a", IC10Type.STRING, "b", IC10Type.ANY),
						new BiConsumer<IC10State, Object[]>() {
							@Override
							@SuppressWarnings("unchecked")
							public void accept(IC10State env, Object[] args) {
								World world = env.getControlWorld();
								BlockPos pos = env.getControlPos();
								if (world == null || pos == null) return;
								String msg = args[1] != null ? args[1].toString() : "null";
								AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
										pos.getX(), pos.getY(), pos.getZ(),
										pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
								).expand(1.25D, 1.25D, 1.25D);
								List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(null, box);
								for (Entity entity : entities) {
									if (entity instanceof EntityPlayer) {
										((EntityPlayer) entity).addChatMessage(new ChatComponentText(EnumChatFormatting.GREEN + (String) args[0] + ": " + EnumChatFormatting.RESET + msg));
									}
								}
							}
						},
						"Sends message to players in 3x3x3 area",
						"in form of a: b"
				),
				"Querying", map(
						"query", make(
								args("register", IC10Type.REGISTER, "link", IC10Type.STRING, "property", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										DataValue var = null;
										String tag = (String) args[1];
										String property = (String) args[2];
										World world = env.getControlWorld();
										if (env.node.ctrl != null && world != null && env.node.ctrl.taggedLinks.containsKey(tag)) {
											BlockPos pos = env.node.ctrl.taggedLinks.get(tag);
											if (world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
												net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
												if (te instanceof IControllable) {
													var = ((IControllable) te).getQueryData().get(property);
												}
											}
										}
										env.setRegister(asInt(args[0]), readVarValue(var));
									}
								},
								"Register = property of linked machine"
						),
						"queryadd", make(
								args("register", IC10Type.REGISTER, "property", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										String property = (String) args[1];
										Double value = null;
										World world = env.getControlWorld();
										if (env.node.ctrl != null && world != null) {
											for (BlockPos pos : env.node.ctrl.taggedLinks.values()) {
												if (world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
													net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
													if (te instanceof IControllable) {
														DataValue dv = ((IControllable) te).getQueryData().get(property);
														if (dv instanceof DataValueFloat) {
															if (value == null) value = 0d;
															value += dv.getNumber();
														} else {
															value = null;
															break;
														}
													}
												}
											}
										}
										env.setRegister(asInt(args[0]), value == null ? "< ERROR >" : value);
									}
								},
								"Register = bulk query ADD with property"
						),
						"queryavg", make(
								args("register", IC10Type.REGISTER, "property", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										String property = (String) args[1];
										Double value = null;
										int div = 0;
										World world = env.getControlWorld();
										if (env.node.ctrl != null && world != null) {
											for (BlockPos pos : env.node.ctrl.taggedLinks.values()) {
												if (world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
													net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
													if (te instanceof IControllable) {
														DataValue dv = ((IControllable) te).getQueryData().get(property);
														if (dv instanceof DataValueFloat) {
															if (value == null) value = 0d;
															value += dv.getNumber();
															div++;
														} else {
															value = null;
															break;
														}
													}
												}
											}
										}
										env.setRegister(asInt(args[0]), (value == null || div == 0) ? "< ERROR >" : (value / div));
									}
								},
								"Register = bulk query AVERAGE with property"
						),
						"querymul", make(
								args("register", IC10Type.REGISTER, "property", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										String property = (String) args[1];
										Double value = null;
										World world = env.getControlWorld();
										if (env.node.ctrl != null && world != null) {
											for (BlockPos pos : env.node.ctrl.taggedLinks.values()) {
												if (world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
													net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
													if (te instanceof IControllable) {
														DataValue dv = ((IControllable) te).getQueryData().get(property);
														if (dv instanceof DataValueFloat) {
															if (value == null) value = 1d;
															value *= dv.getNumber();
														} else {
															value = null;
															break;
														}
													}
												}
											}
										}
										env.setRegister(asInt(args[0]), value == null ? "< ERROR >" : value);
									}
								},
								"Register = bulk query MULTIPLY with property"
						),
						"queryh", make(
								args("register", IC10Type.REGISTER, "property", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										String property = (String) args[1];
										Double value = null;
										World world = env.getControlWorld();
										if (env.node.ctrl != null && world != null) {
											for (BlockPos pos : env.node.ctrl.taggedLinks.values()) {
												if (world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
													net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
													if (te instanceof IControllable) {
														DataValue dv = ((IControllable) te).getQueryData().get(property);
														if (dv instanceof DataValueFloat) {
															if (value == null) value = (double) dv.getNumber();
															value = Math.max(dv.getNumber(), value);
														} else {
															value = null;
															break;
														}
													}
												}
											}
										}
										env.setRegister(asInt(args[0]), value == null ? "< ERROR >" : value);
									}
								},
								"Register = bulk query HIGHEST with property"
						),
						"queryl", make(
								args("register", IC10Type.REGISTER, "property", IC10Type.STRING),
								new BiConsumer<IC10State, Object[]>() {
									@Override
									public void accept(IC10State env, Object[] args) {
										String property = (String) args[1];
										Double value = null;
										World world = env.getControlWorld();
										if (env.node.ctrl != null && world != null) {
											for (BlockPos pos : env.node.ctrl.taggedLinks.values()) {
												if (world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
													net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
													if (te instanceof IControllable) {
														DataValue dv = ((IControllable) te).getQueryData().get(property);
														if (dv instanceof DataValueFloat) {
															if (value == null) value = (double) dv.getNumber();
															value = Math.min(dv.getNumber(), value);
														} else {
															value = null;
															break;
														}
													}
												}
											}
										}
										env.setRegister(asInt(args[0]), value == null ? "< ERROR >" : value);
									}
								},
								"Register = bulk query LOWEST with property"
						)
				)
		);
		rebuildInsnTable();
	}
}
