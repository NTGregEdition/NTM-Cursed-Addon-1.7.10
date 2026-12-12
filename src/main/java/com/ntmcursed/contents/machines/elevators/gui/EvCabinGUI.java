package com.ntmcursed.contents.machines.elevators.gui;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.ElevatorServerPacket;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.BellButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.CloseButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.ElevatorButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.FireButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.FloorButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.OpenButton;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SideOnly(Side.CLIENT)
public class EvCabinGUI extends LCEGuiInfoContainer {
	static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/gui/elevators/cab_002.png");
	final ElevatorEntity entity;

	final List<FiaUIRect> addMenuRects = new ArrayList<FiaUIRect>();
	static final String[] addMenuButtons = new String[]{"Floor", "Fire", "Open", "Close", "Bell"};
	FiaUIRect addBtn;
	FiaUIRect rmBtn;
	int addBtnTimer = 0;
	int rmBtnTimer = 0;
	boolean renderAddMenu = false;
	int addMenuTimer = 0;
	int addMenuSelection = -1;
	int buttonSelection = -1;
	boolean dragging = false;

	private final GuiTextField[] fields = new GuiTextField[3];
	private final FiaUIRect[] fieldButtons = new FiaUIRect[3];
	private final int[] fieldButtonTicks = new int[3];

	int lastLength = -1;
	int startX = 0;
	int startY = 0;
	ElevatorButton buttonToReset = null;

	public EvCabinGUI(EntityPlayer player, ElevatorEntity entity) {
		super(new EvCabinContainer(player, entity));
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 173;
	}

	@Override
	public void initGui() {
		super.initGui();
		addMenuRects.clear();
		int spacing = 15;
		int yOffset = addMenuButtons.length * spacing / 2;
		for (int i = 0; i < addMenuButtons.length; i++) {
			addMenuRects.add(new FiaUIRect(this, xSize / 2 - 40, ySize / 2 - yOffset + spacing * i, 80, 13));
		}
		Keyboard.enableRepeatEvents(true);
		for (int z = 0; z < 3; z++) {
			fields[z] = new GuiTextField(this.fontRendererObj, guiLeft + 120, guiTop + 11 + 19 * z, 29, 9);
			fields[z].setTextColor(0x5BBC00);
			fields[z].setDisabledTextColour(0x499500);
			fields[z].setEnableBackgroundDrawing(false);
			fieldButtons[z] = new FiaUIRect(this, 152, 5 + 19 * z, 18, 18);
		}
		addBtn = new FiaUIRect(this, 114, 62, 27, 13);
		rmBtn = new FiaUIRect(this, 143, 62, 27, 13);
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		super.onGuiClosed();
	}

