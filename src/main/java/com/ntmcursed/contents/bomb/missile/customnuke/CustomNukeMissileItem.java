package com.ntmcursed.contents.bomb.missile.customnuke;

import com.hbm.blocks.bomb.NukeCustom;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.NBTStack;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import com.hbm.tileentity.bomb.TileEntityNukeCustom.CustomNukeEntry;
import com.hbm.tileentity.bomb.TileEntityNukeCustom.EnumEntryType;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave4CombatRegistrar;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.List;

/**
 * Custom Nuke Missile item holding a 27-slot configurable payload inventory in NBT.
 */
public class CustomNukeMissileItem extends ItemMissile {
	public CustomNukeMissileItem(String s) {
		super(MissileFormFactor.MICRO, MissileTier.TIER0);
		this.setUnlocalizedName(s);
		this.setTextureName("hbm:missile_custom");
		this.setCreativeTab(MainRegistry.missileTab);
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return 1;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			player.openGui(CursedAddon.instance, Wave4CombatRegistrar.guiIdCustomNukeMissile, world, 0, 0, 0);
		}
		return stack;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
		super.addInformation(stack, player, list, bool);
		list.add(EnumChatFormatting.LIGHT_PURPLE + "[" + I18nUtil.resolveKey("item.missile_customnuke.desc") + "]" + EnumChatFormatting.RESET);
	}

	/**
	 * 27-slot payload inventory backed by the held {@link CustomNukeMissileItem} stack NBT.
	 */
	public static class CustomNukeMissileInventory implements IInventory {
		public final EntityPlayer player;
		public final ItemStack box;
		private final ItemStack[] slots = new ItemStack[27];

		public float tnt;
		public float nuke;
		public float hydro;
		public float amat;
		public float dirty;
		public float schrab;
		public float euph;

		public CustomNukeMissileInventory(EntityPlayer player, ItemStack box) {
			this.player = player;
			this.box = box;
			readFromNBT();
		}

		private void readFromNBT() {
			if (box == null) {
				update();
				return;
			}
			if (!box.hasTagCompound()) {
				box.setTagCompound(new NBTTagCompound());
			}
			NBTTagCompound invTag = box.getTagCompound().getCompoundTag("Inventory");
			NBTTagList list = invTag.getTagList("Items", Constants.NBT.TAG_COMPOUND);
			for (int i = 0; i < slots.length; i++) {
				slots[i] = null;
			}
			for (int i = 0; i < list.tagCount(); i++) {
				NBTTagCompound slotTag = list.getCompoundTagAt(i);
				int slot = slotTag.getByte("Slot") & 255;
				if (slot >= 0 && slot < slots.length) {
					slots[slot] = ItemStack.loadItemStackFromNBT(slotTag);
				}
			}
			update();
		}

		private void writeToNBT() {
			if (box == null) {
				return;
			}
			if (!box.hasTagCompound()) {
				box.setTagCompound(new NBTTagCompound());
			}
			NBTTagList list = new NBTTagList();
			for (int i = 0; i < slots.length; i++) {
				if (slots[i] != null) {
					NBTTagCompound slotTag = new NBTTagCompound();
					slotTag.setByte("Slot", (byte) i);
					slots[i].writeToNBT(slotTag);
					list.appendTag(slotTag);
				}
			}
			NBTTagCompound invTag = new NBTTagCompound();
			invTag.setTag("Items", list);
			invTag.setFloat("tnt", Math.min(tnt, NukeCustom.maxTnt));
			invTag.setFloat("nuke", Math.min(nuke, NukeCustom.maxNuke));
			invTag.setFloat("hydro", Math.min(hydro, NukeCustom.maxHydro));
			invTag.setFloat("amat", Math.min(amat, NukeCustom.maxAmat));
			invTag.setFloat("dirty", Math.min(dirty, 100.0F));
			invTag.setFloat("schrab", Math.min(schrab, NukeCustom.maxSchrab));
			invTag.setFloat("euph", Math.min(euph, 100.0F));
			box.getTagCompound().setTag("Inventory", invTag);
		}

		public void update() {
			float tnt = 0.0F, tntMod = 1.0F;
			float nuke = 0.0F, nukeMod = 1.0F;
			float hydro = 0.0F, hydroMod = 1.0F;
			float amat = 0.0F, amatMod = 1.0F;
			float dirty = 0.0F, dirtyMod = 1.0F;
			float schrab = 0.0F, schrabMod = 1.0F;
			float euph = 0.0F;

			for (int i = 0; i < slots.length; i++) {
				ItemStack stack = slots[i];
				if (stack == null) {
					continue;
				}
				ComparableStack comp = new NBTStack(stack).makeSingular();
				CustomNukeEntry ent = TileEntityNukeCustom.entries.get(comp);
				if (ent == null) {
					ent = TileEntityNukeCustom.entries.get(new ComparableStack(stack).makeSingular());
				}
				if (ent == null) {
					continue;
				}

				if (ent.entry == EnumEntryType.ADD) {
					switch (ent.type) {
						case TNT: tnt += ent.value; break;
						case NUKE: nuke += ent.value; break;
						case HYDRO: hydro += ent.value; break;
						case AMAT: amat += ent.value; break;
						case DIRTY: dirty += ent.value; break;
						case SCHRAB: schrab += ent.value; break;
						case EUPH: euph += ent.value; break;
					}
				} else if (ent.entry == EnumEntryType.MULT) {
					switch (ent.type) {
						case TNT: tntMod *= ent.value; break;
						case NUKE: nukeMod *= ent.value; break;
						case HYDRO: hydroMod *= ent.value; break;
						case AMAT: amatMod *= ent.value; break;
						case DIRTY: dirtyMod *= ent.value; break;
						case SCHRAB: schrabMod *= ent.value; break;
						default: break;
					}
				}
			}

			tnt *= tntMod;
			nuke *= nukeMod;
			hydro *= hydroMod;
			amat *= amatMod;
			dirty *= dirtyMod;
			schrab *= schrabMod;

			if (tnt < 16.0F) nuke = 0.0F;
			if (nuke < 100.0F) hydro = 0.0F;
			if (nuke < 50.0F) amat = 0.0F;
			if (nuke < 50.0F) schrab = 0.0F;
			if (schrab == 0.0F) euph = 0.0F;

			this.tnt = Math.min(tnt, NukeCustom.maxTnt);
			this.nuke = Math.min(nuke, NukeCustom.maxNuke);
			this.hydro = Math.min(hydro, NukeCustom.maxHydro);
			this.amat = Math.min(amat, NukeCustom.maxAmat);
			this.dirty = Math.min(dirty, 100.0F);
			this.schrab = Math.min(schrab, NukeCustom.maxSchrab);
			this.euph = Math.min(euph, 100.0F);
		}

		public float getNukeAdj() {
			if (nuke == 0.0F) {
				return 0.0F;
			}
			return Math.min(nuke + tnt / 2.0F, NukeCustom.maxNuke);
		}

		public float getHydroAdj() {
			if (hydro == 0.0F) {
				return 0.0F;
			}
			return Math.min(hydro + nuke / 2.0F + tnt / 4.0F, NukeCustom.maxHydro);
		}

		public float getAmatAdj() {
			if (amat == 0.0F) {
				return 0.0F;
			}
			return Math.min(amat + hydro / 2.0F + nuke / 4.0F + tnt / 8.0F, NukeCustom.maxAmat);
		}

		public float getSchrabAdj() {
			if (schrab == 0.0F) {
				return 0.0F;
			}
			return Math.min(schrab + amat / 2.0F + hydro / 4.0F + nuke / 8.0F + tnt / 16.0F, NukeCustom.maxSchrab);
		}

		@Override
		public int getSizeInventory() {
			return slots.length;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return (slot >= 0 && slot < slots.length) ? slots[slot] : null;
		}

		@Override
		public ItemStack decrStackSize(int slot, int count) {
			if (slot < 0 || slot >= slots.length || slots[slot] == null) {
				return null;
			}
			ItemStack stack;
			if (slots[slot].stackSize <= count) {
				stack = slots[slot];
				slots[slot] = null;
			} else {
				stack = slots[slot].splitStack(count);
				if (slots[slot].stackSize <= 0) {
					slots[slot] = null;
				}
			}
			markDirty();
			return stack;
		}

		@Override
		public ItemStack getStackInSlotOnClosing(int slot) {
			if (slot < 0 || slot >= slots.length || slots[slot] == null) {
				return null;
			}
			ItemStack stack = slots[slot];
			slots[slot] = null;
			return stack;
		}

		@Override
		public void setInventorySlotContents(int slot, ItemStack stack) {
			if (slot < 0 || slot >= slots.length) {
				return;
			}
			slots[slot] = stack;
			if (stack != null && stack.stackSize > getInventoryStackLimit()) {
				stack.stackSize = getInventoryStackLimit();
			}
			markDirty();
		}

		@Override
		public String getInventoryName() {
			return "item.missile_customnuke.name";
		}

		@Override
		public boolean hasCustomInventoryName() {
			return box != null && box.hasDisplayName();
		}

		@Override
		public int getInventoryStackLimit() {
			return 1;
		}

		@Override
		public void markDirty() {
			update();
			writeToNBT();
		}

		@Override
		public boolean isUseableByPlayer(EntityPlayer player) {
			return true;
		}

		@Override
		public void openInventory() {
		}

		@Override
		public void closeInventory() {
			markDirty();
		}

		@Override
		public boolean isItemValidForSlot(int slot, ItemStack stack) {
			return true;
		}
	}
}
