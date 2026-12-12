package com.ntmcursed.init;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.debug.blackhole_test.DebugBHRender;
import com.ntmcursed.contents.debug.blackhole_test.DebugBHTE;
import com.ntmcursed.contents.debug.rbmk_jet.DebugRBMKJetEmitter;
import com.ntmcursed.contents.debug.render_test.DebugRenderTestRender;
import com.ntmcursed.contents.debug.render_test.DebugRenderTestTE;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.advisor.AdvisorItem;
import com.ntmcursed.contents.gear.advisor.AdvisorRender;
import com.ntmcursed.contents.gear.advisor.container.AdvisorUI;
import com.ntmcursed.contents.gear.advisor.container.AdvisorUI.HistoryElement;
import com.ntmcursed.contents.gear.advisor.container.AdvisorUIRead;
import com.ntmcursed.contents.gear.advisor.container.IAdvisorUI;
import com.ntmcursed.contents.gear.utility.fuzzy.FuzzyIdentifierItem;
import com.ntmcursed.contents.gear.utility.fuzzy.FuzzyIdentifierRender;
import com.ntmcursed.contents.gear.wands.ItemWandSaving;
import com.ntmcursed.contents.machines.reactors.rbmk.effects.ParticleRBMKJet;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.eventbuses.LeafiaClientListener.HandlerClient;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.passive.TopRender.Highlight;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Client-only wiring and render registration for Wave 4B gear and debug blocks.
 */
@SideOnly(Side.CLIENT)
public final class Wave4GearClient {
	private static boolean inited = false;
	private static Highlight wandHighlight;
	private static Highlight wandSavingHighlight;

	private Wave4GearClient() {
	}

	private static Highlight getWandHighlight() {
		if (wandHighlight == null) {
			wandHighlight = new Highlight();
			wandHighlight.setColor(0x90FF30);
		}
		return wandHighlight;
	}

	private static Highlight getWandSavingHighlight() {
		if (wandSavingHighlight == null) {
			wandSavingHighlight = new Highlight();
			wandSavingHighlight.color = LeafiaUtil.colorFromTextFormat(EnumChatFormatting.GOLD);
			wandSavingHighlight.colorTop = wandSavingHighlight.color | 0xFF000000;
			wandSavingHighlight.label = new Object[]{EnumChatFormatting.BOLD + "Saving Structure"};
		}
		return wandSavingHighlight;
	}

	private static void ensureStructDir() {
		try {
			if (!Files.exists(Paths.get("ntmstructs"))) {
				Files.createDirectory(Paths.get("ntmstructs"));
				List<String> list = new ArrayList<String>();
				list.add("Structures saved with /hbmleaf wand save <name> will end up here");
				list.add("Can be loaded with Structure Wand!");
				Files.write(Paths.get("ntmstructs/README.txt"), list);
			}
		} catch (IOException ignored) {
		}
	}

	public static void initClient() {
		if (inited) {
			return;
		}
		inited = true;

		ensureStructDir();

		MinecraftForgeClient.registerItemRenderer(Wave4GearRegistrar.advisor, new AdvisorRender());
		MinecraftForgeClient.registerItemRenderer(Wave4GearRegistrar.fuzzy_identifier, FuzzyIdentifierRender.INSTANCE);

		ClientRegistry.bindTileEntitySpecialRenderer(DebugBHTE.class, new DebugBHRender());
		ClientRegistry.bindTileEntitySpecialRenderer(DebugRenderTestTE.class, new DebugRenderTestRender());

		Wave4GearRegistrar.clientGuiBridge = new Wave4GearRegistrar.ClientGuiBridge() {
			@Override
			public Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
				if (id == Wave4GearRegistrar.GUI_ID_ADVISOR) {
					return new AdvisorUI();
				}
				if (id == Wave4GearRegistrar.GUI_ID_ADVISOR_READ) {
					return new AdvisorUIRead("", 0);
				}
				return null;
			}
		};

		AdvisorItem.clientActions = new AdvisorItem.ClientActions() {
			@Override
			public void openAdvisorGui() {
				Minecraft.getMinecraft().displayGuiScreen(new AdvisorUI());
			}

			@Override
			public void playWarningSound() {
				Minecraft.getMinecraft().getSoundHandler().playSound(
						PositionedSoundRecord.func_147674_a(new ResourceLocation(CursedSoundNames.ADVISOR_WARNING), 1.0F)
				);
			}
		};

