package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.bomb.Landmine;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.bomb.TileEntityLandmine;
import com.ntmcursed.interfaces.bombs.IMixinTileEntityLandmine;
import com.ntmcursed.unsorted.explosion_vnt.EntityProcessorLandmine;
import com.ntmcursed.unsorted.explosion_vnt.EntityProcessorPlayerLandmine;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Landmine.class, remap = false)
public abstract class MixinLandmine extends BlockContainer implements IBomb {
	@Unique
	private static final ThreadLocal<Boolean> LEAFIA_PLAYER_PLACED = new ThreadLocal<Boolean>();

	protected MixinLandmine(Material material) {
		super(material);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, x, y, z, placer, stack);
		if (placer != null) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityLandmine) {
				((IMixinTileEntityLandmine) te).leafia$setPlacersUuid(placer.getUniqueID());
			}
		}
	}

	@Inject(
			method = "explode",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_147480_a(IIIZ)Z", remap = false),
			require = 1
	)
	private void leafia$onExplodePre(World world, int x, int y, int z, CallbackInfoReturnable<BombReturnCode> cir) {
		TileEntity te = world.getTileEntity(x, y, z);
		boolean playerPlaced = te instanceof TileEntityLandmine && ((IMixinTileEntityLandmine) te).leafia$getPlacersUuid() != null;
		LEAFIA_PLAYER_PLACED.set(Boolean.valueOf(playerPlaced));
	}

	@Inject(method = "explode", at = @At("RETURN"), require = 1)
	private void leafia$onExplodePost(World world, int x, int y, int z, CallbackInfoReturnable<BombReturnCode> cir) {
		LEAFIA_PLAYER_PLACED.remove();
	}

	@Redirect(
			method = "explode",
			at = @At(value = "NEW", target = "(DF)Lcom/hbm/explosion/vanillant/standard/EntityProcessorCrossSmooth;", remap = false),
			require = 1
	)
	private EntityProcessorCrossSmooth leafia$onCreateEntityProcessor(double nodeDist, float fixedDamage) {
		if (Boolean.TRUE.equals(LEAFIA_PLAYER_PLACED.get())) {
			return new EntityProcessorPlayerLandmine(nodeDist, fixedDamage);
		}
		return new EntityProcessorLandmine(nodeDist, fixedDamage);
	}
}
