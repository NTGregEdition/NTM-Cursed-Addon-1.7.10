package com.ntmcursed.contents.machines.misc.modular_turbine.core;

import api.hbm.block.IToolable;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.machine.ItemMachineUpgrade.UpgradeType;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE.AssemblyReturnCode;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE.AssemblyReturnCode.ReturnCodeError;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.passive.TopRender.Highlight;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class MTCoreBlock extends ModularTurbineBlockBase {
	public MTCoreBlock(String s) {
		super(s);
		ModularTurbineBlockBase.ALL_COMPONENTS_FOR_RENDER.remove(this);
	}

	@Override
	public int shaftHeight() {
		return 0;
	}

	@Override
	public TurbineComponentType componentType() {
		return null;
	}

	@Override
	public int[] canConnectTo() {
		return new int[0]; // doesn't matter for the core
	}

	@Override
	public int size() {
		return 0; // doesn't matter for the core
	}

	@Override
	public double weight() {
		return 0;
	}

	@Override
	public int[] getDimensions() {
		return new int[]{ 0, 0, 0, 0, 0, 0 };
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new MTCoreTE();
	}

	public static class TurbineErrorHighlight extends RecordablePacket {
		private static volatile Consumer<TurbineErrorHighlight> clientConsumer = null;

		public BlockPos posA;
		public BlockPos posB;

		public TurbineErrorHighlight() { }

		public TurbineErrorHighlight(BlockPos posA, BlockPos posB) {
			this.posA = posA;
			this.posB = posB;
		}

		@Override
		public void toBits(LeafiaBuf buf) {
			BlockPos a = posA != null ? posA : new BlockPos(0, 0, 0);
			BlockPos b = posB != null ? posB : a;
			buf.writeInt(a.getX());
			buf.writeInt(a.getY());
			buf.writeInt(a.getZ());
			buf.writeInt(b.getX());
			buf.writeInt(b.getY());
			buf.writeInt(b.getZ());
		}

		@Override
		public void fromBits(LeafiaBuf buf) {
			posA = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
			posB = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static {
				clientConsumer = new Consumer<TurbineErrorHighlight>() {
					@Override
					public void accept(TurbineErrorHighlight msg) {
						handle(msg);
					}
				};
			}

			static void handle(TurbineErrorHighlight msg) {
				if (msg.posA == null || msg.posB == null) {
					return;
				}
				Highlight highlightA = new Highlight(msg.posA);
				Highlight highlightB = new Highlight(msg.posB);
				highlightA.setLabel("ERROR");
				highlightB.setLabel("ERROR");
				highlightA.setLifetime(8);
				highlightB.setLifetime(8);
				highlightA.setColor(0xFF0000);
				highlightB.setColor(0xFF0000);
				highlightA.ray = Vec3.createVectorHelper(
					msg.posB.getX() - msg.posA.getX(),
					msg.posB.getY() - msg.posA.getY(),
					msg.posB.getZ() - msg.posA.getZ()
				);
				highlightA.show();
				highlightB.show();
			}
		}

		public static class Handler implements IMessageHandler<TurbineErrorHighlight, IMessage> {
			@Override
			public IMessage onMessage(final TurbineErrorHighlight message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) {
					return null;
				}
				Consumer<TurbineErrorHighlight> consumer = clientConsumer;
				if (consumer == null) {
					try {
						Class.forName(TurbineErrorHighlight.class.getName() + "$ClientHandler");
						consumer = clientConsumer;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) {
					return null;
				}
				final Consumer<TurbineErrorHighlight> activeConsumer = consumer;
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						activeConsumer.accept(message);
					}
				});
				return null;
			}
		}
	}

	static Item getOverdriveUpgradeFromInt(int tier) {
		switch (tier) {
			case 1: return ModItems.upgrade_overdrive_1;
			case 2: return ModItems.upgrade_overdrive_2;
			case 3: return ModItems.upgrade_overdrive_3;
			default: return null;
		}
	}

	private static void spawnDrop(World world, double x, double y, double z, ItemStack stack) {
		EntityItem item = new EntityItem(world, x, y, z, stack);
		world.spawnEntityInWorld(item);
	}

	@Override
	public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer playerIn, int side, float hitX, float hitY, float hitZ) {
		TileEntity te = worldIn.getTileEntity(x, y, z);
		if (te instanceof MTCoreTE) {
			MTCoreTE core = (MTCoreTE) te;
			ItemStack stack = playerIn.getHeldItem();
			if (stack != null && stack.getItem() instanceof ItemMachineUpgrade) {
				ItemMachineUpgrade upgrade = (ItemMachineUpgrade) stack.getItem();
				if (upgrade.type == UpgradeType.OVERDRIVE) {
					if (!worldIn.isRemote) {
						if (core.overdrive == 0) {
							core.overdrive = upgrade.tier;
							stack.stackSize--;
							if (stack.stackSize <= 0) {
								playerIn.inventory.setInventorySlotContents(playerIn.inventory.currentItem, null);
							}
							playerIn.inventoryContainer.detectAndSendChanges();
							worldIn.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:item.upgradePlug", 1.0F, 1.0F);
						}
					}
					return true;
				}
			} else if (stack != null && IToolable.ToolType.getType(stack) == ToolType.SCREWDRIVER) {
				if (!worldIn.isRemote) {
					Item item = getOverdriveUpgradeFromInt(core.overdrive);
					if (item != null) {
						core.overdrive = 0;
						spawnDrop(worldIn, playerIn.posX, playerIn.posY, playerIn.posZ, new ItemStack(item));
						worldIn.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "hbm:block.lockHang", 0.85F, 1.0F);
					}
				}
				return true;
			}
			if (core.components.isEmpty()) {
				if (!worldIn.isRemote) {
					AssemblyReturnCode code = core.reassemble();
					if (code instanceof ReturnCodeError) {
						ReturnCodeError error = (ReturnCodeError) code;
						playerIn.addChatMessage(
							new ChatComponentTranslation("chat.turbine.error." + error.reason.name().toLowerCase())
								.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
						);
						if (playerIn instanceof EntityPlayerMP) {
							CursedNet.wrapper.sendTo(new TurbineErrorHighlight(error.errorPosA, error.errorPosB), (EntityPlayerMP) playerIn);
						}
					}
				}
				return true;
			}
		}
		return false;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof MTCoreTE) {
			MTCoreTE core = (MTCoreTE) te;
			Item item = getOverdriveUpgradeFromInt(core.overdrive);
			if (item != null) {
				core.overdrive = 0;
				if (!world.isRemote) {
					spawnDrop(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(item));
				}
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}
}