		ItemWandSaving.clientActions = new ItemWandSaving.ClientActions() {
			@Override
			public void updateSelectionHighlight(int x0, int y0, int z0, int x1, int y1, int z1) {
				Highlight h = getWandHighlight();
				h.center = Vec3.createVectorHelper(x0 / 2.0D + x1 / 2.0D, y0 / 2.0D + y1 / 2.0D, z0 / 2.0D + z1 / 2.0D);
				h.size = Vec3.createVectorHelper(x1 - x0, y1 - y0, z1 - z0);
				h.show();
			}

			@Override
			public void setSelectionBlock(int x, int y, int z) {
				Highlight h = getWandHighlight();
				h.setBlock(new BlockPos(x, y, z));
				h.show();
			}

			@Override
			public void hideSelectionHighlight() {
				getWandHighlight().hide();
			}

			@Override
			public void setSavingHighlight(boolean show, BlockPos min, BlockPos max) {
				Highlight high = getWandSavingHighlight();
				if (show && min != null && max != null) {
					high.setArea(min, max);
					high.show();
				} else {
					high.hide();
				}
			}

			@Override
			public void saveProductToDisk(String name, byte[] data) {
				Minecraft mc = Minecraft.getMinecraft();
				ensureStructDir();
				try {
					Files.write(Paths.get("ntmstructs/" + name + ".ntmstruct"), data);
				} catch (IOException exception) {
					if (mc.thePlayer != null) {
						mc.thePlayer.addChatMessage(new TextWarningLeafia("Couldn't save structure " + name + ": " + exception.getMessage()));
					}
					return;
				}
				if (mc.thePlayer != null) {
					mc.thePlayer.addChatMessage(new ChatComponentText("Save complete!"));
				}
			}
		};

		DebugRBMKJetEmitter.clientEmitter = new DebugRBMKJetEmitter.ClientEmitter() {
			@Override
			public void emit(World world, int x, int y, int z) {
				ParticleRBMKJet jet = new ParticleRBMKJet(world, x + 0.5D, y, z + 0.5D, 30);
				Minecraft.getMinecraft().effectRenderer.addEffect(jet);
			}
		};

		Wave4GearPackets.clientBridge = new Wave4GearPackets.ClientBridge() {
			@Override
			public void onAdvisorSync(List<String> warnings) {
				IAdvisorUI ui = AdvisorUI.instance;
				if (ui instanceof AdvisorUI) {
					AdvisorUI main = (AdvisorUI) ui;
					main.warnings.clear();
					int length = warnings.size();
					for (int i = length - 1; i >= 0; i--) {
						main.warnings.add(0, new HistoryElement(warnings.get(i), i));
					}
					main.updateRects();
					main.loading = false;
				}
			}

			@Override
			public void onAdvisorWarning(int warningId) {
				AdvisorItem.Warns.applyWarningId(warningId);
			}

			@Override
			public void onFuzzyResponse(int fluidId) {
				FluidType fluid = Fluids.fromID(fluidId);
				if (fluid != null && Minecraft.getMinecraft().thePlayer != null) {
					Minecraft.getMinecraft().thePlayer.addChatMessage(
							new ChatComponentTranslation("item.fuzzy_identifier.message", fluid.getLocalizedName())
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
					);
				}
			}

			@Override
			public void onSavingWandRemove() {
				if (ItemWandSaving.clientActions != null) {
					ItemWandSaving.clientActions.hideSelectionHighlight();
				}
			}

			@Override
			public void onSavingWandSave(boolean hasBounds, BlockPos min, BlockPos max) {
				if (ItemWandSaving.clientActions != null) {
					ItemWandSaving.clientActions.setSavingHighlight(hasBounds, min, max);
				}
			}

			@Override
			public void onSavingWandProduct(String name, byte[] data) {
				if (ItemWandSaving.clientActions != null) {
					ItemWandSaving.clientActions.saveProductToDisk(name, data);
				}
			}
		};

		HandlerClient.CLIENT_TICK_HOOKS.add(new Runnable() {
			@Override
			public void run() {
				AdvisorItem.Warns.preTick();
			}
		});

		HandlerClient.wandVHeldCheck = new Predicate<EntityPlayer>() {
			@Override
			public boolean test(EntityPlayer player) {
				if (player == null) {
					return false;
				}
				ItemStack held = player.getHeldItem();
				if (held != null && held.getItem() == Wave4GearRegistrar.wand_v) {
					return true;
				}
				for (int i = 0; i < 9; i++) {
					ItemStack hotbar = player.inventory.mainInventory[i];
					if (hotbar != null && hotbar.getItem() == Wave4GearRegistrar.wand_v) {
						return true;
					}
				}
				return false;
			}
		};

		LeafiaClientUtil.onTankClickHook = new Consumer<FluidType>() {
			@Override
			public void accept(FluidType fluidType) {
				if (fluidType == null) {
					return;
				}
				Minecraft mc = Minecraft.getMinecraft();
				if (mc.thePlayer == null) {
					return;
				}
				ItemStack cursor = mc.thePlayer.inventory.getItemStack();
				if (cursor != null && cursor.getItem() instanceof FuzzyIdentifierItem) {
					Wave4GearPackets.sendFuzzySetToServer(fluidType.getName());
					mc.thePlayer.addChatMessage(
							new ChatComponentTranslation("item.fuzzy_identifier.message", fluidType.getLocalizedName())
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
					);
				}
			}
		};
	}
}
