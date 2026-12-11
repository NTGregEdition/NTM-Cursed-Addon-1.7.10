package com.ntmcursed.contents.machines.elevators.floors;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender.S6;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender.Skylift;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import static com.ntmcursed.contents.machines.elevators.car.ElevatorRender.model;

@SideOnly(Side.CLIENT)
public class EvFloorRender extends TileEntitySpecialRenderer {
	private static HFRWavefrontObject mdl;
	public static final ResourceLocation steel = new ResourceLocation("hbm", "textures/blocks/block_steel.png");

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = model("floor_walled");
		}
		return mdl;
	}

	@SideOnly(Side.CLIENT)
	public static class EvFloorItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -4.0D, 0.0D);
			GL11.glScaled(3.0D, 3.0D, 3.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.35D, 0.35D, 0.35D);
		}

		@Override
		public void renderCommonWithStack(ItemStack stack) {
			HFRWavefrontObject model = getModel();
			GL11.glDisable(GL11.GL_CULL_FACE);
			Minecraft.getMinecraft().getTextureManager().bindTexture(steel);
			model.renderPart("Wall");
			Block bluk = (stack != null && stack.getItem() instanceof ItemBlock) ? Block.getBlockFromItem(stack.getItem()) : null;
			if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(Skylift.frame);
			} else {
				Minecraft.getMinecraft().getTextureManager().bindTexture(S6.door);
			}
			model.renderPart("Frames");
			if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(Skylift.door);
			}
			model.renderPart("DoorL");
			model.renderPart("DoorR");
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof EvFloorTE)) return;
		EvFloorTE te = (EvFloorTE) tile;
		HFRWavefrontObject model = getModel();

		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - 10) {
			case 2:
				GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 3:
				GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				break;
			default:
				break;
		}

		Block bluk = te.getBlockType();
		if (bluk == Wave3ElevatorRegistrar.elevator_s6floor) {
			bindTexture(S6.door);
		} else if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
			bindTexture(Skylift.frame);
		}
		model.renderPart("Frames");

		float door = te.open.get();
		if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
			bindTexture(Skylift.door);
		}
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(-0.440625F * door, 0.0D, 0.0D);
		model.renderPart("DoorL");
		LeafiaGls.popMatrix();

		LeafiaGls.pushMatrix();
		LeafiaGls.translate(0.440625F * door, 0.0D, 0.0D);
		model.renderPart("DoorR");
		LeafiaGls.popMatrix();

		if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
			bindTexture(Skylift.frame);
		}

		boolean on = false;
		if (te.pulley != null && te.pulley.elevator != null) {
			String key = "floor" + te.floor;
			on = te.pulley.elevator.enabledButtons.contains(key) || te.pulley.elevator.clickedButtons.containsKey(key);
		}
		if (bluk == Wave3ElevatorRegistrar.elevator_s6floor) {
			bindTexture(on ? S6.buttonOn : S6.buttonOff);
		} else if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
			bindTexture(on ? Skylift.buttonOn : Skylift.buttonOff);
		}

		LeafiaBrush brush = LeafiaBrush.instance;
		float staticX = 0.125F * 5;
		float staticY = 0.125F * 8;
		float staticZ = 0.501F;
		brush.startDrawingQuads();
		if (bluk == Wave3ElevatorRegistrar.elevator_s6floor) {
			brush.addVertexWithUV(staticX + 0.15D / 16.0D, staticY + 0.15D / 16.0D, staticZ, 0, 1);
			brush.addVertexWithUV(staticX + 0.85D / 16.0D, staticY + 0.15D / 16.0D, staticZ, 1, 1);
			brush.addVertexWithUV(staticX + 0.85D / 16.0D, staticY + 0.85D / 16.0D, staticZ, 1, 0);
			brush.addVertexWithUV(staticX + 0.15D / 16.0D, staticY + 0.85D / 16.0D, staticZ, 0, 0);
		} else if (bluk == Wave3ElevatorRegistrar.elevator_skyliftfloor) {
			brush.addVertexWithUV(staticX - 0.25D / 16.0D, staticY - 0.25D / 16.0D, staticZ, 0, 1);
			brush.addVertexWithUV(staticX + 1.25D / 16.0D, staticY - 0.25D / 16.0D, staticZ, 1, 1);
			brush.addVertexWithUV(staticX + 1.25D / 16.0D, staticY + 1.25D / 16.0D, staticZ, 1, 0);
			brush.addVertexWithUV(staticX - 0.25D / 16.0D, staticY + 1.25D / 16.0D, staticZ, 0, 0);
		}
		brush.draw();
		LeafiaGls.popMatrix();
	}
}
