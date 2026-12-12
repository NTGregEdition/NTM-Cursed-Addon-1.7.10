package com.ntmcursed.mixin.building;

import com.hbm.tileentity.machine.TileEntityLockableBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrate;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrateBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityCrateBase.class, remap = false)
public abstract class MixinTileEntityCrateBaseLabel extends TileEntityLockableBase
		implements IMixinTileEntityCrateBase, IMixinTileEntityCrate {

	@Unique private boolean leafia$isOnRack = false;
	@Unique private Item leafia$icon = null;
	@Unique private int leafia$meta = -1;
	@Unique private ItemStack leafia$iconStack = null;
	@Unique private final String[] leafia$labelsVert = new String[]{"", "", "", ""};
	@Unique private String leafia$labelUpper = "";
	@Unique private String leafia$labelMiddle = "";
	@Unique private String leafia$labelLower = "";

	@Unique
	private final IInventory leafia$iconHandler = new IInventory() {
		@Override public int getSizeInventory() { return 1; }
		@Override public ItemStack getStackInSlot(int slot) { return slot == 0 ? leafia$iconStack : null; }
		@Override public ItemStack decrStackSize(int slot, int count) {
			if (slot == 0) {
				leafia$setIcon(null, -1);
			}
			return null;
		}
		@Override public ItemStack getStackInSlotOnClosing(int slot) { return null; }
		@Override public void setInventorySlotContents(int slot, ItemStack stack) {
			if (slot == 0) {
				if (stack != null) {
					leafia$setIcon(stack.getItem(), stack.getItemDamage());
				} else {
					leafia$setIcon(null, -1);
				}
			}
		}
		@Override public String getInventoryName() { return "crate.label.icon"; }
		@Override public boolean hasCustomInventoryName() { return false; }
		@Override public int getInventoryStackLimit() { return 1; }
		@Override public void markDirty() { MixinTileEntityCrateBaseLabel.this.markDirty(); }
		@Override public boolean isUseableByPlayer(EntityPlayer player) { return MixinTileEntityCrateBaseLabel.this.canAccess(player); }
		@Override public void openInventory() {}
		@Override public void closeInventory() {}
		@Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return slot == 0; }
	};

	@Unique
	private void leafia$refreshIconStack() {
		if (leafia$icon != null) {
			leafia$iconStack = new ItemStack(leafia$icon, 1, Math.max(leafia$meta, 0));
		} else {
			leafia$iconStack = null;
		}
	}

	@Override
	public void leafia$setOnRack() {
		leafia$isOnRack = true;
	}

	@Override
	public boolean leafia$isOnRack() {
		return leafia$isOnRack;
	}

	@Inject(method = {"isUseableByPlayer", "func_70300_a"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void leafia$onIsUseableByPlayer(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (leafia$isOnRack) {
			cir.setReturnValue(!this.isInvalid());
			cir.cancel();
		}
	}

	@Override public IInventory leafia$getIconHandler() { return leafia$iconHandler; }
	@Override public String[] leafia$verticalLabels() { return leafia$labelsVert; }
	@Override public String leafia$upperLabel() { return leafia$labelUpper; }
	@Override public String leafia$middleLabel() { return leafia$labelMiddle; }
	@Override public String leafia$lowerLabel() { return leafia$labelLower; }
	@Override public Pair<Item, Integer> leafia$icon() { return new Pair<Item, Integer>(leafia$icon, leafia$meta); }

	@Override
	public void leafia$setIcon(Item item, int meta) {
		leafia$icon = item;
		leafia$meta = item == null ? -1 : meta;
		leafia$refreshIconStack();
	}

	@Override public void leafia$setUpperLabel(String label) { leafia$labelUpper = label == null ? "" : label; }
	@Override public void leafia$setMiddleLabel(String label) { leafia$labelMiddle = label == null ? "" : label; }
	@Override public void leafia$setLowerLabel(String label) { leafia$labelLower = label == null ? "" : label; }

	@Override
	public String getPacketIdentifier() {
		return "CRATE";
	}

	@Override
	public double affectionRange() {
		return 64.0D;
	}

	@Unique
	private void leafia$setLabelFromData(byte key, Object value) {
		if (key >= 0 && key < 4) {
			leafia$labelsVert[key] = value instanceof String ? (String) value : "";
		} else if (key == 5) {
			leafia$labelUpper = value instanceof String ? (String) value : "";
		} else if (key == 6) {
			leafia$labelMiddle = value instanceof String ? (String) value : "";
		} else if (key == 7) {
			leafia$labelLower = value instanceof String ? (String) value : "";
		} else if (key == 8) {
			if (value == null) {
				leafia$icon = null;
			} else {
				leafia$icon = (Item) Item.itemRegistry.getObject((String) value);
			}
			leafia$refreshIconStack();
		} else if (key == 9 && value instanceof Integer) {
			leafia$meta = (Integer) value;
			leafia$refreshIconStack();
		}
	}

	@Override
	public LeafiaPacket generateSyncPacket() {
		LeafiaPacket packet = LeafiaPacket._start(this);
		for (int i = 0; i < 4; i++) {
			packet.__write(i, leafia$labelsVert[i]);
		}
		packet.__write(5, leafia$labelUpper);
		packet.__write(6, leafia$labelMiddle);
		packet.__write(7, leafia$labelLower);
		packet.__write(8, leafia$icon != null ? Item.itemRegistry.getNameForObject(leafia$icon) : null);
		packet.__write(9, leafia$meta);
		return packet;
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		leafia$setLabelFromData(key, value);
		this.markDirty();
		if (worldObj != null && !worldObj.isRemote) {
			LeafiaPacket._start(this).__write(key, value).__sendToAffectedClients();
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		leafia$setLabelFromData(key, value);
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		generateSyncPacket().__sendToClient(plr);
	}

	@Unique
	private static String leafia$tryReadString(NBTTagCompound compound, String key) {
		return compound.hasKey(key) ? compound.getString(key) : "";
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("TAIL"), remap = false, require = 1)
	private void leafia$readLabelsNBT(NBTTagCompound compound, CallbackInfo ci) {
		leafia$labelUpper = leafia$tryReadString(compound, "leafia_label_upper");
		leafia$labelMiddle = leafia$tryReadString(compound, "leafia_label_middle");
		leafia$labelLower = leafia$tryReadString(compound, "leafia_label_lower");
		for (int i = 0; i < 4; i++) {
			leafia$labelsVert[i] = leafia$tryReadString(compound, "leafia_label_" + i);
		}
		if (compound.hasKey("leafia_icon_item")) {
			leafia$icon = (Item) Item.itemRegistry.getObject(compound.getString("leafia_icon_item"));
			leafia$meta = compound.getInteger("leafia_icon_meta");
		} else {
			leafia$icon = null;
			leafia$meta = -1;
		}
		leafia$refreshIconStack();
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("TAIL"), remap = false, require = 1)
	private void leafia$writeLabelsNBT(NBTTagCompound compound, CallbackInfo ci) {
		if (!leafia$labelUpper.isEmpty()) compound.setString("leafia_label_upper", leafia$labelUpper);
		if (!leafia$labelMiddle.isEmpty()) compound.setString("leafia_label_middle", leafia$labelMiddle);
		if (!leafia$labelLower.isEmpty()) compound.setString("leafia_label_lower", leafia$labelLower);
		for (int i = 0; i < 4; i++) {
			if (!leafia$labelsVert[i].isEmpty()) {
				compound.setString("leafia_label_" + i, leafia$labelsVert[i]);
			}
		}
		if (leafia$icon != null) {
			String name = Item.itemRegistry.getNameForObject(leafia$icon);
			if (name != null) {
				compound.setString("leafia_icon_item", name);
				compound.setInteger("leafia_icon_meta", leafia$meta);
			}
		}
	}
}
