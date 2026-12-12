package com.ntmcursed.dev.machine;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.database.ReactorTiers;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

import java.util.List;

@SideOnly(Side.CLIENT)
public class MachineTooltip {

	/**
	 * Gets called before addInformation().
	 */
	@SideOnly(Side.CLIENT)
	public static void addInfoASM(Item item, List<String> tooltip) {
		if (item == null || tooltip == null) {
			return;
		}
		Integer tierObj = ReactorTiers.getTier(item);
		if (tierObj != null) {
			int tier = tierObj;
			String preformat = I18nUtil.resolveKey("desc.leafia._reactortier.desc.title");
			String format = preformat.replace("{tier}", Integer.toString(tier + 1))
				.replace("{name}", I18nUtil.resolveKey("desc.leafia._reactortier.name." + ReactorTiers.names.get(tier)))
				.replace("{class}", I18nUtil.resolveKey("desc.leafia._reactortier.class." + ReactorTiers.classes.get(tier)));
			String prefix = EnumChatFormatting.DARK_GRAY + "" + EnumChatFormatting.ITALIC;
			tooltip.add(prefix + format);
			prefix += "  ";
			if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
				if (tier < ReactorTiers.names.size() - 1) {
					tooltip.add(prefix + I18nUtil.resolveKey("desc.leafia._reactortier.desc.next",
						I18nUtil.resolveKey("desc.leafia._reactortier.name." + ReactorTiers.names.get(tier + 1))));
				}
				if (tier > 0) {
					tooltip.add(prefix + I18nUtil.resolveKey("desc.leafia._reactortier.desc.previous",
						I18nUtil.resolveKey("desc.leafia._reactortier.name." + ReactorTiers.names.get(tier - 1))));
				}
			} else {
				tooltip.add(prefix + I18nUtil.resolveKey("desc.leafia._reactortier.desc.shift"));
			}
		}

