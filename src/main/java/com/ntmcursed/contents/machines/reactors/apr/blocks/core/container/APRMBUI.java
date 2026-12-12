package com.ntmcursed.contents.machines.reactors.apr.blocks.core.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import com.ntmcursed.dev.LeafiaUtil.ScrollUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@SideOnly(Side.CLIENT)
public class APRMBUI extends GuiScreenLeafia {
	public final APRCoreTE te;
	public static final ResourceLocation tex = new ResourceLocation(
		CursedAddon.MODID,
		"textures/_integrated/machines/reactors/apr/gui_assembly.png"
	);
	public List<Integer> chambers = new ArrayList<Integer>();

	public enum ErrorType {
		INTERSECTION, TOO_LARGE, TOO_SMALL, MALFORMED
	}

	public static class ScrollItem {
		public GuiTextField field;
		public int index;
		public FiaUIRect deleteOrAdd;
		public ErrorType errorType = null;
	}

	public GuiButton highlight;
	public boolean scrollin = false;
	public FiaUIRect scrollRect;
	public boolean highlightOnClose = false;
	public final List<ScrollItem> items = new ArrayList<ScrollItem>();
	public int scrollPos = 0;

	public APRMBUI(APRCoreTE te) {
		this.te = te;
		xSize = 195;
		ySize = 130 + 5;
		chambers.addAll(te.chambers);
	}

