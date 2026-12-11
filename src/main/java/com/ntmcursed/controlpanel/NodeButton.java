package com.ntmcursed.controlpanel;

import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import org.lwjgl.opengl.GL11;

public class NodeButton extends NodeElement {

	public NodeButton(String name, Node parent, int idx) {
		super(parent, idx);
		this.name = name;
		resetOffset();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render(float mX, float mY) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(NodeSystem.node_tex);
		ControlRenderHelper.startDrawingQuads();
		float x = offsetX + 4;
		float y = offsetY + 8;
		ControlRenderHelper.drawGuiRectBatchedColor(x, y, 0F, 0.890625F, 32, 6, 0.609375F, 0.984375F, 1, 1, 1, 1);
		ControlRenderHelper.finishDrawing();

		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef(0.35F, 0.35F, 0.35F);
		GL11.glTranslatef(43 - font.getStringWidth(name) / 2F, 5, 0);
		font.drawString(name, 0, 0, 0xFF5F5F5F, false);
		GL11.glPopMatrix();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean onClick(float x, float y) {
		return ControlGeometry.intersects2DBox(x, y, getBox());
	}

	@SideOnly(Side.CLIENT)
	public float[] getBox() {
		return new float[] { 3 + offsetX, -3 + offsetY + 10, 37 + offsetX, 3 + offsetY + 10 };
	}
}
