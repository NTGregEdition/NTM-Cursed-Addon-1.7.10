package com.ntmcursed.contents.gear.advisor.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.advisor.AdvisorItem;
import com.ntmcursed.contents.gear.advisor.AdvisorItem.AdvisorSignalType;
import com.ntmcursed.dev.LeafiaUtil.ScrollUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.net.CursedSoundNames;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class AdvisorUI extends GuiScreenLeafia implements IAdvisorUI {
	public static IAdvisorUI instance = null;
	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/items/advisor/ui/main.png");
	private static final ResourceLocation SOUND_ACTIVATE = new ResourceLocation(CursedSoundNames.ADVISOR_ACTIVATE);

	public boolean loading = true;
	boolean screenSwitching = false;
	FiaUIRect scrollRect;
	FiaUIRect dismissRect;
	FiaUIRect readRect;
	int dismissCooldown = 0;
	boolean scrollin = false;

	public List<HistoryElement> warnings = new ArrayList<HistoryElement>();
	int scroll = 0;
	int selection = -1;

	public AdvisorUI() {
		Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(SOUND_ACTIVATE, 1.0F));
		instance = this;
		xSize = 195;
		ySize = 145;
		Wave4GearPackets.sendAdvisorActionToServer(AdvisorSignalType.SYNC_REQUEST, null, 0);
	}

	public AdvisorUI(int scroll) {
		this.scroll = scroll;
		instance = this;
		xSize = 195;
		ySize = 145;
		Wave4GearPackets.sendAdvisorActionToServer(AdvisorSignalType.SYNC_REQUEST, null, 0);
	}

	@Override
	public void onGuiClosed() {
		if (screenSwitching) {
			return;
		}
		instance = null;
		Wave4GearPackets.sendAdvisorActionToServer(AdvisorSignalType.CLOSE, null, 0);
		super.onGuiClosed();
	}

	public void updateRects() {
		for (HistoryElement warning : warnings) {
			warning.rect.updateGuiPosition(this);
			warning.dirty = false;
		}
	}

	void drawButton(String s, FiaUIRect rect) {
		int width = fontRendererObj.getStringWidth(s);
		fontRendererObj.drawString(s, rect.guiLeft + rect.x + rect.w / 2 - width / 2, rect.guiTop + rect.y + 3, 4210752);
	}

	@Override
	public void initGui() {
		super.initGui();
		scrollRect = new FiaUIRect(this, 175, 18, 12, 106);
		dismissRect = new FiaUIRect(this, 90, 127, 48, 13);
		readRect = new FiaUIRect(this, 140, 127, 48, 13);
		updateRects();
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int i = -MathHelper.clamp_int(Mouse.getEventDWheel(), -1, 1);
		if (getMaxScroll() > 0) {
			scroll += i;
			scroll = MathHelper.clamp_int(scroll, 0, getMaxScroll());
		}
	}

	@Override
	protected void mouseClicked(int x, int y, int b) {
		super.mouseClicked(x, y, b);
		if (b == 0) {
			if (scrollRect.isMouseIn(x, y)) {
				scrollin = true;
			} else if (dismissRect.isMouseIn(x, y)) {
				if (selection != -1) {
					playClick(1.0F);
					int dismissIndex = warnings.size() - 1 - selection;
					Wave4GearPackets.sendAdvisorActionToServer(AdvisorSignalType.DISMISS, null, dismissIndex);
					selection = -1;
				} else {
					playDenied();
				}
			} else if (readRect.isMouseIn(x, y)) {
				if (selection != -1) {
					playClick(1.0F);
					HistoryElement element = warnings.get(selection);
					screenSwitching = true;
					Minecraft.getMinecraft().displayGuiScreen(
							new AdvisorUIRead(I18nUtil.resolveKey(AdvisorItem.msgRoot + element.key + ".message"), scroll)
					);
				} else {
					playDenied();
				}
			} else {
				selection = -1;
			}
			for (int i = scroll; i <= scroll + 5; i++) {
				if (i < warnings.size()) {
					HistoryElement element = warnings.get(i);
					if (element.rect.isMouseIn(x, y + 18 * scroll)) {
						selection = i;
						playClick(1.0F);
					}
				}
			}
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		super.mouseMovedOrUp(mouseX, mouseY, state);
		if (state == 0) {
			scrollin = false;
		}
	}

	public static class HistoryElement {
		final String key;
		final FiaUIRect rect;
		final int index;
		boolean dirty = true;

		public HistoryElement(String key, int index) {
			this.key = key;
			this.index = index;
			rect = new FiaUIRect(8, 17 + 18 * index, 162, 18);
		}
	}

	int getMaxScroll() {
		return warnings.size() - 6;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, f);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPushMatrix();
		GL11.glTranslated(guiLeft, guiTop, 0.0D);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glPopMatrix();
	}

	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = I18n.format(Wave4GearRegistrar.advisor.getUnlocalizedName() + ".name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
	}

	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		if (loading) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
		} else {
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		}
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (loading) {
			fontRendererObj.drawString(
					"Loading...",
					(int) (guiLeft + xSize / 2.0F - 0.5F - fontRendererObj.getStringWidth("Loading...") / 2.0F),
					(int) (guiTop + ySize / 2.0F - 6.5F),
					0xFFFFFF,
					true
			);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			return;
		}
		int maxScroll = Math.max(getMaxScroll(), 0);
		scroll = MathHelper.clamp_int(scroll, 0, maxScroll);
		int scrollBarPos = 0;
		if (maxScroll > 0) {
			if (scrollin) {
				scroll = ScrollUtil._getScrollOffset(15, 106, mouseY - 18 - guiTop, maxScroll);
			}
			scrollBarPos = ScrollUtil.getScrollBarPos(15, 106, ScrollUtil._getScrollRatio(scroll, maxScroll));
		}
		drawTexturedModalRect(guiLeft + 175, guiTop + 18 + scrollBarPos, (maxScroll > 0) ? 195 : 207, 0, 12, 15);

		if (dismissRect.isMouseIn(mouseX, mouseY)) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
		}
		if (dismissCooldown > 0) {
			dismissCooldown--;
			drawTexturedModalByFiaRect(dismissRect, 0, 181);
		} else if (dismissRect.isMouseIn(mouseX, mouseY)) {
			drawTexturedModalByFiaRect(dismissRect, 90, 127);
		}

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		if (readRect.isMouseIn(mouseX, mouseY)) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
			drawTexturedModalByFiaRect(readRect, 140, 127);
		}

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		for (int i = scroll; i <= scroll + 5; i++) {
			if (i < warnings.size()) {
				HistoryElement element = warnings.get(i);
				if (element.rect.isMouseIn(mouseX, mouseY + 18 * scroll)) {
					GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
				}
				drawTexturedModalRect(
						element.rect.guiLeft + element.rect.x,
						element.rect.guiTop + element.rect.y - scroll * 18,
						0,
						(selection == i) ? 163 : 145,
						162,
						18
				);
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
				fontRendererObj.drawString(
						I18nUtil.resolveKey(AdvisorItem.msgRoot + element.key + ".name"),
						element.rect.guiLeft + element.rect.x + 5,
						element.rect.guiTop + element.rect.y + 5 - scroll * 18,
						0xa6a6a6,
						true
				);
				Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			}
		}
		drawButton(I18nUtil.resolveKey("item.advisor.gui.main.dismiss"), dismissRect);
		drawButton(I18nUtil.resolveKey("item.advisor.gui.main.read"), readRect);
	}
}
