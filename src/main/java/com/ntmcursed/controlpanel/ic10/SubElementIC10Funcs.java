package com.ntmcursed.controlpanel.ic10;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.SubElement;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Argument;
import com.ntmcursed.controlpanel.ic10.IC10.IC10Instruction;
import com.ntmcursed.dev.LeafiaUtil.ScrollUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.awt.Desktop;
import java.net.URI;
import java.nio.DoubleBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@SideOnly(Side.CLIENT)
public class SubElementIC10Funcs extends SubElement {

	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/control_panel/gui_ic10_funcs.png");
	public static final ResourceLocation extra = new ResourceLocation(CursedAddon.MODID, "textures/gui/control_panel/gui_ic10_funcs_extra.png");

	public SubElementIC10Funcs(GuiControlEdit gui) {
		super(gui);
	}

	public FiaUIRect scrollRect;
	public GuiButton btn_back;
	public GuiButton btn_src;

	public static class ListObject {
		int parenthesis = 0;
	}

	public static class ListInstruction extends ListObject {
		public List<String> list = new ArrayList<String>();
	}

	public static class ListCategory extends ListObject {
		public String name;
		public List<ListObject> contents = new ArrayList<ListObject>();
		public FiaUIRect expandButton;
		public boolean unfolded = false;
		public boolean visible = false;
	}

	int parenthesisOffset = 6;
	public List<ListObject> contents = new ArrayList<ListObject>();
	public List<ListCategory> cats = new ArrayList<ListCategory>();

	@SuppressWarnings("unchecked")
	public void addContents(List<ListObject> contents, Map<String, Object> map, int parenthesis) {
		for (Entry<String, Object> entry : map.entrySet()) {
			if (entry.getValue() instanceof Map<?, ?>) {
				ListCategory item = new ListCategory();
				item.parenthesis = parenthesis;
				item.expandButton = new FiaUIRect(55 + (2 + parenthesis * parenthesisOffset) / 2, 15, 9 / 2, 9 / 2)
						.updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
				item.name = entry.getKey();
				addContents(item.contents, (Map<String, Object>) entry.getValue(), parenthesis + 1);
				contents.add(item);
				cats.add(item);
			} else if (entry.getValue() instanceof IC10Instruction) {
				IC10Instruction insn = (IC10Instruction) entry.getValue();
				ListInstruction item = new ListInstruction();
				item.parenthesis = parenthesis;
				StringBuilder title = new StringBuilder(EnumChatFormatting.YELLOW + entry.getKey() + EnumChatFormatting.GRAY);
				for (IC10Argument arg : insn.args) {
					title.append(" ").append(arg.name).append("<").append(arg.type.name().toLowerCase()).append(">");
				}
				item.list.add(title.toString());
				item.list.addAll(Arrays.asList(insn.desc));
				contents.add(item);
			}
		}
	}

