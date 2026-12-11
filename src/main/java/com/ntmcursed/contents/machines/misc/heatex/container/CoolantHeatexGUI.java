package com.ntmcursed.contents.machines.misc.heatex.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.misc.heatex.CoolantHeatexTE;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;
import java.util.Collections;

/**
 * Client GUI for the Coolant Heat Exchanger.
 */
@SideOnly(Side.CLIENT)
public class CoolantHeatexGUI extends LCEGuiInfoContainer {

	private final CoolantHeatexTE heatex;
	static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/gui/lftr/gui_heatex.png");
	private GuiTextField fieldCycles;
	private GuiTextField fieldDelay;
	private FiaUIRect ntmfSwitch;
	private FiaUIRect coolantMode;

	public CoolantHeatexGUI(InventoryPlayer invPlayer, CoolantHeatexTE heatex) {
		super(new CoolantHeatexContainer(invPlayer, heatex));
		this.heatex = heatex;
		this.xSize = 176;
		this.ySize = 204;
	}

	@Override
	public void initGui() {
		super.initGui();
		ntmfSwitch = new FiaUIRect(this, 50, 72, 51, 16);
		coolantMode = new FiaUIRect(this, 107, 78, 14, 18);
		Keyboard.enableRepeatEvents(true);
		this.fieldCycles = new GuiTextField(this.fontRendererObj, guiLeft + 73 - 6, guiTop + 31, 30, 10);
		initText(this.fieldCycles);
		this.fieldCycles.setText(String.valueOf(heatex.amountToCool));

		this.fieldDelay = new GuiTextField(this.fontRendererObj, guiLeft + 73 - 6, guiTop + 49, 30, 10);
		initText(this.fieldDelay);
		this.fieldDelay.setText(String.valueOf(heatex.tickDelay));
	}

	protected void initText(GuiTextField field) {
		field.setTextColor(0x00ff00);
		field.setDisabledTextColour(0x00ff00);
		field.setEnableBackgroundDrawing(false);
		field.setMaxStringLength(5);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (fieldCycles != null) {
			fieldCycles.updateCursorCounter();
		}
		if (fieldDelay != null) {
			fieldDelay.updateCursorCounter();
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		this.drawElectricityInfo(this, mouseX, mouseY, guiLeft + 152, guiTop + 18, 16, 52, heatex.power, CoolantHeatexTE.maxPower);

		if (ntmfSwitch.isMouseIn(mouseX, mouseY)) {
			this.func_146283_a(Arrays.asList(
				EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("gui.coolant_heatex.ntmfswitch.title"),
				EnumChatFormatting.LIGHT_PURPLE + " " + I18nUtil.resolveKey("gui.coolant_heatex.ntmfswitch.desc.ff"),
				EnumChatFormatting.LIGHT_PURPLE + " " + I18nUtil.resolveKey("gui.coolant_heatex.ntmfswitch.desc.ntmf"),
				" " + I18nUtil.resolveKey("gui.coolant_heatex.ntmfswitch", heatex.ntmfMode ? "NTMF" : "FF")
			), mouseX, mouseY);
		}

		if (coolantMode.isMouseIn(mouseX, mouseY)) {
			int idx = Math.floorMod(heatex.coolantMode, CoolantHeatexTE.coolants.length);
			this.func_146283_a(Arrays.asList(
				I18nUtil.resolveKey("gui.coolant_heatex.coolant", CoolantHeatexTE.coolants[idx].getLocalizedName()).split("\\$")
			), mouseX, mouseY);
		}

		if (guiLeft + 70 - 6 <= mouseX && guiLeft + 70 - 6 + 36 > mouseX && guiTop + 26 < mouseY && guiTop + 26 + 18 >= mouseY) {
			this.func_146283_a(Collections.singletonList(I18nUtil.resolveKey("gui.heatex.amount")), mouseX, mouseY);
		}
		if (guiLeft + 70 - 6 <= mouseX && guiLeft + 70 - 6 + 36 > mouseX && guiTop + 44 < mouseY && guiTop + 44 + 18 >= mouseY) {
			this.func_146283_a(Collections.singletonList(I18nUtil.resolveKey("gui.heatex.cycle")), mouseX, mouseY);
		}

		LeafiaClientUtil.renderTankInfo(heatex.ntmf_inputB, this, mouseX, mouseY, guiLeft + 107, guiTop + 18, 16, 52);
		LeafiaClientUtil.renderTankInfo(heatex.ntmf_outputB, this, mouseX, mouseY, guiLeft + 124, guiTop + 79, 10, 16);
		if (heatex.ntmfMode) {
			LeafiaClientUtil.renderTankInfo(heatex.ntmf_inputA, this, mouseX, mouseY, guiLeft + 17, guiTop + 18, 16, 52);
			LeafiaClientUtil.renderTankInfo(heatex.ntmf_outputA, this, mouseX, mouseY, guiLeft + 41, guiTop + 18, 16, 52);
		} else {
			LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 17, guiTop + 18, 16, 52, heatex.ff_inputA, CursedFluidCompat.toFF(heatex.inputFilter));
			LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 41, guiTop + 18, 16, 52, heatex.ff_outputA, CursedFluidCompat.toFF(heatex.outputFilter));
		}

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (mouseButton == 0) {
			if (ntmfSwitch.isMouseIn(mouseX, mouseY)) {
				playClick(1);
				LeafiaPacket._start(heatex).__write(0, false).__sendToServer();
			}
			if (coolantMode.isMouseIn(mouseX, mouseY)) {
				playClick(1);
				LeafiaPacket._start(heatex).__write(0, true).__sendToServer();
			}
		}
		this.fieldCycles.mouseClicked(mouseX, mouseY, mouseButton);
		this.fieldDelay.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.heatex.hasCustomInventoryName() ? this.heatex.getInventoryName() : I18n.format(this.heatex.getName());

