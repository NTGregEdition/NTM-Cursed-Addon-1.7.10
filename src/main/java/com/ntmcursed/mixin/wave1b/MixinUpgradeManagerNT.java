package com.ntmcursed.mixin.wave1b;

import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.tileentity.network.RTTYSystem.RTTYChannel;
import com.ntmcursed.init.Wave1BRegistrar;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(value = UpgradeManagerNT.class, remap = false)
public class MixinUpgradeManagerNT {
	@Shadow
	public Map<UpgradeType, Integer> upgrades;

	@Unique
	private World leafia$world;

	@Unique
	private final List<String> leafia$channels = new ArrayList<String>();

	@Inject(method = "checkSlotsInternal", at = @At(value = "HEAD"), require = 1)
	private void leafia$onCheckSlotsInternal(TileEntity te, ItemStack[] slots, int start, int end, CallbackInfo ci) {
		leafia$channels.clear();
		if (te == null || slots == null) {
			leafia$world = null;
			return;
		}
		leafia$world = te.getWorldObj();
		int lo = Math.max(0, start);
		int hi = Math.min(slots.length - 1, end);
		for (int i = lo; i <= hi; i++) {
			ItemStack stack = slots[i];
			if (stack != null && stack.getItem() == Wave1BRegistrar.upgrade_control) {
				NBTTagCompound tag = stack.getTagCompound();
				String freq = tag != null ? tag.getString("freq") : "";
				leafia$channels.add(freq);
			}
		}
	}

	@Inject(method = "getLevel", at = @At(value = "HEAD"), require = 1, cancellable = true)
	private void leafia$onGetLevel(UpgradeType type, CallbackInfoReturnable<Integer> cir) {
		if (leafia$world == null || leafia$channels.isEmpty()) return;
		for (String freq : leafia$channels) {
			RTTYChannel chan = RTTYSystem.listen(leafia$world, freq);
			Integer cur = upgrades.get(type);
			int level = cur != null ? cur : 0;
			if (chan != null) {
				String msg = String.valueOf(chan.signal);
				int lvl = 0;
				try {
					lvl = Integer.parseInt(msg);
				} catch (Exception ignored) {}
				level = Math.min(lvl, level);
			} else {
				level = 0;
			}
			cir.setReturnValue(level);
			return;
		}
	}
}
