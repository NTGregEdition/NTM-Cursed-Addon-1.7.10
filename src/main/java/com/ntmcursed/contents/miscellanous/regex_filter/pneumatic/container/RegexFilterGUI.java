package com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE.RegexFilter;
import com.ntmcursed.dev.LeafiaUtil.ScrollUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SideOnly(Side.CLIENT)
public class RegexFilterGUI extends LCEGuiInfoContainer implements IRegexFilterGUI {
	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/regex_filter.png");

	private final RegexFilterTE entity;
	private int truncatorLength = 0;
	private FiaUIRect scrollRect;
	private boolean screenSwitching = false;
	private int scroll = 0;
	private boolean scrollin = false;
	private final List<RegexEntry> list = new ArrayList<RegexEntry>();

	public RegexFilterGUI(InventoryPlayer invPlayer, RegexFilterTE entity) {
		super(new RegexFilterContainer(invPlayer, entity));
		entity.gui = this;
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 185;
	}

	public RegexFilterGUI(Container container, RegexFilterTE entity) {
		super(container);
		entity.gui = this;
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 185;
	}

	public static class RegexEntry {
		FiaUIRect rect;
		FiaUIRect blacklistRect;
		RegexFilter filter;
	}

	@Override
	public void initGui() {
		super.initGui();
		truncatorLength = fontRendererObj.getStringWidth("...");
		scrollRect = new FiaUIRect(this, 156, 17, 12, 52);
		generateRegexEntries();
	}

	@Override
	public void onSyncFilters() {
		generateRegexEntries();
	}

	@Override
	public void onGuiClosed() {
		if (!screenSwitching) {
			super.onGuiClosed();
		}
	}

	private int getMaxScroll() {
		return entity.filters.size() - 2;
	}

	private void generateRegexEntries() {
		list.clear();
		for (int i = 0; i < entity.filters.size() + 1; i++) {
			RegexEntry entry = new RegexEntry();
			if (i < entity.filters.size()) {
				entry.filter = entity.filters.get(i);
				entry.rect = new FiaUIRect(this, 133, 18 + i * 18, 14, 14);
				entry.blacklistRect = new FiaUIRect(this, 122, 19 + i * 18, 10, 12);
			} else {
				entry.rect = new FiaUIRect(this, 86, 18 + i * 18, 14, 14);
			}
			list.add(entry);
		}
		int maxScroll = Math.max(getMaxScroll(), 0);
		scroll = MathHelper.clamp_int(scroll, 0, maxScroll);
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int dWheel = Mouse.getEventDWheel();
		int i = dWheel == 0 ? 0 : (dWheel > 0 ? -1 : 1);
		if (getMaxScroll() > 0 && i != 0) {
			scroll = MathHelper.clamp_int(scroll + i, 0, getMaxScroll());
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		super.renderHoveredToolTip(mouseX, mouseY);
		for (int i = scroll; i <= scroll + 2; i++) {
			if (i < list.size()) {
				RegexEntry entry = list.get(i);
				if (entry.rect.isMouseIn(mouseX, mouseY + scroll * 18)) {
					if (entry.filter == null) {
						this.func_146283_a(Collections.singletonList(I18nUtil.resolveKey("tile.regex_filter.gui.main.add")), mouseX, mouseY);
					} else {
						this.func_146283_a(Collections.singletonList(I18nUtil.resolveKey("tile.regex_filter.gui.main.edit")), mouseX, mouseY);
					}
					break;
				}
				if (entry.filter != null && entry.blacklistRect.isMouseIn(mouseX, mouseY + scroll * 18)) {
					this.func_146283_a(
						Collections.singletonList(I18nUtil.resolveKey("tile.regex_filter.gui.main." + (entry.filter.blacklist ? "blacklist" : "whitelist"))),
						mouseX,
						mouseY
					);
				}
			} else {
				break;
			}
		}
	}

	@Override
	protected void mouseClicked(int x, int y, int b) {
		super.mouseClicked(x, y, b);
		if (b == 0) {
			if (scrollRect.isMouseIn(x, y)) {
				scrollin = true;
			}
			for (int i = scroll; i <= scroll + 2; i++) {
				if (i < list.size()) {
					RegexEntry entry = list.get(i);
					if (entry.filter != null && entry.blacklistRect.isMouseIn(x, y + scroll * 18)) {
						playClick(1.0F);
						entry.filter.blacklist = !entry.filter.blacklist;
						entity.generateSyncPacket().__sendToServer();
					}
					if (entry.rect.isMouseIn(x, y + scroll * 18)) {
						playClick(1.0F);
						screenSwitching = true;
						mc.displayGuiScreen(new RegexFilterGUIFilter(inventorySlots, entity, entry.filter));
						break;
					}
				} else {
					break;
				}
			}
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int which) {
		super.mouseMovedOrUp(mouseX, mouseY, which);
		if (which == 0) {
			scrollin = false;
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = I18n.format(this.entity.getBlockType().getUnlocalizedName() + ".name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int maxScroll = Math.max(getMaxScroll(), 0);
		int scrollBarPos = 0;
		if (maxScroll > 0) {
			if (scrollin) {
				scroll = ScrollUtil._getScrollOffset(15, 52, mouseY - 17 - guiTop, maxScroll);
			}
			scrollBarPos = ScrollUtil.getScrollBarPos(15, 52, ScrollUtil._getScrollRatio(scroll, maxScroll));
		}
		drawTexturedModalRect(guiLeft + 156, guiTop + 17 + scrollBarPos, (maxScroll > 0) ? 176 : 188, 0, 12, 15);
		int pos = 0;
		for (int i = scroll; i <= scroll + 2; i++) {
			if (i < list.size()) {
				RegexEntry entry = list.get(i);
				if (entry.filter != null) {
					drawTexturedModalRect(guiLeft + 37, guiTop + 16 + pos * 18, 0, 185, 112, 18);
					String text = entry.filter.regex;
					if (fontRendererObj.getStringWidth(text) > 88) {
						StringBuilder trimmed = new StringBuilder();
						for (char c : entry.filter.regex.toCharArray()) {
							if (fontRendererObj.getStringWidth(trimmed.toString() + c) + truncatorLength <= 77) {
								trimmed.append(c);
							} else {
								trimmed.append("...");
								break;
							}
						}
						text = trimmed.toString();
					}
					fontRendererObj.drawStringWithShadow(text, guiLeft + 37 + 5, guiTop + 16 + pos * 18 + 5, 0xA6A6A6);
					Minecraft.getMinecraft().getTextureManager().bindTexture(texture);

					float color = entry.filter.blacklist ? 0.0F : 1.0F;
					if (entry.blacklistRect.isMouseIn(mouseX, mouseY + scroll * 18)) {
						color = entry.filter.blacklist ? 0.1F : 0.9F;
					}
					GL11.glColor4f(color, color, color, 1.0F);
					drawTexturedModalRect(
						entry.blacklistRect.guiLeft + entry.blacklistRect.x,
						entry.blacklistRect.guiTop + entry.blacklistRect.y - scroll * 18,
						112, 185, 10, 12
					);
					GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
				}
				if (entry.rect.isMouseIn(mouseX, mouseY + scroll * 18)) {
					GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
				}
				drawTexturedModalRect(
					entry.rect.guiLeft + entry.rect.x,
					entry.rect.guiTop + entry.rect.y - scroll * 18,
					entry.filter != null ? 225 : 239, 171,
					14, 14
				);
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			} else {
				break;
			}
			pos++;
		}
	}
}
