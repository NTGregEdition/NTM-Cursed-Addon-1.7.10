package com.ntmcursed.contents.network.fluid;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.network.fluid.gauges.FluidDuctGaugeTE;
import com.ntmcursed.contents.network.fluid.valves.FluidDuctValveTE;
import com.ntmcursed.init.Wave1DRegistrar;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class FluidDuctEquipmentRender extends TileEntitySpecialRenderer {

	public static final ResourceLocation NTMF = new ResourceLocation("hbm", "textures/blocks/pipe_silver.png");
	public static final HFRWavefrontObject MDL_GAUGE = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/pipes/gauge.obj"));
	public static final HFRWavefrontObject MDL_VALVE = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/pipes/valve.obj"));
	public static final HFRWavefrontObject MDL_VALVE_RS = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/pipes/valve_rs.obj"));
	public static final ResourceLocation TEX_GAUGE = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/pipes/gauge.png");
	public static final ResourceLocation TEX_VALVE = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/pipes/valve.png");

	public static class FluidDuctEquipmentItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -2.0D, 0.0D);
			GL11.glScaled(20.0D, 20.0D, 20.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(4.0D, 4.0D, 4.0D);
		}

		@Override
		public void renderCommonWithStack(ItemStack stack) {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			if (stack != null && stack.getItem() instanceof ItemBlock) {
				Block block = ((ItemBlock) stack.getItem()).field_150939_a;
				HFRWavefrontObject mdl = MDL_GAUGE;
				ResourceLocation tex = TEX_GAUGE;
				if (block == Wave1DRegistrar.fluid_duct_valve_mdl) {
					mdl = MDL_VALVE;
					tex = TEX_VALVE;
				} else if (block == Wave1DRegistrar.fluid_duct_valve_mdl_rs) {
					mdl = MDL_VALVE_RS;
					tex = TEX_VALVE;
				}
				Minecraft.getMinecraft().getTextureManager().bindTexture(NTMF);
				mdl.renderPart("pipe");
				LeafiaGls.color(1.0F, 1.0F, 1.0F);
				Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
				mdl.renderPart("body");
				if (block == Wave1DRegistrar.fluid_duct_gauge_mdl) {
					mdl.renderPart("needle");
				}
				if (block == Wave1DRegistrar.fluid_duct_valve_mdl) {
					mdl.renderPart("valve");
				}
			}
		}
	}

	private void setColorFromFluid(FluidType fluid) {
		int code = fluid.getColor();
		float max = 240.0F / 255.0F;
		float red = ((code >>> 16) & 0xFF) / 255.0F;
		float green = ((code >>> 8) & 0xFF) / 255.0F;
		float blue = (code & 0xFF) / 255.0F;
		LeafiaGls.color(red * max, green * max, blue * max);
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof FluidDuctEquipmentTE)) {
			return;
		}
		FluidDuctEquipmentTE te = (FluidDuctEquipmentTE) tile;
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x + 0.5D, y + 0.5D, z + 0.5D);
		Block block = te.getBlockType();
		if (block instanceof FluidDuctEquipmentBase) {
			HFRWavefrontObject mdl = MDL_GAUGE;
			ResourceLocation tex = TEX_GAUGE;
			if (block == Wave1DRegistrar.fluid_duct_valve_mdl) {
				mdl = MDL_VALVE;
				tex = TEX_VALVE;
			} else if (block == Wave1DRegistrar.fluid_duct_valve_mdl_rs) {
				mdl = MDL_VALVE_RS;
				tex = TEX_VALVE;
			}
			LeafiaGls.rotate(180.0F - FluidDuctEquipmentTE.horizontalIndex(te.direction) * 90.0F, 0.0F, 1.0F, 0.0F);
			LeafiaGls.rotate(-90.0F * te.face, 1.0F, 0.0F, 0.0F);
			if (te.vertical) {
				LeafiaGls.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
			}
			bindTexture(NTMF);
			if (te.getType() != null) {
				setColorFromFluid(te.getType());
			}
			mdl.renderPart("pipe");
			LeafiaGls.color(1.0F, 1.0F, 1.0F);
			bindTexture(tex);
			mdl.renderPart("body");
			if (te instanceof FluidDuctGaugeTE) {
				FluidDuctGaugeTE gauge = (FluidDuctGaugeTE) te;
				float ratio = gauge.maximum > 0 ? gauge.fillPerSec / (float) gauge.maximum : 0.0F;
				LeafiaGls.rotate(-Math.min(ratio * 360.0F, 350.0F + gauge.local_dialRand), 0.0F, 0.0F, 1.0F);
				mdl.renderPart("needle");
			}
			if (te instanceof FluidDuctValveTE && mdl != MDL_VALVE_RS) {
				FluidDuctValveTE valve = (FluidDuctValveTE) te;
				float addition = (valve.local_angle - valve.local_angle_last) * partialTicks;
				float finalval = valve.local_angle_last + addition;
				LeafiaGls.rotate((10.0F - finalval) * 9.0F, 0.0F, 0.0F, 1.0F);
				mdl.renderPart("valve");
			}
		}
		LeafiaGls.popMatrix();
	}
}
