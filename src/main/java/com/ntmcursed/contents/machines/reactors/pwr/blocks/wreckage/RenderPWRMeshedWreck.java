package com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage;

import com.hbm.blocks.ModBlocks;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.S_GroupObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck.RuntimeRenderType;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck.Variation;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class RenderPWRMeshedWreck extends TileEntitySpecialRenderer {

	private static final ResourceLocation FALLBACK_TEXTURE = new ResourceLocation("hbm", "textures/blocks/brick_concrete.png");
	private static final Map<String, HFRWavefrontObject> MESH_CACHE = new HashMap<String, HFRWavefrontObject>();
	private static final Map<String, ResourceLocation> TEX_CACHE = new HashMap<String, ResourceLocation>();

	private static HFRWavefrontObject getMesh(String meshName) {
		if (meshName == null) {
			return null;
		}
		HFRWavefrontObject mesh = MESH_CACHE.get(meshName);
		if (mesh == null) {
			mesh = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/pwrwreck/" + meshName + ".obj"));
			MESH_CACHE.put(meshName, mesh);
		}
		return mesh;
	}

	public static ResourceLocation resolveIconTexture(IIcon icon) {
		if (icon == null) {
			return FALLBACK_TEXTURE;
		}
		return resolveIconName(icon.getIconName());
	}

	public static ResourceLocation resolveIconName(String iconName) {
		if (iconName == null || iconName.isEmpty()) {
			return FALLBACK_TEXTURE;
		}
		ResourceLocation cached = TEX_CACHE.get(iconName);
		if (cached != null) {
			return cached;
		}
		int colon = iconName.indexOf(':');
		String domain = colon >= 0 ? iconName.substring(0, colon) : "minecraft";
		String path = colon >= 0 ? iconName.substring(colon + 1) : iconName;
		if (path.startsWith("textures/blocks/")) {
			path = path.substring("textures/blocks/".length());
		} else if (path.startsWith("blocks/")) {
			path = path.substring("blocks/".length());
		}
		ResourceLocation candidate = new ResourceLocation(domain, "textures/blocks/" + path + ".png");
		try {
			Minecraft.getMinecraft().getResourceManager().getResource(candidate);
			TEX_CACHE.put(iconName, candidate);
			return candidate;
		} catch (Throwable ignored) {
			TEX_CACHE.put(iconName, FALLBACK_TEXTURE);
			return FALLBACK_TEXTURE;
		}
	}

	public static ResourceLocation getBlockSideTexture(Block block, int meta, int side) {
		if (block == null) {
			return FALLBACK_TEXTURE;
		}
		try {
			IIcon icon = block.getIcon(side, meta);
			if (icon == null && side != 2) {
				icon = block.getIcon(2, meta);
			}
			if (icon == null && side != 1) {
				icon = block.getIcon(1, meta);
			}
			return resolveIconTexture(icon);
		} catch (Throwable ignored) {
			return FALLBACK_TEXTURE;
		}
	}

	private void bindBlockSide(Block block, int meta, int side) {
		bindTexture(getBlockSideTexture(block, meta, side));
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (!(te instanceof PWRMeshedWreckEntity)) {
			return;
		}
		PWRMeshedWreckEntity entity = (PWRMeshedWreckEntity) te;
		World world = entity.getWorldObj();
		if (world == null || entity.resourceLocation == null) {
			return;
		}
		Variation var = entity.getVariation();
		if (var == null) {
			return;
		}
		HFRWavefrontObject mesh = getMesh(var.meshName);
		if (mesh == null) {
			return;
		}

		LeafiaGls._push();
		LeafiaGls.pushMatrix();
		try {
			LeafiaGls.translate(x + 0.5D, y + 0.5D, z + 0.5D);
			LeafiaGls.enableLighting();
			LeafiaGls.disableCull();

			Block selfBlock = world.getBlock(entity.xCoord, entity.yCoord, entity.zCoord);
			if (selfBlock instanceof PWRMeshedWreck) {
				int faceMeta = world.getBlockMetadata(entity.xCoord, entity.yCoord, entity.zCoord);
				if (faceMeta == 0) { // DOWN
					LeafiaGls.rotate(-180.0F, 1.0F, 0.0F, 0.0F);
				} else if (faceMeta != 1) { // Horizontal faces (NORTH=2, SOUTH=3, WEST=4, EAST=5)
					float angle = PWRMeshedWreck.getHorizontalAngleForMeta(faceMeta);
					LeafiaGls.rotate(180.0F - angle, 0.0F, 1.0F, 0.0F);
					LeafiaGls.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
				}
			}

			if (var.renderType == null) {
				int mode = 0;
				for (S_GroupObject group : mesh.groupObjects) {
					if ("FRONT".equals(group.name)) {
						mode = 0b100;
					} else if ("TOP".equals(group.name)) {
						mode |= 0b010;
					} else if ("BOTTOM".equals(group.name)) {
						mode |= 0b001;
					}
				}
				if ((mode & 0b100) > 0) {
					var.renderType = RuntimeRenderType.ALL_SIX;
				} else if ((mode & 0b001) > 0) {
					var.renderType = RuntimeRenderType.SIDE_TOP_BOTTOM;
				} else if ((mode & 0b010) > 0) {
					var.renderType = RuntimeRenderType.SIDE_TOP;
				} else {
					var.renderType = RuntimeRenderType.PARTICLE;
				}
			}

			double scorch = Math.pow(entity.scorch / 7.0D, 0.8D) * 0.9D;
			double scorch2 = Math.pow(entity.scorch / 7.0D, 4.0D);
			LeafiaGls.color(
					(float) (1.0D - scorch),
					(float) (1.0D - scorch - scorch2 * 0.05D),
					(float) (1.0D - scorch - scorch2 * 0.06D)
			);

			Block displayBlock = PWRMeshedWreck.resolveBlock(entity.resourceLocation);
			if (displayBlock == null) {
				displayBlock = ModBlocks.brick_concrete;
			}
			int meta = entity.meta;

			switch (var.renderType) {
				case PARTICLE:
					bindBlockSide(displayBlock, meta, 2);
					mesh.renderAll();
					break;
				case ALL_SIX:
					bindBlockSide(displayBlock, meta, 2); // NORTH -> FRONT
					mesh.renderPart("FRONT");
					bindBlockSide(displayBlock, meta, 5); // EAST -> RIGHT
					mesh.renderPart("RIGHT");
					bindBlockSide(displayBlock, meta, 3); // SOUTH -> BACK
					mesh.renderPart("BACK");
					bindBlockSide(displayBlock, meta, 4); // WEST -> LEFT
					mesh.renderPart("LEFT");
					// fall-through intentionally matches LCA
				case SIDE_TOP_BOTTOM:
					bindBlockSide(displayBlock, meta, 0); // DOWN -> BOTTOM
					mesh.renderPart("BOTTOM");
					// fall-through intentionally matches LCA
				case SIDE_TOP:
					bindBlockSide(displayBlock, meta, 1); // UP -> TOP
					mesh.renderPart("TOP");
					if (var.renderType != RuntimeRenderType.ALL_SIX) {
						bindBlockSide(displayBlock, meta, 2); // SIDE
						mesh.renderPart("SIDE");
					}
					break;
			}
		} finally {
			LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
			LeafiaGls.popMatrix();
			LeafiaGls._pop();
		}
	}
}
