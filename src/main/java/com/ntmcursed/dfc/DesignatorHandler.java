package com.ntmcursed.dfc;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.net.CursedSoundNames;

import api.hbm.item.IDesignatorItem;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

/** Aims a DFC component at the target stored in a designator, or retunes its coolant with a fluid identifier, when it is right-clicked. */
public class DesignatorHandler {

	@SubscribeEvent
	public void onInteract(PlayerInteractEvent event) {

		if(CursedConfig.disableAddonDFC) return;
		if(event.action != Action.RIGHT_CLICK_BLOCK || event.world.isRemote) return;

		// NTM's control packets re-fire this event while a machine GUI is open, which must not re-aim the part
		if(event.entityPlayer.openContainer != event.entityPlayer.inventoryContainer) return;

		// A sneaking click never reaches the block's own handler, it goes to the item instead (which is how a designator gets pointed at a component)
		if(event.entityPlayer.isSneaking()) return;

		ItemStack held = event.entityPlayer.getHeldItem();
		if(held == null) return;

		World world = event.world;
		TileEntity te = world.getTileEntity(event.x, event.y, event.z);
		if(!(te instanceof IDfcComponent)) return;

		Item item = held.getItem();
		NBTTagCompound tag = held.getTagCompound();

		if(item instanceof IDesignatorItem && tag != null) {

			// The three coordinates are read as stored; designators without a height (the manual one) point at y 0
			int tx = tag.getInteger("xCoord");
			int ty = tag.getInteger("yCoord");
			int tz = tag.getInteger("zCoord");

			event.setCanceled(true);

			if(tx == te.xCoord && ty == te.yCoord && tz == te.zCoord) {
				world.playSoundEffect(te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D, CursedSoundNames.BUTTON_NO, 1.0F, 1.0F);
				return;
			}

			((IDfcComponent) te).dfcAim().aimAt(te, tx, ty, tz);
			te.markDirty();
			world.playSoundEffect(te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D, CursedSoundNames.BUTTON_YES, 1.0F, 1.0F);

		} else if(item instanceof IItemFluidIdentifier && te instanceof IDfcCoolant) {
			switchCoolant(event, (IDfcCoolant) te, ((IItemFluidIdentifier) item).getType(world, te.xCoord, te.yCoord, te.zCoord, held));
		}
	}

	private static void switchCoolant(PlayerInteractEvent event, IDfcCoolant component, FluidType type) {

		FluidType hot = DfcCoolant.hotOf(type);
		FluidTank in = component.dfcCoolantIn();
		if(hot == null || in.getTankType() == type) return;

		in.setTankType(type);
		component.dfcCoolantOut().setTankType(hot);
		event.setCanceled(true);

		ChatComponentTranslation message = new ChatComponentTranslation("info.dfc.coolant.changed", new ChatComponentTranslation(type.getConditionalName()));
		event.entityPlayer.addChatMessage(message.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW)));
	}
}