	@Override
	public void initGui() {
		btn_back = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 7, gui.getGuiTop() + 13, 30, 20, "Back"));
		btn_src = gui.addButton(new GuiButton(gui.currentButtonId(), gui.getGuiLeft() + 7, gui.getGuiTop() + 45, 40, 20, "Source"));
		super.initGui();
		scrollRect = new FiaUIRect(236, 13, 12, 229).updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
		contents.clear();
		cats.clear();
		addContents(contents, IC10.insn_def, 0);
	}

	@Override
	protected void renderBackground() {
		gui.mc.getTextureManager().bindTexture(texture);
		gui.drawTexturedModalRect(gui.getGuiLeft(), gui.getGuiTop(), 0, 0, gui.getXSize() - 5, gui.getYSize() - 5);
	}

	public void drawStretchedModal(int x, int y, int tx, int ty, int tw, int th, int w, int h) {
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef((float) w / tw, (float) h / th, 1.0F);
		gui.drawTexturedModalRect(0, 0, tx, ty, tw, th);
		GL11.glPopMatrix();
	}

	public void drawPanel(int x, int y, int w, int h) {
		gui.mc.getTextureManager().bindTexture(extra);

		drawStretchedModal(x, y, 24, 0, 1, 1, 1, 1);
		drawStretchedModal(x + w - 1, y, 26, 0, 1, 1, 1, 1);
		drawStretchedModal(x + w - 1, y + h - 1, 26, 2, 1, 1, 1, 1);
		drawStretchedModal(x, y + h - 1, 24, 2, 1, 1, 1, 1);

		drawStretchedModal(x + 1, y, 25, 0, 1, 1, w - 2, 1);
		drawStretchedModal(x + 1, y + h - 1, 25, 2, 1, 1, w - 2, 1);
		drawStretchedModal(x, y + 1, 24, 1, 1, 1, 1, h - 2);
		drawStretchedModal(x + w - 1, y + 1, 26, 1, 1, 1, 1, h - 2);

		drawStretchedModal(x + 1, y + 1, 25, 1, 1, 1, w - 2, h - 2);
	}

	public static void openSource() {
		try {
			if (Desktop.isDesktopSupported()) {
				Desktop.getDesktop().browse(new URI("https://github.com/ntmleafia/NTM-Cursed-Addon/blob/1150244670adf77c1a46f5dadf722c6f83e1a4a0/src/main/java/com/leafia/contents/machines/controlpanel/ic10/IC10.java"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == btn_back) {
			gui.popElement();
		}
		if (button == btn_src) {
			openSource();
		}
	}

	@Override
	protected void enableButtons(boolean enable) {
		btn_back.enabled = enable;
		btn_back.visible = enable;
		btn_src.enabled = enable;
		btn_src.visible = enable;
	}

	public static DoubleBuffer dbuf = null;
	public int scroll = 0;

	public int getContentHeight() {
		return lastY;
	}

	public int getMaxScroll() {
		return getContentHeight() - 229;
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
			scroll = MathHelper.clamp_int(scroll + (int) (delta * 10), 0, Math.max(getMaxScroll(), 0));
		}
	}

	boolean scrollin = false;

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (button == 0) {
			scrollRect.updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
			if (scrollRect.isMouseIn(mouseX, mouseY)) {
				scrollin = true;
			}
			for (ListCategory cat : cats) {
				cat.expandButton.updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
				if (cat.expandButton.isMouseIn(mouseX, mouseY) && cat.visible) {
					gui.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 2.0F));
					cat.unfolded = !cat.unfolded;
				}
			}
		}
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		if (state == 0) {
			scrollin = false;
		}
	}

	int lastY = 0;

	public void iterate(List<ListObject> list) {
		for (ListObject obj : list) {
			if (obj instanceof ListCategory) {
				ListCategory cat = (ListCategory) obj;
				int o = parenthesisOffset * cat.parenthesis;
				drawPanel(o, lastY, 175 * 2 - o, 13);
				cat.expandButton.updateGuiPosition(gui.getGuiLeft(), gui.getGuiTop());
				if (cat.expandButton.isMouseIn(mouseX + gui.getGuiLeft(), mouseY + gui.getGuiTop())) {
					GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
				}
				gui.drawTexturedModalRect(2 + o, lastY + 2, cat.unfolded ? 9 : 0, 15, 9, 9);
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
				gui.getFontRenderer().drawString(cat.name, 12 + o, lastY + 3, 0xFFFFFF);
				cat.expandButton.y = 13 + (lastY + 2) / 2 - scroll;
				lastY += 13;
				cat.visible = true;
				if (cat.unfolded) {
					iterate(cat.contents);
				}
			} else if (obj instanceof ListInstruction) {
				ListInstruction insn = (ListInstruction) obj;
				int o = parenthesisOffset * insn.parenthesis;
				int space = 10;
				int h = insn.list.size() * space + 3;
				drawPanel(o, lastY, 175 * 2 - o, h);
				for (int i = 0; i < insn.list.size(); i++) {
					gui.getFontRenderer().drawString(insn.list.get(i), 2 + o, lastY + 3 + space * i, 0xFFFFFF);
				}
				lastY += h;
			}
		}
	}

	public void updateList() {
		for (ListCategory cat : cats) {
			cat.visible = false;
		}
		lastY = 0;
		GL11.glPushMatrix();
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		iterate(contents);
		GL11.glPopMatrix();
		lastY /= 2;
	}

	@Override
	protected void drawScreen() {
		if (dbuf == null) {
			dbuf = GLAllocation.createDirectByteBuffer(16 * 4).asDoubleBuffer();
		}
		int maxScroll = Math.max(getMaxScroll(), 0);
		GL11.glDisable(GL11.GL_LIGHTING);
		scroll = MathHelper.clamp_int(scroll, 0, maxScroll);
		int scrollBarPos = 0;
		if (maxScroll > 0) {
			if (scrollin) {
				scroll = ScrollUtil._getScrollOffset(15, 229, mouseY - 13, maxScroll);
			}
			scrollBarPos = ScrollUtil.getScrollBarPos(15, 229, ScrollUtil._getScrollRatio(scroll, maxScroll));
		}
		gui.mc.getTextureManager().bindTexture(extra);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		gui.drawTexturedModalRect(gui.getGuiLeft() + 236, gui.getGuiTop() + 13 + scrollBarPos, (maxScroll > 0) ? 0 : 12, 0, 12, 15);

		GL11.glPushMatrix();
		GL11.glTranslatef(gui.getGuiLeft() + 55, gui.getGuiTop() + 13, 0);
		{
			GL11.glEnable(GL11.GL_CLIP_PLANE2);
			dbuf.put(new double[] { 0, 1, 0, 0 });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE2, dbuf);

			GL11.glEnable(GL11.GL_CLIP_PLANE3);
			dbuf.put(new double[] { 0, -1, 0, 229 });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE3, dbuf);
		}
		GL11.glPushMatrix();
		{
			GL11.glTranslatef(0, -scroll, 0);
			gui.mc.getTextureManager().bindTexture(extra);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			updateList();
		}
		GL11.glPopMatrix();
		GL11.glDisable(GL11.GL_CLIP_PLANE2);
		GL11.glDisable(GL11.GL_CLIP_PLANE3);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopMatrix();
	}
}
