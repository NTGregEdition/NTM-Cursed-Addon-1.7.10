package com.ntmcursed.mixin.bombs;

import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.explosion.ExplosionSolinium;
import com.hbm.world.WorldUtil;
import com.hbm.world.biome.BiomeGenCraterBase;
import com.ntmcursed.savedata.FalloutSavedData;
import com.ntmcursed.savedata.FalloutSavedData.FalloutData;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ExplosionSolinium.class, remap = false)
public class MixinExplosionSolinium {
	@Shadow
	public int radius2;
	@Shadow
	public float explosionCoefficient2;
	@Shadow
	public float explosionCoefficient;
	@Shadow
	public int posX;
	@Shadow
	public int posY;
	@Shadow
	public int posZ;
	@Shadow
	public World worldObj;

	/**
	 * @author ntmleafia
	 * @reason add biome change and clear fallout fog
	 */
	@Overwrite
	private void breakColumn(int x, int z) {
		FalloutSavedData saved = FalloutSavedData.forWorld(this.worldObj);
		for (FalloutData map : saved.falloutMap) {
			if (map.pos.distanceTo(Vec3.createVectorHelper(this.posX, 0.0D, this.posZ)) <= map.radius) {
				map.expire();
				saved.markDirty();
			}
		}
		int dist = this.radius2 - (x * x + z * z);
		if (dist > 0) {
			dist = (int) Math.sqrt(dist);
			for (int y = (int) (dist / this.explosionCoefficient2); y > -dist / this.explosionCoefficient; y--) {
				ExplosionNukeGeneric.solinium(this.worldObj, this.posX + x, this.posY + y, this.posZ + z);
			}
			int wx = this.posX + x;
			int wz = this.posZ + z;
			BiomeGenBase curBiome = this.worldObj.getBiomeGenForCoords(wx, wz);
			if (curBiome instanceof BiomeGenCraterBase) {
				BiomeGenBase naturalBiome = this.worldObj.getWorldChunkManager().getBiomeGenAt(wx, wz);
				if (naturalBiome != null) {
					WorldUtil.setBiome(this.worldObj, wx, wz, naturalBiome);
					Chunk chunk = this.worldObj.getChunkFromBlockCoords(wx, wz);
					WorldUtil.syncBiomeChange(this.worldObj, chunk);
				}
			}
		}
	}
}