	private void drawHoverText(String text, int mouseX, int mouseY) {
		this.func_146283_a(Collections.singletonList(text), mouseX, mouseY);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		if (!renderAddMenu) {
			super.drawScreen(mouseX, mouseY, partialTicks);
			if (entity.buttons.size() < lastLength) {
				if (buttonToReset != null) {
					buttonToReset.x = startX;
					buttonToReset.y = startY;
					buttonToReset = null;
				}
				buttonSelection = -1;
				dragging = false;
				lastLength = entity.buttons.size();
			}
			if (dragging && buttonSelection >= 0 && buttonSelection < entity.buttons.size()) {
				ElevatorButton button = entity.buttons.get(buttonSelection);
				int x = (mouseX - 92 - guiLeft) / 3;
				int y = Math.round((78.5F - (mouseY - guiTop)) / 3.0F);
				button.x = x;
				button.y = y;
			} else {
				if (fieldButtons[0].isMouseIn(mouseX, mouseY)) {
					drawHoverText(I18nUtil.resolveKey("gui.evcab.floor"), mouseX, mouseY);
				}
				if (fieldButtons[1].isMouseIn(mouseX, mouseY)) {
					drawHoverText(I18nUtil.resolveKey("gui.evcab.floordisplay"), mouseX, mouseY);
				}
				if (fieldButtons[2].isMouseIn(mouseX, mouseY)) {
					drawHoverText(I18nUtil.resolveKey("gui.evcab.label"), mouseX, mouseY);
				}
				if (addBtn.isMouseIn(mouseX, mouseY)) {
					drawHoverText(I18nUtil.resolveKey("gui.evcab.add"), mouseX, mouseY);
				}
				if (rmBtn.isMouseIn(mouseX, mouseY)) {
					drawHoverText(I18nUtil.resolveKey("gui.evcab.rm"), mouseX, mouseY);
				}
				for (int i = 0; i < entity.buttons.size(); i++) {
					ElevatorButton button = entity.buttons.get(i);
					FiaUIRect rect = getButtonRect(button.x, button.y);
					if (rect.isMouseIn(mouseX, mouseY)) {
						String s = "Error!";
						if (button instanceof FloorButton) s = ((FloorButton) button).label;
						else if (button instanceof OpenButton) s = "Open";
						else if (button instanceof CloseButton) s = "Close";
						else if (button instanceof BellButton) s = "Bell";
						else if (button instanceof FireButton) s = "Fire Service";
						drawHoverText(s, mouseX, mouseY);
					}
				}
			}
		} else {
			drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
			drawDefaultBackground();
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			for (int i = 0; i < addMenuButtons.length; i++) {
				FiaUIRect rect = addMenuRects.get(i);
				String s = addMenuButtons[i];
				if ("Fire".equals(s)) s = s + " Service";
				else s = s + " Button";
				drawTexturedModalRect(rect.absX(), rect.absY(), 176, addMenuSelection == i ? 13 : 0, rect.w, rect.h);
				this.fontRendererObj.drawString(s, rect.absX() + rect.w / 2 - this.fontRendererObj.getStringWidth(s) / 2, rect.absY() + 3, 4210752);
				LeafiaGls.color(1, 1, 1);
				Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			}
			if (addMenuSelection >= 0) {
				addMenuTimer++;
				if (addMenuTimer >= 10) {
					addMenuTimer = 0;
					addMenuSelection = -1;
					renderAddMenu = false;
				}
			}
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		if (!renderAddMenu) {
			super.mouseClicked(mouseX, mouseY, mouseButton);
			if (mouseButton == 0 && !dragging) {
				if (addBtn.isMouseIn(mouseX, mouseY) && addBtnTimer <= 0) {
					addBtnTimer = 20;
					renderAddMenu = true;
					playClick(1.0F);
				}
				if (rmBtn.isMouseIn(mouseX, mouseY)) {
					if (buttonSelection != -1) {
						rmBtnTimer = 20;
						playClick(1.0F);
						CursedNet.wrapper.sendToServer(ElevatorServerPacket.buttonRemove(entity, buttonSelection));
						buttonSelection = -1;
					} else {
						playDenied();
					}
				}
				for (int i = 0; i < entity.buttons.size(); i++) {
					ElevatorButton button = entity.buttons.get(i);
					FiaUIRect rect = new FiaUIRect(this, getButtonUIX(button.x), getButtonUIY(button.y), 6, 3);
					if (rect.isMouseIn(mouseX, mouseY)) {
						if (buttonSelection != i) {
							buttonSelection = i;
							if (button instanceof FloorButton) {
								FloorButton floor = (FloorButton) button;
								fields[0].setText(Integer.toString(floor.floor));
								String disp = entity.specialDisplayFloors.get(floor.floor);
								fields[1].setText(disp != null ? disp : Integer.toString(floor.floor));
								fields[2].setText(floor.label);
							} else {
								fields[0].setText("");
								fields[1].setText("");
								fields[2].setText("");
							}
							playClick(1.5F);
						} else {
							dragging = true;
							buttonToReset = button;
							startX = button.x;
							startY = button.y;
						}
						return;
					}
				}
				boolean savePressed = false;
				for (int i = 0; i < 3; i++) {
					if (fieldButtons[i].isMouseIn(mouseX, mouseY)) {
						if (buttonSelection < 0 || buttonSelection >= entity.buttons.size()
								|| !(entity.buttons.get(buttonSelection) instanceof FloorButton)) {
							playDenied();
							break;
						}
						savePressed = true;
						if (i == 0) {
							try {
								int floorNum = Integer.parseInt(fields[0].getText());
								playClick(1.0F);
								fieldButtonTicks[0] = 20;
								CursedNet.wrapper.sendToServer(ElevatorServerPacket.buttonEditFloor(entity, buttonSelection, floorNum));
							} catch (NumberFormatException ignored) {
								playDenied();
							}
						} else {
							playClick(1.0F);
							fieldButtonTicks[i] = 20;
							CursedNet.wrapper.sendToServer(ElevatorServerPacket.buttonEditText(entity, buttonSelection, i, fields[i].getText()));
						}
					}
				}
				boolean fieldPressed = false;
				for (int z = 0; z < 3; z++) {
					fields[z].mouseClicked(mouseX, mouseY, mouseButton);
					fieldPressed = fields[z].isFocused() || fieldPressed;
				}
				if (!savePressed && !fieldPressed) {
					buttonSelection = -1;
					fields[0].setText("");
					fields[1].setText("");
					fields[2].setText("");
				}
			}
		} else if (mouseButton == 0 && addMenuSelection < 0) {
			for (int i = 0; i < addMenuButtons.length; i++) {
				if (addMenuRects.get(i).isMouseIn(mouseX, mouseY)) {
					addMenuSelection = i;
					playClick(1.0F);
					CursedNet.wrapper.sendToServer(ElevatorServerPacket.buttonAdd(entity, i));
					return;
				}
			}
			renderAddMenu = false;
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		super.mouseMovedOrUp(mouseX, mouseY, state);
		if (state == 0 && dragging) {
			dragging = false;
			buttonToReset = null;
			if (buttonSelection >= 0 && buttonSelection < entity.buttons.size()) {
				ElevatorButton button = entity.buttons.get(buttonSelection);
				CursedNet.wrapper.sendToServer(ElevatorServerPacket.buttonMove(entity, buttonSelection, button.x, button.y));
			}
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
	}

	int getButtonUIX(int btnX) {
		return 92 + btnX * 3 - 3;
	}

	int getButtonUIY(int btnY) {
		return 80 - btnY * 3 - 3;
	}

	FiaUIRect getButtonRect(int x, int y) {
		return new FiaUIRect(this, getButtonUIX(x), getButtonUIY(y), 6, 3);
	}

	void renderButtons(int ox, int oy) {
		for (int i = 0; i < entity.buttons.size(); i++) {
			ElevatorButton button = entity.buttons.get(i);
			drawTexturedModalRect(ox + getButtonUIX(button.x), oy + getButtonUIY(button.y), 176 + (i == buttonSelection ? 6 : 0), 39, 6, 3);
		}
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		drawDefaultBackground();
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		for (int z = 0; z < 3; z++) {
			if (fields[z].isFocused()) {
				drawTexturedModalRect(guiLeft + 116, guiTop + 7 + 19 * z, 188, 39, 32, 14);
			}
		}
		for (int z = 0; z < 3; z++) {
			fields[z].drawTextBox();
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		LeafiaGls.color(1, 1, 1);
		for (int i = 0; i < 3; i++) {
			if (fieldButtonTicks[i] > 0) {
				fieldButtonTicks[i]--;
				drawTexturedModalRect(fieldButtons[i].absX(), fieldButtons[i].absY(), 230, 26, 18, 18);
			}
		}
		if (addBtnTimer > 0) {
			addBtnTimer--;
			drawTexturedModalRect(addBtn.absX(), addBtn.absY(), 176, 26, addBtn.w, addBtn.h);
		}
		if (rmBtnTimer > 0) {
			rmBtnTimer--;
			drawTexturedModalRect(rmBtn.absX(), rmBtn.absY(), 203, 26, rmBtn.w, rmBtn.h);
		}
		renderButtons(guiLeft, guiTop);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		for (int z = 0; z < 3; z++) {
			if (fields[z].textboxKeyTyped(typedChar, keyCode)) return;
		}
		super.keyTyped(typedChar, keyCode);
	}
}
