package com.ntmcursed.init;

import com.ntmcursed.contents.machines.elevators.ElevatorClientHooks;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets;
import com.ntmcursed.contents.machines.elevators.EvBufferRender;
import com.ntmcursed.contents.machines.elevators.EvBufferTE;
import com.ntmcursed.contents.machines.elevators.EvPulleyRender;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.EvShaftBlockRender;
import com.ntmcursed.contents.machines.elevators.EvShaftNeo;
import com.ntmcursed.contents.machines.elevators.EvShaftRender;
import com.ntmcursed.contents.machines.elevators.EvShaftTE;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.car.ElevatorRender;
import com.ntmcursed.contents.machines.elevators.car.styles.EvStyleItemRender;
import com.ntmcursed.contents.machines.elevators.floors.EvFloor;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorBlockRender;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorGUI;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorRender;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorTE;
import com.ntmcursed.contents.machines.elevators.gui.EvCabinGUI;
import com.ntmcursed.contents.machines.elevators.items.EvSpawnItemRender;
import com.ntmcursed.contents.machines.elevators.items.WeightSpawnItemRender;
import com.ntmcursed.contents.machines.elevators.items.radio.container.EvRadioUI;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightRender;
import com.ntmcursed.sound.LCEAudioWrapper;
import com.ntmcursed.sound.LCEAudioWrapperClientStartStop;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

/**
 * Client-only registration and hooks for Wave 3F Elevators.
 */
@SideOnly(Side.CLIENT)
public final class Wave3ElevatorClient {
	private Wave3ElevatorClient() {
	}

	public static void initClient() {
		Wave3ElevatorRegistrar.clientGuiBridge = new Wave3ElevatorRegistrar.ClientGuiBridge() {
			@Override
			public Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
				return Wave3ElevatorClient.provideClientGui(id, player, world, x, y, z);
			}
		};

		ElevatorNetPackets.clientHooks = new ElevatorClientHooks() {
			@Override
			public EntityPlayer getClientPlayer() {
				return Minecraft.getMinecraft().thePlayer;
			}

			@Override
			public void openRadioUI() {
				Minecraft.getMinecraft().displayGuiScreen(new EvRadioUI());
			}

			@Override
			public void handleRadioSync(int upOrdinal, int downOrdinal, int idleOrdinal) {
				EvRadioUI ui = EvRadioUI.instance;
				if (ui != null) {
					ui.upOrdinal = upOrdinal;
					ui.downOrdinal = downOrdinal;
					ui.idleOrdinal = idleOrdinal;
					ui.loading = false;
				}
			}

			@Override
			public Object startLoopingMusic(World world, String loopSound, String endSound, float x, float y, float z) {
				LCEAudioWrapperClientStartStop wrapper = new LCEAudioWrapperClientStartStop(world, loopSound, null, endSound, 1.0F);
				wrapper.updatePosition(x, y, z);
				wrapper.setLooped(true);
				wrapper.startSound();
				return wrapper;
			}

			@Override
			public void updateMusicPosition(Object wrapper, float x, float y, float z) {
				if (wrapper instanceof LCEAudioWrapper) {
					((LCEAudioWrapper) wrapper).updatePosition(x, y, z);
				}
			}

			@Override
			public void stopMusic(Object wrapper) {
				if (wrapper instanceof LCEAudioWrapper) {
					((LCEAudioWrapper) wrapper).stopSound();
				}
			}
		};

		EvShaftNeo.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(EvShaftNeo.renderID, new EvShaftBlockRender());

		EvFloor.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(EvFloor.renderID, new EvFloorBlockRender());

		ClientRegistry.bindTileEntitySpecialRenderer(EvBufferTE.class, new EvBufferRender());
		ClientRegistry.bindTileEntitySpecialRenderer(EvPulleyTE.class, new EvPulleyRender());
		ClientRegistry.bindTileEntitySpecialRenderer(EvShaftTE.class, new EvShaftRender());
		ClientRegistry.bindTileEntitySpecialRenderer(EvFloorTE.class, new EvFloorRender());

		RenderingRegistry.registerEntityRenderingHandler(ElevatorEntity.class, new ElevatorRender());
		RenderingRegistry.registerEntityRenderingHandler(EvWeightEntity.class, new EvWeightRender());

		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(Wave3ElevatorRegistrar.elevator_buffer), new EvBufferRender.EvBufferItemRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(Wave3ElevatorRegistrar.elevator_pulley), new EvPulleyRender.EvPulleyItemRender());

		EvFloorRender.EvFloorItemRender floorItemRender = new EvFloorRender.EvFloorItemRender();
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(Wave3ElevatorRegistrar.elevator_s6floor), floorItemRender);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(Wave3ElevatorRegistrar.elevator_skyliftfloor), floorItemRender);

		EvStyleItemRender styleItemRender = new EvStyleItemRender();
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_s6floor, styleItemRender);
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_s6ceiling, styleItemRender);
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_s6door, styleItemRender);
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_s6wall, styleItemRender);
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_s6window, styleItemRender);
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_skyliftdoor, styleItemRender);

		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.ev_spawn, new EvSpawnItemRender());
		MinecraftForgeClient.registerItemRenderer(Wave3ElevatorRegistrar.weight_spawn, new WeightSpawnItemRender());
	}

	public static Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id == Wave3ElevatorRegistrar.guiIdFloor) {
			TileEntity te = world != null ? world.getTileEntity(x, y, z) : null;
			return te instanceof EvFloorTE ? new EvFloorGUI((EvFloorTE) te) : null;
		}
		if (id == Wave3ElevatorRegistrar.guiIdCabin) {
			Entity raw = world != null ? world.getEntityByID(x) : null;
			ElevatorEntity entity = (raw instanceof ElevatorEntity) ? (ElevatorEntity) raw : ElevatorEntity.lastEntityEw;
			return entity != null ? new EvCabinGUI(player, entity) : null;
		}
		return null;
	}
}
