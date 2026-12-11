package com.ntmcursed.contents.machines.elevators.car.styles;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender.S6;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender.Skylift;
import com.ntmcursed.contents.machines.elevators.car.styles.EvStyleItem.StyleType;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EvStyleItemRender extends ItemRenderBase {
	@Override
	public void renderInventory() {
		GL11.glTranslated(0.0D, -4.0D, 0.0D);
		GL11.glScaled(4.0D, 4.0D, 4.0D);
	}

	@Override
	public void renderNonInv() {
		GL11.glTranslated(0.0D, -0.5D, 0.0D);
		GL11.glScaled(0.45D, 0.45D, 0.45D);
	}

	@Override
	public void renderCommonWithStack(ItemStack stack) {
		if (stack == null || !(stack.getItem() instanceof EvStyleItem)) return;
		EvStyleItem item = (EvStyleItem) stack.getItem();
		String style = item.getStyleId();

		LeafiaGls.pushMatrix();
		GL11.glDisable(GL11.GL_CULL_FACE);
		if (item.type == StyleType.CEILING) {
			LeafiaGls.translate(0.0D, -2.0D, 0.0D);
		} else if (item.type == StyleType.WALL) {
			LeafiaGls.translate(0.0D, 0.0D, 0.94D);
		}

		HFRWavefrontObject s6Mdl = S6.getMdl();
		HFRWavefrontObject skyliftMdl = Skylift.getMdl();

		if ("s6wall".equals(style)) {
			bindTexture(ElevatorRender.support);
			s6Mdl.renderPart("WallFrames");
			bindTexture(S6.wall);
			s6Mdl.renderPart("WallIn");
			s6Mdl.renderPart("WallOut");
		} else if ("s6window".equals(style)) {
			bindTexture(ElevatorRender.support);
			s6Mdl.renderPart("WallFrames");
			bindTexture(S6.window);
			s6Mdl.renderPart("WallIn");
			s6Mdl.renderPart("WallOut");
		} else if ("s6floor".equals(style)) {
			bindTexture(ElevatorRender.support);
			s6Mdl.renderPart("FloorSide");
			bindTexture(S6.floor);
			s6Mdl.renderPart("Floor");
		} else if ("s6ceiling".equals(style)) {
			bindTexture(ElevatorRender.support);
			s6Mdl.renderPart("CeilingSide");
			bindTexture(S6.ceiling);
			s6Mdl.renderPart("Ceiling");
		} else if ("s6door".equals(style)) {
			bindTexture(S6.door);
			s6Mdl.renderPart("DoorFrame");
			s6Mdl.renderPart("DoorL");
			s6Mdl.renderPart("DoorR");
			bindTexture(S6.arrowOff);
			s6Mdl.renderPart("ArrowUp");
			s6Mdl.renderPart("ArrowDn");
			bindTexture(S6.floor);
			s6Mdl.renderPart("DoorFloor");
			bindTexture(S6.logo);
			s6Mdl.renderPart("Logo");
			LeafiaGls.disableLighting();
			bindTexture(S6.ind.get(""));
			s6Mdl.renderPart("Digit10");
			bindTexture(S6.ind.get("1"));
			s6Mdl.renderPart("Digit0");
			LeafiaGls.enableLighting();
		} else if ("skyliftdoor".equals(style)) {
			bindTexture(Skylift.frame);
			skyliftMdl.renderPart("DoorFrame");
			bindTexture(Skylift.door);
			skyliftMdl.renderPart("DoorL");
			skyliftMdl.renderPart("DoorR");
			bindTexture(Skylift.arrowOff);
			skyliftMdl.renderPart("ArrowUp");
			skyliftMdl.renderPart("ArrowDn");
			bindTexture(S6.floor);
			skyliftMdl.renderPart("DoorFloor");
			bindTexture(Skylift.logo);
			skyliftMdl.renderPart("Logo");
			bindTexture(Skylift.leafia);
			skyliftMdl.renderPart("Name");
			bindTexture(Skylift.skylift);
			skyliftMdl.renderPart("Skylift");
			LeafiaGls.disableLighting();
			bindTexture(Skylift.ind.get(""));
			skyliftMdl.renderPart("Digit10");
			bindTexture(Skylift.ind.get("1"));
			skyliftMdl.renderPart("Digit0");
			LeafiaGls.enableLighting();
		}

		GL11.glEnable(GL11.GL_CULL_FACE);
		LeafiaGls.popMatrix();
	}

	private static void bindTexture(ResourceLocation loc) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
	}
}
