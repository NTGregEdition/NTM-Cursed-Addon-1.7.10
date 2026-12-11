package com.ntmcursed.controlpanel.instruments.types.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.ColumnType;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.RBMKColumn;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual.RBMKColor;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.instruments.AddonControlType;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.render.LeafiaBrush;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class RBMKDisplay extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation GUI_RL = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/rbmk.png");

	public int width = 7;
	public int height = 7;
	public boolean offsetX = false;
	public boolean offsetY = false;

	public RBMKDisplay(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		configMap.put("width", new DataValueFloat(width));
		configMap.put("height", new DataValueFloat(height));
		configMap.put("offsetU", new DataValueFloat(0));
		configMap.put("offsetV", new DataValueFloat(0));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new RBMKDisplayCSE(gui, configs);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Entry<String, DataValue> entry : configMap.entrySet()) {
			switch (entry.getKey()) {
				case "width":
					width = MathHelper.clamp_int((int) entry.getValue().getNumber(), 1, 27);
					break;
				case "height":
					height = MathHelper.clamp_int((int) entry.getValue().getNumber(), 1, 27);
					break;
				case "offsetU":
					offsetX = entry.getValue().getBoolean();
					break;
				case "offsetV":
					offsetY = entry.getValue().getBoolean();
					break;
			}
		}
	}

	@Override
	public ControlType getControlType() {
		return AddonControlType.RBMK_DISPLAY;
	}

	@Override
	public float[] getSize() {
		return new float[] { width * 0.5F, height * 0.5F, 0.05F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@SideOnly(Side.CLIENT)
	private static float[] colorForType(ColumnType type) {
		if (type == null) return new float[] { 0.12F, 0.12F, 0.12F };
		switch (type) {
			case FUEL:
				return new float[] { 0.85F, 0.45F, 0.10F };
			case FUEL_SIM:
				return new float[] { 0.70F, 0.30F, 0.10F };
			case CONTROL:
				return new float[] { 0.40F, 0.40F, 0.45F };
			case CONTROL_AUTO:
				return new float[] { 0.20F, 0.55F, 0.65F };
			case BOILER:
				return new float[] { 0.25F, 0.55F, 0.90F };
			case MODERATOR:
				return new float[] { 0.22F, 0.22F, 0.24F };
			case ABSORBER:
				return new float[] { 0.15F, 0.38F, 0.38F };
			case REFLECTOR:
				return new float[] { 0.75F, 0.75F, 0.78F };
			case OUTGASSER:
				return new float[] { 0.65F, 0.28F, 0.72F };
			case BREEDER:
				return new float[] { 0.82F, 0.65F, 0.15F };
			case STORAGE:
				return new float[] { 0.50F, 0.35F, 0.22F };
			case COOLER:
				return new float[] { 0.35F, 0.80F, 0.90F };
			case HEATEX:
				return new float[] { 0.42F, 0.68F, 0.48F };
			default:
				return new float[] { 0.28F, 0.28F, 0.28F };
		}
	}

	@SideOnly(Side.CLIENT)
	private static float[] colorForManualGroup(RBMKColor color) {
		if (color == null) return null;
		switch (color) {
			case RED:
				return new float[] { 0.95F, 0.20F, 0.20F };
			case YELLOW:
				return new float[] { 0.95F, 0.85F, 0.15F };
			case GREEN:
				return new float[] { 0.20F, 0.85F, 0.25F };
			case BLUE:
				return new float[] { 0.25F, 0.45F, 0.95F };
			case PURPLE:
				return new float[] { 0.75F, 0.25F, 0.95F };
			default:
				return null;
		}
	}

	@SideOnly(Side.CLIENT)
	private void drawQuad(LeafiaBrush brush, double x0, double z0, double x1, double z1, float r, float g, float b) {
		GL11.glColor4f(r, g, b, 1.0F);
		brush.startDrawingQuads();
		brush.addVertexWithUV(x0, 0, z1, 0, 1);
		brush.addVertexWithUV(x1, 0, z1, 1, 1);
		brush.addVertexWithUV(x1, 0, z0, 1, 0);
		brush.addVertexWithUV(x0, 0, z0, 0, 0);
		brush.draw();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		float[] size = getSize();
		float totalW = size[0];
		float totalH = size[1];
		float cellW = totalW / width;
		float cellH = totalH / height;
		float border = 0.08F;

		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		texmg.bindTexture(SOLID);
		LeafiaBrush brush = LeafiaBrush.instance;

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslated(posX - totalW / 2.0D, 0.002D, posY - totalH / 2.0D);

		// Outer bezel
		drawQuad(brush, -border, -border, totalW + border, totalH + border, 0.20F, 0.20F, 0.20F);
		GL11.glTranslated(0, 0.001, 0);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		drawQuad(brush, 0, 0, totalW, totalH, 0.05F, 0.06F, 0.07F);

		World world = panel != null && panel.parent != null ? panel.parent.getControlWorld() : null;
		int[] centerCore = null;
		TileEntityRBMKConsole linkedConsole = null;
		if (world != null) {
			for (BlockPos link : taggedLinks.values()) {
				if (!world.blockExists(link.getX(), link.getY(), link.getZ())) continue;
				Block b = world.getBlock(link.getX(), link.getY(), link.getZ());
				if (b instanceof RBMKBase) {
					centerCore = ((RBMKBase) b).findCore(world, link.getX(), link.getY(), link.getZ());
					if (centerCore != null) break;
				} else {
					TileEntity te = world.getTileEntity(link.getX(), link.getY(), link.getZ());
					if (te instanceof TileEntityRBMKConsole && linkedConsole == null) {
						linkedConsole = (TileEntityRBMKConsole) te;
					}
				}
			}
		}

		float pad = Math.min(cellW, cellH) * 0.08F;
		for (int gx = 0; gx < width; gx++) {
			for (int gz = 0; gz < height; gz++) {
				double x0 = gx * cellW + pad;
				double z0 = gz * cellH + pad;
				double x1 = (gx + 1) * cellW - pad;
				double z1 = (gz + 1) * cellH - pad;

				TileEntityRBMKBase colTe = null;
				ColumnType colType = null;
				double heatFrac = 0.0D;
				double level = -1.0D;
				RBMKColor manualColor = null;
				double rodEnrich = -1.0D;

				int dx = gx - width / 2 + (offsetX ? 1 : 0);
				int dz = gz - height / 2 + (offsetY ? 1 : 0);

				if (centerCore != null && world != null) {
					int tx = centerCore[0] + dx;
					int ty = centerCore[1];
					int tz = centerCore[2] + dz;
					if (world.blockExists(tx, ty, tz)) {
						Block b = world.getBlock(tx, ty, tz);
						if (b instanceof RBMKBase) {
							int[] colCore = ((RBMKBase) b).findCore(world, tx, ty, tz);
							if (colCore != null) {
								TileEntity te = world.getTileEntity(colCore[0], colCore[1], colCore[2]);
								if (te instanceof TileEntityRBMKBase) {
									colTe = (TileEntityRBMKBase) te;
									colType = colTe.getConsoleType();
									heatFrac = MathHelper.clamp_double((colTe.heat - 20.0D) / Math.max(1.0D, colTe.maxHeat() - 20.0D), 0.0D, 1.0D);
									if (colTe instanceof TileEntityRBMKControl) {
										level = ((TileEntityRBMKControl) colTe).level;
										if (colTe instanceof TileEntityRBMKControlManual) {
											manualColor = ((TileEntityRBMKControlManual) colTe).color;
										}
									}
									if (colTe instanceof TileEntityRBMKRod) {
										NBTTagCompound consoleNbt = colTe.getNBTForConsole();
										if (consoleNbt != null && consoleNbt.hasKey("enrichment")) {
											rodEnrich = consoleNbt.getDouble("enrichment");
										}
									}
								}
							}
						}
					}
				} else if (linkedConsole != null && linkedConsole.columns != null) {
					int cx = 7 + dx;
					int cz = 7 + dz;
					if (cx >= 0 && cx < 15 && cz >= 0 && cz < 15) {
						RBMKColumn col = linkedConsole.columns[cz * 15 + cx];
						if (col != null) {
							colType = col.type;
							if (col.data != null) {
								double maxH = Math.max(1.0D, col.data.getDouble("maxHeat"));
								heatFrac = MathHelper.clamp_double((col.data.getDouble("heat") - 20.0D) / maxH, 0.0D, 1.0D);
								if (col.data.hasKey("level")) {
									level = col.data.getDouble("level");
								}
								if (col.data.hasKey("enrichment")) {
									rodEnrich = col.data.getDouble("enrichment");
								}
							}
						}
					}
				}

				if (colType == null) {
					drawQuad(brush, x0, z0, x1, z1, 0.10F, 0.11F, 0.13F);
					continue;
				}

				float[] colRgb = colorForType(colType);
				// Blend cell color slightly toward heat alert as column approaches maxHeat
				float hr = (float) MathHelper.clamp_double(colRgb[0] + heatFrac * (1.0D - colRgb[0]), 0.0D, 1.0D);
				float hg = (float) MathHelper.clamp_double(colRgb[1] * (1.0D - heatFrac * 0.65D), 0.0D, 1.0D);
				float hb = (float) MathHelper.clamp_double(colRgb[2] * (1.0D - heatFrac * 0.75D), 0.0D, 1.0D);
				GL11.glTranslated(0, 0.0005, 0);
				drawQuad(brush, x0, z0, x1, z1, hr, hg, hb);

				if (rodEnrich >= 0.0D) {
					double barH = (z1 - z0) * MathHelper.clamp_double(rodEnrich, 0.05D, 1.0D);
					GL11.glTranslated(0, 0.0005, 0);
					drawQuad(brush, x0 + pad, z1 - barH, x1 - pad, z1 - pad, 1.0F, 0.80F, 0.25F);
					GL11.glTranslated(0, -0.0005, 0);
				}

				if (level >= 0.0D) {
					double barH = (z1 - z0 - pad * 2) * MathHelper.clamp_double(level, 0.0D, 1.0D);
					GL11.glTranslated(0, 0.0005, 0);
					drawQuad(brush, x0 + pad, z1 - pad - barH, x1 - pad, z1 - pad, 0.35F, 0.90F, 0.45F);
					float[] badge = colorForManualGroup(manualColor);
					if (badge != null) {
						double bw = (x1 - x0) * 0.35D;
						drawQuad(brush, x0, z0, x0 + bw, z0 + bw, badge[0], badge[1], badge[2]);
					}
					GL11.glTranslated(0, -0.0005, 0);
				}
				GL11.glTranslated(0, -0.0005, 0);
			}
		}

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		GL11.glPopMatrix();
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		float g = this == selectedControl ? 0.8F : 1.0F;
		Minecraft.getMinecraft().getTextureManager().bindTexture(SOLID);
		ControlRenderHelper.startDrawingQuads();
		ControlRenderHelper.appendGuiQuad(renderBox[0], renderBox[1], renderBox[2], renderBox[3], 0F, 0F, 1F, 1F, 0.15F, 0.18F * g, 0.20F, 1.0F);
		ControlRenderHelper.finishDrawing();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return GUI_RL;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new RBMKDisplay(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
	}
}
