package com.ntmcursed.controlpanel.ic10;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.SubElement;
import com.ntmcursed.controlpanel.ic10.IC10GuiHook.IC10Screens;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;

import java.util.*;
import java.util.Map.Entry;

@SideOnly(Side.CLIENT)
public class SubElementIC10Examples extends SubElement {

	public static final Map<String, ArrayList<ArrayList<Object>>> examples = new LinkedHashMap<String, ArrayList<ArrayList<Object>>>();

	@SafeVarargs
	static <T> ArrayList<T> asArrayList(T... a) {
		return new ArrayList<T>(Arrays.asList(a));
	}

	static {
		examples.put("3 Second Clock", asArrayList(
				asArrayList((Object) "alias", 1, "timer", 1, "r0"),
				asArrayList((Object) "alias", 1, "on", 1, "r1"),
				new ArrayList<Object>(),
				asArrayList((Object) "#", " reset variables"),
				asArrayList((Object) "move", 1, "timer", 1, "0"),
				asArrayList((Object) "move", 1, "on", 1, "0"),
				new ArrayList<Object>(),
				asArrayList((Object) "Loop:"),
				asArrayList((Object) 2, "#", " check if timer equals 3"),
				asArrayList((Object) 2, "seq", 1, "on", 1, "timer", 1, "3"),
				asArrayList((Object) 2, "s", 1, "\"signal\"", 1, "on"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "#", " adds timer 1 and modulo by 4"),
				asArrayList((Object) 2, "#", " (1mod4=1, 2mod4=2, 3mod4=3, 4mod4=0, 5mod4=1, 6mod4=2...)"),
				asArrayList((Object) 2, "add", 1, "timer", 1, "timer", 1, "1"),
				asArrayList((Object) 2, "mod", 1, "timer", 1, "timer", 1, "4"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "#", " 1 second = 2 stationeers ticks"),
				asArrayList((Object) 2, "yield"),
				asArrayList((Object) 2, "yield"),
				asArrayList((Object) 2, "j", 1, "Loop")
		));
		examples.put("3 Second Capacitor", asArrayList(
				asArrayList((Object) "alias", 1, "timer", 1, "r0"),
				asArrayList((Object) "alias", 1, "input", 1, "r1"),
				asArrayList((Object) "alias", 1, "output", 1, "r2"),
				asArrayList((Object) "define", 1, "duration", 1, "3", 1, "#", " 3 seconds"),
				new ArrayList<Object>(),
				asArrayList((Object) "#", " reset variables"),
				asArrayList((Object) "move", 1, "timer", 1, "0"),
				asArrayList((Object) "move", 1, "input", 1, "0"),
				asArrayList((Object) "move", 1, "output", 1, "0"),
				new ArrayList<Object>(),
				asArrayList((Object) "Loop:"),
				asArrayList((Object) 2, "ln", 1, "input", 1, "\"signal\"", 1, "#", " read port \"signal\""),
				asArrayList((Object) 2, "max", 1, "output", 1, "input", 1, "output"),
				asArrayList((Object) 2, "beqz", 1, "output", 1, "Idle", 1, "#", " if output is off"),
				asArrayList((Object) 2, "beqz", 1, "input", 1, "IfOff", 1, "#", " if input is off but output is on"),
				asArrayList((Object) "Idle:", 1, "#", " if is on, or is off but 3 seconds had already passed"),
				asArrayList((Object) 2, "move", 1, "timer", 1, "0"),
				asArrayList((Object) 2, "move", 1, "output", 1, "input", 1, "#", " turn off output if input is off"),
				asArrayList((Object) 2, "s", 1, "\"signal\"", 1, "output", 1, "#", " apply to port \"signal\""),
				asArrayList((Object) 2, "sleep", 1, "1", 1, "#", " wait 1 minecraft tick"),
				asArrayList((Object) 2, "j", 1, "Loop"),
				asArrayList((Object) "IfOff:", 1, "#", " during the 3 seconds after being turned off"),
				asArrayList((Object) 2, "bge", 1, "timer", 1, "duration", 1, "Idle", 1, "#", " if timer has reached 3 seconds"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "add", 1, "timer", 1, "timer", 1, "0.5"),
				asArrayList((Object) 2, "s", 1, "\"signal\"", 1, "output", 1, "#", " apply to port \"signal\""),
				asArrayList((Object) 2, "yield", 1, "#", " wait 1 stationeers tick (= 0.5 seconds)"),
				asArrayList((Object) 2, "j", 1, "Loop")
		));
		examples.put("Simple NOT Gate", asArrayList(
				asArrayList((Object) "Loop:"),
				asArrayList((Object) 2, "ln", 1, "r0", 1, "\"signal\"", 1, "#", " read port \"signal\" into register0"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "#", " do the NOT operation"),
				asArrayList((Object) 2, "seq", 1, "r0", 1, "r0", 1, "0", 1, "#", " set register0 = 1 if 0,1 otherwise"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "s", 1, "\"signal\"", 1, "r0", 1, "#", " apply register0 to port \"signal\""),
				asArrayList((Object) 2, "sleep", 1, "1", 1, "#", " wait 1 minecraft tick"),
				asArrayList((Object) 2, "j", 1, "Loop", 1, "#", " jump to start")
		));
		examples.put("Simple RoR NOT Gate", asArrayList(
				asArrayList((Object) "Loop:"),
				asArrayList((Object) 2, "lnr", 1, "r0", 1, "\"meow\"", 1, "#", " read RoR signal \"meow\" into register0"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "#", " do the NOT operation"),
				asArrayList((Object) 2, "seq", 1, "r0", 1, "r0", 1, "0", 1, "#", " set register0 = 1 if 0,1 otherwise"),
				asArrayList((Object) 2),
				asArrayList((Object) 2, "sr", 1, "\"mrow\"", 1, "r0", 1, "#", " apply register0 to RoR freq \"mrow\""),
				asArrayList((Object) 2, "sleep", 1, "1", 1, "#", " wait 1 minecraft tick"),
				asArrayList((Object) 2, "j", 1, "Loop", 1, "#", " jump to start")
		));
	}

