package com.ntmcursed.contents.cannery.cannery;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.ModItems;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.wiaj.JarScene;
import com.hbm.wiaj.JarScript;
import com.hbm.wiaj.WorldInAJar;
import com.hbm.wiaj.actions.ActionCreateActor;
import com.hbm.wiaj.actions.ActionOffsetBy;
import com.hbm.wiaj.actions.ActionRemoveActor;
import com.hbm.wiaj.actions.ActionRotateBy;
import com.hbm.wiaj.actions.ActionSetBlock;
import com.hbm.wiaj.actions.ActionSetTile;
import com.hbm.wiaj.actions.ActionSetZoom;
import com.hbm.wiaj.actions.ActionUpdateActor;
import com.hbm.wiaj.actions.ActionWait;
import com.hbm.wiaj.actors.ActorFancyPanel;
import com.hbm.wiaj.actors.ActorFancyPanel.Orientation;
import com.hbm.wiaj.actors.ActorTileEntity;
import com.hbm.wiaj.actors.ITileActorRenderer;
import com.hbm.wiaj.cannery.CanneryBase;
import com.ntmcursed.contents.cannery.actions.ActionOffsetAndZoom;
import com.ntmcursed.contents.cannery.actors.ActorVisFrame;
import com.ntmcursed.contents.machines.processing.mixingvat.MixingVatRenderNeo;
import com.ntmcursed.contents.network.ff_duct.FFDuctTE;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFHandler;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.init.Wave1DRegistrar;
import com.ntmcursed.init.Wave2PwrCoreRegistrar.PWR;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.llib.math.LeafiaColor;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class CanneryLFTR extends CanneryBase {
	@Override
	public ItemStack getIcon() {
		return new ItemStack(Wave3LftrRegistrar.element);
	}

	@Override
	public String getName() {
		return "cannery.leafia.lftr";
	}

	@Override
	public JarScript createScript() {
		WorldInAJar world = new WorldInAJar(9, 12, 9);
		JarScript script = new JarScript(world);
		int center = 4;
		{
			// INTRODUCTION
			JarScene scene = new JarScene(script);
			scene.add(new ActionSetZoom(1.5, 0));
			for (int x = world.sizeX - 1; x >= 0; x--) {
				for (int z = 0; z < world.sizeZ; z++) {
					scene.add(new ActionSetBlock(x, 0, z, ModBlocks.concrete_smooth));
				}
				scene.add(new ActionWait(2));
			}
			{
				// build example LFTR
				for (int y = 1; y <= 3; y++) {
					scene.add(new ActionSetBlock(center - 1, y, center - 1, ModBlocks.deco_pipe_framed, 0));
					scene.add(new ActionSetBlock(center + 1, y, center - 1, ModBlocks.deco_pipe_framed, 0));
					scene.add(new ActionSetBlock(center - 1, y, center + 1, ModBlocks.deco_pipe_framed, 0));
					scene.add(new ActionSetBlock(center + 1, y, center + 1, ModBlocks.deco_pipe_framed, 0));
				}
				for (int rx = -1; rx <= 1; rx++) {
					for (int rz = -1; rz <= 1; rz++) {
						scene.add(new ActionSetBlock(center + rx, 4, center + rz, ModBlocks.brick_compound));
						scene.add(new ActionSetBlock(center + rx, 8, center + rz, ModBlocks.brick_compound));
					}
				}
				scene.add(new ActionSetBlock(center, 4, center, Wave3LftrRegistrar.plug, 2));
				scene.add(new ActionSetBlock(center, 4, center - 1, Wave1DRegistrar.ff_duct_solid_shielded));
				for (int y = 5; y <= 7; y++) {
					Block hull = (y == 6 ? ModBlocks.brick_concrete : ModBlocks.brick_compound);
					for (int rx = -1; rx <= 1; rx++) {
						scene.add(new ActionSetBlock(center + rx, y, center - 2, hull));
						scene.add(new ActionSetBlock(center + rx, y, center + 2, hull));
					}
					for (int rz = -1; rz <= 1; rz++) {
						scene.add(new ActionSetBlock(center - 2, y, center + rz, hull));
						scene.add(new ActionSetBlock(center + 2, y, center + rz, hull));
					}
					scene.add(new ActionSetBlock(center, y, center, Wave3LftrRegistrar.element));
					scene.add(new ActionSetBlock(center - 1, y, center - 1, Wave3LftrRegistrar.element));
					scene.add(new ActionSetBlock(center + 1, y, center - 1, Wave3LftrRegistrar.element));
					scene.add(new ActionSetBlock(center + 1, y, center + 1, Wave3LftrRegistrar.element));
					scene.add(new ActionSetBlock(center - 1, y, center + 1, Wave3LftrRegistrar.element));
					addArbitrary(scene, center - 1, y, center);
					addArbitrary(scene, center + 1, y, center);
					addArbitrary(scene, center, y, center - 1);
					addArbitrary(scene, center, y, center + 1);
				}
				for (int y = 8; y <= 11; y++) {
					Block block = (y == 8 ? Wave3LftrRegistrar.control : Wave3LftrRegistrar.extension);
					scene.add(new ActionSetBlock(center, y, center, block, 0));
					scene.add(new ActionSetBlock(center - 1, y, center - 1, block, 0));
					scene.add(new ActionSetBlock(center + 1, y, center - 1, block, 0));
					scene.add(new ActionSetBlock(center - 1, y, center + 1, block, 0));
					scene.add(new ActionSetBlock(center + 1, y, center + 1, block, 0));
				}
				for (int y = 1; y <= 3; y++) {
					placePipe(scene, center, y, center);
				}
				scene.add(new ActionSetTile(center, 0, center, generateDuctTE()));
				scene.add(new ActionSetBlock(center, 0, center, Wave1DRegistrar.ff_duct_solid_shielded));
				scene.add(new ActionSetBlock(center, 6, center, Wave3LftrRegistrar.ejector, 3));
			}
			showText(scene, 0, -30, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.0"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));
			showText(scene, 0, -30, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.1"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));
			showText(scene, 0, -30, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.2"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));
			script.addScene(scene);
		}
		{
			// MIXING VAT
			JarScene scene = new JarScene(script);
			for (int y = 11; y >= 0; y--) {
				scene.add(new ActionWait(3));
				for (int x = center - 2; x <= center + 2; x++) {
					for (int z = center - 2; z <= center + 2; z++) {
						removeArbitrary(scene, x, y, z);
						scene.add(new ActionSetTile(x, y, z, null));
						scene.add(new ActionSetBlock(x, y, z, y == 0 ? ModBlocks.concrete_smooth : Blocks.air));
					}
				}
			}
			scene.add(new ActionWait(20));
			scene.add(new ActionOffsetAndZoom(0, 3.5, 0, 0.5, 20));
			scene.add(new ActionWait(2));

			showText(scene, 0, 0, Orientation.CENTER, I18nUtil.resolveKey("cannery.leafia.lftr.3"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(20));
			NBTTagCompound data = new NBTTagCompound();
			data.setDouble("x", center);
			data.setDouble("y", 1);
			data.setDouble("z", center - 1);
			data.setInteger("meta", 12);
			data.setBoolean("spin", false);
			scene.add(new ActionCreateActor(1, new ActorTileEntity(new ActorMixingVat(), data)));

			scene.add(new ActionWait(10));
			showText(scene, 0, -15, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.4"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));

			showText(scene, 40, 9, Orientation.LEFT, new ItemStack(ModItems.nugget_th232, 4), new ItemStack(ModItems.nugget_u235, 2));
			scene.add(new ActionWait(30));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(10));
			scene.add(new ActionUpdateActor(1, "spin", true));
			scene.add(new ActionWait(20 * 3));
			scene.add(new ActionUpdateActor(1, "spin", false));
			scene.add(new ActionWait(20));

			showText(scene, 0, -15, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.5"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(20));
			{
				scene.add(new ActionSetTile(center - 1, 1, center + 1, new FFDummyConnector()));
				placePipe(scene, center - 2, 1, center + 1);
				placePipe(scene, center - 2, 1, center + 2);
				placePipe(scene, center - 2, 1, center + 3);
			}
			scene.add(new ActionWait(10));

			showText(scene, 0, -15, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.6"));
			scene.add(new ActionWait(20 * 7));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(20));
			scene.add(new ActionRemoveActor(1));
			scene.add(new ActionSetTile(center - 1, 1, center + 1, null));
			removePipe(scene, center - 2, 1, center + 1);
			removePipe(scene, center - 2, 1, center + 2);
			removePipe(scene, center - 2, 1, center + 3);

			scene.add(new ActionWait(20));

			scene.add(new ActionOffsetBy(0, -1.5, 0, 20));
			scene.add(new ActionWait(2));
			scene.add(new ActionSetBlock(center, 3, center, Wave3LftrRegistrar.element));

			scene.add(new ActionWait(10));
			for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
				for (int i = 1; i <= 4; i++) {
					BlockPos p = new BlockPos(center, 3, center).offset(face, i);
					if (p.getY() < 1) {
						continue;
					}
					addFlux(scene, script, p.getX(), p.getY(), p.getZ());
				}
			}
			scene.add(new ActionWait(10));

			script.addScene(scene);
		}
		{
			// FLUX
			JarScene scene = new JarScene(script);
			scene.add(new ActionWait(10));
			showText(scene, 0, -15, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.7"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(20));
			for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
				for (int i = 1; i <= 4; i++) {
					BlockPos p = new BlockPos(center, 3, center).offset(face, i);
					if (p.getY() < 1) {
						continue;
					}
					removeFlux(scene, p.getX(), p.getY(), p.getZ());
				}
			}
			scene.add(new ActionWait(20));
			FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(center + 0.5, 3.5, center + 0.5));
			doCornerFlux2D(scene, script, mat, false);
			doCornerFlux2D(scene, script, mat.rotateY(90), false);
			doCornerFlux2D(scene, script, mat.rotateX(90), false);

			scene.add(new ActionWait(10));
			scene.add(new ActionRotateBy(30, 0, 20));
			scene.add(new ActionWait(2));
			showText(scene, 0, -15, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.8"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));
			scene.add(new ActionWait(10));
			scene.add(new ActionRotateBy(-30, 0, 20));

			scene.add(new ActionWait(10));
			doCornerFlux2D(scene, script, mat, true);
			doCornerFlux2D(scene, script, mat.rotateY(90), true);
			doCornerFlux2D(scene, script, mat.rotateX(90), true);
			scene.add(new ActionWait(20));

			script.addScene(scene);
		}
		{
			// MELTDOWN
			JarScene scene = new JarScene(script);

			showText(scene, 0, -15, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.9"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(20));

			script.addScene(scene);
		}
		{
			// CONTROL RODS
			JarScene scene = new JarScene(script);
			scene.add(new ActionSetBlock(center, 3, center - 1, Wave3LftrRegistrar.control, ForgeDirection.SOUTH.ordinal()));
			scene.add(new ActionSetBlock(center, 3, center - 2, Wave3LftrRegistrar.extension, 8));
			scene.add(new ActionWait(20));
			scene.add(new ActionSetBlock(center, 3, center - 1, Blocks.air));
			scene.add(new ActionSetBlock(center, 3, center - 2, Blocks.air));
			scene.add(new ActionSetBlock(center - 1, 3, center, Wave3LftrRegistrar.control, ForgeDirection.EAST.ordinal()));
			scene.add(new ActionSetBlock(center - 2, 3, center, Wave3LftrRegistrar.extension, 4));
			scene.add(new ActionWait(20));
			scene.add(new ActionSetBlock(center - 1, 3, center, Blocks.air));
			scene.add(new ActionSetBlock(center - 2, 3, center, Blocks.air));
			scene.add(new ActionSetBlock(center, 4, center, Wave3LftrRegistrar.control, 0));
			scene.add(new ActionSetBlock(center, 5, center, Wave3LftrRegistrar.extension, 0));
			scene.add(new ActionWait(10));

			showText(scene, 0, -32, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.a"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));
			showText(scene, 0, -32, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.b"));
			scene.add(new ActionWait(20 * 6));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionSetBlock(center, 4, center, Blocks.air));
			scene.add(new ActionSetBlock(center, 5, center, Blocks.air));
			scene.add(new ActionSetBlock(center, 3, center, Blocks.air));
			scene.add(new ActionWait(20));
			scene.add(new ActionOffsetBy(0, 1.5, 0, 20));
			scene.add(new ActionWait(20));

			script.addScene(scene);
		}
		{
			JarScene scene = new JarScene(script);
			scene.add(new ActionSetBlock(center, 1, center, ModBlocks.block_graphite));
			scene.add(new ActionWait(10));

			showText(scene, 0, -5, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.c"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));

			scene.add(new ActionWait(20));
			scene.add(new ActionSetBlock(center, 1, center, Blocks.air));
			scene.add(new ActionWait(20));
			scene.add(new ActionSetBlock(center, 1, center, PWR.reflector));
			scene.add(new ActionWait(10));

			showText(scene, 0, -5, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.d"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));
			scene.add(new ActionSetBlock(center, 1, center, Blocks.air));
			scene.add(new ActionWait(20));

			script.addScene(scene);
		}
		{
			JarScene scene = new JarScene(script);

			scene.add(new ActionSetBlock(center, 1, center, Wave3LftrRegistrar.arbitrary));
			scene.add(new ActionWait(10));

			showText(scene, 0, -5, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.e"));
			scene.add(new ActionWait(20 * 6));
			scene.add(new ActionRemoveActor(0));
			showText(scene, 14, 18, Orientation.LEFT, new ItemStack(ModBlocks.block_graphite));
			scene.add(new ActionWait(15));
			addArbitrary(scene, center, 1, center);
			scene.add(new ActionWait(15));
			scene.add(new ActionRemoveActor(0));
			scene.add(new ActionWait(20));
			removeArbitrary(scene, center, 1, center);
			scene.add(new ActionWait(20));

			script.addScene(scene);
		}
		{
			JarScene scene = new JarScene(script);
			scene.add(new ActionSetBlock(center, 1, center, Wave3LftrRegistrar.plug, 2));
			scene.add(new ActionWait(10));

			showText(scene, 0, -5, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.f"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));
			showText(scene, 0, -5, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.g"));
			scene.add(new ActionWait(20 * 5));
			scene.add(new ActionRemoveActor(0));
			scene.add(new ActionWait(20));
			scene.add(new ActionRotateBy(0, 60, 20));
			scene.add(new ActionWait(2));
			showText(scene, 0, -5, Orientation.BOTTOM, I18nUtil.resolveKey("cannery.leafia.lftr.h"));
			scene.add(new ActionWait(20 * 4));
			scene.add(new ActionRemoveActor(0));
			script.addScene(scene);
		}

		return script;
	}

	public void showText(JarScene scene, int x, int y, Orientation orient, Object... text) {
		scene.add(new ActionCreateActor(0, new ActorFancyPanel(Minecraft.getMinecraft().fontRenderer, x, y, new Object[][]{text}, 200).setColors(colorCopper).setOrientation(orient)));
	}

	public void doCornerFlux2D(JarScene scene, JarScript script, FiaMatrix mat, boolean remove) {
		for (int rx = -1; rx <= 1; rx += 2) {
			for (int ry = -1; ry <= 1; ry += 2) {
				FiaMatrix offset = mat.translate(rx, ry, 0);
				int bx = (int) offset.position.xCoord;
				int by = (int) offset.position.yCoord;
				int bz = (int) offset.position.zCoord;
				if (remove) {
					removeFlux(scene, bx, by, bz);
				} else {
					addFlux(scene, script, bx, by, bz);
				}
			}
		}
	}

	public void addFlux(JarScene scene, JarScript script, int x, int y, int z) {
		scene.add(new ActionCreateActor(getHash(scene, x, y, z), new ActorVisFrame(script, x, y, z, 0xFFFF00, 0.25F)));
	}

	public void removeFlux(JarScene scene, int x, int y, int z) {
		scene.add(new ActionRemoveActor(getHash(scene, x, y, z)));
	}

	public FFDuctTE generateDuctTE() {
		FFDuctTE ductTE = new FFDuctTE();
		ductTE.type = CursedFluids.FLUORIDE;
		return ductTE;
	}

	public void placePipe(JarScene scene, int x, int y, int z) {
		scene.add(new ActionSetTile(x, y, z, generateDuctTE()));
		scene.add(new ActionSetBlock(x, y, z, Wave1DRegistrar.ff_duct, 2));
	}

	public void removePipe(JarScene scene, int x, int y, int z) {
		scene.add(new ActionSetTile(x, y, z, null));
		scene.add(new ActionSetBlock(x, y, z, Blocks.air));
	}

	public int getHash(JarScene scene, int x, int y, int z) {
		int sizeX = scene.script.world.sizeX;
		int sizeY = scene.script.world.sizeY;
		return x + y * sizeX + z * sizeX * sizeY + 300;
	}

	public void addArbitrary(JarScene scene, int x, int y, int z) {
		int hash = getHash(scene, x, y, z);
		NBTTagCompound data = new NBTTagCompound();
		data.setDouble("x", x);
		data.setDouble("y", y);
		data.setDouble("z", z);
		scene.add(new ActionSetBlock(x, y, z, Wave3LftrRegistrar.arbitrary));
		scene.add(new ActionCreateActor(hash, new ActorTileEntity(new ActorArbitrary(), data)));
	}

	public void removeArbitrary(JarScene scene, int x, int y, int z) {
		int hash = getHash(scene, x, y, z);
		scene.add(new ActionSetBlock(x, y, z, Blocks.air));
		scene.add(new ActionRemoveActor(hash));
	}

	public static class FFDummyConnector extends TileEntity implements IFFHandler {
		@Override
		public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
			return 0;
		}

		@Override
		public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
			return null;
		}

		@Override
		public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
			return null;
		}

		@Override
		public boolean canFill(ForgeDirection from, Fluid fluid) {
			return true;
		}

		@Override
		public boolean canDrain(ForgeDirection from, Fluid fluid) {
			return true;
		}

		@Override
		public FluidTankInfo[] getTankInfo(ForgeDirection from) {
			return new FluidTankInfo[0];
		}
	}

	@SideOnly(Side.CLIENT)
	public static class ActorMixingVat implements ITileActorRenderer {
		float mixerRot = 115.0F;
		float prevRot = mixerRot;

		@Override
		public void renderActor(WorldInAJar world, int ticks, float interp, NBTTagCompound data) {
			double x = data.getDouble("x");
			double y = data.getDouble("y");
			double z = data.getDouble("z");
			int metadata = data.getInteger("meta");
			HFRWavefrontObject mdl = MixingVatRenderNeo.getModel();
			ResourceLocation tex = MixingVatRenderNeo.tex;
			ResourceLocation blade = MixingVatRenderNeo.blade;
			ResourceLocation rsc = MixingVatRenderNeo.rsc;

			LeafiaGls.pushMatrix();
			LeafiaGls.enableLighting();
			LeafiaGls.enableCull();
			LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
			switch (metadata - BlockDummyable.offset) {
				case 2:
					LeafiaGls.rotate(180.0F, 0.0F, 1.0F, 0.0F);
					break;
				case 4:
					LeafiaGls.rotate(270.0F, 0.0F, 1.0F, 0.0F);
					break;
				case 3:
					LeafiaGls.rotate(0.0F, 0.0F, 1.0F, 0.0F);
					break;
				case 5:
					LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F);
					break;
				default:
					break;
			}
			LeafiaGls.translate(0.5D, 0.0D, -1.0D);

			ITileActorRenderer.bindTexture(tex);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			mdl.renderPart("Body");
			GL11.glShadeModel(GL11.GL_FLAT);

			ITileActorRenderer.bindTexture(blade);
			LeafiaGls.pushMatrix();
			float rot = prevRot + (mixerRot - prevRot) * interp;
			LeafiaGls.translate(0.0D, 0.0D, -0.5D);
			LeafiaGls.rotate(-rot, 0.0F, 1.0F, 0.0F);
			LeafiaGls.translate(0.0D, 0.0D, 0.5D);
			mdl.renderPart("Spinner");
			LeafiaGls.popMatrix();

			LeafiaGls._push();
			LeafiaGls.pushMatrix();
			GL11.glAlphaFunc(GL11.GL_ALWAYS, 0.0F);
			LeafiaGls.enableBlend();
			LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
			ITileActorRenderer.bindTexture(rsc);
			float level = 1.0F;
			FluidType ntmf = CursedFluids.FLUORIDE;
			LeafiaColor color = new LeafiaColor(ntmf.getColor());
			LeafiaGls.color(color.getRed(), color.getGreen(), color.getBlue());
			LeafiaGls.translate(0.0D, 1.12171D * (1.0D - level), 0.0D);
			LeafiaGls.scale(1.0F, level, 1.0F);
			mdl.renderPart("Fluid");
			LeafiaGls.popMatrix();
			LeafiaGls._pop();

			LeafiaGls.color(1.0F, 1.0F, 1.0F);
			LeafiaGls.popMatrix();
		}

		@Override
		public void updateActor(int ticks, NBTTagCompound data) {
			prevRot = mixerRot;
			if (data.getBoolean("spin")) {
				this.mixerRot += 9.0F;
				if (this.mixerRot >= 360.0F) {
					this.mixerRot -= 360.0F;
					this.prevRot -= 360.0F;
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static class ActorArbitrary implements ITileActorRenderer {
		@Override
		public void renderActor(WorldInAJar world, int ticks, float interp, NBTTagCompound data) {
			double x = data.getDouble("x");
			double y = data.getDouble("y");
			double z = data.getDouble("z");
			int bx = (int) (x + 0.5D);
			int by = (int) (y + 0.5D);
			int bz = (int) (z + 0.5D);

			GL11.glPushMatrix();
			GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			ITileActorRenderer.bindTexture(TextureMap.locationBlocksTexture);

			Block display = ModBlocks.block_graphite;
			Tessellator tess = Tessellator.instance;
			double s = 6.0D / 16.0D;
			double d = 0.502D;

			for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
				IIcon icon = display.getIcon(facing.ordinal(), 0);
				if (icon == null) {
					icon = display.getBlockTextureFromSide(facing.ordinal());
				}
				if (icon == null) {
					continue;
				}
				int light = world.getLightBrightnessForSkyBlocks(bx + facing.offsetX, by + facing.offsetY, bz + facing.offsetZ, 0);
				int lx = light & 0xFFFF;
				int ly = light >> 16;
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) lx, (float) ly);

				double u0 = icon.getMinU();
				double u1 = icon.getMaxU();
				double v0 = icon.getMinV();
				double v1 = icon.getMaxV();

				tess.startDrawingQuads();
				tess.setNormal(facing.offsetX, facing.offsetY, facing.offsetZ);
				switch (facing) {
					case DOWN:
						tess.addVertexWithUV(-s, -d, -s, u0, v0);
						tess.addVertexWithUV( s, -d, -s, u1, v0);
						tess.addVertexWithUV( s, -d,  s, u1, v1);
						tess.addVertexWithUV(-s, -d,  s, u0, v1);
						break;
					case UP:
						tess.addVertexWithUV(-s,  d,  s, u0, v1);
						tess.addVertexWithUV( s,  d,  s, u1, v1);
						tess.addVertexWithUV( s,  d, -s, u1, v0);
						tess.addVertexWithUV(-s,  d, -s, u0, v0);
						break;
					case NORTH:
						tess.addVertexWithUV( s, -s, -d, u0, v1);
						tess.addVertexWithUV(-s, -s, -d, u1, v1);
						tess.addVertexWithUV(-s,  s, -d, u1, v0);
						tess.addVertexWithUV( s,  s, -d, u0, v0);
						break;
					case SOUTH:
						tess.addVertexWithUV(-s, -s,  d, u0, v1);
						tess.addVertexWithUV( s, -s,  d, u1, v1);
						tess.addVertexWithUV( s,  s,  d, u1, v0);
						tess.addVertexWithUV(-s,  s,  d, u0, v0);
						break;
					case WEST:
						tess.addVertexWithUV(-d, -s, -s, u0, v1);
						tess.addVertexWithUV(-d, -s,  s, u1, v1);
						tess.addVertexWithUV(-d,  s,  s, u1, v0);
						tess.addVertexWithUV(-d,  s, -s, u0, v0);
						break;
					case EAST:
						tess.addVertexWithUV( d, -s,  s, u0, v1);
						tess.addVertexWithUV( d, -s, -s, u1, v1);
						tess.addVertexWithUV( d,  s, -s, u1, v0);
						tess.addVertexWithUV( d,  s,  s, u0, v0);
						break;
					default:
						break;
				}
				tess.draw();
			}

			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			GL11.glPopMatrix();
		}

		@Override
		public void updateActor(int ticks, NBTTagCompound data) {
		}
	}
}