		Object regNameObj = Item.itemRegistry.getNameForObject(item);
		if (regNameObj != null) {
			String full = regNameObj.toString();
			int colon = full.indexOf(':');
			String path = colon >= 0 ? full.substring(colon + 1) : full;
			if (path.startsWith("tile.")) {
				path = path.substring(5);
			} else if (path.startsWith("item.")) {
				path = path.substring(5);
			}
			switch (path) {
				// CONDENSERS
				case "machine_condenser":
				case "machine_condenser_powered":
				case "machine_tower_small":
				case "machine_tower_large":
					addCondenser(tooltip);
					break;

				// GENERATORS
				case "machine_turbine":
				case "machine_large_turbine":
				case "machine_industrial_turbine":
				case "machine_chungus":
				case "machine_generator":
				case "machine_industrial_generator":
				case "machine_diesel":
				case "machine_rtg_grey":
				case "machine_rtg":
				case "machine_flare":
				case "machine_turbofan":
				case "machine_turbinegas":
				case "machine_radgen":
				case "machine_amgen":
				case "machine_geo":
				case "machine_minirtg":
				case "rtg_polonium":
				case "machine_spp_bottom":
				case "machine_spp_top":
					addGenerator(tooltip);
					break;

				// HEAT EXCHANGERS
				case "machine_solar_boiler":
				case "heat_boiler":
				case "machine_boiler":
				case "machine_industrial_boiler":
				case "machine_hephaestus":
					addBoiler(tooltip);
					break;

				// ZIRNOX & FUSION
				case "machine_zirnox":
				case "reactor_zirnox":
					addBoiler(tooltip);
					addNuclear(tooltip);
					break;
				case "fusion_boiler":
					addMultiblock(tooltip);
					addModular(tooltip);
					addBoiler(tooltip);
					break;
				case "fusion_torus":
					addMultiblock(tooltip);
					addModular(tooltip);
					addNuclear(tooltip);
					break;
				case "fusion_klystron":
				case "fusion_breeder":
				case "fusion_collector":
				case "fusion_coupler":
					addMultiblock(tooltip);
					addModular(tooltip);
					break;
				case "fusion_mhdt":
					addMultiblock(tooltip);
					addModular(tooltip);
					addGenerator(tooltip);
					break;
				case "struct_torus_core":
					addMultiblock(tooltip);
					addCore(tooltip);
					break;
				case "fusion_component":
					addMultiblock(tooltip);
					break;

				// SOME RANDOM MULTIBLOCKS
				case "struct_launcher_core":
				case "struct_launcher_core_large":
				case "struct_soyuz_core":
					addMultiblock(tooltip);
					addCore(tooltip);
					break;
				case "struct_launcher":
				case "struct_scaffold":
					addMultiblock(tooltip);
					break;

				case "icf_controller":
					addMultiblock(tooltip);
					addModular(tooltip);
					addCore(tooltip);
					break;
				case "icf_laser_component":
					addMultiblock(tooltip);
					addModular(tooltip);
					break;

				// RBMK
				case "rbmk_blank":
				case "rbmk_moderator":
				case "rbmk_control":
				case "rbmk_control_mod":
				case "rbmk_control_auto":
				case "rbmk_control_reasim":
				case "rbmk_control_reasim_auto":
				case "rbmk_reflector":
				case "rbmk_absorber":
				case "rbmk_outgasser":
				case "rbmk_cooler":
				case "rbmk_storage":
					addMultiblock(tooltip);
					addModular(tooltip);
					break;
				case "rbmk_rod":
				case "rbmk_rod_mod":
				case "rbmk_rod_reasim":
				case "rbmk_rod_reasim_mod":
					addMultiblock(tooltip);
					addModular(tooltip);
					addNuclear(tooltip);
					break;
				case "rbmk_boiler":
				case "rbmk_heater":
					addMultiblock(tooltip);
					addModular(tooltip);
					addBoiler(tooltip);
					break;

				// WATZ
				case "watz":
					addMultiblock(tooltip);
					addBoiler(tooltip);
					addNuclear(tooltip);
					break;
				case "watz_pump":
					addMultiblock(tooltip);
					addCore(tooltip);
					break;
				case "struct_watz_core":
					addMultiblock(tooltip);
					addCore(tooltip);
					addBoiler(tooltip);
					addNuclear(tooltip);
					break;
				case "watz_element":
				case "watz_cooler":
				case "watz_casing":
				case "watz_end":
					addMultiblock(tooltip);
					break;

				// ICF
				case "struct_icf_core":
					addMultiblock(tooltip);
					addCore(tooltip);
					addNuclear(tooltip);
					break;
				case "icf_component":
					addMultiblock(tooltip);
					addNuclear(tooltip);
					break;

				// HADRON
				case "pa_source":
				case "pa_detector":
					addMultiblock(tooltip);
					addModular(tooltip);
					addCore(tooltip);
					break;
				case "pa_beamline":
				case "pa_rfc":
				case "pa_quadrupole":
				case "pa_dipole":
					addMultiblock(tooltip);
					addModular(tooltip);
					break;
				default:
					break;
			}
		}
	}

	public static void append(List<String> tooltip, String s) {
		if (tooltip.isEmpty()) {
			tooltip.add(s);
		} else {
			tooltip.set(tooltip.size() - 1, tooltip.get(tooltip.size() - 1) + s);
		}
	}

	public static void addGenerator(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.AQUA + "< " + I18nUtil.resolveKey("trait._machine.power") + " >");
	}

	public static void addBoiler(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.GOLD + "< " + I18nUtil.resolveKey("trait._machine.steam") + " >");
	}

	public static void addCondenser(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.LIGHT_PURPLE + "< " + I18nUtil.resolveKey("trait._machine.condenser") + " >");
	}

	public static void addNuclear(List<String> tooltip) {
		append(tooltip, EnumChatFormatting.DARK_GREEN + " -" + I18nUtil.resolveKey("trait._machine.nuclear"));
	}

	public static void addMultiblock(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.GRAY + "< " + I18nUtil.resolveKey("trait._machine.multiblock") + " >");
	}

	public static void addModular(List<String> tooltip) {
		append(tooltip, EnumChatFormatting.GREEN + " -" + I18nUtil.resolveKey("trait._machine.modular"));
	}

	public static void addCore(List<String> tooltip) {
		append(tooltip, EnumChatFormatting.RED + " -" + I18nUtil.resolveKey("trait._machine.multiblock.core"));
	}

	public static void addShit(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.DARK_RED + "< Obsolete >");
	}

	public static void addWIP(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.DARK_RED + "< Unfinished / Extremely buggy >");
	}

	public static void addBeta(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.LIGHT_PURPLE + "< Beta Feature >");
	}

	public static void addUpdate(List<String> tooltip, String... oldKeys) {
		StringBuilder buffer = new StringBuilder(I18nUtil.resolveKey(oldKeys[0]));
		for (int i = 1; i < oldKeys.length; i++) {
			if (i >= oldKeys.length - 1) {
				buffer.append(" and ");
			} else {
				buffer.append(", ");
			}
			buffer.append(I18nUtil.resolveKey(oldKeys[i]));
		}
		tooltip.add(EnumChatFormatting.DARK_PURPLE + "(Formerly " + buffer + ")");
	}
}
