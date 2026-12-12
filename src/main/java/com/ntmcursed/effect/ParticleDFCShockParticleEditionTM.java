package com.ntmcursed.effect;

import com.ntmcursed.render.LCEBeamPronter;
import com.ntmcursed.render.LCEBeamPronter.EnumBeamType;
import com.ntmcursed.render.LCEBeamPronter.EnumWaveType;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Polyline DFC shock particle rendered with HBM {@link BeamPronter} in 1.7.10.
 */
@SideOnly(Side.CLIENT)
public class ParticleDFCShockParticleEditionTM extends EntityFX {
	private final List<Vec3> shock;

	public ParticleDFCShockParticleEditionTM(World worldIn, double posXIn, double posYIn, double posZIn, List<Vec3> shock) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.shock = shock;
		this.particleMaxAge = 4;
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotationX, float rotationXZ, float rotationZ, float rotationYZ, float rotationXY) {
		if (shock == null || worldObj == null) return;
		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		if (view != null) {
			interpPosX = view.lastTickPosX + (view.posX - view.lastTickPosX) * (double) partialTicks;
			interpPosY = view.lastTickPosY + (view.posY - view.lastTickPosY) * (double) partialTicks;
			interpPosZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * (double) partialTicks;
		}
		LeafiaGls.pushMatrix();
		float pX = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
		float pY = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
		float pZ = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);
		LeafiaGls.translate(pX - this.posX, pY - this.posY, pZ - this.posZ);
		if (worldObj.rand.nextInt(4) >= 1) {
			Vec3 lastPos = null;
			for (int i = 0; i < shock.size(); i++) {
				Vec3 pos = shock.get(i);
				if (lastPos != null && pos.distanceTo(lastPos) >= 0.1D) {
					LeafiaGls.pushMatrix();
					LeafiaGls.translate(lastPos.xCoord, lastPos.yCoord, lastPos.zCoord);
					Vec3 delta = Vec3.createVectorHelper(
						pos.xCoord - lastPos.xCoord,
						pos.yCoord - lastPos.yCoord,
						pos.zCoord - lastPos.zCoord
					);
					LCEBeamPronter.prontBeam(
						delta,
						EnumWaveType.STRAIGHT, EnumBeamType.SOLID,
						0x5B1D00, 0x7F7F7F,
						0, 1, 0.0F, 2, 0.25F
					);
					LeafiaGls.popMatrix();
				}
				lastPos = pos;
			}
		}
		LeafiaGls.popMatrix();
	}
}
