package com.ntmcursed.dev;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.llib.group.LeafiaMap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

/**
 * Client utility helpers (all client-facing methods marked @SideOnly(Side.CLIENT)).
 */
public class LeafiaClientUtil {
	public static final class MSRFuelTooltipInfo {
		public final String funcString;
		public final double decayRate;

		public MSRFuelTooltipInfo(String funcString, double decayRate) {
			this.funcString = funcString;
			this.decayRate = decayRate;
		}
	}

	/**
	 * Extensible MSR fuel display metadata (keyed by "type" in itemMixture NBT).
	 */
	public static final Map<String, MSRFuelTooltipInfo> MSR_FUEL_INFO = new HashMap<>();
	static {
		MSR_FUEL_INFO.put("th232", new MSRFuelTooltipInfo("x^0.3/B", 0));
		MSR_FUEL_INFO.put("pa233", new MSRFuelTooltipInfo("x^0.3/B", 0.03));
		MSR_FUEL_INFO.put("u233", new MSRFuelTooltipInfo("x^0.85/B", 0));
		MSR_FUEL_INFO.put("u235", new MSRFuelTooltipInfo("x^0.75/B", 0));
		MSR_FUEL_INFO.put("pa234", new MSRFuelTooltipInfo("x^0.15/B", 0));
	}

	/**
	 * Hook populated when FuzzyIdentifierItem is ported (invoked when clicking a fluid tank gauge in a GUI).
	 */
	public static Consumer<FluidType> onTankClickHook = null;

