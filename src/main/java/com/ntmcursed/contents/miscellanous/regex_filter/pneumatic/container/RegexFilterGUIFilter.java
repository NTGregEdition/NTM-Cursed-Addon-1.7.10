package com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE.FilterType;
import com.ntmcursed.contents.miscellanous.regex_filter.pneumatic.RegexFilterTE.RegexFilter;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.GuiScreenLeafia;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SideOnly(Side.CLIENT)
public class RegexFilterGUIFilter extends GuiScreenLeafia implements IRegexFilterGUI {
	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/regex_filter.png");

	private final RegexFilterTE entity;
	private final Container container;
	public RegexFilter filter;
	private FilterType filterType = FilterType.RESOURCE_ID;
	private GuiTextField field;
	private FiaUIRect modeRect;
	private FiaUIRect saveRect;
	private boolean screenSwitching = false;

	public RegexFilterGUIFilter(Container container, RegexFilterTE entity, RegexFilter filter) {
		entity.gui = this;
		this.entity = entity;
		this.filter = filter;
		if (filter != null) {
			filterType = filter.type;
		}
		this.container = container;
		this.xSize = 176;
		this.ySize = 41;
	}

	@Override
	public void initGui() {
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		modeRect = new FiaUIRect(this, 132, 16, 18, 18);
		saveRect = new FiaUIRect(this, 151, 16, 18, 18);
		field = new GuiTextField(this.fontRendererObj, guiLeft + 8 + 4, guiTop + 18 + 4, 117 - 8, 10);
		field.setTextColor(0x5BBC00);
		field.setDisabledTextColour(0x499500);
		field.setEnableBackgroundDrawing(false);
		if (filter != null) {
			field.setText(filter.regex);
		}
		field.setMaxStringLength(50);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (field != null) {
			field.updateCursorCounter();
		}
	}

	@Override
	public void onSyncFilters() {
		if (filter == null) return;
		for (RegexFilter other : entity.filters) {
			if (other.equals(filter)) {
				filter = other;
				return;
			}
		}
		exitConfig();
	}

	private void exitConfig() {
		screenSwitching = true;
		mc.displayGuiScreen(new RegexFilterGUI(container, entity));
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		if (!screenSwitching && this.mc != null && this.mc.thePlayer != null) {
			container.onContainerClosed(mc.thePlayer);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		this.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (modeRect.isMouseIn(mouseX, mouseY)) {
			this.func_146283_a(
				Collections.singletonList(
					I18nUtil.resolveKey(
						"tile.regex_filter.gui.config.filter",
						I18nUtil.resolveKey("tile.regex_filter.gui.filter." + filterType.name())
					)
				),
				mouseX,
				mouseY
			);
		} else if (saveRect.isMouseIn(mouseX, mouseY)) {
			List<String> texts = new ArrayList<String>();
			if (isDelete()) {
				texts.add(I18nUtil.resolveKey("tile.regex_filter.gui.config.delete"));
			} else {
				texts.add(I18nUtil.resolveKey("tile.regex_filter.gui.config.save"));
				if (filter != null) {
					texts.add(I18nUtil.resolveKey("tile.regex_filter.gui.config.shift"));
				}
			}
			this.func_146283_a(texts, mouseX, mouseY);
		}
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPushMatrix();
		GL11.glTranslated(guiLeft, guiTop, 0.0D);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glPopMatrix();
	}

	@Override
	protected void mouseClicked(int x, int y, int mouseButton) {
		super.mouseClicked(x, y, mouseButton);
		if (field != null) {
			field.mouseClicked(x, y, mouseButton);
		}
		if (mouseButton == 0) {
			if (modeRect.isMouseIn(x, y)) {
				playClick(1.0F);
				filterType = FilterType.values()[(filterType.ordinal() + 1) % FilterType.values().length];
			} else if (saveRect.isMouseIn(x, y)) {
				if (isDelete()) {
					playClick(1.0F);
					entity.filters.remove(filter);
				} else {
					if (!LeafiaUtil.isRegexValid(field.getText())) {
						playDenied();
						return;
					}
					playClick(1.0F);
					RegexFilter f = filter;
					if (f == null) {
						f = new RegexFilter();
					}
					f.type = filterType;
					f.regex = field.getText();
					if (filter == null) {
						entity.filters.add(f);
					}
					filter = null;
				}
				entity.generateSyncPacket().__sendToServer();
				exitConfig();
			}
		}
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = I18n.format(this.entity.getBlockType().getUnlocalizedName() + ".name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
	}

	private boolean isDelete() {
		if (filter == null) return false;
		return Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
	}

	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		this.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 203, xSize, ySize);
		boolean valid = LeafiaUtil.isRegexValid(field.getText());

		if (modeRect.isMouseIn(mouseX, mouseY)) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
		}
		drawTexturedModalRect(guiLeft + 132, guiTop + 16, 200, filterType.ordinal() * 18, 18, 18);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		if (saveRect.isMouseIn(mouseX, mouseY)) {
			GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
		}
		drawTexturedModalRect(guiLeft + 151, guiTop + 16, isDelete() ? 194 : 176, 219, 18, 18);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		if (field.isFocused()) {
			drawTexturedModalRect(guiLeft + 8, guiTop + 18, 136, 185, 117, 14);
		}
		field.setTextColor(valid ? 0x5BBC00 : 0xD84747);
		field.setDisabledTextColour(valid ? 0x499500 : 0xA33A3A);
		field.drawTextBox();
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if ((keyCode == 1 || keyCode == 13) && field.isFocused()) {
			field.setFocused(false);
			return;
		}
		if (!field.textboxKeyTyped(typedChar, keyCode)) {
			if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
				exitConfig();
			}
		}
	}
}
