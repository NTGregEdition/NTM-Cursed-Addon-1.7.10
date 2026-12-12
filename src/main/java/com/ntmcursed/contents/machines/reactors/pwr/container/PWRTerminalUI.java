package com.ntmcursed.contents.machines.reactors.pwr.container;

import com.hbm.interfaces.Spaghetti;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.contents.machines.reactors.pwr.container.PWRTerminalContainer.RemoteSlot;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.llib.math.range.RangeInt;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

@SideOnly(Side.CLIENT)
public class PWRTerminalUI extends LCEGuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/reactors/leafia_pwr.png");

	final IPWRTerminalCore core;
	final TileEntity terminal;
	final TileEntity entity;

	static final int UI_EDGE = 10;
	static final int UI_CORNER = 28;
	static final int UI_SLOT = 18;

	RangeInt rangeX = new RangeInt(Integer.MAX_VALUE, Integer.MIN_VALUE);
	RangeInt rangeZ = new RangeInt(Integer.MAX_VALUE, Integer.MIN_VALUE);
	static final int centerX = 45 + 176 / 2;
	static final int inventoryStart = 18;
	static final int inventoryHeight = 100;
	static final int preferredWidth = 176;
	int preferredHeight = 0;
	double calculatedScale = 1.0D;

	final int pwrWidth;
	final int pwrHeight;
	int rawWidth = 0;
	int rawHeight = 0;

	static class TileData {
		final int width;
		final int height;
		final int xTex;
		final int yTex;
		final int xOffset;
		final int yOffset;

		TileData(int width, int height, int xTex, int yTex, int xOffset, int yOffset) {
			this.width = width;
			this.height = height;
			this.xTex = xTex;
			this.yTex = yTex;
			this.xOffset = xOffset;
			this.yOffset = yOffset;
		}
	}

	void drawEdgeTile(int x, int y, TileData LU, TileData RU, TileData LD, TileData RD) {
		drawTexturedModalRect(x + LU.xOffset, y + LU.yOffset, LU.xTex, LU.yTex, LU.width, LU.height);
		drawTexturedModalRect(x + RU.xOffset + 9, y + RU.yOffset, RU.xTex, RU.yTex, RU.width, RU.height);
		drawTexturedModalRect(x + LD.xOffset, y + LD.yOffset + 9, LD.xTex, LD.yTex, LD.width, LD.height);
		drawTexturedModalRect(x + RD.xOffset + 9, y + RD.yOffset + 9, RD.xTex, RD.yTex, RD.width, RD.height);
	}

	static class EdgeTile {
		final TileData LU;
		final TileData RU;
		final TileData LD;
		final TileData RD;

		@Spaghetti("i'm stupid ok?")
		EdgeTile(ColumnVector vector, TileData lu, TileData ru, TileData ld, TileData rd) {
			if (vector.y == 1) {
				LU = lu;
				RU = ru;
				LD = ld;
				RD = rd;
			} else if (vector.x == 1) {
				LU = ld;
				RU = lu;
				LD = rd;
				RD = ru;
			} else if (vector.y == -1) {
				LU = rd;
				RU = ld;
				LD = ru;
				RD = lu;
			} else if (vector.x == -1) {
				LU = ru;
				RU = rd;
				LD = lu;
				RD = ld;
			} else {
				throw new LeafiaDevFlaw("Invalid EdgeTile vector: " + vector.x + "," + vector.y);
			}
		}

		void draw(PWRTerminalUI self, int x, int y) {
			self.drawEdgeTile(x, y, LU, RU, LD, RD);
		}
	}

	final Map<ColumnPos, EdgeTile> edgeTileMap = new LeafiaMap<ColumnPos, EdgeTile>();

	TileData tileA(ColumnVector vector, int fromCenterX, int fromCenterY) {
		ColumnPos texPos = new ColumnPos(2, 2).add(vector, fromCenterY).add(vector.right(), fromCenterX);
		return tileA(texPos.x, texPos.y);
	}

	TileData tileB(ColumnVector vector, int fromCenterX, int fromCenterY) {
		ColumnPos texPos = new ColumnPos(1, 1).add(vector, fromCenterY).add(vector.right(), fromCenterX);
		return tileB(texPos.x, texPos.y);
	}

	TileData tileA(int tx, int ty) {
		int width = 10;
		int height = 10;
		int texX = 0;
		int texY = 0;
		int offX = 0;
		int offY = 0;
		switch (tx * 10 + ty) {
			case 21:
				texX = 140;
				texY = 130;
				offX = -1;
				offY = -1;
				break;
			case 12:
				texX = 130;
				texY = 141;
				offX = -1;
				break;
			case 32:
				texX = 151;
				texY = 140;
				offY = -1;
				break;
			case 23:
				texX = 141;
				texY = 151;
				break;
			default:
				width = 9;
				height = 9;
				switch (tx) {
					case 0:
						texX = 120;
						width = 10;
						offX = -1;
						break;
					case 4:
						texX = 161;
						width = 10;
						break;
					default:
						texX = 131 + (tx - 1) * 10;
						break;
				}
				switch (ty) {
					case 0:
						texY = 120;
						height = 10;
						offY = -1;
						break;
					case 4:
						texY = 161;
						height = 10;
						break;
					default:
						texY = 131 + (ty - 1) * 10;
						break;
				}
				break;
		}
		return new TileData(width, height, texX, texY, offX, offY);
	}

	TileData tileB(int tx, int ty) {
		switch (tx * 10 + ty) {
			case 0:
				return new TileData(9, 10, 121, 172, 0, -1);
			case 10:
				return new TileData(9, 10, 131, 172, 0, -1);
			case 20:
				return new TileData(10, 9, 141, 173, 0, 0);

			case 1:
				return new TileData(10, 9, 120, 183, -1, 0);
			case 11:
				return new TileData(9, 9, 131, 183, 0, 0);
			case 21:
				return new TileData(10, 9, 141, 183, 0, 0);

			case 2:
				return new TileData(10, 9, 120, 193, -1, 0);
			case 12:
				return new TileData(9, 10, 131, 193, 0, 0);
			case 22:
				return new TileData(9, 10, 141, 193, 0, 0);
		}
		throw new LeafiaDevFlaw("PWR texture " + tx + "," + ty + " does not exist on Type B Texture");
	}

	static class ColumnPos {
		final int x;
		final int y;

		ColumnPos(int x, int y) {
			this.x = x;
			this.y = y;
		}

		ColumnPos(ColumnVector vector) {
			this.x = vector.x;
			this.y = -vector.y;
		}

		ColumnPos(BlockPos pos) {
			this.x = pos.getX();
			this.y = pos.getZ();
		}

		ColumnPos add(int x, int y) {
			return new ColumnPos(this.x + x, this.y + y);
		}

		ColumnPos add(ColumnVector vector, int distance) {
			return add(vector.x * distance, -vector.y * distance);
		}

		ColumnPos subtract(int x, int y) {
			return new ColumnPos(this.x - x, this.y - y);
		}

		ColumnPos subtract(ColumnVector vector, int distance) {
			return subtract(vector.x * distance, -vector.y * distance);
		}

		@Override
		public int hashCode() {
			return 31 * x + y;
		}

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof ColumnPos) {
				ColumnPos pos = (ColumnPos) obj;
				return pos.x == this.x && pos.y == this.y;
			}
			return super.equals(obj);
		}
	}

	static class ColumnVector {
		final int x;
		final int y;

		ColumnVector(int x, int y) {
			this.x = x;
			this.y = y;
		}

		ColumnVector right() {
			return new ColumnVector(y, -x);
		}

		ColumnVector left() {
			return new ColumnVector(-y, x);
		}

		ColumnVector back() {
			return new ColumnVector(-x, -y);
		}
	}

	private static final ColumnVector[] HORIZONTAL_VECTORS = new ColumnVector[] {
			new ColumnVector(0, 1),   // NORTH
			new ColumnVector(1, 0),   // EAST
			new ColumnVector(0, -1),  // SOUTH
			new ColumnVector(-1, 0)   // WEST
	};

	final Set<BlockPos> fuels;
	final Set<BlockPos> controls;
	final HashMap<String, LeafiaSet<BlockPos>> controlsByName;
	final double[] rodPositions;
	final double[] rodPositionsD;
	static final int playerInventoryWidth = 176;

	public PWRTerminalUI(InventoryPlayer invPlayer, TileEntity terminal, IPWRTerminalCore core) {
		super(new PWRTerminalContainer(invPlayer, terminal, core));
		this.terminal = terminal;
		this.core = core;
		this.fuels = core.getFuelPositions();
		this.controls = core.getProjectionControlPositions();
		this.controlsByName = new HashMap<String, LeafiaSet<BlockPos>>();
		World world = core.getWorld();
		for (BlockPos pos : core.getControlPositions()) {
			if (world != null) {
				TileEntity entity1 = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
				if (entity1 instanceof PWRControlTE) {
					PWRControlTE control = (PWRControlTE) entity1;
					String rodName = control.name != null ? control.name : PWRControlTE.defaultName;
					LeafiaSet<BlockPos> group = controlsByName.get(rodName);
					if (group == null) {
						group = new LeafiaSet<BlockPos>();
						controlsByName.put(rodName, group);
					}
					group.add(pos);
				}
			}
		}
		this.rodPositions = new double[controlsByName.keySet().size()];
		this.rodPositionsD = new double[rodPositions.length];
		this.entity = core.getCompanion();

		Set<ColumnPos> set2d = new LeafiaSet<ColumnPos>();
		for (BlockPos worldPos : core.getProjectionPositions()) {
			BlockPos pos = core.terminalToLocal(terminal, worldPos);
			rangeX.min = Math.min(rangeX.min, pos.getX());
			rangeX.max = Math.max(rangeX.max, pos.getX());
			rangeZ.min = Math.min(rangeZ.min, pos.getZ());
			rangeZ.max = Math.max(rangeZ.max, pos.getZ());
			set2d.add(new ColumnPos(pos.getX(), pos.getZ()));
		}
		if (rangeX.min > rangeX.max) {
			rangeX.min = 0;
			rangeX.max = 0;
		}
		if (rangeZ.min > rangeZ.max) {
			rangeZ.min = 0;
			rangeZ.max = 0;
		}

		for (ColumnPos pos : set2d) {
			for (ColumnVector vector : HORIZONTAL_VECTORS) {
				ColumnPos forward = pos.add(vector, 1);
				if (!set2d.contains(forward)) {
					boolean spaceRight = !set2d.contains(pos.add(vector.right(), 1));
					boolean spaceLeft = !set2d.contains(pos.add(vector.left(), 1));

					boolean spaceRightDn = !set2d.contains(pos.subtract(vector, 1).add(vector.right(), 1));
					boolean spaceLeftDn = !set2d.contains(pos.subtract(vector, 1).add(vector.left(), 1));

					boolean spaceRightUp = !set2d.contains(pos.add(vector, 1).add(vector.right(), 1));
					boolean spaceLeftUp = !set2d.contains(pos.add(vector, 1).add(vector.left(), 1));
					boolean spaceRight2Up = !set2d.contains(pos.add(vector, 1).add(vector.right(), 2));
					boolean spaceLeft2Up = !set2d.contains(pos.add(vector, 1).add(vector.left(), 2));
					if (!spaceLeftUp && spaceRightUp) {
						edgeTileMap.put(forward, new EdgeTile(vector,
								tileA(vector, 0, 0), tileA(vector, 1, 1),
								tileA(vector, 0, 0), tileA(vector, 0, 0)
						));
						if (spaceRight && !spaceRightDn) {
							edgeTileMap.put(forward.add(vector.right(), 1), new EdgeTile(vector,
									tileA(vector, 2, 2), tileB(vector, 0, 0),
									tileA(vector, 1, 1), tileA(vector, 2, 2)
							));
						}
					} else if (spaceLeftUp && !spaceRightUp) {
						edgeTileMap.put(forward, new EdgeTile(vector,
								tileA(vector, -1, 1), tileA(vector, 0, 0),
								tileA(vector, 0, 0), tileA(vector, 0, 0)
						));
						if (spaceLeft && !spaceLeftDn) {
							edgeTileMap.put(forward.add(vector.left(), 1), new EdgeTile(vector,
									tileB(vector, 0, 0), tileA(vector, -2, 2),
									tileA(vector, -2, 2), tileA(vector, -1, 1)
							));
						}
					} else {
						edgeTileMap.put(forward, new EdgeTile(vector,
								!spaceLeft2Up ? tileA(vector, 2, 2) : tileB(vector, 0, 0),
								!spaceRight2Up ? tileA(vector, -2, 2) : tileB(vector, 0, 0),
								!spaceLeft2Up ? tileB(vector, 0, 1) : tileA(vector, 0, 2),
								!spaceRight2Up ? tileB(vector, -1, 1) : tileA(vector, 0, 2)
						));
						if (spaceRight) {
							edgeTileMap.put(forward.add(vector.right(), 1), new EdgeTile(vector,
									tileB(vector, 0, 0), tileB(vector, 0, 0),
									tileA(vector, 1, spaceRightDn ? 0 : 2),
									spaceRightDn ? tileB(vector, 0, 0) : tileA(vector, 2, 2)
							));
						}
						if (spaceLeft) {
							edgeTileMap.put(forward.add(vector.left(), 1), new EdgeTile(vector,
									tileB(vector, 0, 0), tileB(vector, 0, 0),
									spaceLeftDn ? tileB(vector, 0, 0) : tileA(vector, -2, 2),
									tileA(vector, spaceLeftDn ? 0 : -1, spaceLeftDn ? 1 : 2)
							));
						}
					}
				}
			}
		}

		pwrWidth = Math.max(1, rangeX.max - rangeX.min + 1);
		pwrHeight = Math.max(1, rangeZ.max - rangeZ.min + 1);

		rawWidth = pwrWidth * 18 + UI_EDGE * 2;
		rawHeight = pwrHeight * 18 + UI_EDGE * 2;
	}

	int inventorySpacing = 5;
	int containerOffset = 0;

	@Override
	public void initGui() {
		preferredHeight = height - inventoryHeight - inventorySpacing;
		this.calculatedScale = Math.min(Math.min(preferredWidth / (double) rawWidth, preferredHeight / (double) rawHeight), 1.0D);
		this.containerOffset = (int) Math.round(rawHeight * calculatedScale) + inventorySpacing - inventoryStart - UI_EDGE;
		this.xSize = 215;
		this.ySize = containerOffset + inventoryHeight;
		super.initGui();
		guiTop -= UI_EDGE / 2;
		guiLeft = width / 2 - 45 - playerInventoryWidth / 2;
		for (int i = 0; i < inventorySlots.inventorySlots.size(); i++) {
			Object slotObj = inventorySlots.inventorySlots.get(i);
			if (slotObj instanceof RemoteSlot) {
				RemoteSlot remote = (RemoteSlot) slotObj;
				ColumnPos cpos = new ColumnPos(remote.localPos).subtract(rangeX.min, rangeZ.min);
				remote.xDisplayPosition = getSlotX(cpos) + 1;
				remote.yDisplayPosition = getSlotY(cpos) + 1;
			}
		}
	}

	@Override
	public boolean isMouseOverSlot(Slot slot, int mouseX, int mouseY) {
		int x = slot.xDisplayPosition;
		int y = slot.yDisplayPosition;
		if (slot instanceof RemoteSlot) {
			x = (int) (x * calculatedScale) - guiLeft;
			y = (int) (y * calculatedScale) - guiTop;
			return this.isPointInRegion(x, y, (int) (16 * calculatedScale), (int) (16 * calculatedScale), mouseX, mouseY);
		}
		return this.isPointInRegion(x, y + containerOffset, 16, 16, mouseX, mouseY);
	}

	@Override
	protected void drawSlotHighlight(Slot slot) {
		int slotX = slot.xDisplayPosition;
		int slotY = slot.yDisplayPosition;
		LeafiaGls._push();
		LeafiaGls.disableLighting();
		LeafiaGls.disableDepth();
		LeafiaGls.colorMask(true, true, true, false);
		if (slot instanceof RemoteSlot) {
			LeafiaGls.translate(-guiLeft, -guiTop, 0.0D);
			LeafiaGls.pushMatrix();
			LeafiaGls.scale(calculatedScale, calculatedScale, 1.0D);
			this.drawGradientRect(slotX, slotY, slotX + 16, slotY + 16, -2130706433, -2130706433);
			LeafiaGls.popMatrix();
			LeafiaGls.translate(guiLeft, guiTop, 0.0D);
		} else {
			this.drawGradientRect(slotX, slotY + containerOffset, slotX + 16, slotY + 16 + containerOffset, -2130706433, -2130706433);
		}
		LeafiaGls.colorMask(true, true, true, true);
		LeafiaGls._pop();
	}

	@Override
	protected void drawSlots(int mouseX, int mouseY) {
		this.hoveredSlot = null;
		for (int index = 0; index < this.inventorySlots.inventorySlots.size(); ++index) {
			Slot slot = preDrawSlot(index);
			if (slot.func_111238_b()) {
				if (slot instanceof RemoteSlot) {
					LeafiaGls.translate(-guiLeft, -guiTop, 0.0D);
					LeafiaGls.pushMatrix();
					LeafiaGls.scale(calculatedScale, calculatedScale, 1.0D);
					this.drawSlot(slot, slot.xDisplayPosition, slot.yDisplayPosition);
					LeafiaGls.popMatrix();
					LeafiaGls.translate(guiLeft, guiTop, 0.0D);
				} else {
					this.drawSlot(slot, slot.xDisplayPosition, slot.yDisplayPosition + containerOffset);
				}
				detectSlotHover(slot, mouseX, mouseY);
			}
			postDrawSlot(index, slot);
		}
	}

	String[] tip = null;

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		if (!core.isCoreValidFor(terminal)) {
			this.mc.thePlayer.closeScreen();
			return;
		}
		LeafiaGls._push();
		super.drawScreen(mouseX, mouseY, partialTicks);
		super.renderHoveredToolTip(mouseX, mouseY);
		if (tip != null) {
			this.drawFluidInfo(Arrays.asList(tip), mouseX, mouseY);
		}

		FluidTank[] tanks = core.getTanks();
		if (tanks.length >= 3) {
			if (tanks[0] != null) {
				LeafiaClientUtil.renderTankInfo(tanks[0], this, mouseX, mouseY, guiLeft + 5, guiTop + containerOffset + 61, 16, 52);
			}
			if (tanks[1] != null) {
				LeafiaClientUtil.renderTankInfo(tanks[1], this, mouseX, mouseY, guiLeft + 23, guiTop + containerOffset + 61, 16, 52);
			}
			if (tanks[2] != null) {
				LeafiaClientUtil.renderTankInfo(tanks[2], this, mouseX, mouseY, guiLeft + 23, guiTop + containerOffset + 32, 16, 26);
			}
		}
		if (tanks.length >= 5 && tanks[3] != null && tanks[4] != null && tanks[3].getMaxFill() > 0) {
			LeafiaClientUtil.renderTankInfo(tanks[3], this, mouseX, mouseY, guiLeft - 22, guiTop + containerOffset + 25, 16, 52);
			LeafiaClientUtil.renderTankInfo(tanks[4], this, mouseX, mouseY, guiLeft - 5, guiTop + containerOffset - 3, 10, 16);
		}
		LeafiaGls._pop();

		TextureManager tex = Minecraft.getMinecraft().getTextureManager();
		tex.bindTexture(texture);
		LeafiaGls._push();
		LeafiaGls.resetEffects();
		LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		double masterControl = core.getMasterControl();
		for (int i = -1; i < rodPositions.length; i++) {
			if (((i < 0) ? masterControl : rodPositions[i]) > 0.0D) {
				LeafiaGls.color(1.0F, 1.0F, 1.0F, 0.1F);
				drawTexturedModalRect(guiLeft + 244 + 19 * i + 9, guiTop + containerOffset + 7, 192, 190, 6, 8);
				LeafiaGls.color(1.0F, 1.0F, 1.0F, 0.2F);
				drawTexturedModalRect(guiLeft + 244 + 19 * i + 9 - 16, guiTop + containerOffset + 7 - 15, 153, 190, 38, 38);
			}
		}
		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		LeafiaGls._pop();
	}

	int getContainerX() {
		return (int) ((guiLeft + 45 + playerInventoryWidth / 2) / calculatedScale) - rawWidth / 2;
	}

	public int getSlotX(ColumnPos pos) {
		int containerX = getContainerX();
		return containerX + pos.x * 18 + UI_EDGE;
	}

	public int getSlotY(ColumnPos pos) {
		return (int) (guiTop / calculatedScale) + pos.y * 18;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 53, containerOffset + 24, 4210752);
	}

	Integer rodGrab = null;
	Integer rodHover = null;
	String hoveringRodName = null;
	double rodHoverPosition = 0.0D;
	boolean compressionHover = false;

	void sendRodControl(int mouseX, int mouseY, int button) {
		if (rodGrab != null) {
			core.sendRodControlPacket(hoveringRodName, rodHoverPosition);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (rodHover != null) {
			rodGrab = rodHover;
			playClick(1.0F);
		} else if (compressionHover) {
			core.sendCompressionPacket(core.getCompression() + ((mouseButton == 0) ? 1 : -1));
			playClick(1.0F);
		}
		sendRodControl(mouseX, mouseY, mouseButton);
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
		super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
		sendRodControl(mouseX, mouseY, clickedMouseButton);
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		super.mouseReleased(mouseX, mouseY, state);
		rodGrab = null;
	}

	boolean hoverNoOffset(int rectX, int rectY, int rectWidth, int rectHeight, int pointX, int pointY) {
		return pointX >= rectX && pointX <= rectX + rectWidth && pointY >= rectY && pointY <= rectY + rectHeight;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		tip = null;
		rodHover = null;
		compressionHover = false;
		LeafiaGls._push();
		super.drawDefaultBackground();
		LeafiaGls.pushMatrix();
		TextureManager tex = Minecraft.getMinecraft().getTextureManager();
		tex.bindTexture(texture);
		RangeInt rodRange;
		drawTexturedModalRect(guiLeft, guiTop + containerOffset, 0, 0, 244, 118);

		double masterControl = core.getMasterControl();
		{
			int x = guiLeft + 244 - 19;
			int y = guiTop + containerOffset + 7;
			rodRange = new RangeInt(y + 18 + 88, y + 18);

			int pix = (int) Math.floor((1.0D - masterControl) * 88.0D);
			drawTexturedModalRect(x + 8, y + 18, 42, 235 - pix, 8, pix);

			boolean isHovering = hoverNoOffset(x + 6, y + 17, 12, 92, mouseX, mouseY);
			if ((rodGrab == null) ? isHovering : (rodGrab.intValue() == -1)) {
				rodHover = Integer.valueOf(-1);
				rodHoverPosition = MathHelper.clamp_double(rodRange.ratio(mouseY), 0.0D, 1.0D);
				hoveringRodName = null;
				tip = LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.controlrods", masterControl * 100.0D, 0);
			}
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(x, y + 106, 0.0D);
			LeafiaGls.pushMatrix();
			LeafiaGls.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
			LeafiaGls.scale(7.0D / 13.0D, 7.0D / 13.0D, 1.0D);
			this.fontRendererObj.drawString(EnumChatFormatting.BOLD + "Master Control", 0, 3, 0xFFFFFF);
			tex.bindTexture(texture);
			LeafiaGls.popMatrix();
			LeafiaGls.popMatrix();
			if (masterControl > 0.0D) {
				drawTexturedModalRect(x + 9, y, 192, 190, 6, 8);
			}
		}

		List<String> names = new ArrayList<String>(controlsByName.keySet());
		Collections.sort(names);
		Iterator<String> iter = names.iterator();
		World world = core.getWorld();
		for (int i = 0; iter.hasNext(); i++) {
			String s = iter.next();
			int x = guiLeft + 244 + 19 * i;
			int y = guiTop + containerOffset + 7;
			drawTexturedModalRect(x, y, iter.hasNext() ? 0 : 19, 120, iter.hasNext() ? 19 : 22, 111);

			LeafiaGls.pushMatrix();
			LeafiaGls.translate(x, y + 106, 0.0D);
			LeafiaGls.pushMatrix();
			LeafiaGls.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
			LeafiaGls.scale(7.0D / 13.0D, 7.0D / 13.0D, 1.0D);
			this.fontRendererObj.drawString(EnumChatFormatting.BOLD + s, 0, 3, 4210752);
			tex.bindTexture(texture);
			LeafiaGls.popMatrix();
			LeafiaGls.popMatrix();

			boolean isAllEqual = true;
			int number = 0;
			double position = 0.0D;
			Double lastPosition = null;
			for (BlockPos pos : controlsByName.get(s)) {
				if (world != null) {
					TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
					if (te instanceof PWRControlTE) {
						PWRControlTE control = (PWRControlTE) te;
						number++;
						position += control.position;
						if (lastPosition != null) {
							if (control.position != lastPosition.doubleValue()) {
								isAllEqual = false;
							}
						} else {
							lastPosition = Double.valueOf(control.position);
						}
					}
				}
			}
			rodPositions[i] = number > 0 ? (position / number) : 0.0D;
			rodPositionsD[i] = core.getControlDemand(s);

			LeafiaGls._push();
			{
				boolean isHovering = hoverNoOffset(x + 6, y + 17, 12, 92, mouseX, mouseY);
				if ((rodGrab == null) ? isHovering : (rodGrab.intValue() == i)) {
					rodHover = Integer.valueOf(i);
					rodHoverPosition = MathHelper.clamp_double(rodRange.ratio(mouseY), 0.0D, 1.0D);
					hoveringRodName = s;
					tip = LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.controlrods", rodPositions[i] * 100.0D, 0);
				}
				float col = isHovering ? 0.85F : 1.0F;

				int pix = (int) Math.floor((1.0D - rodPositions[i]) * 88.0D);
				LeafiaGls.color(col, col, col, isAllEqual ? 1.0F : 0.4F);
				drawTexturedModalRect(x + 8, y + 18, 42, 235 - pix, 8, pix);

				pix = (int) Math.floor((1.0D - rodPositionsD[i]) * 88.0D);
				LeafiaGls.color(col, col, col, 0.25F);
				drawTexturedModalRect(x + 8, y + 18, 42, 235 - pix, 8, pix);
			}
			LeafiaGls._pop();
			LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
			if (position > 0.0D) {
				drawTexturedModalRect(x + 9, y, 192, 190, 6, 8);
			}
		}

		LeafiaGls._push();
		LeafiaGls.resetEffects();
		LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		for (int i = -1; i < rodPositions.length; i++) {
			if (((i < 0) ? masterControl : rodPositions[i]) > 0.0D) {
				drawTexturedModalRect(guiLeft + 244 + 19 * i + 9 - 16, guiTop + containerOffset + 7 - 15, 153, 190, 38, 38);
			}
		}
		LeafiaGls._pop();

		LeafiaGls.scale(calculatedScale, calculatedScale, 1.0D);
		for (Entry<ColumnPos, EdgeTile> entry : edgeTileMap.entrySet()) {
			ColumnPos pos = entry.getKey().subtract(rangeX.min, rangeZ.min);
			entry.getValue().draw(this, getSlotX(pos), getSlotY(pos));
		}
		for (BlockPos worldPos : core.getProjectionPositions()) {
			BlockPos pos = core.terminalToLocal(terminal, worldPos);
			if (!rangeX.isInRange(pos.getX()) || !rangeZ.isInRange(pos.getZ())) {
				this.mc.thePlayer.closeScreen();
				break;
			}
			ColumnPos cpos = new ColumnPos(pos).subtract(rangeX.min, rangeZ.min);
			if (fuels.contains(worldPos)) {
				drawTexturedModalRect(getSlotX(cpos), getSlotY(cpos), 191, 120, 18, 18);
			} else if (controls.contains(worldPos)) {
				drawTexturedModalRect(getSlotX(cpos), getSlotY(cpos), 172, 120, 18, 18);
				if (world != null) {
					TileEntity te = world.getTileEntity(worldPos.getX(), worldPos.getY(), worldPos.getZ());
					if (te instanceof PWRControlTE) {
						PWRControlTE control = (PWRControlTE) te;
						int level = (int) Math.min(Math.floor(control.position * 5.0D), 4.0D);
						drawTexturedModalRect(getSlotX(cpos) + 5, getSlotY(cpos) + 5, 153 + level * 8, 181, 8, 8);
					}
				}
			} else if (world != null) {
				int wx = worldPos.getX();
				int wy = worldPos.getY();
				int wz = worldPos.getZ();
				Block block = world.getBlock(wx, wy, wz);
				IIcon topIcon = null;
				if (!block.isAir(world, wx, wy, wz) && block.getRenderType() != -1) {
					try {
						topIcon = block.getIcon(world, wx, wy, wz, 1);
					} catch (Throwable ignored) {
						topIcon = null;
					}
					if (topIcon == null) {
						try {
							topIcon = block.getIcon(1, world.getBlockMetadata(wx, wy, wz));
						} catch (Throwable ignored) {
							topIcon = null;
						}
					}
				}
				if (topIcon != null) {
					int slotX = getSlotX(cpos);
					int slotY = getSlotY(cpos);
					drawTexturedModalRect(slotX, slotY, 210, 120, 18, 18);
					tex.bindTexture(TextureMap.locationBlocksTexture);
					float uMin = topIcon.getInterpolatedU(3.0D);
					float uMax = topIcon.getInterpolatedU(13.0D);
					float vMin = topIcon.getInterpolatedV(3.0D);
					float vMax = topIcon.getInterpolatedV(13.0D);
					Tessellator tessellator = Tessellator.instance;
					tessellator.startDrawingQuads();
					tessellator.addVertexWithUV(slotX + 3, slotY + 3 + 12, this.zLevel, uMin, vMax);
					tessellator.addVertexWithUV(slotX + 3 + 12, slotY + 3 + 12, this.zLevel, uMax, vMax);
					tessellator.addVertexWithUV(slotX + 3 + 12, slotY + 3, this.zLevel, uMax, vMin);
					tessellator.addVertexWithUV(slotX + 3, slotY + 3, this.zLevel, uMin, vMin);
					tessellator.draw();
					tex.bindTexture(texture);
				} else {
					drawTexturedModalRect(getSlotX(cpos), getSlotY(cpos), 172, 120, 18, 18);
				}
			} else {
				drawTexturedModalRect(getSlotX(cpos), getSlotY(cpos), 172, 120, 18, 18);
			}
		}
		LeafiaGls.popMatrix();

		FluidTank[] tanks = core.getTanks();
		if (tanks.length >= 3) {
			if (tanks[0] != null) {
				tanks[0].renderTank(guiLeft + 5, guiTop + containerOffset + 61 + 52, zLevel, 16, 52);
			}
			if (tanks[1] != null) {
				tanks[1].renderTank(guiLeft + 23, guiTop + containerOffset + 61 + 52, zLevel, 16, 52);
			}
			if (tanks[2] != null) {
				tanks[2].renderTank(guiLeft + 23, guiTop + containerOffset + 32 + 26, zLevel, 16, 26);
			}
		}

		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		tex.bindTexture(texture);
		if (tanks.length > 2 && tanks[2] != null && tanks[2].getFill() > 0) {
			if (core.getWarnTicks() >= 3) {
				drawTexturedModalRect(guiLeft + 18, guiTop + containerOffset, 42, 120, 26, 26);
			}
		}

		if (tanks.length >= 5 && tanks[3] != null && tanks[4] != null && tanks[3].getMaxFill() > 0) {
			int compression = core.getCompression();
			drawTexturedModalRect(guiLeft - 27, guiTop + containerOffset - 9, 69, 120, 38, 127);
			drawTexturedModalRect(guiLeft - 22, guiTop + containerOffset - 4, 14 * compression, 238, 14, 18);
			if (isPointInRegion(-22, containerOffset - 4, 14, 18, mouseX, mouseY)) {
				tip = LeafiaClientUtil.statusDecimals("desc.leafia._repeated.reactors.compression", Math.pow(10.0D, compression), 0);
				compressionHover = true;
			}
			tanks[3].renderTank(guiLeft - 22, guiTop + containerOffset + 25 + 52, zLevel, 16, 52);
			tanks[4].renderTank(guiLeft - 5, guiTop + containerOffset - 3 + 16, zLevel, 10, 16);
		}
		LeafiaGls._pop();
	}
}
