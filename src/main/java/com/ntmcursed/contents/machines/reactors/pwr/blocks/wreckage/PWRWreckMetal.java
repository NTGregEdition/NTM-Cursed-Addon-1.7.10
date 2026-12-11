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

public class PWRWreckMetal extends PWRMeshedWreck {

	public static final VariationGroup variations = new VariationGroupConstructor()
			.setErosion(Erosion.NONE)
			.addVariation("intact", (WreckBound[]) null)
			.setErosion(Erosion.SLIGHT)
			.addVariation("metal_slight_0", new WreckBound(0, 0, 2, 2, 0, 1.9))
			.addVariation("metal_slight_1", WreckBound.blend(-5, -5, 5, 5, 0, 9.5))
			.setErosion(Erosion.NORMAL)
			.addVariation("metal_wreck_0", WreckBound.blend(-5, -5, 5, 5, 0, 8))
			.setErosion(Erosion.RUBBLE)
			.addVariation("metal_rubble_0",
					WreckBound.blend(-5, 1, 4, 5, 0, 0.75),
					WreckBound.blend(-5, -5, 5, 1, 0, 0.5),
					WreckBound.blend(-2, -4, 4, 1, 0, 2)
			)
			.compile();

	public PWRWreckMetal() {
		super(Material.iron, Block.soundTypeMetal, "lwrwreck_metal");
		setBlockTextureName("hbm:block_steel");
		setCreativeTab(null);
	}

	@Override
	public Item getDebrisItem() {
		return Wave2PwrUiRegistrar.pwr_shrapnel;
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
			String thoriumName = getBlockRegistryName(ModBlocks.block_thorium);
			wreck.resourceLocation = thoriumName != null ? thoriumName : "hbm:tile.block_thorium";
			wreck.variation = variations.NORMAL.length > 0 ? world.rand.nextInt(variations.NORMAL.length) : 0;
			wreck.scorch = world.rand.nextInt(8);
			entity.markDirty();
		}
	}
}
