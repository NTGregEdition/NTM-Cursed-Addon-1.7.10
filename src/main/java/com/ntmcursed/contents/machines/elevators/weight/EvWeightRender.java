package com.ntmcursed.contents.machines.elevators.weight;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

@SideOnly(Side.CLIENT)
public class EvWeightRender extends Render {
	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = ElevatorRender.model("weight");
		}
		return mdl;
	}

	@Override
	public void doRender(Entity entityRaw, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!(entityRaw instanceof EvWeightEntity)) return;
		EvWeightEntity entity = (EvWeightEntity) entityRaw;

		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x, y, z);
		LeafiaGls.rotate(entityYaw, 0, -1, 0);
		bindTexture(ElevatorRender.support);
		getModel().renderAll();

		if (entity.pulley != null) {
			bindTexture(ElevatorRender.cable);
			LeafiaGls.pushMatrix();
			LeafiaBrush brush = LeafiaBrush.instance;
			double ex = entity.prevPosX + (entity.posX - entity.prevPosX) * partialTicks;
			double ey = entity.prevPosY + (entity.posY - entity.prevPosY) * partialTicks + 3.0625D;
			double ez = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * partialTicks;
			ForgeDirection rot = ForgeDirection.getOrientation(entity.pulley.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
			Vec3 difference = Vec3.createVectorHelper(
					entity.pulley.xCoord + 0.5D + rot.offsetX * 1.4062D - ex,
					entity.pulley.yCoord - ey,
					entity.pulley.zCoord + 0.5D + rot.offsetZ * 1.4062D - ez
			);
			LeafiaGls.translate(0.0D, 3.0625D, 0.0D);
			brush.startDrawingQuads();
			for (int i = -2; i <= 2; i++) {
				double oz = i * 0.0625D * 2.0D;
				ElevatorRender.renderCable(
						Vec3.createVectorHelper(0.0D, 0.0D, oz),
						Vec3.createVectorHelper(difference.xCoord, difference.yCoord, difference.zCoord + oz),
						0.0625D
				);
			}
			brush.draw();
			LeafiaGls.popMatrix();
		}
		LeafiaGls.popMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return ElevatorRender.support;
	}
}
