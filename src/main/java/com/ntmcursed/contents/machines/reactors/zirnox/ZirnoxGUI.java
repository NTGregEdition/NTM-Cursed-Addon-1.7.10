package com.ntmcursed.contents.machines.reactors.zirnox;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.control.fuel.nuclearfuel.BullshitUnits;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.interfaces.zirnox.IMixinTileEntityReactorZIRNOX;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ZirnoxGUI extends LCEGuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/reactors/leafia_zirnox.png");
	private static final ResourceLocation texture_02 = new ResourceLocation(CursedAddon.MODID, "textures/gui/reactors/leafia_zirnox_02.png");

	private final TileEntityReactorZirnox entity;
	private boolean barGrabbed = false;
	private boolean valveOpen = false;

	public ZirnoxGUI(InventoryPlayer invPlayer, TileEntityReactorZirnox entity) {
		super(new ZirnoxContainer(invPlayer, entity));
		this.entity = entity;
		this.xSize = 215;
		this.ySize = 243;
	}

	@Override
	public void initGui() {
		super.initGui();
		LeafiaPacket._validate(this.entity);
	}

	enum ui {
		tankFeedwater(193, 27, 16, 52),
		tankSteam(179, 128, 10, 16),
		barHullTemp(24, 25, 4, 88),
		barControlRod(181, 28, 8, 90),
		valve(11, 123, 26, 26),
		gaugePressure(5, 26, 18, 18),
		gaugeCoolant(5, 65, 18, 12);

		final int x;
		final int y;
		final int width;
		final int height;

		ui(int x, int y, int width, int height) {
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
		}
	}

	private boolean isHovering(int mouseX, int mouseY, ui element) {
		return ((mouseX >= element.x + guiLeft) && (mouseX <= element.x + element.width + guiLeft)
				&& (mouseY >= element.y + guiTop) && (mouseY <= element.y + element.height + guiTop));
	}

	private void drawTankInfo(int mouseX, int mouseY, ui element, FluidTank tank) {
		LeafiaClientUtil.renderTankInfo(tank, this, mouseX, mouseY, guiLeft + element.x, guiTop + element.y, element.width, element.height);
	}

	private void drawInfo(int mouseX, int mouseY, ui element, String[] desc) {
		this.drawCustomInfo(this, mouseX, mouseY, guiLeft + element.x, guiTop + element.y - 1, element.width, element.height, desc);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		IMixinTileEntityReactorZIRNOX mixin = (IMixinTileEntityReactorZIRNOX) entity;

		drawTankInfo(mouseX, mouseY, ui.tankFeedwater, entity.water);
		drawTankInfo(mouseX, mouseY, ui.tankSteam, entity.steam);
		if (!CursedConfig.bullshitUnits) {
			drawInfo(mouseX, mouseY, ui.barHullTemp, LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.temp.hull", mixin.zirnox2$getHullTemp(), 1));
		} else {
			drawInfo(mouseX, mouseY, ui.barHullTemp, LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.temp.hull.bs", BullshitUnits.celsiusToG(mixin.zirnox2$getHullTemp()), 1));
		}
		this.drawCustomInfo(this, mouseX, mouseY, guiLeft + ui.barControlRod.x, guiTop + ui.barControlRod.y - 1, ui.barControlRod.width + 4, ui.barControlRod.height,
				LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.controlrods", mixin.zirnox2$getRods(), 0));
		drawInfo(mouseX, mouseY, ui.valve, I18nUtil.resolveKeyArray("desc.leafia.zirnox.vent"));
		if (!CursedConfig.bullshitUnits) {
			drawInfo(mouseX, mouseY, ui.gaugePressure, LeafiaClientUtil.statusDecimals("desc.leafia.zirnox.pressure", mixin.zirnox2$getPressure(), 1));
		} else {
			drawInfo(mouseX, mouseY, ui.gaugePressure, LeafiaClientUtil.statusDecimals("desc.leafia.zirnox.pressure.bs", mixin.zirnox2$getPressure() * 1770.49585941D, 1));
		}
		drawTankInfo(mouseX, mouseY, ui.gaugeCoolant, entity.carbonDioxide);

		String[] text = I18nUtil.resolveKeyArray("desc.leafia.zirnox.tips.coolant");
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36, 16, 16, guiLeft - 8, guiTop + 36 + 16, text);

		String[] text1 = I18nUtil.resolveKeyArray("desc.leafia.zirnox.tips.pressure");
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36 + 16, 16, 16, guiLeft - 8, guiTop + 36 + 16, text1);

		String[] text0 = I18nUtil.resolveKeyArray("desc.leafia._repeated." + ((mixin.zirnox2$getRods() != 0) ? "reactors.on" : "reactors.off"));
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 176, guiTop + 6 - 1, 18, 19, mouseX, mouseY, text0);

		if (entity.water.getFill() <= 0) {
			String[] text2 = I18nUtil.resolveKeyArray(
					"desc.leafia._repeated.reactors.require.properly",
					I18nUtil.resolveKey("tile.water.name")
			);
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36 + 32, 16, 16, guiLeft - 8, guiTop + 36 + 32 + 16, text2);
		}

		if (entity.carbonDioxide.getFill() < 4000) {
			String[] text3 = I18nUtil.resolveKeyArray(
					"desc.leafia._repeated.reactors.require.properly",
					I18nUtil.resolveKey("desc.leafia._short.fluid.co2")
			);
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft - 16, guiTop + 36 + 32 + 16, 16, 16, guiLeft - 8, guiTop + 36 + 32 + 16, text3);
		}

		String[] text4 = LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.compression", (short) Math.pow(10, mixin.zirnox2$getCompression()), 0);
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 162, guiTop + 128 - 1, 16, 20, mouseX, mouseY, text4);
		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int x, int y, int i) {
		super.mouseClicked(x, y, i);
		IMixinTileEntityReactorZIRNOX mixin = (IMixinTileEntityReactorZIRNOX) entity;
		if (barGrabbed || valveOpen) {
			return;
		}
		if (guiLeft + 180 <= x && guiLeft + 180 + 10 > x && guiTop + 28 < y && guiTop + 28 + 88 >= y) {
			barGrabbed = true;
			this.playClick(1.0F);

			int rods = (y - (guiTop + 28 - 2)) * 100 / 88;
			if (rods < 0) rods = 0;
			if (rods > 100) rods = 100;
			rods = 100 - rods;

			LeafiaPacket._start(entity)
					.__write(IMixinTileEntityReactorZIRNOX.packetKeys.CONTROL_RODS.key, (byte) rods)
					.__sendToServer();
		}

		if (guiLeft + 162 <= x && guiLeft + 162 + 14 > x && guiTop + 127 < y && guiTop + 127 + 18 >= y) {
			this.playClick(1.0F);
			LeafiaPacket._start(entity)
					.__write(IMixinTileEntityReactorZIRNOX.packetKeys.COMPRESSION.key, (byte) ((mixin.zirnox2$getCompression() + 1) % 4))
					.__sendToServer();
		}

		if (isHovering(x, y, ui.valve)) {
			valveOpen = true;
			LeafiaPacket._start(entity)
					.__write(IMixinTileEntityReactorZIRNOX.packetKeys.OPENVALVE.key, true)
					.__sendToServer();
		}
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
		if (barGrabbed) {
			int rods = Math.max(0, Math.min(100, (mouseY - (guiTop + 28 - 2)) * 100 / 88));
			rods = 100 - rods;
			LeafiaPacket._start(entity)
					.__write(IMixinTileEntityReactorZIRNOX.packetKeys.CONTROL_RODS.key, (byte) rods)
					.__sendToServer();
		}
		super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		barGrabbed = false;
		if (valveOpen) {
			LeafiaPacket._start(entity)
					.__write(IMixinTileEntityReactorZIRNOX.packetKeys.OPENVALVE.key, false)
					.__sendToServer();
		}
		valveOpen = false;
		super.mouseReleased(mouseX, mouseY, state);
	}

	@Override
	public void onGuiClosed() {
		if (valveOpen) {
			LeafiaPacket._start(entity)
					.__write(IMixinTileEntityReactorZIRNOX.packetKeys.OPENVALVE.key, false)
					.__sendToServer();
		}
		valveOpen = false;
		super.onGuiClosed();
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.entity.hasCustomInventoryName() ? this.entity.getInventoryName() : I18n.format(this.entity.getName());
		this.fontRendererObj.drawString(name, 107 - this.fontRendererObj.getStringWidth(name) / 2, 4, 15066597);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 26, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		IMixinTileEntityReactorZIRNOX mixin = (IMixinTileEntityReactorZIRNOX) entity;
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, 143);
		drawTexturedModalRect(guiLeft + 19, guiTop + 143, 19, 143, 176, ySize - 143);

		// Hull Temperature bar
		int pix = (int) Math.floor(Math.min((mixin.zirnox2$getHullTemp() - 20) / (mixin.zirnox2$getMeltingPoint() - 20), 1) * 88);
		if (pix > 0) {
			drawTexturedModalRect(guiLeft + 25, guiTop + 115 - pix, 246, 172 - pix, 4, pix);
		}

		// Control Rod
		float col = isHovering(mouseX, mouseY, ui.barControlRod) ? 0.85F : 1F;
		pix = (int) Math.floor((1 - mixin.zirnox2$getRods() / 100f) * 88);
		GL11.glColor4f(col, col, col, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft + 181, guiTop + 28, 238, 172 - pix, 8, pix);
		pix = (int) Math.floor((1 - mixin.zirnox2$getRodsTarget() / 100f) * 88);
		GL11.glColor4f(col, col, col, 0.25F);
		drawTexturedModalRect(guiLeft + 181, guiTop + 28, 238, 172 - pix, 8, pix);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		if (mixin.zirnox2$getRods() > 0) {
			drawTexturedModalRect(guiLeft + 175, guiTop + 10, 233, 239, 23, 17);
		}

		// CO2 Gauge
		drawTexturedModalRect(guiLeft + 5, guiTop + 65, 238,
				(int) Math.floor(entity.carbonDioxide.getFill() / (float) entity.carbonDioxide.getMaxFill() * 6f + 0.5f) * 12,
				18, 12);

		// Pressure Dial
		if (mixin.zirnox2$getPressure() < mixin.zirnox2$getMaxPressure()) {
			drawTexturedModalRect(guiLeft + 5, guiTop + 26, 220,
					18 * (int) Math.floor(mixin.zirnox2$getPressure() / mixin.zirnox2$getMaxPressure() * 12 + 0.5),
					18, 18);
		} else {
			drawTexturedModalRect(guiLeft + 5, guiTop + 26, 202 + 18 * mixin.zirnox2$dialX(), 198 + 18 * mixin.zirnox2$dialY(), 18, 18);
		}

		// PAGE 2
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture_02);
		// Valve
		col = isHovering(mouseX, mouseY, ui.valve) ? 1F : 0.8F;
		GL11.glColor4f(col, col, col, 1.0F);
		drawTexturedModalRect(guiLeft + 11, guiTop + 123, 0, 38 + 26 * mixin.zirnox2$valveLevel(), 26, 26);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		// Compression
		drawTexturedModalRect(guiLeft + 162, guiTop + 127, mixin.zirnox2$getCompression() % 2 * 14, mixin.zirnox2$getCompression() / 2 * 19, 14, 19);

		// Control Rods overlay
		int level = (int) Math.min(Math.floor(mixin.zirnox2$getRods() / 20f), 4) - 1;
		if (level >= 0) {
			drawTexturedModalRect(guiLeft + 55, guiTop + 24, 28 + level % 2 * 104, level / 2 * 104, 104, 104);
		}

		this.drawInfoPanel(guiLeft - 16, guiTop + 36, 16, 16, 2);
		this.drawInfoPanel(guiLeft - 16, guiTop + 36 + 16, 16, 16, 3);

		if (entity.water.getFill() <= 0) {
			this.drawInfoPanel(guiLeft - 16, guiTop + 36 + 32, 16, 16, 6);
		}

		if (entity.carbonDioxide.getFill() < 4000) {
			this.drawInfoPanel(guiLeft - 16, guiTop + 36 + 32 + 16, 16, 16, 7);
		}

		entity.water.renderTank(guiLeft + 193, guiTop + 79, zLevel, 16, 52);
		entity.steam.renderTank(guiLeft + 179, guiTop + 145, zLevel, 10, 16);
	}
}
