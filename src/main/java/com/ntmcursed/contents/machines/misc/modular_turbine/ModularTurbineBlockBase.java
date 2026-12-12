package com.ntmcursed.contents.machines.misc.modular_turbine;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreBlock;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.IMTPortBlock;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTComponentPortTE;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.llib.math.SIPfx;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class ModularTurbineBlockBase extends AddonBlockDummyable implements IToolable, ILookOverlay, ITooltipProvider, IMTStageUpgradeContributor, IMTMachineUpgradeContributor {
	public static final List<ModularTurbineBlockBase> ALL_COMPONENTS_FOR_RENDER = new ArrayList<ModularTurbineBlockBase>();
	static final ResourceLocation cursor = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/modular_turbines/cursor.png");

	public ModularTurbineBlockBase(String s) {
		super(Material.iron, s);
		setHardness(5.0F);
		setResistance(50.0F);
		setCreativeTab(MainRegistry.machineTab);
		setBlockTextureName(CursedAddon.MODID + ":building/modular_turbine");
		ALL_COMPONENTS_FOR_RENDER.add(this);
	}

	public abstract int shaftHeight();

	public enum TurbineComponentType {
		BLADES(true),
		SEPARATOR,
		PORT(true),
		INLINE_PORT, // special
		FLYWHEEL,
		SHAFT_ONLY,
		GENERATOR;

		public final boolean isSeparator;

		TurbineComponentType(boolean needsSeparation) {
			this.isSeparator = !needsSeparation;
		}

		TurbineComponentType() {
			this.isSeparator = true;
		}
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		MachineTooltip.addBeta(list);
		MachineTooltip.addMultiblock(list);
		MachineTooltip.addModular(list);
		if (this instanceof MTCoreBlock) {
			MachineTooltip.addCore(list);
		}
		if ("glass".equals(variant())) {
			list.addAll(Arrays.asList(I18nUtil.resolveKey("info.turbine._tooltip.glass").split("\\$")));
		}
		list.add(EnumChatFormatting.AQUA + I18nUtil.resolveKey("info.turbine.weight", "+" + weight() + " WU"));
	}

	public abstract TurbineComponentType componentType();

	public String variant() {
		return "default";
	}

	/** Sizes this component can connect to. Empty array means all components. */
	public abstract int[] canConnectTo();

	public abstract int size();

	public abstract double weight();

	public static ForgeDirection getAssemblyFacingFromMeta(int meta) {
		if (meta >= 12 && meta <= 15) {
			return ForgeDirection.getOrientation(meta - 10).getOpposite();
		}
		return ForgeDirection.UNKNOWN;
	}

	public static ForgeDirection rotateY(ForgeDirection dir) {
		switch (dir) {
			case NORTH: return ForgeDirection.EAST;
			case EAST: return ForgeDirection.SOUTH;
			case SOUTH: return ForgeDirection.WEST;
			case WEST: return ForgeDirection.NORTH;
			default: return dir;
		}
	}

	public static ForgeDirection rotateYCCW(ForgeDirection dir) {
		switch (dir) {
			case NORTH: return ForgeDirection.WEST;
			case WEST: return ForgeDirection.SOUTH;
			case SOUTH: return ForgeDirection.EAST;
			case EAST: return ForgeDirection.NORTH;
			default: return dir;
		}
	}

	public static boolean sameAxis(ForgeDirection a, ForgeDirection b) {
		if (a == ForgeDirection.UNKNOWN || b == ForgeDirection.UNKNOWN) {
			return false;
		}
		return (a.offsetX != 0 && b.offsetX != 0)
			|| (a.offsetY != 0 && b.offsetY != 0)
			|| (a.offsetZ != 0 && b.offsetZ != 0);
	}

	public static float getHorizontalAngle(ForgeDirection facing) {
		switch (facing) {
			case SOUTH: return 0.0F;
			case WEST: return 90.0F;
			case NORTH: return 180.0F;
			case EAST: return 270.0F;
			default: return 0.0F;
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
		if (!(player instanceof EntityPlayer)) {
			return;
		}
		EntityPlayer pl = (EntityPlayer) player;
		safeRem = true;
		world.setBlockToAir(x, y, z);
		safeRem = false;

		double ang = player.rotationYaw;
		if (player.isSneaking()) {
			ang += 180.0D;
		}

		int i = MathHelper.floor_double(ang * 4.0D / 360.0D + 0.5D) & 3;
		int o = -getOffset();
		y += getHeightOffset();

		ForgeDirection dir;
		switch (i) {
			case 0: dir = ForgeDirection.getOrientation(2); break;
			case 1: dir = ForgeDirection.getOrientation(5); break;
			case 2: dir = ForgeDirection.getOrientation(3); break;
			case 3: dir = ForgeDirection.getOrientation(4); break;
			default: dir = ForgeDirection.NORTH; break;
		}

		dir = getDirModified(dir);

		if (player.isSneaking()) {
			int shift = getDimensions()[2] - o;
			x += dir.offsetX * shift;
			z += dir.offsetZ * shift;
		}

		if (!checkRequirement(world, x, y, z, dir, o)) {
			if (!pl.capabilities.isCreativeMode) {
				ItemStack stack = pl.inventory.mainInventory[pl.inventory.currentItem];
				Item item = Item.getItemFromBlock(this);

				if (stack == null) {
					pl.inventory.mainInventory[pl.inventory.currentItem] = new ItemStack(this);
				} else if (stack.getItem() != item || stack.stackSize >= stack.getMaxStackSize()) {
					pl.inventory.addItemStackToInventory(new ItemStack(this));
				} else {
					stack.stackSize++;
				}
			}
			return;
		}

		if (!world.isRemote) {
			int cx = x + dir.offsetX * o;
			int cy = y + dir.offsetY * o;
			int cz = z + dir.offsetZ * o;
			int meta = getMetaForCore(world, cx, cy, cz, pl, dir.ordinal() + offset);
			world.setBlock(cx, cy, cz, this, meta, 3);
			IPersistentNBT.restoreData(world, cx, cy, cz, itemStack);
			fillSpace(world, x, y, z, dir, o);
		}
		y -= getHeightOffset();
		world.scheduleBlockUpdate(x, y, z, this, 1);
		world.scheduleBlockUpdate(x, y, z, this, 2);
	}

	@SideOnly(Side.CLIENT)
	void addCoreInfo(MTCoreTE c, List<String> texts) {
		if (c.turbulence > 20) {
			texts.add("&[" + (BobMathUtil.getBlink() ? 0xff0000 : 0xffff00) + "&]" + I18nUtil.resolveKey("info.turbine.turbulence.warning"));
			if (c.turbulenceReasonInputSurge || c.turbulenceReasonInverseBlades || c.turbulenceReasonTooManyBlades) {
				texts.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("info.turbine.turbulence.reasons"));
				if (c.turbulenceReasonInputSurge) {
					texts.add(EnumChatFormatting.GOLD + "- " + I18nUtil.resolveKey("info.turbine.turbulence.reason.surge"));
				}
				if (c.turbulenceReasonInverseBlades) {
					texts.add(EnumChatFormatting.GOLD + "- " + I18nUtil.resolveKey("info.turbine.turbulence.reason.wrongblades"));
				}
				if (c.turbulenceReasonTooManyBlades) {
					texts.add(EnumChatFormatting.GOLD + "- " + I18nUtil.resolveKey("info.turbine.turbulence.reason.toomanyblades"));
				}
			}
		}
		texts.add(I18nUtil.resolveKey("info.turbine.rps", String.format("%01.2f", c.rps)));
		texts.add(EnumChatFormatting.GRAY + "- " + I18nUtil.resolveKey("info.turbine.overdrive", "+" + MTCoreTE.getRPSBoost(c.overdrive)));
		if (c.overdrive > 0) {
			texts.add(EnumChatFormatting.GRAY + "- " + I18nUtil.resolveKey("info.turbine.downgrade"));
		}
		texts.add(I18nUtil.resolveKey("info.turbine.weight", String.format("%01.2f WU", c.weight)));
		texts.add(I18nUtil.resolveKey("info.turbine.turbulence", String.format("%01.2f%%", c.turbulence)));
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		List<String> texts = new ArrayList<String>();
		int[] core = findCore(world, x, y, z);
		if (core != null) {
			TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
			if (tile instanceof MTCoreTE) {
				MTCoreTE te = (MTCoreTE) tile;
				if (te.components.isEmpty()) {
					texts.add("&[" + (BobMathUtil.getBlink() ? 0xff0000 : 0xffff00) + "&]" + I18nUtil.resolveKey("info.turbine.assembly.unassembled"));
				} else {
					addCoreInfo(te, texts);
				}
			} else if (tile instanceof ModularTurbineComponentTE) {
				ModularTurbineComponentTE te = (ModularTurbineComponentTE) tile;
				MTCoreTE c = te.core;
				if (c == null) {
					texts.add("&[" + (BobMathUtil.getBlink() ? 0xff0000 : 0xffff00) + "&]" + I18nUtil.resolveKey("info.turbine.assembly.unassembled"));
				} else {
					addCoreInfo(c, texts);
				}
				if (te instanceof MTComponentPortTE) {
					MTComponentPortTE port = (MTComponentPortTE) te;
					texts.add(I18nUtil.resolveKey("info.turbine.identifier", port.identifier != null ? port.identifier.getLocalizedName() : "N/A"));
					if (!port.decompress) {
						texts.add(I18nUtil.resolveKey("info.turbine.decompression", I18nUtil.resolveKey(port.decompress ? "info.turbine.state.enabled" : "info.turbine.state.disabled")));
					}
					if (te.assembly != null) {
						texts.add(EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET + te.assembly.input.getTankType().getLocalizedName() + ": " + te.assembly.input.getFill() + "/" + te.assembly.input.getMaxFill() + "mB");
						texts.add(EnumChatFormatting.RED + "<- " + EnumChatFormatting.RESET + te.assembly.output.getTankType().getLocalizedName() + ": " + te.assembly.output.getFill() + "/" + te.assembly.output.getMaxFill() + "mB");
					}
				}
				if (te.core != null) {
					texts.add(EnumChatFormatting.RED + "-> " + EnumChatFormatting.RESET + SIPfx.auto(te.core.displayPowerGenerated) + "HE");
				}
			}
			ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
			LeafiaGls.color(1.0F, 1.0F, 1.0F);
			if (componentType() == TurbineComponentType.BLADES) {
				event.setCanceled(true);
				LeafiaGls.enableBlend();
				LeafiaGls.tryBlendFuncSeparate(SourceFactor.ONE_MINUS_DST_COLOR, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ONE, DestFactor.ZERO);
				LeafiaGls.pushMatrix();
				ScaledResolution resolution = event.resolution;
				LeafiaGls.translate(resolution.getScaledWidth_double() / 2.0D, resolution.getScaledHeight_double() / 2.0D, 0.0D);
				Minecraft mc = Minecraft.getMinecraft();
				mc.renderEngine.bindTexture(cursor);
				ForgeDirection facing = getAssemblyFacingFromMeta(world.getBlockMetadata(core[0], core[1], core[2]));
				float face = getHorizontalAngle(facing);
				float yaw = mc.thePlayer.rotationYaw;
				boolean inverse = mc.thePlayer.rotationPitch < 0;
				LeafiaGls.rotate((face - yaw) * (inverse ? -1.0F : 1.0F) + (inverse ? 180.0F : 0.0F), 0.0F, 0.0F, 1.0F);
				mc.ingameGUI.drawTexturedModalRect(-6, -6, 0, 0, 12, 12);
				LeafiaGls.popMatrix();
				LeafiaGls.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
				LeafiaGls.disableBlend();
				mc.renderEngine.bindTexture(Gui.icons);
			}
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (this instanceof IMTPortBlock) {
			int[] core = findCore(world, x, y, z);
			if (core != null) {
				TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
				if (tile instanceof MTComponentPortTE) {
					MTComponentPortTE port = (MTComponentPortTE) tile;
					ItemStack stack = player.getHeldItem();
					if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
						IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
						FluidType type = identifier.getType(world, core[0], core[1], core[2], stack);
						if (MTCoreTE.steamTypes.contains(type)) {
							if (port.identifier == null || !port.identifier.equals(type)) {
								if (!world.isRemote) {
									port.identifier = type;
									LeafiaPacket._start(port)
										.__write(MTPacketId.PORT_IDENTIFIER.id, port.identifier.getName())
										.__sendToAffectedClients();
									if (port.core != null) {
										port.core.disassemble();
									}
								}
								return true;
							}
						}
					}
				}
			}
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		if (this instanceof IMTPortBlock) {
			int[] core = findCore(world, x, y, z);
			if (core != null) {
				TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
				if (tile instanceof MTComponentPortTE) {
					MTComponentPortTE port = (MTComponentPortTE) tile;
					boolean changed = false;
					if (player.isSneaking()) {
						if (port.identifier != null) {
							changed = true;
							if (!world.isRemote) {
								port.identifier = null;
								LeafiaPacket._start(port)
									.__write(MTPacketId.PORT_IDENTIFIER.id, null)
									.__sendToAffectedClients();
							}
						}
					}
					if (changed) {
						if (!world.isRemote && port.core != null) {
							port.core.disassemble();
						}
						return true;
					}
				}
			}
		}
		return false;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
		super.onNeighborBlockChange(world, x, y, z, neighborBlock);
		int[] core = findCore(world, x, y, z);
		if (core != null) {
			TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
			if (tile instanceof ModularTurbineComponentTE) {
				ModularTurbineComponentTE te = (ModularTurbineComponentTE) tile;
				if (world.isRemote) {
					te.local$firstRender = true;
				} else if (neighborBlock instanceof ModularTurbineBlockBase) {
					if (te.core != null) {
						te.core.disassemble();
					}
				}
			}
		}
	}
}
