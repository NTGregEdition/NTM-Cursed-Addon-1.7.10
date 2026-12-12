package com.ntmcursed.contents.machines.processing.mixingvat.container;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatTE;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import org.lwjgl.opengl.GL11;

import java.util.Collections;

/** Client GUI for the Nuclear Mixing Vat mode. */
@SideOnly(Side.CLIENT)
public class MixingVatNclrGUI extends LCEGuiInfoContainer {

	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/processing/mixingvat_nuclear.png");
	private final MixingVatTE vat;
	private FiaUIRect clear;

	public MixingVatNclrGUI(InventoryPlayer invPlayer, MixingVatTE vat) {
		super(new MixingVatContainer(invPlayer, vat));
		this.vat = vat;

		this.xSize = 210;
		this.ySize = 203;
	}

	@Override
	public void initGui() {
		super.initGui();
		clear = new FiaUIRect(this, 156, 39, 8, 8);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		Fluid ffType = CursedFluidCompat.toFF(vat.inputTypeNc);
		LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 26, guiTop + 17, 16, 52, vat.tankNc0, ffType);
		LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 134, guiTop + 17, 16, 52, vat.tankNc1, ffType);

		this.drawElectricityInfo(this, mouseX, mouseY, guiLeft + 186, guiTop + 18, 16, 35, vat.power, MixingVatTE.maxPower);

		if (clear != null && clear.isMouseIn(mouseX, mouseY)) {
			this.func_146283_a(Collections.singletonList(I18nUtil.resolveKey("gui.desc.voidcontents")), mouseX, mouseY);
		}

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (clear != null && clear.isMouseIn(mouseX, mouseY) && mouseButton == 0) {
			playClick(1.0F);
			LeafiaPacket._start(vat).__write(0, true).__sendToServer();
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.vat.hasCustomInventoryName()
				? this.vat.getInventoryName()
				: I18n.format(this.vat.getInventoryName());

		this.fontRendererObj.drawString(name, 176 / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		this.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int i = (int) vat.getPowerRemainingScaled(35);
		drawTexturedModalRect(guiLeft + 186, guiTop + 53 - i, 210, 35 - i, 16, i);
		if (vat.power >= 1000L / 20L) {
			drawTexturedModalRect(guiLeft + 190, guiTop + 4, 210, 35, 9, 12);
		}

		int j = (int) vat.getProgressScaled(54);
		drawTexturedModalRect(guiLeft + 70, guiTop + 54, 0, 203, j, 16);

		LeafiaClientUtil.drawLiquid(vat.tankNc0, guiLeft, guiTop, zLevel, 16, 52, 44 - 18, 97);
		LeafiaClientUtil.drawLiquid(vat.tankNc1, guiLeft, guiTop, zLevel, 16, 52, 44 - 18 + 108, 97);
	}
}