	protected void bindGuiTexture(ResourceLocation loc) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
	}

	protected void drawHoveringText(String line, int x, int y) {
		this.func_146283_a(Collections.singletonList(line), x, y);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		super.initGui();
		regenItems();
		buttonList.clear();
		boolean creative = Minecraft.getMinecraft().thePlayer != null && Minecraft.getMinecraft().thePlayer.capabilities.isCreativeMode;
		highlight = new GuiButton(
			43,
			guiLeft + xSize / 2 - 50,
			guiTop + 110,
			100,
			20,
			I18nUtil.resolveKey(creative ? "desc.leafia.apr_mb.autobuild" : "desc.leafia.apr_mb.highlight")
		);
		buttonList.add(highlight);
		scrollRect = new FiaUIRect(this, 175, 9, 12, 98);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == 43) {
			highlightOnClose = true;
			this.mc.thePlayer.closeScreen();
		}
	}

	public void regenItems() {
		items.clear();
		for (int i = 0; i < chambers.size(); i++) {
			int r = chambers.get(i);
			GuiTextField field = new GuiTextField(fontRendererObj, guiLeft + 113 + 2, 0, 30, 10);
			field.setTextColor(0x5BBC00);
			field.setDisabledTextColour(0x499500);
			field.setEnableBackgroundDrawing(false);
			field.setMaxStringLength(2);
			field.setText(Integer.toString(r));
			ScrollItem item = new ScrollItem();
			item.index = i;
			item.field = field;
			item.deleteOrAdd = new FiaUIRect(this, 148, 0, 19, 19);
			items.add(item);
		}
		ScrollItem item = new ScrollItem();
		item.index = chambers.size();
		item.deleteOrAdd = new FiaUIRect(this, 80, 0, 19, 19);
		items.add(item);
		int maxScroll = Math.max(0, items.size() - 4);
		if (scrollPos > maxScroll) {
			scrollPos = maxScroll;
		}
	}

	public interface ScrollItemConsumer {
		void accept(int i, ScrollItem item, int mx, int my);
	}

	public void forItems(ScrollItemConsumer consumer, int mx, int my) {
		int size = items.size();
		for (int i = scrollPos; i < scrollPos + 4; i++) {
			if (items.size() != size) {
				break;
			}
			if (i >= items.size()) {
				break;
			}
			ScrollItem item = items.get(i);
			consumer.accept(i, item, mx, my);
		}
	}

	public void updatePosition(int i, ScrollItem item, int mouseX, int mouseY) {
		if (item.field != null) {
			item.field.yPosition = guiTop + 13 + 4 - (scrollPos - i) * 25;
		}
		item.deleteOrAdd.y = 11 - (scrollPos - i) * 25;
	}

	public void renderItems(int i, ScrollItem item, int mouseX, int mouseY) {
		if (item.field != null) {
			drawTexturedModalRect(guiLeft + 9, guiTop + 9 - (scrollPos - i) * 25, 0, 130 + 5, 160, 23);
			fontRendererObj.drawString(I18nUtil.resolveKey("desc.leafia.apr_mb.radius"), guiLeft + 15, guiTop + 17 - (scrollPos - i) * 25, 4210752);
			bindGuiTexture(tex);
			item.field.setTextColor(0x5BBC00);
			item.field.setDisabledTextColour(0x499500);
			LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
			if (item.errorType != null) {
				drawTexturedModalRect(guiLeft + 113, guiTop + 13 - (scrollPos - i) * 25, 195, 15, 32, 15);
				item.field.setTextColor(0xFF0000);
				item.field.setDisabledTextColour(0x950000);
			} else if (item.field.isFocused()) {
				drawTexturedModalRect(guiLeft + 113, guiTop + 13 - (scrollPos - i) * 25, 195, 0, 32, 15);
			}
			item.field.drawTextBox();
			bindGuiTexture(tex);
			LeafiaGls.color(0.9F, 0.9F, 0.9F, 1.0F);
			if (item.deleteOrAdd.isMouseIn(mouseX, mouseY)) {
				drawTexturedModalByFiaRect(item.deleteOrAdd, 139, 132 + 5);
			}
			LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		} else {
			if (item.deleteOrAdd.isMouseIn(mouseX, mouseY)) {
				LeafiaGls.color(0.9F, 0.9F, 0.9F, 1.0F);
			}
			drawTexturedModalByFiaRect(item.deleteOrAdd, 160, 130 + 5);
			LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		}
	}

	public boolean isHoveringOnField(GuiTextField field, int mouseX, int mouseY) {
		return mouseX >= field.xPosition && mouseX < field.xPosition + field.width
			&& mouseY >= field.yPosition && mouseY < field.yPosition + field.height;
	}

	public void renderHoveredInfo(int i, ScrollItem item, int mouseX, int mouseY) {
		if (item.field != null) {
			if (isHoveringOnField(item.field, mouseX, mouseY)) {
				if (item.errorType != null) {
					drawHoveringText(I18nUtil.resolveKey("desc.leafia.apr_mb.error." + item.errorType.name().toLowerCase(Locale.ROOT)), mouseX, mouseY);
				}
			}
			if (item.deleteOrAdd.isMouseIn(mouseX, mouseY)) {
				drawHoveringText(I18nUtil.resolveKey("desc.leafia.apr_mb.delete"), mouseX, mouseY);
			}
		} else {
			if (item.deleteOrAdd.isMouseIn(mouseX, mouseY)) {
				drawHoveringText(I18nUtil.resolveKey("desc.leafia.apr_mb.add"), mouseX, mouseY);
			}
		}
	}

	public void onClick(int i, ScrollItem item, int mouseX, int mouseY) {
		if (item.field != null) {
			if (item.deleteOrAdd.isMouseIn(mouseX, mouseY)) {
				chambers.remove(i);
				regenItems();
				playClick(1.0F);
			}
		} else {
			if (item.deleteOrAdd.isMouseIn(mouseX, mouseY)) {
				chambers.add(APRCoreTE.minChamberRadius);
				regenItems();
				playClick(1.0F);
			}
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		forItems(new ScrollItemConsumer() {
			@Override
			public void accept(int i, ScrollItem item, int mx, int my) {
				renderHoveredInfo(i, item, mx, my);
			}
		}, mouseX, mouseY);
		if (te.assembled) {
			this.mc.thePlayer.closeScreen();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		for (ScrollItem item : items) {
			if (item.field != null) {
				item.field.mouseClicked(mouseX, mouseY, mouseButton);
			}
		}
		forItems(new ScrollItemConsumer() {
			@Override
			public void accept(int i, ScrollItem item, int mx, int my) {
				onClick(i, item, mx, my);
			}
		}, mouseX, mouseY);
		if (scrollRect.isMouseIn(mouseX, mouseY) && mouseButton == 0) {
			scrollin = true;
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		super.mouseMovedOrUp(mouseX, mouseY, state);
		if (state == 0) {
			scrollin = false;
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		for (ScrollItem item : items) {
			if (item.field != null) {
				if (item.field.textboxKeyTyped(typedChar, keyCode)) {
					return;
				}
			}
		}
		super.keyTyped(typedChar, keyCode);
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		te.requestChambers(chambers, highlightOnClose);
	}

	public void putIntersectionError(int i) {
		if (i >= 0 && i < items.size()) {
			ScrollItem item = items.get(i);
			if (item.errorType == null) {
				item.errorType = ErrorType.INTERSECTION;
			}
		}
	}

	@Override
	protected void drawGuiScreenBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		drawDefaultBackground();
		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		bindGuiTexture(tex);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int maxScroll = Math.max(0, items.size() - 4);
		int scrollBarPos = 0;
		if (maxScroll > 0) {
			if (scrollin) {
				scrollPos = ScrollUtil._getScrollOffset(15, 98, mouseY - 9 - guiTop, maxScroll);
			}
			scrollBarPos = ScrollUtil.getScrollBarPos(15, 98, ScrollUtil._getScrollRatio(scrollPos, maxScroll));
		}
		drawTexturedModalRect(guiLeft + 175, guiTop + 9 + scrollBarPos, (maxScroll > 0) ? 232 : 244, 0, 12, 15);
		for (int i = 0; i < items.size(); i++) {
			ScrollItem item = items.get(i);
			if (item.field != null && i < chambers.size()) {
				item.errorType = null;
				try {
					int v = Integer.parseInt(item.field.getText());
					if (v < APRCoreTE.minChamberRadius) {
						item.errorType = ErrorType.TOO_SMALL;
					} else if (v > APRCoreTE.maxChamberRadius) {
						item.errorType = ErrorType.TOO_LARGE;
					} else {
						chambers.set(i, v);
					}
				} catch (NumberFormatException ignored) {
					item.errorType = ErrorType.MALFORMED;
				}
			}
		}
		List<Integer> order = new ArrayList<Integer>(chambers.size());
		for (int i = 0; i < chambers.size(); i++) {
			order.add(i);
		}
		Collections.sort(order, new Comparator<Integer>() {
			@Override
			public int compare(Integer a, Integer b) {
				return Integer.compare(chambers.get(a), chambers.get(b));
			}
		});
		int lastR = 0;
		int lastIdx = -1;
		for (int i = 0; i < order.size(); i++) {
			int idx = order.get(i);
			int r = chambers.get(idx);
			if (lastIdx >= 0 && r - lastR <= 3) {
				putIntersectionError(idx);
				putIntersectionError(lastIdx);
			}
			lastIdx = idx;
			lastR = r;
		}
		forItems(new ScrollItemConsumer() {
			@Override
			public void accept(int i, ScrollItem item, int mx, int my) {
				updatePosition(i, item, mx, my);
			}
		}, mouseX, mouseY);
		forItems(new ScrollItemConsumer() {
			@Override
			public void accept(int i, ScrollItem item, int mx, int my) {
				renderItems(i, item, mx, my);
			}
		}, mouseX, mouseY);
	}
}
