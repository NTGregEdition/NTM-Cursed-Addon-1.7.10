package com.ntmcursed.controlpanel;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class ItemList {

	private static final ResourceLocation WHITE_TEX = new ResourceLocation(CursedAddon.MODID, "textures/misc/white.png");

	public float posX;
	public float posY;
	public float width;
	public int textColor = 0xFFAFAFAF;
	public float r = 0.5F;
	public float g = 0.5F;
	public float b = 0.5F;
	public float alpha = 0.5F;

	public List<String> itemNames = new ArrayList<String>();
	public Function<String, ItemList> action;

	public ItemList child;

	public boolean isClosed;

	public ItemList(float posX, float posY, float width, Function<String, ItemList> a) {
		this.posX = posX;
		this.posY = posY;
		this.width = width;
		this.action = a;
		isClosed = false;
	}

	public ItemList addItems(String item) {
		itemNames.add(item);
		return this;
	}

	public ItemList addItems(String item1, String item2) {
		itemNames.add(item1);
		itemNames.add(item2);
		return this;
	}

	public ItemList addItems(String... items) {
		Collections.addAll(itemNames, items);
		return this;
	}

	public ItemList addItems(Collection<String> items) {
		itemNames.addAll(items);
		return this;
	}

	@SideOnly(Side.CLIENT)
	public void render(float mouseX, float mouseY) {
		if (isClosed) {
			return;
		}
		if (child != null) {
			child.render(mouseX, mouseY);
		}
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		Minecraft.getMinecraft().getTextureManager().bindTexture(WHITE_TEX);
		ControlRenderHelper.startDrawingQuads();
		ControlRenderHelper.drawGuiRectBatchedColor(posX, posY, 0, 0, width, itemNames.size() * 6 + 4, 1, 1, r, g, b, alpha);
		int idx = getMouseoverIndex(mouseX, mouseY);
		if (idx != -1) {
			ControlRenderHelper.drawGuiRectBatchedColor(posX, posY + idx * 6 + 2, 0, 0, width, 5, 1, 1, r + 0.1F, g + 0.1F, b + 0.1F, alpha);
		}
		ControlRenderHelper.finishDrawing();
		GL11.glDisable(GL11.GL_BLEND);

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, posY, 0);
		GL11.glScalef(0.4F, 0.4F, 1.0F);
		float y = 7;
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		for (String s : itemNames) {
			if (s.startsWith("{expandable}")) {
				font.drawString(">", (int) (width * 2 - 6), (int) y, textColor, false);
				s = s.substring(12);
			}
			font.drawString(s, 2, (int) y, textColor, false);
			y += 15;
		}
		GL11.glPopMatrix();
	}

	@SideOnly(Side.CLIENT)
	public boolean mouseClicked(float x, float y) {
		if (isClosed) {
			return false;
		}
		boolean didAction = false;
		if (child != null && ControlGeometry.intersects2DBox(x, y, child.getBoundingBox())) {
			return child.mouseClicked(x, y);
		} else {
			if (child != null) {
				child.close();
				child = null;
			}
			float yPos = posY + 2;
			for (String s : itemNames) {
				if (x > posX && x < posX + width && y > yPos && y < yPos + 6) {
					ItemList newList = action.apply(s);
					if (newList != null) {
						newList.posX = posX + width;
						newList.posY = yPos;
						child = newList;
					} else {
						didAction = true;
					}
				}
				yPos += 6;
			}
		}
		return didAction;
	}

	@SideOnly(Side.CLIENT)
	public int getMouseoverIndex(float x, float y) {
		float yPos = posY + 2;
		for (int i = 0; i < itemNames.size(); i++) {
			if (x > posX && x < posX + width && y > yPos && y < yPos + 5) {
				return i;
			}
			yPos += 6;
		}
		return -1;
	}

	public float[] getBoundingBox() {
		if (child != null) {
			float[] box = child.getBoundingBox();
			return new float[] { Math.min(posX, box[0]), Math.min(posY, box[1]), Math.max(posX + width, box[2]), Math.max(posY + itemNames.size() * 6 + 4, box[3]) };
		}
		return new float[] { posX, posY, posX + width, posY + itemNames.size() * 6 + 4 };
	}

	public void close() {
		isClosed = true;
	}

	public void open() {
		isClosed = false;
	}
}
