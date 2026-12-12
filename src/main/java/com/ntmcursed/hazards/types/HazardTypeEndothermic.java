package com.ntmcursed.hazards.types;

import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;

public class HazardTypeEndothermic extends HazardTypeContainmentBase {
	public static final HazardTypeEndothermic INSTANCE = new HazardTypeEndothermic();

	public interface EndothermicExplosionHandler {
		void explode(DamageSource source, World world, Vec3 pos, double level);
	}

	/** Optional handler wired by Wave 2 NukeLCA/LCETorex when ported. */
	public static EndothermicExplosionHandler explosionHandler;

	@Override
	public void addHazardInformation(EntityPlayer entityPlayer, List list, float v, ItemStack itemStack, List<HazardModifier> modifiers) {
		super.addHazardInformation(entityPlayer, list, v, itemStack, modifiers);
		list.addAll(Arrays.asList(I18nUtil.resolveKey("trait._hazarditem.containment.endo").split("\\$")));
	}

	@Override
	public void onDestroyed(DamageSource source, World world, Vec3 pos, double level) {
		if (world == null || world.isRemote || source == DamageSource.outOfWorld) {
			return;
		}
		if (explosionHandler != null) {
			explosionHandler.explode(source, world, pos, level);
			return;
		}
		EntityNukeTorex.statFacStandard(world, pos.xCoord, pos.yCoord, pos.zCoord, (float) level);
		world.spawnEntityInWorld(EntityNukeExplosionMK5.statFacNoRad(world, Math.max(1, (int) level), pos.xCoord, pos.yCoord, pos.zCoord));
	}
}
