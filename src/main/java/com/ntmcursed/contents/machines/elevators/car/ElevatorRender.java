package com.ntmcursed.contents.machines.elevators.car;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.BellButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.CloseButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.ElevatorButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.FireButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.FloorButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.OpenButton;
import com.ntmcursed.contents.machines.elevators.car.styles.panels.ElevatorPanelBase;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class ElevatorRender extends Render {
	public static final ResourceLocation buttonLabelOpen = resource("buttons/open");
	public static final ResourceLocation buttonLabelClose = resource("buttons/close");
	public static final ResourceLocation buttonLabelBell = resource("buttons/bell");
	public static final ResourceLocation support = resource("support");
	public static final ResourceLocation cable = resource("rope");

	public static ResourceLocation resource(String shortPath) {
		return new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/elevator/" + shortPath + ".png");
	}

	public static HFRWavefrontObject model(String shortPath) {
		return new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/elevators/" + shortPath + ".obj"));
	}

	public static Map<String, ResourceLocation> indicator(String shortPath) {
		Map<String, ResourceLocation> map = new HashMap<String, ResourceLocation>();
		map.put("", resource(shortPath + "off"));
		map.put(" ", resource(shortPath + "off"));
		for (String allowedDigit : ElevatorEntity.ALLOWED_DIGITS) {
			// Indicator textures on disk use lowercase filenames (l.png, r.png, b.png, e.png).
			map.put(allowedDigit, resource(shortPath + allowedDigit.toLowerCase(Locale.ROOT)));
		}
		return map;
	}

	@SideOnly(Side.CLIENT)
	public static class S6 {
		private static HFRWavefrontObject mdl;
		public static final ResourceLocation floor = resource("s6/floor");
		public static final ResourceLocation ceiling = resource("s6/ceiling");
		public static final ResourceLocation wall = resource("s6/wall");
		public static final ResourceLocation window = resource("s6/window");
		public static final ResourceLocation door = resource("s6/door");
		public static final ResourceLocation logo = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/exaprism_txt_lowres.png");
		public static final ResourceLocation arrowOff = resource("s6/arrow_off");
		public static final ResourceLocation arrowOn = resource("s6/arrow_on");
		public static final ResourceLocation buttonOff = resource("s6/buttons/button_off");
		public static final ResourceLocation buttonOn = resource("s6/buttons/button_on");
		public static final ResourceLocation buttonLabel = resource("s6/buttons/button_label");
		public static final ResourceLocation buttonFireOff = resource("s6/buttons/28275428");
		public static final ResourceLocation buttonFireOn = resource("s6/buttons/28275551");
		public static final Map<String, ResourceLocation> ind = indicator("s6/indicator/");

		public static HFRWavefrontObject getMdl() {
			if (mdl == null) {
				mdl = model("otis_s6");
			}
			return mdl;
		}
	}

	@SideOnly(Side.CLIENT)
	public static class Skylift {
		private static HFRWavefrontObject mdl;
		public static final ResourceLocation frame = resource("skylift/door");
		public static final ResourceLocation door = resource("skylift/door_color");
		public static final ResourceLocation logo = resource("skylift/logo");
		public static final ResourceLocation leafia = resource("skylift/leafia");
		public static final ResourceLocation skylift = resource("skylift/skylift");
		public static final ResourceLocation arrowOff = resource("skylift/arrow_off");
		public static final ResourceLocation arrowOn = resource("skylift/arrow_on");
		public static final ResourceLocation buttonOff = resource("skylift/buttons/button_off");
		public static final ResourceLocation buttonOn = resource("skylift/buttons/button_on");
		public static final ResourceLocation buttonLabel = resource("skylift/buttons/button_label");
		public static final Map<String, ResourceLocation> ind = indicator("skylift/indicator/");

		public static HFRWavefrontObject getMdl() {
			if (mdl == null) {
				mdl = model("skylift");
			}
			return mdl;
		}
	}

	public static void renderCable(Vec3 startPos, Vec3 endPos, double thickness) {
		thickness /= 2.0D;
		LeafiaBrush brush = LeafiaBrush.instance;
		brush.addVertexWithUV(startPos.xCoord - thickness, startPos.yCoord, startPos.zCoord + thickness, 0, 1);
		brush.addVertexWithUV(startPos.xCoord + thickness, startPos.yCoord, startPos.zCoord + thickness, 1, 1);
		brush.addVertexWithUV(endPos.xCoord + thickness, endPos.yCoord, endPos.zCoord + thickness, 1, 0);
		brush.addVertexWithUV(endPos.xCoord - thickness, endPos.yCoord, endPos.zCoord + thickness, 0, 0);

		brush.addVertexWithUV(startPos.xCoord + thickness, startPos.yCoord, startPos.zCoord - thickness, 0, 1);
		brush.addVertexWithUV(startPos.xCoord - thickness, startPos.yCoord, startPos.zCoord - thickness, 1, 1);
		brush.addVertexWithUV(endPos.xCoord - thickness, endPos.yCoord, endPos.zCoord - thickness, 1, 0);
		brush.addVertexWithUV(endPos.xCoord + thickness, endPos.yCoord, endPos.zCoord - thickness, 0, 0);

		brush.addVertexWithUV(startPos.xCoord - thickness, startPos.yCoord, startPos.zCoord - thickness, 0, 1);
		brush.addVertexWithUV(startPos.xCoord - thickness, startPos.yCoord, startPos.zCoord + thickness, 1, 1);
		brush.addVertexWithUV(endPos.xCoord - thickness, endPos.yCoord, endPos.zCoord + thickness, 1, 0);
		brush.addVertexWithUV(endPos.xCoord - thickness, endPos.yCoord, endPos.zCoord - thickness, 0, 0);

		brush.addVertexWithUV(startPos.xCoord + thickness, startPos.yCoord, startPos.zCoord + thickness, 0, 1);
		brush.addVertexWithUV(startPos.xCoord + thickness, startPos.yCoord, startPos.zCoord - thickness, 1, 1);
		brush.addVertexWithUV(endPos.xCoord + thickness, endPos.yCoord, endPos.zCoord - thickness, 1, 0);
		brush.addVertexWithUV(endPos.xCoord + thickness, endPos.yCoord, endPos.zCoord + thickness, 0, 0);
	}

	@Override
	public void doRender(Entity entityRaw, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!(entityRaw instanceof ElevatorEntity)) return;
		ElevatorEntity entity = (ElevatorEntity) entityRaw;
		HFRWavefrontObject s6Mdl = S6.getMdl();
		HFRWavefrontObject skyliftMdl = Skylift.getMdl();

		boolean hasPower = entity.pulley != null && entity.pulley.getPower() >= EvPulleyTE.consumption;
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x, y, z);
		LeafiaGls.rotate(entityYaw, 0, -1, 0);

		LeafiaBrush brush = LeafiaBrush.instance;
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		bindTexture(cable);
		if (entity.pulley != null) {
			LeafiaGls.pushMatrix();
			double ex = entity.prevPosX + (entity.posX - entity.prevPosX) * partialTicks;
			double ey = entity.prevPosY + (entity.posY - entity.prevPosY) * partialTicks + 2.5D;
			double ez = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * partialTicks;
			Vec3 diff = Vec3.createVectorHelper(
					entity.pulley.xCoord + 0.5D - ex,
					entity.pulley.yCoord - ey,
					entity.pulley.zCoord + 0.5D - ez
			);
			LeafiaGls.translate(0.0D, 2.5D, 0.0D);
			brush.startDrawingQuads();
			for (int i = -2; i <= 2; i++) {
				double oz = i * 0.0625D * 2.0D;
				renderCable(
						Vec3.createVectorHelper(0.0D, 0.0D, oz),
						Vec3.createVectorHelper(diff.xCoord, diff.yCoord, diff.zCoord + oz),
						0.0625D
				);
			}
			brush.draw();
			LeafiaGls.popMatrix();
		}

		bindTexture(support);
		s6Mdl.renderPart("Frames");
		LeafiaGls.color(1, 1, 1);

		ResourceLocation floorTexture = S6.floor;
		for (int i = 0; i < 6; i++) {
			String style = entity.getDataString(ElevatorEntity.styleParams[i]);
			LeafiaGls.pushMatrix();
			int r = i - 2;
			if (i >= 2) {
				LeafiaGls.rotate(90 * r, 0, 1, 0);
			}
			if ("s6floor".equals(style)) {
				floorTexture = S6.floor;
				bindTexture(floorTexture);
				s6Mdl.renderPart("Floor");
				bindTexture(support);
				s6Mdl.renderPart("FloorSide");
			} else if ("s6ceiling".equals(style)) {
				bindTexture(S6.ceiling);
				s6Mdl.renderPart("Ceiling");
				bindTexture(support);
				s6Mdl.renderPart("CeilingSide");
			} else if ("s6wall".equals(style)) {
				bindTexture(support);
				s6Mdl.renderPart("WallFrames");
				s6Mdl.renderPart("WallOut");
				bindTexture(S6.wall);
				s6Mdl.renderPart("WallIn");
			} else if ("s6window".equals(style)) {
				bindTexture(support);
				s6Mdl.renderPart("WallFrames");
				bindTexture(S6.window);
				s6Mdl.renderPart("WallOut");
				s6Mdl.renderPart("WallIn");
			} else if ("s6door".equals(style)) {
				bindTexture(S6.door);
				s6Mdl.renderPart("DoorFrame");
				float door = entity.getDataFloat(ElevatorEntity.DOOR_IN);
				if (!entity.hasExteriorDoor(r)) door = 0;
				LeafiaGls.pushMatrix();
				LeafiaGls.translate(-0.440625F * door, 0.0D, 0.0D);
				s6Mdl.renderPart("DoorL");
				LeafiaGls.popMatrix();
				LeafiaGls.pushMatrix();
				LeafiaGls.translate(0.440625F * door, 0.0D, 0.0D);
				s6Mdl.renderPart("DoorR");
				LeafiaGls.popMatrix();

				bindTexture(floorTexture);
				s6Mdl.renderPart("DoorFloor");
				bindTexture(S6.logo);
				s6Mdl.renderPart("Logo");

				int dir = entity.getDataInteger(ElevatorEntity.ARROW);
				bindTexture((dir == 1 && hasPower) ? S6.arrowOn : S6.arrowOff);
				if (dir == 1 && hasPower) LeafiaGls.disableLighting();
				s6Mdl.renderPart("ArrowUp");
				LeafiaGls.enableLighting();
				bindTexture((dir == -1 && hasPower) ? S6.arrowOn : S6.arrowOff);
				if (dir == -1 && hasPower) LeafiaGls.disableLighting();
				s6Mdl.renderPart("ArrowDn");
				LeafiaGls.enableLighting();

				LeafiaGls.disableLighting();
				String display = entity.getDataString(ElevatorEntity.FLOOR_DISPLAY);
				if (display.length() < 2) display = " " + display;
				if (display.length() < 2) display = " " + display;
				if (!hasPower) display = "  ";
				bindTexture(S6.ind.getOrDefault(display.substring(1, 2), S6.ind.get(" ")));
				s6Mdl.renderPart("Digit0");
				bindTexture(S6.ind.getOrDefault(display.substring(0, 1), S6.ind.get(" ")));
				s6Mdl.renderPart("Digit10");
				LeafiaGls.enableLighting();

				renderButtons(entity, r, false, brush, font);
			} else if ("skyliftdoor".equals(style)) {
				bindTexture(Skylift.frame);
				skyliftMdl.renderPart("DoorFrame");
				bindTexture(Skylift.door);
				float door = entity.getDataFloat(ElevatorEntity.DOOR_IN);
				if (!entity.hasExteriorDoor(r)) door = 0;
				LeafiaGls.pushMatrix();
				LeafiaGls.translate(-0.440625F * door, 0.0D, 0.0D);
				skyliftMdl.renderPart("DoorL");
				LeafiaGls.popMatrix();
				LeafiaGls.pushMatrix();
				LeafiaGls.translate(0.440625F * door, 0.0D, 0.0D);
				skyliftMdl.renderPart("DoorR");
				LeafiaGls.popMatrix();

				bindTexture(floorTexture);
				skyliftMdl.renderPart("DoorFloor");
				bindTexture(Skylift.logo);
				skyliftMdl.renderPart("Logo");
				bindTexture(Skylift.leafia);
				skyliftMdl.renderPart("Name");
				bindTexture(Skylift.skylift);
				skyliftMdl.renderPart("Skylift");

				int dir = entity.getDataInteger(ElevatorEntity.ARROW);
				bindTexture((dir == 1 && hasPower) ? Skylift.arrowOn : Skylift.arrowOff);
				if (dir == 1 && hasPower) LeafiaGls.disableLighting();
				skyliftMdl.renderPart("ArrowUp");
				LeafiaGls.enableLighting();
				bindTexture((dir == -1 && hasPower) ? Skylift.arrowOn : Skylift.arrowOff);
				if (dir == -1 && hasPower) LeafiaGls.disableLighting();
				skyliftMdl.renderPart("ArrowDn");
				LeafiaGls.enableLighting();

				LeafiaGls.disableLighting();
				String display = entity.getDataString(ElevatorEntity.FLOOR_DISPLAY);
				if (display.length() < 2) display = " " + display;
				if (display.length() < 2) display = " " + display;
				if (!hasPower) display = "  ";
				bindTexture(Skylift.ind.getOrDefault(display.substring(1, 2), Skylift.ind.get(" ")));
				skyliftMdl.renderPart("Digit0");
				bindTexture(Skylift.ind.getOrDefault(display.substring(0, 1), Skylift.ind.get(" ")));
				skyliftMdl.renderPart("Digit10");
				LeafiaGls.enableLighting();

				renderButtons(entity, r, true, brush, font);
			}
			LeafiaGls.popMatrix();
		}

		LeafiaGls.popMatrix();
	}

	private void renderButtons(ElevatorEntity entity, int sideIndex, boolean skylift, LeafiaBrush brush, FontRenderer font) {
		ElevatorPanelBase panel = entity.getPanel(sideIndex);
		if (panel == null) return;

		int staticX = panel.getStaticX();
		double staticZ = panel.getStaticZ();
		try {
			for (int i = 0; i < entity.buttons.size(); i++) {
				ElevatorButton button = entity.buttons.get(i);
				if (button instanceof FireButton) {
					bindTexture(S6.buttonFireOff);
					brush.startDrawingQuads();
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D - 0.2D / 16.0D, -staticZ, 0, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 1.0D / 16.0D, button.y / 16.0D - 0.2D / 16.0D, -staticZ, 1, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 1.0D / 16.0D, button.y / 16.0D + 1.2D / 16.0D, -staticZ, 1, 0);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D + 1.2D / 16.0D, -staticZ, 0, 0);
					brush.draw();
					continue;
				}
				boolean lit = entity.enabledButtons.contains(button.id) || entity.clickedButtons.containsKey(button.id);
				if (!skylift) {
					bindTexture(lit ? S6.buttonOn : S6.buttonOff);
					brush.startDrawingQuads();
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 0.15D / 16.0D, button.y / 16.0D + 0.15D / 16.0D, -staticZ, 0, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 0.85D / 16.0D, button.y / 16.0D + 0.15D / 16.0D, -staticZ, 1, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 0.85D / 16.0D, button.y / 16.0D + 0.85D / 16.0D, -staticZ, 1, 0);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 0.15D / 16.0D, button.y / 16.0D + 0.85D / 16.0D, -staticZ, 0, 0);
					brush.draw();

					bindTexture(S6.buttonLabel);
					brush.startDrawingQuads();
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D, -staticZ, 0, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D, button.y / 16.0D, -staticZ, 1, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D, button.y / 16.0D + 1.0D / 16.0D, -staticZ, 1, 0);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D + 1.0D / 16.0D, -staticZ, 0, 0);
					brush.draw();
				} else {
					bindTexture(lit ? Skylift.buttonOn : Skylift.buttonOff);
					brush.startDrawingQuads();
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 0.25D / 16.0D, button.y / 16.0D - 0.25D / 16.0D, -staticZ, 0, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 1.25D / 16.0D, button.y / 16.0D - 0.25D / 16.0D, -staticZ, 1, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D + 1.25D / 16.0D, button.y / 16.0D + 1.25D / 16.0D, -staticZ, 1, 0);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 0.25D / 16.0D, button.y / 16.0D + 1.25D / 16.0D, -staticZ, 0, 0);
					brush.draw();

					bindTexture(Skylift.buttonLabel);
					brush.startDrawingQuads();
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D, -staticZ, 0, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 0.25D / 16.0D, button.y / 16.0D, -staticZ, 1, 1);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 0.25D / 16.0D, button.y / 16.0D + 1.25D / 16.0D, -staticZ, 1, 0);
					brush.addVertexWithUV(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D + 1.25D / 16.0D, -staticZ, 0, 0);
					brush.draw();
				}

				String text = null;
				if (button instanceof FloorButton) text = ((FloorButton) button).label;
				if (text != null) {
					LeafiaGls.pushMatrix();
					LeafiaGls.translate(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D + 1.0D / 16.0D, -staticZ + 0.001D);
					LeafiaGls.scale(1.0D / 16.0D / (9.0D + 4.0D));
					LeafiaGls.translate((9.0D + 4.0D) / 2.0D - font.getStringWidth(text) / 2.0D, 0.0D, 0.0D);
					LeafiaGls.rotate(180, 1, 0, 0);
					font.drawString(text, 0, 3, 0xFFFFFF);
					LeafiaGls.popMatrix();
				} else {
					ResourceLocation res = null;
					if (button instanceof OpenButton) res = buttonLabelOpen;
					if (button instanceof CloseButton) res = buttonLabelClose;
					if (button instanceof BellButton) res = buttonLabelBell;
					if (res != null) {
						LeafiaGls.pushMatrix();
						LeafiaGls.translate(staticX / 16.0D + button.x / 16.0D - 1.0D / 16.0D, button.y / 16.0D + 1.0D / 16.0D, -staticZ + 0.001D);
						LeafiaGls.scale(1.0D / 16.0D / (9.0D + 4.0D));
						LeafiaGls.translate(1.0D, -1.0D, 0.0D);
						bindTexture(res);
						brush.startDrawingQuads();
						brush.addVertexWithUV(0, -11, 0, 0, 1);
						brush.addVertexWithUV(11, -11, 0, 1, 1);
						brush.addVertexWithUV(11, 0, 0, 1, 0);
						brush.addVertexWithUV(0, 0, 0, 0, 0);
						brush.draw();
						LeafiaGls.popMatrix();
					}
				}
			}
		} catch (ConcurrentModificationException ignored) {
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return null;
	}
}
