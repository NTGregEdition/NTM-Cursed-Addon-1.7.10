package com.ntmcursed.contents.machines.reactors.rbmk.columns.control_auto.container;

import com.hbm.inventory.container.ContainerRBMKControlAuto;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlAuto;
import com.hbm.util.BobMathUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.gui.FiaUIRect;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKControlAuto;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RBMKControlAutoGUI extends LCEGuiInfoContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/gui/reactors/rbmk_control_auto_az5able.png");
	private final TileEntityRBMKControlAuto rod;
	private final GuiTextField[] fields;

	private static final int OFFS_A = 13;
	private static final int OFFS_B = 16;

	private FiaUIRect rectBulb;
	private FiaUIRect rectAll;
	private FiaUIRect rectOne;

	public RBMKControlAutoGUI(InventoryPlayer invPlayer, TileEntityRBMKControlAuto tedf) {
		super(new ContainerRBMKControlAuto(invPlayer, tedf));
		this.rod = tedf;
		this.fields = new GuiTextField[4];
		this.xSize = 176;
		this.ySize = 186;
	}

	@Override
	public void initGui() {
		super.initGui();
		this.rectBulb = new FiaUIRect(this, 151, 34, 10, 11);
		this.rectAll = new FiaUIRect(this, 151, 54, 10, 10);
		this.rectOne = new FiaUIRect(this, 151, 70, 10, 10);
		Keyboard.enableRepeatEvents(true);

		for (int i = 0; i < 4; i++) {
			this.fields[i] = new GuiTextField(this.fontRendererObj, guiLeft + 30 - OFFS_A, guiTop + 27 + 11 * i, 26, 6);
			this.fields[i].setTextColor(-1);
			this.fields[i].setDisabledTextColour(-1);
			this.fields[i].setEnableBackgroundDrawing(false);

			if (i < 2) {
				this.fields[i].setMaxStringLength(3);
			} else {
				this.fields[i].setMaxStringLength(4);
			}
		}

		this.fields[0].setText(String.valueOf((int) rod.levelUpper));
		this.fields[1].setText(String.valueOf((int) rod.levelLower));
		this.fields[2].setText(String.valueOf((int) rod.heatUpper));
		this.fields[3].setText(String.valueOf((int) rod.heatLower));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 124 - OFFS_B, guiTop + 29, 16, 56, mouseX, mouseY,
			new String[]{ (int) (rod.level * 100) + "%" });

		if (rod.isPowered()) {
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 136, guiTop + 21, 16, 16, mouseX, mouseY,
				new String[]{ BobMathUtil.getShortNumber(rod.power) + " / " + BobMathUtil.getShortNumber(50000L) + "HE" });
		}

		String func = "Function: ";
		if (rod.function != null) {
			switch (rod.function) {
				case LINEAR:
					func += "Linear";
					break;
				case QUAD_UP:
					func += "Quadratic";
					break;
				case QUAD_DOWN:
					func += "Inverse Quadratic";
					break;
			}
		}

		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 58 - OFFS_A, guiTop + 26, 28, 19, mouseX, mouseY, new String[]{ func });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 61 - OFFS_A, guiTop + 48, 22, 10, mouseX, mouseY, new String[]{ "Select linear interpolation" });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 61 - OFFS_A, guiTop + 59, 22, 10, mouseX, mouseY, new String[]{ "Select quadratic interpolation" });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 61 - OFFS_A, guiTop + 70, 22, 10, mouseX, mouseY, new String[]{ "Select inverse quadratic interpolation" });

		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 28 - OFFS_A, guiTop + 26, 30, 10, mouseX, mouseY, new String[]{ "Level at max heat", "Should be smaller than level at min heat" });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 28 - OFFS_A, guiTop + 37, 30, 10, mouseX, mouseY, new String[]{ "Level at min heat", "Should be larger than level at min heat" });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 28 - OFFS_A, guiTop + 48, 30, 10, mouseX, mouseY, new String[]{ "Max heat", "Must be larger than min heat" });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 28 - OFFS_A, guiTop + 59, 30, 10, mouseX, mouseY, new String[]{ "Min heat", "Must be smaller than max heat" });
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 28 - OFFS_A, guiTop + 70, 30, 10, mouseX, mouseY, new String[]{ "Save parameters" });

		IMixinTileEntityRBMKControlAuto mixin = (IMixinTileEntityRBMKControlAuto) rod;
		if (rectBulb.isMouseIn(mouseX, mouseY)) {
			drawFluidInfo(new String[]{ mixin.leafia$getScrammed() ? EnumChatFormatting.GOLD + "Rod is shut off" : "Rod is active" }, mouseX, mouseY);
		}
		if (rectAll.isMouseIn(mouseX, mouseY)) {
			drawFluidInfo(new String[]{ "Acknowledge All" }, mouseX, mouseY);
		}
		if (rectOne.isMouseIn(mouseX, mouseY)) {
			drawFluidInfo(new String[]{ "Acknowledge" }, mouseX, mouseY);
		}
	}

	@Override
	protected void mouseClicked(int x, int y, int i) {
		super.mouseClicked(x, y, i);

		for (int j = 0; j < 4; j++) {
			this.fields[j].mouseClicked(x, y, i);
		}
		if (i == 0) {
			if (rectOne.isMouseIn(x, y)) {
				IMixinTileEntityRBMKControlAuto mixin = (IMixinTileEntityRBMKControlAuto) rod;
				if (mixin.leafia$getScrammed()) {
					playClick(1.0F);
					NBTTagCompound data = new NBTTagCompound();
					data.setBoolean("acknowledge", false);
					PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, rod.xCoord, rod.yCoord, rod.zCoord));
				} else {
					playDenied();
				}
			}

			if (rectAll.isMouseIn(x, y)) {
				playClick(1.0F);
				NBTTagCompound data = new NBTTagCompound();
				data.setBoolean("acknowledge", true);
				PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, rod.xCoord, rod.yCoord, rod.zCoord));
			}

			if (guiLeft + 28 - OFFS_A <= x && guiLeft + 28 + 30 - OFFS_A > x && guiTop + 70 < y && guiTop + 70 + 10 >= y) {
				playClick(1.0F);
				NBTTagCompound data = new NBTTagCompound();
				double[] vals = new double[]{ 0D, 0D, 0D, 0D };

				for (int k = 0; k < 4; k++) {
					double clamp = k < 2 ? 100.0D : 9999.0D;
					if (NumberUtils.isNumber(fields[k].getText())) {
						int j = (int) MathHelper.clamp_double(Double.parseDouble(fields[k].getText()), 0.0D, clamp);
						fields[k].setText(String.valueOf(j));
						vals[k] = j;
					} else {
						fields[k].setText("0");
					}
				}

				data.setDouble("levelUpper", vals[0]);
				data.setDouble("levelLower", vals[1]);
				data.setDouble("heatUpper", vals[2]);
				data.setDouble("heatLower", vals[3]);

				PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, rod.xCoord, rod.yCoord, rod.zCoord));
			}

			for (int k = 0; k < 3; k++) {
				if (guiLeft + 61 - OFFS_A <= x && guiLeft + 61 + 22 - OFFS_A > x && guiTop + 48 + k * 11 < y && guiTop + 48 + 10 + k * 11 >= y) {
					playClick(1.0F);
					NBTTagCompound data = new NBTTagCompound();
					data.setInteger("function", k);
					PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, rod.xCoord, rod.yCoord, rod.zCoord));
				}
			}
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = I18n.format(this.rod.getName());
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (((IMixinTileEntityRBMKControlAuto) rod).leafia$getScrammed() && System.currentTimeMillis() % 500L < 250L) {
			drawTexturedModalRect(guiLeft + 144, guiTop + 26, 0, 186, 24, 25);
		}

		int height = (int) (56 * (1D - rod.level));
		if (height > 0) {
			drawTexturedModalRect(guiLeft + 124 - OFFS_B, guiTop + 29, 176, 56 - height, 8, height);
		}

		int f = rod.function != null ? rod.function.ordinal() : 0;
		drawTexturedModalRect(guiLeft + 59 - OFFS_A, guiTop + 27, 184, f * 19, 26, 19);

		if (rod.isPowered()) {
			drawTexturedModalRect(guiLeft + 136, guiTop + 21, 210, rod.hasPower ? 16 : 0, 16, 16);
		}

		for (int i = 0; i < 4; i++) {
			this.fields[i].drawTextBox();
		}
	}

	@Override
	protected void keyTyped(char c, int i) {
		for (int j = 0; j < 4; j++) {
			if (this.fields[j].textboxKeyTyped(c, i)) {
				return;
			}
		}
		super.keyTyped(c, i);
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		super.onGuiClosed();
	}
}
