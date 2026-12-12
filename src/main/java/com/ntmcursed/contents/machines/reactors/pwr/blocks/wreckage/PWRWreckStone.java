package com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.init.Wave2PwrUiRegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class PWRWreckStone extends PWRMeshedWreck {

	public static final VariationGroup variations = new VariationGroupConstructor()
			.setErosion(Erosion.NONE)
			.addVariation("intact", (WreckBound[]) null)
			.setErosion(Erosion.SLIGHT)
			.addVariation("stone_slight_0", new WreckBound(0, 0, 2, 2, 0, 1.9))
			.addVariation("stone_slight_1", new WreckBound(0, 0, 2, 2, 0, 1.9))
			.addVariation("stone_slight_2", new WreckBound(0, 0, 2, 2, 0, 1.9))
			.setErosion(Erosion.NORMAL)
			.addVariation("wreck_stone", new WreckBound(0, 0, 2, 2, 0, 1.75))
			.addVariation("wreck_stone_3", new WreckBound(0, 0, 2, 2, 0, 1.6))
			.setErosion(Erosion.RUBBLE)
			.addVariation("stone_rubble_0_flip",
					WreckBound.blend(-5, -5, -1, -1, 0, 0.75),
					WreckBound.blend(-5, -1, -1, 3, 0, 0.5),
					WreckBound.blend(-1, -5, 3, -3, 0, 0.5),
					WreckBound.blend(2, -3, 5, 1, 0, 0.75),
					WreckBound.blend(-2, 0, 2, 3, 0, 0.75),
					WreckBound.blend(1, 3, 5, 5, 0, 0.5)
			)
			.addVariation("stone_rubble_1",
					WreckBound.blend(-5, -4, 5, 5, 0, 0.5)
			)
			.addVariation("stone_rubble_2",
					WreckBound.blend(-5, 1, 4, 5, 0, 0.75),
					WreckBound.blend(-5, -5, 5, 1, 0, 0.5),
					WreckBound.blend(-2, -4, 4, 1, 0, 2)
			)
			.addVariation("stone_rubble_3",
					new WreckBound(0.7, 0.41, 0.6, 0.8, 0, 0.15),
					WreckBound.blend(0, -1, 4, 3.5, 0, 0.75),
					WreckBound.blend(-3, 1, 4, 3.5, 0, 0.75)
			)
			.compile();

	public PWRWreckStone() {
		super(Material.iron, Block.soundTypeStone, "lwrwreck_stone");
		setBlockTextureName("hbm:brick_concrete");
		setCreativeTab(null);
	}

	@Override
	public Item getDebrisItem() {
		return Wave2PwrUiRegistrar.pwr_piece;
	}

	@Override
	public VariationGroup getVariations() {
		return variations;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, x, y, z, placer, stack);
		TileEntity entity = world.getTileEntity(x, y, z);
		if (entity instanceof PWRMeshedWreckEntity) {
			PWRMeshedWreckEntity wreck = (PWRMeshedWreckEntity) entity;
			wreck.wreckType = this;
			String concreteName = getBlockRegistryName(ModBlocks.brick_concrete);
			wreck.resourceLocation = concreteName != null ? concreteName : "hbm:tile.brick_concrete";
			wreck.variation = variations.NORMAL.length > 0 ? world.rand.nextInt(variations.NORMAL.length) : 0;
			wreck.scorch = world.rand.nextInt(8);
			entity.markDirty();
		}
	}
}
