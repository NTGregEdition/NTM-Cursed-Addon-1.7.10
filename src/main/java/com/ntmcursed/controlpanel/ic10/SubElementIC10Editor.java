package com.ntmcursed.controlpanel.ic10;

import com.hbm.util.Tuple.Pair;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.SubElement;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Argument;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Instruction;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Type;
import com.ntmcursed.controlpanel.ic10.IC10GuiHook.IC10Screens;
import com.ntmcursed.dev.LeafiaUtil.ScrollUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.llib.math.LeafiaColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.nio.DoubleBuffer;
import java.util.*;
import java.util.Map.Entry;

@SideOnly(Side.CLIENT)
public class SubElementIC10Editor extends SubElement {

	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/control_panel/gui_ic10_editor.png");
	public static final ResourceLocation solid = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");

	public static class UndoData {
	}

	public static class UndoDataAddRemove extends UndoData {
		public int line;
		public int pos;
		public String str;
		public boolean isAdd;

		public UndoDataAddRemove(int line, int pos, String str, boolean isAdd) {
			this.line = line;
			this.pos = pos;
			this.str = str;
			this.isAdd = isAdd;
		}
	}

	public static class UndoDataReplace extends UndoData {
		public int lst;
		public ArrayList<ArrayList<Object>> before;
		public ArrayList<ArrayList<Object>> after;
		public int[] cursorBefore;
		public int[] cursorAfter;

		public UndoDataReplace(int lst, ArrayList<ArrayList<Object>> before, ArrayList<ArrayList<Object>> after, int[] cursorBefore, int[] cursorAfter) {
			this.lst = lst;
			this.before = before;
			this.after = after;
			this.cursorBefore = cursorBefore;
			this.cursorAfter = cursorAfter;
		}
	}

	public NodeIC10 currentNode = null;
	public ArrayList<ArrayList<Object>> instructions = new ArrayList<ArrayList<Object>>();
	public List<UndoData> undoHistory = new ArrayList<UndoData>();
	public int undoCurrent = -1;
	public UndoData lastUndo = null;

	public GuiButton btn_back;
	public GuiButton btn_funcs;
	public GuiButton btn_examples;

	public SubElementIC10Editor(GuiControlEdit gui) {
		super(gui);
	}

	public void openNode(NodeIC10 node) {
		this.currentNode = node;
		this.instructions = node.instructions;
		if (this.instructions.isEmpty()) {
			this.instructions.add(new ArrayList<Object>());
		}
		this.cursor = null;
		this.selStart = null;
		this.typing = null;
		this.scrollRatioX = 0;
		this.scrollRatioY = 0;
		resetHistoryAfterReplace();
	}

	public void resetHistoryAfterReplace() {
		this.undoHistory.clear();
		this.undoCurrent = -1;
		this.lastUndo = null;
		if (this.instructions.isEmpty()) {
			this.instructions.add(new ArrayList<Object>());
		}
		this.cursor = null;
		this.selStart = null;
		if (currentNode != null) {
			currentNode.resetState();
		}
	}

