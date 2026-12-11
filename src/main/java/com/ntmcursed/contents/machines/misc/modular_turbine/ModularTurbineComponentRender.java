package com.ntmcursed.contents.machines.misc.modular_turbine;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase.TurbineComponentType;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class ModularTurbineComponentRender extends TileEntitySpecialRenderer {
	private static final String BASE_PATH = "textures/_integrated/machines/modular_turbines/";

	private static HFRWavefrontObject mdl;
	private static HFRWavefrontObject genMdl;
	private static HFRWavefrontObject fwMdl;

	public static final ResourceLocation tex0 = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "texture0.png");
	public static final ResourceLocation tex0g = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "texture0_glass.png");
	public static final ResourceLocation tex0s = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "texture0_smooth.png");
	public static final ResourceLocation tex0gs = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "texture0_glass_smooth.png");
	public static final ResourceLocation tex1 = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "texture1.png");
	public static final ResourceLocation gen3x3tetx = new ResourceLocation(CursedAddon.MODID, BASE_PATH + "generator3x3.png");
	public static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");

	public static HFRWavefrontObject getMdl() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, BASE_PATH + "export.obj"));
		}
		return mdl;
	}

	public static HFRWavefrontObject getGenMdl() {
		if (genMdl == null) {
			genMdl = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, BASE_PATH + "gen3x3.obj"));
		}
		return genMdl;
	}

	public static HFRWavefrontObject getFwMdl() {
		if (fwMdl == null) {
			fwMdl = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, BASE_PATH + "flywheel.obj"));
		}
		return fwMdl;
	}

	private void safeBindTexture(ResourceLocation loc) {
		if (this.field_147501_a != null && this.field_147501_a.field_147553_e != null) {
			this.bindTexture(loc);
		} else {
			Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
		}
	}

	@SideOnly(Side.CLIENT)
	public static class ModularTurbineComponentItemRender extends ItemRenderBase {
		private final ModularTurbineComponentRender cloneRenderer = new ModularTurbineComponentRender();
		private final Map<Block, ModularTurbineComponentTE> dummyTEMap = new HashMap<Block, ModularTurbineComponentTE>();

		public ModularTurbineComponentItemRender() {
			if (TileEntityRendererDispatcher.instance != null) {
				cloneRenderer.func_147497_a(TileEntityRendererDispatcher.instance);
			}
		}

		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, 2.0D, 0.0D);
			GL11.glScaled(18.0D, 18.0D, 18.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(4.0D, 4.0D, 4.0D);
		}

		@Override
		public void renderCommonWithStack(ItemStack stack) {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			if (stack != null && stack.getItem() instanceof ItemBlock) {
				Block block = ((ItemBlock) stack.getItem()).field_150939_a;
				if (block instanceof ModularTurbineBlockBase) {
					ModularTurbineBlockBase turbine = (ModularTurbineBlockBase) block;
					int shaft = turbine.shaftHeight();
					int size = shaft * 2 + 1;
					LeafiaGls.scale(1.0D / size);
					LeafiaGls.translate(0.0D, -size / 2.0D, 0.0D);
					ModularTurbineComponentTE dummyTE = dummyTEMap.get(block);
					if (dummyTE == null) {
						dummyTE = new ModularTurbineComponentTE();
						dummyTEMap.put(block, dummyTE);
						dummyTE.setBlockType(block);
						dummyTE.blockMetadata = ForgeDirection.NORTH.ordinal() + 10;
					}
					if (TileEntityRendererDispatcher.instance != null) {
						cloneRenderer.func_147497_a(TileEntityRendererDispatcher.instance);
					}
					cloneRenderer.renderTileEntityAt(dummyTE, -0.5D, 0.0D, -0.5D, 0.0F);
				}
			}
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof ModularTurbineComponentTE)) {
			return;
		}
		ModularTurbineComponentTE te = (ModularTurbineComponentTE) tile;
		// CAUTION: WHEN USING te.getWorldObj(), DON'T FORGET NULL POINTER CHECK
		// BECAUSE THIS METHOD IS ALSO USED FOR ITEM RENDERING!
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - 10) {
			case 2: LeafiaGls.rotate(180.0F, 0.0F, 1.0F, 0.0F); break;
			case 3: LeafiaGls.rotate(0.0F, 0.0F, 1.0F, 0.0F); break;
			case 4: LeafiaGls.rotate(270.0F, 0.0F, 1.0F, 0.0F); break;
			case 5: LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F); break;
			default: break;
		}
		LeafiaGls.shadeModel(GL11.GL_SMOOTH);
		Block blockType = te.getBlockType();
		if (blockType instanceof ModularTurbineBlockBase) {
			ModularTurbineBlockBase block = (ModularTurbineBlockBase) blockType;
			int[] dimensions = block.getDimensions();
			int forwardSize = dimensions[2];
			int backwardSize = dimensions[3];
			int totalSize = 1 + forwardSize + backwardSize;
			double totalSizeHalf = 1 + forwardSize / 2.0D + backwardSize / 2.0D;
			ForgeDirection face = ModularTurbineBlockBase.getAssemblyFacingFromMeta(te.getBlockMetadata());
			boolean renderShaft = block.componentType() != null;
			boolean reverseShaft = face == ForgeDirection.SOUTH || face == ForgeDirection.WEST;
			HFRWavefrontObject obj = getMdl();

			if (renderShaft) {
				LeafiaGls.pushMatrix();
				LeafiaGls.translate(0.0D, block.shaftHeight() + 0.5D, 0.0D);
				if (te.core != null) {
					double spin = te.core.local$shaftAnglePrev + (te.core.local$shaftAngle - te.core.local$shaftAnglePrev) * partialTicks;
					if (!reverseShaft) {
						spin *= -1.0D;
					}
					LeafiaGls.rotate((float) spin, 0.0F, 0.0F, 1.0F);
				}
				safeBindTexture(tex1);
				LeafiaGls.pushMatrix();
				LeafiaGls.translate(0.0D, 0.0D, -(forwardSize - backwardSize) / 2.0D);
				LeafiaGls.scale(1.0D, 1.0D, totalSize + 0.01D / totalSizeHalf);
				obj.renderPart("Shaft");
				LeafiaGls.popMatrix();

				if (block.componentType() == TurbineComponentType.FLYWHEEL) {
					float light = 0.539F;
					float dark = 0.195F;
					safeBindTexture(SOLID);
					HFRWavefrontObject fw = getFwMdl();
					String part = "Flywheel" + block.size() + "x" + block.size();
					switch (block.size()) {
						case 2:
						case 3:
							LeafiaGls.pushMatrix();
							LeafiaGls.translate(0.0D, 0.0D, -0.25D);
							LeafiaGls.color(light, light, light);
							fw.renderPart(part);
							LeafiaGls.color(dark, dark, dark);
							fw.renderPart(part + ".001");
							LeafiaGls.popMatrix();
							LeafiaGls.pushMatrix();
							LeafiaGls.translate(0.0D, 0.0D, 0.25D);
							LeafiaGls.color(light, light, light);
							fw.renderPart(part);
							LeafiaGls.color(dark, dark, dark);
							fw.renderPart(part + ".001");
							LeafiaGls.popMatrix();
							break;
						case 5:
						case 7:
						case 9:
							LeafiaGls.color(light, light, light);
							fw.renderPart(part);
							LeafiaGls.color(dark, dark, dark);
							fw.renderPart(part + ".001");
							break;
						default:
							break;
					}
					LeafiaGls.color(1.0F, 1.0F, 1.0F);
				} else if (block.componentType() == TurbineComponentType.BLADES) {
					if (te.hasWorldObj()) {
						te.local$checkForBlades(te.local$firstRender);
					}
					te.local$firstRender = false;
					double diameter = block.size();
					ModularTurbineComponentTE curBlade = te;
					while (curBlade.local$nextBlade != null) {
						curBlade = curBlade.local$nextBlade;
						diameter *= 0.9D;
					}
					LeafiaGls.scale(diameter / 3.0D, diameter / 3.0D, 2.0D);
					LeafiaGls.disableCull();
					if (reverseShaft) {
						LeafiaGls.scale(-1.0D, 1.0D, 1.0D);
					}
					LeafiaGls.pushMatrix();
					LeafiaGls.translate(0.0D, 0.0D, -0.125D);
					obj.renderPart("Blades");
					LeafiaGls.popMatrix();
					LeafiaGls.pushMatrix();
					LeafiaGls.scale(Math.pow(0.9D, 0.5D), Math.pow(0.9D, 0.5D), 1.0D);
					LeafiaGls.rotate(7.5F, 0.0F, 0.0F, 1.0F);
					LeafiaGls.translate(0.0D, 0.0D, 0.125D);
					obj.renderPart("Blades");
					LeafiaGls.popMatrix();
					LeafiaGls.enableCull();
				}
				LeafiaGls.popMatrix();
			}

			if (block.componentType() == TurbineComponentType.BLADES) {
				String name = "Tube" + block.size();
				String variant = block.variant();
				if ("glass".equals(variant)) {
					safeBindTexture(tex0g);
				} else if ("smooth".equals(variant)) {
					safeBindTexture(tex0s);
				} else if ("glass_smooth".equals(variant)) {
					safeBindTexture(tex0gs);
				} else {
					safeBindTexture(tex0);
				}
				LeafiaGls.disableCull();
				obj.renderPart(name + ".001");
				LeafiaGls.enableCull();
				safeBindTexture(tex1);
				obj.renderPart(name);
			} else if (block.componentType() == TurbineComponentType.FLYWHEEL) {
				// Flywheel body is rendered on the shaft above.
			} else if (block.componentType() == TurbineComponentType.GENERATOR) {
				if (block.size() == 3) {
					safeBindTexture(gen3x3tetx);
					getGenMdl().renderAll();
				}
			} else {
				safeBindTexture(tex1);
				switch (block.size()) {
					case 2:
					case 3:
						obj.renderPart("Block2_3");
						break;
					case 5:
						obj.renderPart("Block5");
						break;
					case 7:
						obj.renderPart("Block7");
						break;
					case 9:
						obj.renderPart("Block9");
						break;
					default:
						break;
				}
			}
		}
		LeafiaGls.shadeModel(GL11.GL_FLAT);
		LeafiaGls.popMatrix();
	}
}
