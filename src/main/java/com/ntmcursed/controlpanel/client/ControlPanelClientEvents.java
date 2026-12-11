package com.ntmcursed.controlpanel.client;

import com.ntmcursed.ClientProxy;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ControlPanelClientEvents {

	@SubscribeEvent
	public void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
		if (event.target == null || event.target.typeOfHit != MovingObjectType.BLOCK || event.player == null || event.player.worldObj == null) {
			return;
		}
		TileEntity te = event.player.worldObj.getTileEntity(event.target.blockX, event.target.blockY, event.target.blockZ);
		if (!(te instanceof TileEntityControlPanel)) {
			return;
		}

		TileEntityControlPanel panelTe = (TileEntityControlPanel) te;
		panelTe.updateTransform();

		EntityPlayer player = event.player;
		Vec3 eye = player.getPosition(event.partialTicks);
		eye = Vec3.createVectorHelper(eye.xCoord, eye.yCoord + (player.getEyeHeight() - player.getDefaultEyeHeight()), eye.zCoord);
		Control ctrl = panelTe.panel.getSelectedControl(eye, player.getLook(event.partialTicks));
		if (ctrl == null) {
			return;
		}

		AxisAlignedBB ctrlBB = ctrl.getBoundingBox();
		if (ctrlBB == null) {
			return;
		}

		double d0 = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.partialTicks;
		double d1 = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.partialTicks;
		double d2 = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.partialTicks;

		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
		GL11.glLineWidth(2.0F);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDepthMask(false);

		GL11.glPushMatrix();
		GL11.glTranslated(event.target.blockX - d0, event.target.blockY - d1, event.target.blockZ - d2);
		if (panelTe.panel.transform != null) {
			ClientProxy.AUX_GL_BUFFER.rewind();
			panelTe.panel.transform.store(ClientProxy.AUX_GL_BUFFER);
			ClientProxy.AUX_GL_BUFFER.rewind();
			GL11.glMultMatrix(ClientProxy.AUX_GL_BUFFER);
		}
		RenderGlobal.drawOutlinedBoundingBox(ctrlBB.getOffsetBoundingBox(0.0D, -0.01D, 0.0D), -1);
		GL11.glPopMatrix();

		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		event.setCanceled(true);
	}
}
