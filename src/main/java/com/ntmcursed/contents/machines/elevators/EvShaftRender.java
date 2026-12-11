package com.ntmcursed.contents.machines.elevators;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EvShaftRender extends TileEntitySpecialRenderer {
	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = ElevatorRender.model("shaft");
		}
		return mdl;
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof EvShaftTE)) return;
		EvShaftTE te = (EvShaftTE) tile;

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
		LeafiaGls.translate(1.0D, 0.0D, 0.0D);
		bindTexture(ElevatorRender.support);
		getModel().renderAll();
		LeafiaGls.color(1, 1, 1);
		LeafiaGls.popMatrix();
	}
}