	public GuiButton back;
	public List<GuiButton> buttons = new ArrayList<GuiButton>();

	public SubElementIC10Examples(GuiControlEdit gui) {
		super(gui);
	}

	@Override
	public void initGui() {
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		back = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 7, gui.getGuiTop() + 13, 30, 20, "Back"));
		buttons.clear();
		int i = 0;
		for (Entry<String, ArrayList<ArrayList<Object>>> entry : examples.entrySet()) {
			int offset = i * 25;
			buttons.add(gui.addButton(new GuiButton(gui.currentButtonId(), cX - 62, cY - 100 + offset, 170, 20, entry.getKey())));
			i++;
		}
		super.initGui();
	}

	@Override
	protected void enableButtons(boolean enable) {
		back.enabled = enable;
		back.visible = enable;
		for (GuiButton button : buttons) {
			button.enabled = enable;
			button.visible = enable;
		}
	}

	public ArrayList<ArrayList<Object>> deepCopy(ArrayList<ArrayList<Object>> insn) {
		ArrayList<ArrayList<Object>> out = new ArrayList<ArrayList<Object>>();
		for (ArrayList<Object> insns : insn) {
			out.add(new ArrayList<Object>(insns));
		}
		return out;
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == back) {
			gui.popElement();
		} else {
			ArrayList<ArrayList<Object>> insn = examples.get(button.displayString);
			IC10Screens screens = IC10GuiHook.get(gui);
			if (insn != null && screens != null && screens.warning != null) {
				screens.warning.instruction = deepCopy(insn);
				gui.pushElement(screens.warning);
			}
		}
	}

	@Override
	protected void drawScreen() {
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		String text = "Example Codes";
		gui.getFontRenderer().drawString(text, (int) (cX - gui.getFontRenderer().getStringWidth(text) / 2F + 22), cY - 112, 0xFF777777, false);
	}
}
