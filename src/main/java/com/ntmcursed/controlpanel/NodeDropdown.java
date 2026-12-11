package com.ntmcursed.controlpanel;

import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

import java.util.function.Function;
import java.util.function.Supplier;

public class NodeDropdown extends NodeElement {

	public ItemList list;
	public Supplier<String> nameGetter;

	public NodeDropdown(Node parent, int idx, Function<String, ItemList> func, Supplier<String> nameGetter) {
		super(parent, idx);
		list = new ItemList(0, 0, 32, func);
		list.alpha = 0.95F;
		list.r = list.g = list.b = 0.3F;
		list.textColor = 0xFFDFDFDF;
		list.close();
		resetOffset();
		this.nameGetter = nameGetter;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		throw new RuntimeException("Dropdown node should not be serialized!");
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		throw new RuntimeException("Dropdown node should not be serialized!");
	}

	@Override
	public void resetOffset() {
		super.resetOffset();
		if (list != null) {
			list.posX = this.offsetX + 4;
			list.posY = this.offsetY + 14;
		}
	}

	public void setOffset(float x, float y) {
		this.offsetX = x;
		this.offsetY = y;
		list.posX = x + 4;
		list.posY = y + 14;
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
		list.render(mX, mY);

		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef(0.35F, 0.35F, 0.35F);
		String s = nameGetter.get();
		GL11.glTranslatef(43 - font.getStringWidth(s) / 2.0F, 5, 0);
		font.drawString(s, 0, 0, 0xFF5F5F5F, false);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		float width = font.getCharWidth('^');
		float height = font.FONT_HEIGHT;
		float ax = x + 27.5F;
		float ay = y + 2.5F;
		GL11.glTranslatef(ax + width * 0.4F, ay + height * 0.2F, 0);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		if (list.isClosed) {
			GL11.glRotatef(180, 0, 0, 1);
		}
		GL11.glTranslatef(-width * 0.4F, -height * 0.2F, 0);
		font.drawString("^", 0, 0, 0xFF5F5F5F, false);
		GL11.glPopMatrix();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean onClick(float x, float y) {
		if (!list.isClosed && ControlGeometry.intersects2DBox(x, y, list.getBoundingBox())) {
			if (list.mouseClicked(x, y)) {
				list.close();
				return true;
			}
		}
		if (ControlGeometry.intersects2DBox(x, y, getBox())) {
			if (list.isClosed) {
				list.open();
			} else {
				list.close();
			}
			return true;
		}
		return false;
	}

	@SideOnly(Side.CLIENT)
	public float[] getBox() {
		return new float[] { 3 + offsetX, -3 + offsetY + 10, 37 + offsetX, 3 + offsetY + 10 };
	}
}