		this.fontRendererObj.drawString(name, 94 - this.fontRendererObj.getStringWidth(name) / 2, 6, 0xC7C1A3);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (heatex.power >= CoolantHeatexTE.powerConsumption) {
			drawTexturedModalRect(guiLeft + 156, guiTop + 4, 176, 52, 9, 12);
		}

		int j = (int) (heatex.power * 52 / CoolantHeatexTE.maxPower);
		drawTexturedModalRect(guiLeft + 152, guiTop + 70 - j, 176, 52 - j, 16, j);

		// ff/ntmf switch
		drawTexturedModalRect(guiLeft + (heatex.ntmfMode ? 71 : 60), guiTop + 72, 192, 0, 10, 16);

		// coolant switch
		int idx = Math.floorMod(heatex.coolantMode, CoolantHeatexTE.coolants.length);
		drawTexturedModalRect(guiLeft + 107, guiTop + 78, 202 + 14 * idx, 0, 14, 18);

		heatex.ntmf_inputB.renderTank(guiLeft + 107, guiTop + 18 + 52, zLevel, 16, 52);
		heatex.ntmf_outputB.renderTank(guiLeft + 124, guiTop + 79 + 16, zLevel, 10, 16);
		if (heatex.ntmfMode) {
			heatex.ntmf_inputA.renderTank(guiLeft + 17, guiTop + 18 + 52, zLevel, 16, 52);
			heatex.ntmf_outputA.renderTank(guiLeft + 41, guiTop + 18 + 52, zLevel, 16, 52);
		} else {
			LeafiaClientUtil.drawLiquid(heatex.ff_inputA, guiLeft + 17, guiTop + 18 + 52, zLevel, 16, 52, 0, 28);
			LeafiaClientUtil.drawLiquid(heatex.ff_outputA, guiLeft + 41, guiTop + 18 + 52, zLevel, 16, 52, 0, 28);
		}
		this.fieldCycles.drawTextBox();
		this.fieldDelay.drawTextBox();
	}

	@Override
	protected void keyTyped(char c, int i) {
		if (this.fieldCycles.textboxKeyTyped(c, i)) {
			int cyc = Math.max(NumberUtils.toInt(this.fieldCycles.getText()), 1);
			LeafiaPacket._start(heatex).__write(1, cyc).__sendToServer();
			return;
		}
		if (this.fieldDelay.textboxKeyTyped(c, i)) {
			int delay = Math.max(NumberUtils.toInt(this.fieldDelay.getText()), 1);
			LeafiaPacket._start(heatex).__write(2, delay).__sendToServer();
			return;
		}

		super.keyTyped(c, i);
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
}