	@Override
	public void initGui() {
		font = gui.getFontRenderer();
		btn_back = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 7, gui.getGuiTop() + 13, 30, 20, "Back"));
		btn_funcs = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 54, gui.getGuiTop() + 13, 58, 20, "Functions"));
		btn_examples = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 117, gui.getGuiTop() + 13, 58, 20, "Examples"));
		super.initGui();
		scrollXRect = new FiaUIRect(65, 237, 178, 5).updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
		scrollYRect = new FiaUIRect(244, 48, 5, 188).updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		IC10Screens screens = IC10GuiHook.get(gui);
		if (button == btn_back) {
			gui.popElement();
		}
		if (button == btn_funcs && screens != null && screens.funcs != null) {
			gui.pushElement(screens.funcs);
		}
		if (button == btn_examples && screens != null && screens.examples != null) {
			gui.pushElement(screens.examples);
		}
	}

	@Override
	protected void enableButtons(boolean enable) {
		btn_back.enabled = enable;
		btn_back.visible = enable;
		btn_funcs.enabled = enable;
		btn_funcs.visible = enable;
		btn_examples.enabled = enable;
		btn_examples.visible = enable;
	}

	@Override
	protected void renderBackground() {
		gui.mc.getTextureManager().bindTexture(texture);
		gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize() - 5, gui.getYSize() - 5);
	}

	@SafeVarargs
	static <T> ArrayList<T> asArrayList(T... a) {
		return new ArrayList<T>(Arrays.asList(a));
	}

	static String substringSafely(String s, int start) {
		int clampedStart = MathHelper.clamp_int(start, 0, s.length());
		return s.substring(clampedStart);
	}

	static String substringSafely(String s, int start, int end) {
		int clampedEnd = MathHelper.clamp_int(end, 0, s.length());
		int clampedStart = MathHelper.clamp_int(start, 0, clampedEnd);
		return s.substring(clampedStart, clampedEnd);
	}

	String toString(ArrayList<Object> insn) {
		return IC10.lineToString(insn);
	}

	int lenString(ArrayList<Object> insn) {
		int len = 0;
		for (Object object : insn) {
			if (object instanceof Number) {
				len += ((Number) object).intValue();
			} else if (object instanceof String) {
				len += ((String) object).length();
			}
		}
		return len;
	}

	void addString(int ln, int pos, String str) {
		String lineStr = toString(instructions.get(ln));
		int insertAt = MathHelper.clamp_int(pos - 1, 0, lineStr.length());
		String updated = lineStr.substring(0, insertAt) + str + lineStr.substring(insertAt);
		instructions.set(ln, formatInstruction(asArrayList((Object) updated)));
	}

	void removeString(int ln, int pos, int len) {
		String lineStr = toString(instructions.get(ln));
		int end = MathHelper.clamp_int(pos, 0, lineStr.length());
		int start = MathHelper.clamp_int(end - len, 0, end);
		String updated = lineStr.substring(0, start) + lineStr.substring(end);
		instructions.set(ln, formatInstruction(asArrayList((Object) updated)));
	}

	Map<Integer, String> labels = new HashMap<Integer, String>();
	Map<Integer, String> aliases = new HashMap<Integer, String>();
	boolean LMBdown = false;
	int[] cursor = null;
	int[] selStart = null;

	void updateDefsForLine(int ln) {
		labels.remove(ln);
		aliases.remove(ln);
		ArrayList<Object> insn = instructions.get(ln);
		int arg = 0;
		int mode = -1;
		for (Object v0 : insn) {
			if (v0 instanceof String) {
				String v = (String) v0;
				arg++;
				if (v.equals("#")) return;
				if (arg == 1) {
					if (v.equals("alias")) {
						mode = 0;
					} else if (v.equals("define")) {
						mode = 1;
					} else if (v.length() >= 2 && v.endsWith(":")) {
						labels.put(ln, v.substring(0, v.length() - 1));
						return;
					} else {
						return;
					}
				} else {
					if (mode == 0) {
						if (arg == 2) {
							aliases.put(ln, v);
						} else if (arg == 3) {
							if (v.equals("ra") || v.equals("sp")) {
								return;
							} else if (v.startsWith("r")) {
								Integer idx = tonumber(v.substring(1));
								if (idx != null && idx >= 0 && idx <= CursedConfig.ic10maxregisters) {
									return;
								} else {
									break;
								}
							} else {
								break;
							}
						}
					} else if (mode == 1) {
						if (arg == 2) {
							labels.put(ln, v);
						} else if (arg == 3) {
							if (tonumberd(v) != null) {
								return;
							} else {
								break;
							}
						}
					}
				}
			}
		}
		labels.remove(ln);
		aliases.remove(ln);
	}

	public static final int textSpacing = 6;
	public static final int lineHeight = 12;
	public static final int heightOffset = 3;
	FontRenderer font;

	boolean equals(Object a, Object b) {
		if (a == null) return b == null;
		return a.equals(b);
	}

	@Nullable
	Integer tonumber(String s) {
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException ignored) {
			return null;
		}
	}

	@Nullable
	Double tonumberd(String s) {
		try {
			return Double.parseDouble(s);
		} catch (NumberFormatException ignored) {
			return null;
		}
	}

	public static class TypingData {
		List<String> words = new ArrayList<String>();
		int index = -1;
	}

	TypingData typing = null;

	@Nullable
	TypingData getTypingData(ArrayList<Object> insn, int pos) {
		int current = 0;
		TypingData data = new TypingData();
		for (Object object : insn) {
			if (object instanceof String) {
				data.words.add((String) object);
			}
		}
		for (Object object : insn) {
			if (object instanceof Number) {
				current += ((Number) object).intValue();
			} else if (object instanceof String) {
				current += ((String) object).length();
				data.index++;
			}
			if (current >= pos) {
				if (data.index >= 0) {
					return data;
				} else {
					return null;
				}
			}
		}
		return null;
	}

	void renderInstruction(int ln) {
		ArrayList<Object> insn = instructions.get(ln);
		int offset = 0;
		int arg = 0;
		Object insnType = null;
		for (Object v0 : insn) {
			if (v0 instanceof Number) {
				offset += ((Number) v0).intValue();
			} else {
				String v = (String) v0;
				LeafiaColor color = equals(insnType, "invalid") ? IC10Colors.invalid : IC10Colors.plain;
				arg++;
				if (arg == 1) {
					insnType = "invalid";
					color = IC10Colors.invalid;
					if (v.endsWith(":")) {
						insnType = "label";
						color = IC10Colors.label;
					}
					if (IC10.instructions.containsKey(v)) {
						insnType = IC10.instructions.get(v);
						color = IC10Colors.func;
					}
					if (v.equals("define")) {
						insnType = IC10.define;
						color = IC10Colors.label;
					}
				}
				if (v.equals("#")) {
					insnType = "comment";
				}
				if (equals(insnType, "comment")) {
					color = IC10Colors.comment;
				}
				if (insnType instanceof IC10Instruction && arg > 1) {
					IC10Instruction insnI = (IC10Instruction) insnType;
					if (arg - 1 <= insnI.args.size()) {
						IC10Argument data = insnI.args.get(arg - 2);
						IC10Type ex_t = data.type;
						boolean ok = false;
						boolean forceNope = false;
						if (ex_t == IC10Type.NUMBER || ex_t == IC10Type.INTEGER || ex_t == IC10Type.STRING || ex_t == IC10Type.ANY) {
							if (insnI != IC10.define) {
								for (String l : labels.values()) {
									if (l.equals(v)) {
										ok = true;
										color = IC10Colors.label;
										break;
									}
								}
								if (!ok && !forceNope) {
									for (Entry<Integer, String> entry : aliases.entrySet()) {
										int aln = entry.getKey();
										String a = entry.getValue();
										if (a.equals(v) && ln >= aln) {
											ok = true;
											break;
										}
									}
								}
								if (!ok && !forceNope) {
									if (v.equals("ra") || v.equals("sp")) {
										ok = true;
										color = IC10Colors.register;
									} else if (v.startsWith("r")) {
										Integer idx = tonumber(v.substring(1));
										if (idx != null && idx >= 0 && idx <= CursedConfig.ic10maxregisters) {
											ok = true;
											color = IC10Colors.register;
										} else {
											forceNope = true;
										}
									}
								}
							}
							if (!ok && !forceNope) {
								if (ex_t == IC10Type.INTEGER || ex_t == IC10Type.NUMBER || ex_t == IC10Type.ANY) {
									Double d = tonumberd(v);
									if (d != null) {
										ok = true;
										color = IC10Colors.number;
										if (ex_t == IC10Type.INTEGER && (int) (double) d != d) {
											ok = false;
										}
									}
								}
							}
							if (!ok && !forceNope) {
								if (ex_t == IC10Type.STRING || ex_t == IC10Type.ANY) {
									if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
										ok = true;
										color = IC10Colors.string;
									}
								}
							}
							if (!ok) {
								color = IC10Colors.invalid;
							}
						} else if (ex_t == IC10Type.REGISTER) {
							for (Entry<Integer, String> entry : aliases.entrySet()) {
								int aln = entry.getKey();
								String a = entry.getValue();
								if (a.equals(v) && ln >= aln) {
									ok = true;
									break;
								}
							}
							if (!ok && !forceNope) {
								if (v.equals("ra") || v.equals("sp")) {
									ok = true;
									color = IC10Colors.register;
								} else if (v.startsWith("r")) {
									Integer idx = tonumber(v.substring(1));
									if (idx != null && idx >= 0 && idx <= CursedConfig.ic10maxregisters) {
										ok = true;
										color = IC10Colors.register;
									}
								}
							}
							if (!ok) {
								color = IC10Colors.invalid;
							}
						}
					} else {
						color = IC10Colors.invalid;
					}
				}
				setLineText(ln, v, offset, color);
				offset += v.length();
			}
		}
		if (insnType instanceof IC10Instruction) {
			IC10Instruction insnI = (IC10Instruction) insnType;
			if (arg <= insnI.args.size()) {
				for (int sarg = arg; sarg <= insnI.args.size(); sarg++) {
					IC10Argument data = insnI.args.get(sarg - 1);
					String ghost = data.name + "<" + data.type.name().toLowerCase() + ">";
					setLineText(ln, ghost, offset, IC10Colors.suggestion);
					offset = offset + ghost.length() + 1;
				}
			}
		}
	}

	ArrayList<Object> formatInstruction(ArrayList<Object> insn) {
		return IC10.formatInstruction(insn);
	}

	void setLineText(int line, String text, int start, LeafiaColor color) {
		char[] c = text.toCharArray();
		FontRenderer f = font != null ? font : gui.getFontRenderer();
		for (int i = 0; i < c.length; i++) {
			String s = Character.toString(c[i]);
			int width = f.getStringWidth(s);
			f.drawString(s, (start + i) * textSpacing + (int) (textSpacing / 2f - width / 2f) + 2, line * lineHeight + heightOffset, color.toARGB());
		}
	}

	boolean posEquals(int[] p1, int[] p2) {
		if (p1 == null) return p2 == null;
		if (p2 == null) return false;
		return p1[0] == p2[0] && p1[1] == p2[1];
	}

	boolean isCursorBeforeSelectionStart() {
		if (cursor[0] < selStart[0]) return true;
		if (cursor[0] == selStart[0] && cursor[1] < selStart[1]) return true;
		return false;
	}

	Pair<int[], int[]> getSelectionSorted() {
		boolean opposite = isCursorBeforeSelectionStart();
		int[] sst = opposite ? cursor : selStart;
		int[] sen = opposite ? selStart : cursor;
		return new Pair<int[], int[]>(sst, sen);
	}

	Pair<Integer, Integer> getSelectionRangeForLine(int ln, int[] sst, int[] sen) {
		if (sst == null) {
			Pair<int[], int[]> sorted = getSelectionSorted();
			sst = sorted.getKey();
			sen = sorted.getValue();
		}
		int pst;
		int pen;
		if (sen[0] == ln) {
			pen = sen[1];
		} else {
			pen = lenString(instructions.get(ln));
		}
		if (sst[0] == ln) {
			pst = sst[1];
		} else {
			pst = 0;
		}
		return new Pair<Integer, Integer>(pst, pen);
	}

	void deleteSelection(int[] sst, int[] sen) {
		if (sst == null) {
			Pair<int[], int[]> sorted = getSelectionSorted();
			sst = sorted.getKey();
			sen = sorted.getValue();
		}
		cursor = sst;
		String startInsnStr = toString(instructions.get(sst[0]));
		preservePosition = cursor[1];
		String endInsnStr = (sen[0] == sst[0]) ? startInsnStr : toString(instructions.get(sen[0]));
		instructions.set(sst[0], formatInstruction(asArrayList((Object) (substringSafely(startInsnStr, 0, sst[1]) + substringSafely(endInsnStr, sen[1])))));
		int moveUp = sen[0] - sst[0];
		for (int i = 0; i < moveUp; i++) {
			instructions.remove(sst[0] + 1);
		}
	}

	void drawRect(double x0, double y0, double x1, double y1, double r, double g, double b, double a) {
		gui.mc.getTextureManager().bindTexture(solid);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glColor4f((float) r / 255F, (float) g / 255F, (float) b / 255F, (float) a / 255F);
		LeafiaBrush brush = LeafiaBrush.instance;
		brush.startDrawingQuads();
		brush.addVertexWithUV(x0, y1, 0, 0, 1);
		brush.addVertexWithUV(x1, y1, 0, 1, 1);
		brush.addVertexWithUV(x1, y0, 0, 1, 0);
		brush.addVertexWithUV(x0, y0, 0, 0, 0);
		brush.draw();
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	double cursorFlick = 0;
	long lastTimeMillis = System.currentTimeMillis();

	@Override
	protected void update() {
		if (LMBdown && selStart != null) {
			int[] pos = getPositionFromMouse();
			if (pos != null) {
				cursor = pos;
				preservePosition = cursor[1];
			}
		}
	}

	public static List<String> filterByPrefix(Collection<String> col, String pfx) {
		List<String> list = new ArrayList<String>();
		for (String s : col) {
			if (s.toLowerCase().startsWith(pfx.toLowerCase())) {
				list.add(s);
			}
		}
		return list;
	}

	public static final float globalScale = 0.5f;
	public double scrollRatioX = 0;
	public double scrollRatioY = 0;
	public boolean scrollingX = false;
	public boolean scrollingY = false;
	public FiaUIRect scrollXRect;
	public FiaUIRect scrollYRect;
	public int scrollXCount = 1;
	public int scrollYCount = 1;
	public int scrollXThing = 1;
	public int scrollYThing = 1;
	public static DoubleBuffer dbuf = null;
	public static final int scrollAreaX = 178;
	public static final int scrollAreaY = 188;
	public boolean isConnected = false;

	@Override
	protected void drawScreen() {
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		String hint = "Needs to be connected to output nodes!";
		gui.getFontRenderer().drawString(hint, (int) (cX - gui.getFontRenderer().getStringWidth(hint) / 2F + 15), cY - 108 + 17, 0xFF777777, false);

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		if (dbuf == null) {
			dbuf = GLAllocation.createDirectByteBuffer(16 * 4).asDoubleBuffer();
		}
		FontRenderer f = font != null ? font : gui.getFontRenderer();

		gui.mc.getTextureManager().bindTexture(texture);
		double dt = (System.currentTimeMillis() - lastTimeMillis) / 1000d;
		lastTimeMillis = System.currentTimeMillis();
		GL11.glDisable(GL11.GL_LIGHTING);

		scrollXCount = 1;
		for (ArrayList<Object> insn : instructions) {
			scrollXCount = Math.max(scrollXCount, lenString(insn) / 2 + 1);
		}
		scrollYCount = instructions.size();
		double scrollXDiv = Math.max(1, scrollXCount) / 30d;
		double scrollYDiv = Math.max(1, scrollYCount) / 31d;
		int scrollBarXSize = MathHelper.clamp_int((int) (scrollAreaX / scrollXDiv), 20, scrollAreaX);
		int scrollBarYSize = MathHelper.clamp_int((int) (scrollAreaY / scrollYDiv), 20, scrollAreaY);
		scrollXThing = Math.max(0, scrollXCount - 30);
		scrollYThing = Math.max(0, scrollYCount - 31);
		if (scrollingX) {
			scrollRatioX = ScrollUtil._getScrollRatio(scrollBarXSize, scrollAreaX, mouseX - 65);
		}
		if (scrollingY) {
			scrollRatioY = ScrollUtil._getScrollRatio(scrollBarYSize, scrollAreaY, mouseY - 48);
		}
		{
			int pos = gui.getGuiLeft() + 65 + ScrollUtil.getScrollBarPos(scrollBarXSize, scrollAreaX, scrollRatioX);
			gui.drawTexturedModalRect(pos, gui.getGuiTop() + 237, 73, 251, 2, 5);
			gui.drawTexturedModalRect(pos + scrollBarXSize - 2, gui.getGuiTop() + 237, 73 + scrollAreaX - 2, 251, 2, 5);
			gui.drawTexturedModalRect(pos + 2, gui.getGuiTop() + 237, 73 + 2, 251, scrollBarXSize - 4, 5);
		}
		{
			int pos = gui.getGuiTop() + 48 + ScrollUtil.getScrollBarPos(scrollBarYSize, scrollAreaY, scrollRatioY);
			gui.drawTexturedModalRect(gui.getGuiLeft() + 244, pos, 251, 63, 5, 2);
			gui.drawTexturedModalRect(gui.getGuiLeft() + 244, pos + scrollBarYSize - 2, 251, 63 + scrollAreaY - 2, 5, 2);
			gui.drawTexturedModalRect(gui.getGuiLeft() + 244, pos + 2, 251, 63 + 2, 5, scrollBarYSize - 4);
		}

		GL11.glPushMatrix();
		GL11.glTranslatef(gui.getGuiLeft() + 65, gui.getGuiTop() + 48, 0);
		{
			GL11.glEnable(GL11.GL_CLIP_PLANE2);
			dbuf.put(new double[] { 0, 1, 0, 0 });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE2, dbuf);

			GL11.glEnable(GL11.GL_CLIP_PLANE3);
			dbuf.put(new double[] { 0, -1, 0, scrollAreaY });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE3, dbuf);
		}
		GL11.glTranslatef(0, (float) (-scrollYThing * lineHeight * scrollRatioY * globalScale), 0);
		GL11.glScalef(globalScale, globalScale, globalScale);
		for (int i = 0; i < instructions.size(); i++) {
			f.drawString(Integer.toString(i), -2 - f.getStringWidth(Integer.toString(i)), i * lineHeight + heightOffset, 0xAAAAAA);
		}
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(gui.getGuiLeft() + 65, gui.getGuiTop() + 48, 0);
		{
			GL11.glEnable(GL11.GL_CLIP_PLANE0);
			dbuf.put(new double[] { 1, 0, 0, 0 });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE0, dbuf);

			GL11.glEnable(GL11.GL_CLIP_PLANE1);
			dbuf.put(new double[] { -1, 0, 0, scrollAreaX });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE1, dbuf);
		}
		GL11.glTranslatef((float) (-scrollXThing * 2 * textSpacing * scrollRatioX * globalScale), (float) (-scrollYThing * lineHeight * scrollRatioY * globalScale), 0);
		GL11.glScalef(globalScale, globalScale, globalScale);
		for (int i = 0; i < instructions.size(); i++) {
			updateDefsForLine(i);
		}
		for (int i = 0; i < instructions.size(); i++) {
			renderInstruction(i);
		}
		if (cursor != null) {
			if (selStart != null && !posEquals(cursor, selStart)) {
				Pair<int[], int[]> sorted = getSelectionSorted();
				int[] sst = sorted.getKey();
				int[] sen = sorted.getValue();
				for (int ln = sst[0]; ln <= sen[0]; ln++) {
					Pair<Integer, Integer> range = getSelectionRangeForLine(ln, sst, sen);
					int rs = range.getKey();
					int re = range.getValue();
					int start = rs * textSpacing + 2;
					if (rs == 0) start = 0;
					drawRect(start, ln * lineHeight, re * textSpacing + 2, (ln + 1) * lineHeight, 28 * 2, 79 * 2, 111 * 2, 64);
				}
			}
			cursorFlick = (cursorFlick + dt) % 0.75;
			double flk = Math.floor(cursorFlick / 0.375) + 1;
			int x = cursor[1] * textSpacing + 2;
			int y = cursor[0] * lineHeight;
			drawRect(x - 0.5, y, x + 0.5, y + lineHeight, 28 * flk, 79 * flk, 111 * flk, 255);
		}
		GL11.glDisable(GL11.GL_CLIP_PLANE0);
		GL11.glDisable(GL11.GL_CLIP_PLANE1);
		GL11.glDisable(GL11.GL_CLIP_PLANE2);
		GL11.glDisable(GL11.GL_CLIP_PLANE3);

		if (cursor != null && typing != null) {
			int x = cursor[1] * textSpacing + 2;
			int y = (cursor[0] + 1) * lineHeight;
			List<String> suggestions = new ArrayList<String>();
			if (typing.index == 0) {
				List<String> insns = filterByPrefix(IC10.instructions.keySet(), typing.words.get(typing.index));
				for (String insn : insns) {
					IC10Instruction instruction = IC10.instructions.get(insn);
					StringBuilder args = new StringBuilder();
					for (IC10Argument arg : instruction.args) {
						args.append(" ").append(arg.name).append("<").append(arg.type.name().toLowerCase()).append(">");
					}
					suggestions.add(insn + EnumChatFormatting.DARK_GRAY + args);
				}
			} else if (!typing.words.isEmpty() && IC10.instructions.containsKey(typing.words.get(0))) {
				IC10Instruction instruction = IC10.instructions.get(typing.words.get(0));
				int argindex = typing.index - 1;
				if (argindex < instruction.args.size() && typing.index < typing.words.size()) {
					IC10Argument arg = instruction.args.get(argindex);
					if (arg.type != IC10Type.NAME && arg.type != IC10Type.REGISTER) {
						suggestions.addAll(filterByPrefix(aliases.values(), typing.words.get(typing.index)));
						suggestions.addAll(filterByPrefix(labels.values(), typing.words.get(typing.index)));
					} else if (arg.type == IC10Type.REGISTER) {
						suggestions.addAll(filterByPrefix(aliases.values(), typing.words.get(typing.index)));
					}
				}
			}
			Collections.sort(suggestions);
			if (!suggestions.isEmpty()) {
				GL11.glPushMatrix();
				GL11.glTranslatef(x - 10, y, 0);
				gui.drawHoveringText(suggestions, 0, 0);
				GL11.glPopMatrix();
			}
		} else {
			int[] hovering = getPositionFromMouse();
			if (hovering != null && hovering[0] >= 0 && hovering[0] < instructions.size()) {
				ArrayList<Object> insn = instructions.get(hovering[0]);
				int x = hovering[1] * textSpacing + 2;
				int y = (hovering[0] + 1) * lineHeight;
				TypingData data = getTypingData(insn, hovering[1]);
				if (data != null && data.index == 0 && !data.words.isEmpty() && IC10.instructions.containsKey(data.words.get(0))) {
					IC10Instruction instruction = IC10.instructions.get(data.words.get(0));
					StringBuilder args = new StringBuilder();
					for (IC10Argument arg : instruction.args) {
						args.append(" ").append(arg.name).append("<").append(arg.type.name().toLowerCase()).append(">");
					}
					List<String> list = new ArrayList<String>();
					if (args.length() > 0) {
						list.add(EnumChatFormatting.DARK_GRAY + args.substring(1));
					}
					list.addAll(Arrays.asList(instruction.desc));
					GL11.glPushMatrix();
					GL11.glTranslatef(x - 10, y, 0);
					gui.drawHoveringText(list, 0, 0);
					GL11.glPopMatrix();
				}
			}
		}
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopMatrix();
	}

	int mouseX = 0;
	int mouseY = 0;

	@Override
	public void handleMouseInput() {
		int i = Mouse.getEventX() * gui.width / gui.mc.displayWidth;
		int j = gui.height - Mouse.getEventY() * gui.height / gui.mc.displayHeight - 1;
		i -= gui.getGuiLeft();
		j -= gui.getGuiTop();
		mouseX = i;
		mouseY = j;
		double delta = -MathHelper.clamp_int(Mouse.getEventDWheel(), -1, 1);
		if (delta != 0) {
			if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
				scrollRatioX = MathHelper.clamp_double(scrollRatioX + delta / Math.max(scrollXThing, 1), 0, 1);
			} else {
				scrollRatioY = MathHelper.clamp_double(scrollRatioY + delta / Math.max(scrollYThing, 1), 0, 1);
			}
		}
	}

	int[] getPositionFromMouse() {
		if (mouseX >= 65 && mouseY >= 48 && mouseX <= 65 + 178 && mouseY <= 48 + 188) {
			double offsetMouseX = mouseX;
			double offsetMouseY = mouseY;
			offsetMouseX += scrollXThing * 2 * textSpacing * scrollRatioX * globalScale;
			offsetMouseY += scrollYThing * lineHeight * scrollRatioY * globalScale;
			int line = (int) ((offsetMouseY - 48) / globalScale) / lineHeight;
			if (line >= 0 && line < instructions.size()) {
				return new int[] {
						line,
						(int) Math.min(Math.floor((offsetMouseX - 65d) / globalScale / textSpacing + 0.25), lenString(instructions.get(line)))
				};
			}
		}
		return null;
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		this.mouseX = mouseX - gui.getGuiLeft();
		this.mouseY = mouseY - gui.getGuiTop();
		if (button == 0) {
			typing = null;
			LMBdown = true;
			cursor = getPositionFromMouse();
			if (cursor != null) {
				preservePosition = cursor[1];
			}
			selStart = cursor;
			scrollXRect.updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
			scrollYRect.updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
			if (scrollXRect.isMouseIn(mouseX, mouseY)) {
				scrollingX = true;
			}
			if (scrollYRect.isMouseIn(mouseX, mouseY)) {
				scrollingY = true;
			}
		}
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		if (state == 0) {
			LMBdown = false;
			scrollingX = false;
			scrollingY = false;
		}
	}

	void addUndo(UndoData data) {
		if (undoCurrent + 1 < undoHistory.size()) {
			undoHistory.subList(undoCurrent + 1, undoHistory.size()).clear();
		}
		undoHistory.add(data);
		undoCurrent = undoHistory.size() - 1;
		lastUndo = data;
	}

	void undo(boolean isRedo) {
		int index = isRedo ? undoCurrent + 1 : undoCurrent;
		if (index >= 0 && index < undoHistory.size()) {
			UndoData change = undoHistory.get(index);
			undoCurrent = isRedo ? undoCurrent + 1 : undoCurrent - 1;
			if (change instanceof UndoDataAddRemove) {
				UndoDataAddRemove addrmv = (UndoDataAddRemove) change;
				int ln = addrmv.line;
				int pos = addrmv.pos;
				boolean doRemove = addrmv.isAdd;
				if (isRedo) doRemove = !doRemove;
				if (doRemove) {
					removeString(ln, pos + addrmv.str.length() - 1, addrmv.str.length());
					cursor = new int[] { ln, Math.max(pos - 1, 0) };
				} else {
					addString(ln, pos, addrmv.str);
					cursor = new int[] { ln, pos + addrmv.str.length() - 1 };
				}
				selStart = cursor;
			} else if (change instanceof UndoDataReplace) {
				UndoDataReplace replace = (UndoDataReplace) change;
				int lst = replace.lst;
				ArrayList<ArrayList<Object>> newData = isRedo ? replace.after : replace.before;
				ArrayList<ArrayList<Object>> curData = isRedo ? replace.before : replace.after;
				int move = newData.size() - curData.size();
				for (int ln = lst; ln <= lst - 1 + Math.min(newData.size(), curData.size()); ln++) {
					instructions.set(ln, new ArrayList<Object>(newData.get(ln - lst)));
				}
				if (move > 0) {
					ArrayList<ArrayList<Object>> addLines = new ArrayList<ArrayList<Object>>();
					for (int lno = 1; lno <= move; lno++) {
						addLines.add(new ArrayList<Object>(newData.get(curData.size() + lno - 1)));
					}
					instructions.addAll(lst + curData.size(), addLines);
				} else {
					for (int i = 0; i < -move; i++) {
						instructions.remove(lst + newData.size());
					}
				}
				int[] targetCursorPos = isRedo ? replace.cursorAfter : replace.cursorBefore;
				if (targetCursorPos != null) {
					cursor = new int[] { targetCursorPos[0], targetCursorPos[1] };
					selStart = cursor;
				}
			}
		}
	}

	void copySelection(int[] sst, int[] sen) {
		if (sst == null) {
			Pair<int[], int[]> sorted = getSelectionSorted();
			sst = sorted.getKey();
			sen = sorted.getValue();
		}
		StringBuilder copyLines = new StringBuilder();
		for (int ln = sst[0]; ln <= sen[0]; ln++) {
			Pair<Integer, Integer> range = getSelectionRangeForLine(ln, sst, sen);
			String s = substringSafely(toString(instructions.get(ln)), range.getKey(), range.getValue());
			if (ln == sst[0]) {
				copyLines = new StringBuilder(s);
			} else {
				copyLines.append("\n").append(s);
			}
		}
		GuiScreen.setClipboardString(copyLines.toString());
	}

	int preservePosition = 0;
	boolean ignoreCTRLflag = false;

	@Override
	protected void keyTyped(char chr, int code) {
		if (code != Keyboard.KEY_LSHIFT && code != Keyboard.KEY_RSHIFT && code != Keyboard.KEY_LCONTROL && code != Keyboard.KEY_RCONTROL) {
			typing = null;
		}
		boolean SHIFTdown = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
		boolean CTRLdown = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
		if (ignoreCTRLflag) CTRLdown = false;
		if (CTRLdown && code == Keyboard.KEY_Z) {
			undo(false);
		} else if (CTRLdown && code == Keyboard.KEY_Y) {
			undo(true);
		} else if (cursor != null) {
			cursorFlick = 0.375;
			if (cursor[0] >= 0 && cursor[0] < instructions.size()) {
				boolean isArrowKey = false;
				if (code == Keyboard.KEY_LEFT) {
					if (cursor[1] <= 0 && cursor[0] > 0) {
						cursor = new int[] { cursor[0] - 1, lenString(instructions.get(cursor[0] - 1)) };
					} else {
						cursor[1] = Math.max(cursor[1] - 1, 0);
					}
					preservePosition = cursor[1];
					isArrowKey = true;
				} else if (code == Keyboard.KEY_RIGHT) {
					if (cursor[1] >= lenString(instructions.get(cursor[0])) && cursor[0] + 1 < instructions.size()) {
						cursor = new int[] { cursor[0] + 1, 0 };
					} else {
						cursor[1] = Math.min(cursor[1] + 1, lenString(instructions.get(cursor[0])));
					}
					preservePosition = cursor[1];
					isArrowKey = true;
				} else if (code == Keyboard.KEY_UP) {
					int index = Math.max(cursor[0] - 1, 0);
					cursor = new int[] { index, Math.min(lenString(instructions.get(index)), preservePosition) };
					isArrowKey = true;
				} else if (code == Keyboard.KEY_DOWN) {
					int index = Math.min(cursor[0] + 1, instructions.size() - 1);
					cursor = new int[] { index, Math.min(lenString(instructions.get(index)), preservePosition) };
					isArrowKey = true;
				} else if (CTRLdown) {
					if (code == Keyboard.KEY_C) {
						copySelection(null, null);
					} else if (code == Keyboard.KEY_X) {
						copySelection(null, null);
						ignoreCTRLflag = true;
						keyTyped('?', Keyboard.KEY_BACK);
						ignoreCTRLflag = false;
					} else if (code == Keyboard.KEY_V) {
						ArrayList<ArrayList<Object>> backup = new ArrayList<ArrayList<Object>>();
						if (!posEquals(selStart, cursor)) {
							Pair<int[], int[]> sorted = getSelectionSorted();
							int[] sst = sorted.getKey();
							int[] sen = sorted.getValue();
							for (int ln = sst[0]; ln <= sen[0]; ln++) {
								backup.add(instructions.get(ln));
							}
							deleteSelection(sst, sen);
							cursor = sst;
						} else {
							backup.add(instructions.get(cursor[0]));
						}
						int startline = cursor[0];
						ArrayList<ArrayList<Object>> newinsns = new ArrayList<ArrayList<Object>>();

						String strInsn = toString(instructions.get(cursor[0]));
						String pre = substringSafely(strInsn, 0, cursor[1]);
						String post = substringSafely(strInsn, cursor[1]);
						int sidePos = 0;
						String clipText = GuiScreen.getClipboardString();
						String[] clipboard = (clipText != null ? clipText : "").split("\n", -1);
						for (int lno = 0; lno < clipboard.length; lno++) {
							String s = clipboard[lno];
							sidePos = s.length();
							if (lno == clipboard.length - 1) {
								s = s + post;
							}
							if (lno == 0) {
								instructions.set(cursor[0], formatInstruction(asArrayList((Object) (pre + s))));
								sidePos += pre.length();
							} else {
								instructions.add(cursor[0] + lno, formatInstruction(asArrayList((Object) s)));
							}
							newinsns.add(instructions.get(cursor[0] + lno));
						}

						int[] cursorBefore = cursor;
						cursor = new int[] { cursor[0] + clipboard.length - 1, sidePos };
						selStart = cursor;
						preservePosition = cursor[1];

						addUndo(new UndoDataReplace(startline, backup, newinsns, cursorBefore, cursor));
					} else if (code == Keyboard.KEY_A) {
						int index = instructions.size() - 1;
						selStart = new int[] { 0, 0 };
						cursor = new int[] { index, lenString(instructions.get(index)) };
					}
					return;
				} else {
					if (code != Keyboard.KEY_BACK) {
						if (code == Keyboard.KEY_RETURN) {
							ArrayList<Object> curInsn = instructions.get(cursor[0]);
							String strInsn = toString(curInsn);
							int indent = 0;
							if (!curInsn.isEmpty()) {
								Object first = curInsn.get(0);
								if (first instanceof Number) {
									indent = ((Number) first).intValue();
								}
							}
							instructions.set(cursor[0], formatInstruction(asArrayList((Object) substringSafely(strInsn, 0, cursor[1]))));
							instructions.add(cursor[0] + 1, formatInstruction(asArrayList((Object) indent, substringSafely(strInsn, cursor[1]))));
							cursor = new int[] { cursor[0] + 1, indent };
							preservePosition = cursor[1];
						} else {
							if (code == Keyboard.KEY_TAB) {
								int insertPos = cursor[1] + 1;
								cursor[1] = cursor[1] + 2;
								addString(cursor[0], insertPos, "  ");
								boolean undoAppended = false;
								if (lastUndo instanceof UndoDataAddRemove && ((UndoDataAddRemove) lastUndo).isAdd && undoCurrent == undoHistory.size() - 1) {
									UndoDataAddRemove addrmv = (UndoDataAddRemove) lastUndo;
									if (addrmv.line == cursor[0] && addrmv.pos == insertPos - addrmv.str.length()) {
										addrmv.str = addrmv.str + "  ";
										undoAppended = true;
									}
								}
								if (!undoAppended) {
									addUndo(new UndoDataAddRemove(cursor[0], insertPos, "  ", true));
								}
							} else if (!Character.isISOControl(chr)) {
								cursor[1] = cursor[1] + 1;
								addString(cursor[0], cursor[1], String.valueOf(chr));
								boolean undoAppended = false;
								if (lastUndo instanceof UndoDataAddRemove && ((UndoDataAddRemove) lastUndo).isAdd && undoCurrent == undoHistory.size() - 1) {
									UndoDataAddRemove addrmv = (UndoDataAddRemove) lastUndo;
									if (addrmv.line == cursor[0] && addrmv.pos == cursor[1] - addrmv.str.length()) {
										addrmv.str = addrmv.str + chr;
										undoAppended = true;
									}
								}
								if (!undoAppended) {
									addUndo(new UndoDataAddRemove(cursor[0], cursor[1], String.valueOf(chr), true));
								}
							}
							typing = getTypingData(instructions.get(cursor[0]), cursor[1]);
						}
					} else if (!posEquals(selStart, cursor)) {
						Pair<int[], int[]> sorted = getSelectionSorted();
						int[] sst = sorted.getKey();
						int[] sen = sorted.getValue();
						ArrayList<ArrayList<Object>> backup = new ArrayList<ArrayList<Object>>();
						for (int ln = sst[0]; ln <= sen[0]; ln++) {
							backup.add(instructions.get(ln));
						}
						int[] cursorBkp = cursor;
						deleteSelection(sst, sen);
						addUndo(new UndoDataReplace(sst[0], backup, asArrayList(instructions.get(sst[0])), cursorBkp, cursor));
					} else if (cursor[1] > 0) {
						String chr0 = substringSafely(toString(instructions.get(cursor[0])), cursor[1] - 1, cursor[1]);
						removeString(cursor[0], cursor[1], 1);
						boolean undoAppended = false;
						if (lastUndo instanceof UndoDataAddRemove && !((UndoDataAddRemove) lastUndo).isAdd && undoCurrent == undoHistory.size() - 1) {
							UndoDataAddRemove addrmv = (UndoDataAddRemove) lastUndo;
							if (addrmv.line == cursor[0] && addrmv.pos == cursor[1] + 1) {
								addrmv.str = chr0 + addrmv.str;
								addrmv.pos -= 1;
								undoAppended = true;
							}
						}
						if (!undoAppended) {
							addUndo(new UndoDataAddRemove(cursor[0], cursor[1], chr0, false));
						}
						cursor[1] = Math.max(cursor[1] - 1, 0);
						preservePosition = cursor[1];
					} else if (cursor[0] > 0) {
						int[] newcursor = new int[] { cursor[0] - 1, lenString(instructions.get(cursor[0] - 1)) };
						instructions.set(cursor[0] - 1, formatInstruction(asArrayList((Object) (toString(instructions.get(cursor[0] - 1)) + toString(instructions.get(cursor[0]))))));
						instructions.remove(cursor[0]);
						cursor = newcursor;
						preservePosition = cursor[1];
					}
				}
				if (!SHIFTdown || !isArrowKey) {
					selStart = new int[] { cursor[0], cursor[1] };
				}
			}
		}
	}

	@Override
	public void onElementOpen() {
		Keyboard.enableRepeatEvents(true);
	}

	@Override
	public void onElementClose() {
		Keyboard.enableRepeatEvents(false);
		if (currentNode != null) {
			currentNode.resetState();
		}
	}

	@Override
	public void onClose() {
		Keyboard.enableRepeatEvents(false);
		if (currentNode != null) {
			currentNode.resetState();
		}
	}
}
