package com.ntmcursed.controlpanel;

import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;

public class NodeElement {

	public String name = "default";
	public Node parent;
	public int index;
	public float offsetX;
	public float offsetY;

	@SideOnly(Side.CLIENT)
	public void onClicked(SubElement subElement) {
	}

	public NodeElement(Node parent, int idx) {
		this.parent = parent;
		this.index = idx;
		resetOffset();
	}

	public NodeElement(String name, Node parent, int idx) {
		this.name = name;
		this.parent = parent;
		this.index = idx;
		resetOffset();
	}

	@SideOnly(Side.CLIENT)
	public void render(float mX, float mY) {
	}

	public void resetOffset() {
		offsetX = parent.posX;
		offsetY = parent.posY + index * 8;
	}

	@SideOnly(Side.CLIENT)
	public boolean onClick(float x, float y) {
		return false;
	}

	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setFloat("oX", offsetX);
		tag.setFloat("oY", offsetY);
		tag.setInteger("idx", index);
		tag.setInteger("pIdx", sys.nodes.indexOf(parent));
		return tag;
	}

	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		offsetX = tag.getFloat("oX");
		offsetY = tag.getFloat("oY");
		index = tag.getInteger("idx");
		parent = sys.nodes.get(tag.getInteger("pIdx"));
	}
}
