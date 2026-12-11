package com.ntmcursed.dev;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.dfc.CursedFluids;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Client utility helpers (all client-facing methods marked @SideOnly(Side.CLIENT)).
 */
public class LeafiaClientUtil {
	@SideOnly(Side.CLIENT)
	public static String[] statusDecimals(String template, double value, int decimals) {
		double mul = Math.pow(10, decimals);
		return I18nUtil.resolveKeyArray(template, String.format("%01." + decimals + "f", Math.floor(value * mul + 0.5) / mul));
	}

	@SideOnly(Side.CLIENT)
	public static void renderTankInfo(FluidTank tank, LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			List<String> list = new ArrayList<>();
			list.add(tank.getTankType().getLocalizedName());
			list.add(tank.getFill() + "/" + tank.getMaxFill() + "mB");
			if (tank.getPressure() != 0) {
				list.add(EnumChatFormatting.RED + "Pressure: " + tank.getPressure() + " PU");
			}
			tank.getTankType().addInfo(list);
			gui.drawFluidInfo(list.toArray(new String[0]), mouseX, mouseY);
		}
	}

	@SideOnly(Side.CLIENT)
	public static void renderTankInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, net.minecraftforge.fluids.FluidTank fluidTank) {
		renderTankInfo(gui, mouseX, mouseY, x, y, width, height, fluidTank, null);
	}

	@SideOnly(Side.CLIENT)
	public static void renderTankInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, net.minecraftforge.fluids.FluidTank fluidTank, Fluid fluid) {
		if (fluidTank.getFluid() != null)
			renderFluidInfo(gui, mouseX, mouseY, x, y, width, height, fluidTank.getFluid(), fluidTank.getCapacity());
		else
			renderFluidInfo(gui, mouseX, mouseY, x, y, width, height, fluid != null ? new FluidStack(fluid, 0) : null, fluidTank.getCapacity());
	}

	@SideOnly(Side.CLIENT)
	public static void addFluidInfo(FluidStack stack, List<String> texts) {
		addFluidInfo(stack, texts, "");
	}

	@SideOnly(Side.CLIENT)
	public static void addFluidInfo(FluidStack stack, List<String> texts, String prefix) {
		Fluid fluid = stack.getFluid();
		FluidType ntmf = CursedFluids.fromFF(fluid);
		boolean ntmfExists = ntmf != null && !ntmf.equals(Fluids.NONE);
		int temp = fluid.getTemperature() - 273;
		if (temp != 27) {
			String tempColor;
			if (temp < -130) tempColor = "\u00a73";
			else if (temp < 0) tempColor = "\u00a7b";
			else if (temp < 100) tempColor = "\u00a7e";
			else if (temp < 300) tempColor = "\u00a76";
			else if (temp < 1000) tempColor = "\u00a7c";
			else if (temp < 3000) tempColor = "\u00a74";
			else if (temp < 20000) tempColor = "\u00a75";
			else tempColor = "\u00a7d";
			texts.add(prefix + String.format("%s%d\u00b0C", tempColor, temp));
		}
		boolean hasInfo = false;
		boolean shiftHeld = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
		if (ntmfExists) {
			List<String> hidden = new ArrayList<>();
			for (Class<? extends FluidTrait> clazz : FluidTrait.traitList) {
				FluidTrait trait = ntmf.getTrait(clazz);
				if (trait != null) {
					trait.addInfo(texts);
					if (shiftHeld) trait.addInfoHidden(texts);
					trait.addInfoHidden(hidden);
				}
			}
			hasInfo = !hidden.isEmpty();
		}
		if (hasInfo && !shiftHeld) {
			texts.add(I18nUtil.resolveKey("desc.tooltip.hold", "LSHIFT"));
		}
	}

	@SideOnly(Side.CLIENT)
	private static void renderFluidInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, FluidStack stack, int capacity) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			List<String> texts = new ArrayList<>();
			if (stack != null) {
				texts.add(stack.getLocalizedName());
				texts.add(stack.amount + "/" + capacity + "mB");
				addFluidInfo(stack, texts);
			} else {
				texts.add(I18nUtil.resolveKey("desc.none"));
				texts.add("0/" + capacity + "mB");
			}
			gui.drawFluidInfo(texts, mouseX, mouseY);
		}
	}

	@SideOnly(Side.CLIENT)
	public static IIcon getTextureFromFluid(Fluid f) {
		if (f == null) return null;
		return f.getStillIcon();
	}

	@SideOnly(Side.CLIENT)
	public static void drawLiquid(net.minecraftforge.fluids.FluidTank tank, int guiLeft, int guiTop, float zLevel, int sizeX, int sizeY, int offsetX, int offsetY) {
		drawLiquid(tank, guiLeft, guiTop, zLevel, sizeX, sizeY, offsetX, offsetY, false);
	}

	@SideOnly(Side.CLIENT)
	public static void drawLogLiquid(net.minecraftforge.fluids.FluidTank tank, int guiLeft, int guiTop, float zLevel, int sizeX, int sizeY, int offsetX, int offsetY) {
		drawLiquid(tank, guiLeft, guiTop, zLevel, sizeX, sizeY, offsetX, offsetY, true);
	}

	@SideOnly(Side.CLIENT)
	public static void drawLiquid(net.minecraftforge.fluids.FluidTank tank, int guiLeft, int guiTop, float zLevel, int sizeX, int sizeY, int offsetX, int offsetY, boolean log) {
		offsetY -= 44;
		Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.locationBlocksTexture);
		if (tank.getFluid() != null) {
			IIcon liquidIcon = getTextureFromFluid(tank.getFluid().getFluid());
			if (liquidIcon != null) {
				int level = 0;
				if (log) {
					if (tank.getFluidAmount() > 0 && tank.getCapacity() > 1)
						level = (int) (sizeY * (Math.log(tank.getFluidAmount()) / Math.log(tank.getCapacity())));
				} else if (tank.getCapacity() > 0) {
					level = (int) (((double) tank.getFluidAmount() / (double) tank.getCapacity()) * sizeY);
				}
				drawFull(tank.getFluid().getFluid(), guiLeft, guiTop, zLevel, liquidIcon, level, sizeX, offsetX, offsetY);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static void drawLiquid(FluidStack fluid, int guiLeft, int guiTop, float zLevel, int sizeX, int sizeY, int offsetX, int offsetY) {
		if (fluid == null || fluid.getFluid() == null) return;
		drawLiquid(fluid.getFluid(), guiLeft, guiTop, zLevel, sizeX, sizeY, offsetX, offsetY);
	}

	@SideOnly(Side.CLIENT)
	public static void drawLiquid(Fluid fluid, int guiLeft, int guiTop, float zLevel, int sizeX, int sizeY, int offsetX, int offsetY) {
		Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.locationBlocksTexture);
		if (fluid != null) {
			IIcon liquidIcon = getTextureFromFluid(fluid);
			if (liquidIcon != null) {
				drawFull(fluid, guiLeft, guiTop, zLevel, liquidIcon, sizeY, sizeX, offsetX, offsetY);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	private static void drawFull(Fluid f, int guiLeft, int guiTop, float zLevel, IIcon liquidIcon, int level, int sizeX, int offsetX, int offsetY) {
		int color = f.getColor();
		float r = ((color >> 16) & 0xFF) / 255.0F;
		float g = ((color >> 8) & 0xFF) / 255.0F;
		float b = (color & 0xFF) / 255.0F;
		GL11.glColor3f(r, g, b);
		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		double u0 = liquidIcon.getMinU();
		double uRange = liquidIcon.getMaxU() - u0;
		double v0 = liquidIcon.getMinV();
		double vRange = liquidIcon.getMaxV() - v0;
		for (int i = 0; i < level; i += 16) {
			for (int j = 0; j < sizeX; j += 16) {
				int drawX = Math.min(16, sizeX - j);
				int drawY = Math.min(16, level - i);
				double x = guiLeft + offsetX + j;
				double y = guiTop + offsetY - i + (16 - drawY);
				double u1 = u0 + uRange * (drawX / 16.0D);
				double v1 = v0 + vRange * (drawY / 16.0D);
				tess.addVertexWithUV(x, y + drawY, zLevel, u0, v1);
				tess.addVertexWithUV(x + drawX, y + drawY, zLevel, u1, v1);
				tess.addVertexWithUV(x + drawX, y, zLevel, u1, v0);
				tess.addVertexWithUV(x, y, zLevel, u0, v0);
			}
		}
		tess.draw();
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
	}
}
