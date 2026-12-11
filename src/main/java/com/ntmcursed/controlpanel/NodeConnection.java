package com.ntmcursed.controlpanel;

import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueEnum;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeConnection extends NodeElement implements ITypableNode {

	public String name;
	public Node connection;
	public int connectionIndex;

	public DataValue defaultValue;
	public boolean drawsLine = false;
	public boolean isInput;
	public DataType type;
	public StringBuilder builder;
	public boolean isTyping;

	public NodeDropdown enumSelector = null;

	public NodeConnection(String name, Node p, int idx, boolean isInput, DataType type, DataValue defaultVal) {
		super(p, idx);
		this.name = name;
		this.connection = null;
		setDefault(defaultVal);
		this.connectionIndex = -1;
		this.isInput = isInput;
		this.type = type;
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		super.writeToNBT(tag, sys);
		tag.setString("name", name != null ? name : "");
		tag.setInteger("Ci", connectionIndex);
		tag.setInteger("Ni", sys.nodes.indexOf(connection));
		tag.setBoolean("in", isInput);
		tag.setInteger("T", type.ordinal());
		tag.setTag("D", defaultValue.writeToNBT());
		tag.setBoolean("DL", drawsLine);
		return tag;
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
		name = tag.getString("name");
		connectionIndex = tag.getInteger("Ci");
		int nodeIdx = tag.getInteger("Ni");
		if (nodeIdx == -1) {
			connection = null;
		} else {
			connection = sys.nodes.get(nodeIdx);
		}
		isInput = tag.getBoolean("in");
		type = DataType.VALUES[tag.getInteger("T") % DataType.VALUES.length];
		defaultValue = DataValue.newFromNBT(tag.getTag("D"));
		if (defaultValue == null) {
			type = DataType.NUMBER;
			defaultValue = new DataValueFloat(0);
		}
		drawsLine = tag.getBoolean("DL");
		builder = null;
		isTyping = false;
	}

	public void buildFromNBT(NBTTagCompound tag) {
		isInput = tag.getBoolean("in");
		type = DataType.VALUES[tag.getInteger("T") % DataType.VALUES.length];
		defaultValue = DataValue.newFromNBT(tag.getTag("D"));
		if (defaultValue == null) {
			type = DataType.NUMBER;
			defaultValue = new DataValueFloat(0);
		}
		drawsLine = tag.getBoolean("DL");
		builder = null;
		isTyping = false;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void setDefault(final DataValue defaultVal) {
		this.defaultValue = defaultVal;
		type = defaultVal.getType();
		if (type == DataType.ENUM) {
			enumSelector = new NodeDropdown(parent, this.index, new Function<String, ItemList>() {
				@Override
				public ItemList apply(String s) {
					Enum<?>[] vals = ((DataValueEnum<?>) defaultVal).getPossibleValues();
					for (Enum<?> e : vals) {
						if (e.name().equals(s)) {
							defaultValue = new DataValueEnum(e);
							return null;
						}
					}
					return null;
				}
			}, new Supplier<String>() {
				@Override
				public String get() {
					return defaultValue.toString();
				}
			});
			Enum<?>[] vals = ((DataValueEnum<?>) defaultVal).getPossibleValues();
			for (Enum<?> e : vals) {
				enumSelector.list.addItems(e.name());
			}
			enumSelector.setOffset(offsetX, offsetY);
		} else {
			enumSelector = null;
		}
	}

	public NodeConnection removeConnection() {
		if (connection != null) {
			NodeConnection n = connection.outputs.get(connectionIndex);
			drawsLine = false;
			connection = null;
			connectionIndex = -1;
			return n;
		}
		return null;
	}

	public NodeConnection setData(Node connection, int connectionIndex, boolean drawsLine) {
		this.connection = connection;
		this.connectionIndex = connectionIndex;
		this.drawsLine = drawsLine;
		return this;
	}

	@Override
	public void resetOffset() {
		super.resetOffset();
		offsetY += parent.otherElements.size() * 8;
		if (isInput) {
			offsetY += parent.outputs.size() * 8;
		}
		if (enumSelector != null) {
			enumSelector.setOffset(offsetX, offsetY);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render(float mX, float mY) {
		float[] color = type.getColor();
		Minecraft.getMinecraft().getTextureManager().bindTexture(NodeSystem.node_tex);
		ControlRenderHelper.startDrawingQuads();
		float x = offsetX + 38 + (isInput ? -40 : 0);
		float y = offsetY + 8;
		ControlRenderHelper.drawGuiRectBatchedColor(x, y, 0.625F, 0, 4, 4, 0.6875F, 0.0625F, color[0], color[1], color[2], 1);
		color = ControlGeometry.intersects2DBox(mX, mY, this.getValueBox()) && !isTyping
				? new float[] { 1, 1, 1 }
				: new float[] { 0.6F, 0.6F, 0.6F };
		boolean drawField = isInput && type != DataType.COMPOSITE;
		if (drawField) {
			if (enumSelector != null) {
				ControlRenderHelper.finishDrawing();
				enumSelector.render(mX, mY);
				return;
			}
			if (connection == null) {
				ControlRenderHelper.drawGuiRectBatchedColor(x, y - 1, 0, 0.203125F, 40, 6, 0.625F, 0.296875F, color[0], color[1], color[2], 1);
			}
		}
		ControlRenderHelper.finishDrawing();

		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef(0.4F, 0.4F, 0.4F);
		if (isTyping) {
			String s = builder.toString();
			String cursor = (Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().theWorld.getTotalWorldTime() % 20 > 10) ? "_" : "";
			GL11.glPushMatrix();
			GL11.glTranslatef(isInput ? 16 : -font.getStringWidth(name) - 1, 1F, 0);
			font.drawString(s + cursor, 0, 0, 0xFFAFAFAF, false);
			GL11.glPopMatrix();
		} else {
			int hex = isInput ? 0xFFAFAFAF : 0xFF2F2F2F;
			GL11.glPushMatrix();
			GL11.glTranslatef(isInput ? 16 : -font.getStringWidth(name) - 1, 1F, 0);
			font.drawString(name, 0, 0, hex, false);
			GL11.glPopMatrix();
			if (drawField && connection == null) {
				String s = defaultValue.toString();
				if (s.length() > 5) {
					s = s.substring(0, 5);
				}
				GL11.glPushMatrix();
				GL11.glTranslatef(94 - font.getStringWidth(s), 1, 0);
				font.drawString(s, 0, 0, 0xFFAFAFAF, false);
				GL11.glPopMatrix();
			}
		}
		GL11.glPopMatrix();
	}

	@SideOnly(Side.CLIENT)
	public void drawLine(float mouseX, float mouseY) {
		if (drawsLine) {
			Tessellator tess = Tessellator.instance;
			tess.addVertex(offsetX + (isInput ? 0 : 40), offsetY + 10, 0);
			if (connectionIndex == -1 || !isInput) {
				tess.addVertex(mouseX, mouseY, 0);
			} else {
				List<NodeConnection> list = isInput ? connection.outputs : connection.inputs;
				if (list == null) return;
				NodeConnection pair = list.get(connectionIndex);
				tess.addVertex(pair.offsetX + (pair.isInput ? 0 : 40), pair.offsetY + 10, 0);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public float[] getPortBox() {
		float oX = offsetX;
		if (!isInput) {
			oX += 40;
		}
		return new float[] { -2 + oX, -2 + offsetY + 10, 2 + oX, 2 + offsetY + 10 };
	}

	@SideOnly(Side.CLIENT)
	@Override
	public float[] getValueBox() {
		if (enumSelector != null) {
			return enumSelector.getBox();
		}
		return new float[] { 3 + offsetX, -3 + offsetY + 10, 37 + offsetX, 3 + offsetY + 10 };
	}

	public DataValue evaluate() {
		if (connection != null && connectionIndex != -1) {
			return connection.evaluate(connectionIndex);
		}
		return defaultValue;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean isTyping() {
		return isTyping;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void startTyping() {
		isTyping = true;
		builder = new StringBuilder();
		builder.append(defaultValue.toString());
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@SideOnly(Side.CLIENT)
	@Override
	public void stopTyping() {
		DataValue val = new DataValueString(builder.toString());
		builder = null;
		isTyping = false;
		switch (type) {
			case GENERIC:
			case STRING:
				defaultValue = val;
				break;
			case ENUM:
				DataValueEnum<?> def = (DataValueEnum<?>) defaultValue;
				Enum<?>[] possibleVals = def.getPossibleValues();
				boolean matched = false;
				for (Enum<?> e : possibleVals) {
					if (e.name().equalsIgnoreCase(val.toString())) {
						defaultValue = new DataValueEnum(e);
						matched = true;
						break;
					}
				}
				if (!matched) {
					int idx = Math.abs((int) val.getNumber()) % possibleVals.length;
					defaultValue = new DataValueEnum(possibleVals[idx]);
				}
				break;
			case NUMBER:
				defaultValue = new DataValueFloat(val.getNumber());
				break;
			default:
				break;
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void keyTyped(char c, int key) {
		if (key == Keyboard.KEY_BACK) {
			if (builder.length() > 0) {
				builder.deleteCharAt(builder.length() - 1);
			}
		} else if (key == Keyboard.KEY_RETURN) {
			stopTyping();
		} else if (key != Keyboard.KEY_LSHIFT && key != Keyboard.KEY_RSHIFT) {
			builder.append(c);
		}
	}
}