	private static boolean lastClicked = false;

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
			if (!CursedConfig.bullshitUnits) {
				list.add(tank.getFill() + "/" + tank.getMaxFill() + "mB");
			} else {
				list.add((int) (tank.getFill() / 1000d * 9.54406631763) + "/" + (int) (tank.getMaxFill() / 1000d * 9.54406631763) + "house");
			}
			if (tank.getPressure() != 0) {
				list.add(EnumChatFormatting.RED + "Pressure: " + tank.getPressure() + " PU");
			}
			boolean down = Mouse.isButtonDown(0);
			if (down && !lastClicked && onTankClickHook != null) {
				onTankClickHook.accept(tank.getTankType());
			}
			lastClicked = down;
			tank.getTankType().addInfo(list);
			gui.drawFluidInfo(list.toArray(new String[0]), mouseX, mouseY);
		}
	}

	@SideOnly(Side.CLIENT)
	public static void jeiFluidRenderInfo(com.hbm.inventory.FluidStack stack, List<String> info, int mx, int my, int x, int y, int width, int height) {
		if (stack == null || stack.type == null) {
			return;
		}
		mx--;
		my--;
		if (mx >= x && mx <= x + width && my >= y && my <= y + height) {
			info.add(stack.type.getLocalizedName());
			info.add(EnumChatFormatting.GRAY + Integer.toString(stack.fill) + "mB");
			if (stack.pressure != 0) {
				info.add(EnumChatFormatting.RED + "Pressure: " + stack.pressure + " PU");
			}
			stack.type.addInfo(info);
		}
	}

	@SideOnly(Side.CLIENT)
	public static void jeiFluidRenderTank(List<com.hbm.inventory.FluidStack> stacks, com.hbm.inventory.FluidStack stack, int x, int y, int width, int height, boolean horizontal) {
		if (stack == null || stack.type == null) {
			return;
		}
		x++;
		y++;
		FluidType type = stack.type;
		int color = type.getTint();
		double r = ((color & 0xff0000) >> 16) / 255.0D;
		double g = ((color & 0x00ff00) >> 8) / 255.0D;
		double b = (color & 0x0000ff) / 255.0D;
		GL11.glColor3d(r, g, b);
		boolean wasBlendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
		if (!wasBlendEnabled) {
			GL11.glEnable(GL11.GL_BLEND);
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(type.getTexture());
		int maxFill = 0;
		for (com.hbm.inventory.FluidStack stack1 : stacks) {
			if (stack1 != null) {
				maxFill = Math.max(maxFill, stack1.fill);
			}
		}
		int px = maxFill != 0 ? MathHelper.ceiling_float_int(stack.fill * height / (float) maxFill) : 0;
		double minX = x;
		double maxX = x;
		double minY = y;
		double maxY = y;
		double minV = 1.0D - px / 16.0D;
		double maxV = 1.0D;
		double minU = 0.0D;
		double maxU = width / 16.0D;
		if (horizontal) {
			px = maxFill != 0 ? MathHelper.ceiling_float_int(stack.fill * width / (float) maxFill) : 0;
			maxX += px;
			maxY += height;
			minV = 0.0D;
			maxV = height / 16.0D;
			minU = 1.0D;
			maxU = 1.0D - px / 16.0D;
		} else {
			maxX += width;
			minY += height - px;
			maxY += height;
		}
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(minX, maxY, 0, minU, maxV);
		tessellator.addVertexWithUV(maxX, maxY, 0, maxU, maxV);
		tessellator.addVertexWithUV(maxX, minY, 0, maxU, minV);
		tessellator.addVertexWithUV(minX, minY, 0, minU, minV);
		tessellator.draw();

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		if (!wasBlendEnabled) {
			GL11.glDisable(GL11.GL_BLEND);
		}
	}

	@SideOnly(Side.CLIENT)
	public static void renderTankInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, net.minecraftforge.fluids.FluidTank fluidTank) {
		renderTankInfo(gui, mouseX, mouseY, x, y, width, height, fluidTank, null);
	}

	@SideOnly(Side.CLIENT)
	public static void renderTankInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, net.minecraftforge.fluids.FluidTank fluidTank, Fluid fluid) {
		if (fluidTank.getFluid() != null) {
			renderFluidInfo(gui, mouseX, mouseY, x, y, width, height, fluidTank.getFluid(), fluidTank.getCapacity());
		} else {
			renderFluidInfo(gui, mouseX, mouseY, x, y, width, height, fluid != null ? new FluidStack(fluid, 0) : null, fluidTank.getCapacity());
		}
	}

	@SideOnly(Side.CLIENT)
	public static void addFluidInfo(FluidStack stack, List<String> texts) {
		addFluidInfo(stack, texts, "");
	}

	@SideOnly(Side.CLIENT)
	public static void addFluidInfo(FluidStack stack, List<String> texts, String prefix) {
		if (stack == null || stack.getFluid() == null) {
			return;
		}
		Fluid fluid = stack.getFluid();
		FluidType ntmf = CursedFluids.fromFF(fluid);
		boolean ntmfExists = ntmf != null && !ntmf.equals(Fluids.NONE);
		int temp = fluid.getTemperature() - 273;
		if (ntmfExists && ntmf.hasTrait(FT_LFTRCoolant.class)) {
			if (stack.tag != null && stack.tag.hasKey("heat")) {
				temp = (int) (temp + stack.tag.getDouble("heat"));
			}
		}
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
					if (shiftHeld) {
						trait.addInfoHidden(texts);
					}
					trait.addInfoHidden(hidden);
				}
			}
			hasInfo = !hidden.isEmpty();

			if (ntmf.hasTrait(FT_LFTRCoolant.class) && stack.tag != null && stack.tag.hasKey("itemMixture")) {
				Map<String, Double> mixture = new LeafiaMap<>();
				NBTTagList list = stack.tag.getTagList("itemMixture", 10);
				for (int i = 0; i < list.tagCount(); i++) {
					NBTTagCompound compound = list.getCompoundTagAt(i);
					mixture.put(compound.getString("type"), compound.getDouble("amount"));
				}
				if (!mixture.isEmpty()) {
					texts.add(prefix + EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("tile.msr.mixture"));
					for (Entry<String, Double> entry : mixture.entrySet()) {
						texts.add(prefix + " " + EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("tile.msr.fuel." + entry.getKey()) + " " + String.format("%01.3f", entry.getValue()) + "/B ");
						MSRFuelTooltipInfo fuel = MSR_FUEL_INFO.get(entry.getKey());
						if (fuel != null) {
							if (!"0".equals(fuel.funcString)) {
								texts.add(prefix + EnumChatFormatting.LIGHT_PURPLE + "  Heat Function: " + fuel.funcString);
							}
							if (fuel.decayRate > 0) {
								texts.add(prefix + EnumChatFormatting.DARK_PURPLE + "  Decay Function: \u0394T\u00d7" + fuel.decayRate);
							}
						}
					}
				}
			}
		}

		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (LeafiaDebug.isHoldingDebugWand(player) && stack.tag != null) {
			for (Object obj : stack.tag.func_150296_c()) {
				String key = (String) obj;
				NBTBase tag = stack.tag.getTag(key);
				texts.add("TAG >> " + key + ": " + tag.toString());
			}
		}

		if (hasInfo && !shiftHeld) {
			texts.add(I18nUtil.resolveKey("desc.tooltip.hold", "LSHIFT"));
		}
	}

	@SideOnly(Side.CLIENT)
	private static void renderFluidInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, FluidStack stack, int capacity) {
		if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
			List<String> texts = new ArrayList<>();
			if (stack != null && stack.getFluid() != null) {
				texts.add(stack.getLocalizedName());
				texts.add(stack.amount + "/" + capacity + "mB");
				addFluidInfo(stack, texts);
				if (!lastClicked && gui.clickDown && onTankClickHook != null) {
					FluidType ntmf = CursedFluids.fromFF(stack.getFluid());
					if (ntmf != null && !ntmf.equals(Fluids.NONE)) {
						onTankClickHook.accept(ntmf);
					}
				}
			} else {
				texts.add(I18nUtil.resolveKey("desc.none"));
				texts.add("0/" + capacity + "mB");
			}
			gui.drawFluidInfo(texts, mouseX, mouseY);
			lastClicked = gui.clickDown;
		}
	}

	@SideOnly(Side.CLIENT)
	private static void renderFluidInfo(LCEGuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, Fluid fluid, int amount, int capacity) {
		renderFluidInfo(gui, mouseX, mouseY, x, y, width, height, fluid != null ? new FluidStack(fluid, amount) : null, capacity);
	}

	@SideOnly(Side.CLIENT)
	public static IIcon getTextureFromFluid(Fluid f) {
		if (f == null) {
			return null;
		}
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
					if (tank.getFluidAmount() > 0 && tank.getCapacity() > 1) {
						level = (int) (sizeY * (Math.log(tank.getFluidAmount()) / Math.log(tank.getCapacity())));
					}
				} else if (tank.getCapacity() > 0) {
					level = (int) (((double) tank.getFluidAmount() / (double) tank.getCapacity()) * sizeY);
				}
				drawFull(tank.getFluid().getFluid(), guiLeft, guiTop, zLevel, liquidIcon, level, sizeX, offsetX, offsetY);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static void drawLiquid(FluidStack fluid, int guiLeft, int guiTop, float zLevel, int sizeX, int sizeY, int offsetX, int offsetY) {
		if (fluid == null || fluid.getFluid() == null) {
			return;
		}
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
