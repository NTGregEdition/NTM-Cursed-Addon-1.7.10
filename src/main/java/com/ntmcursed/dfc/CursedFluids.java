package com.ntmcursed.dfc;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingType;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.render.util.EnumSymbol;
import com.hbm.util.CompatExternal;
import com.hbm.util.CompatFluidRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.block.OsmiridiumFluid;

import api.hbm.fluidmk2.IFluidRegisterListener;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class CursedFluids {

	/** Fixed ids so saved tanks survive NTM adding fluids; far above anything NTM hands out itself. */
	private static final int PYROGEL_ID = 7100;
	private static final int CRYOINTER_ID = 7101;

	public static FluidType pyrogel;
	public static FluidType cryointer;
	public static Fluid osmiridium;

	private CursedFluids() { }

	public static void register() {

		// Registered by hand because NTM only knows its own traits when it writes and reads the trait config
		FluidTrait.traitNameMap.put("desc", FT_Description.class);
		FluidTrait.traitList.add(FT_Description.class);

		// NTM purges every externally registered fluid whenever it reloads its fluid list, which includes its own postInit,
		// so the fluids are registered again on each load. The same instances come back, tanks keep pointing at them.
		CompatExternal.registerFluidRegisterListener(new IFluidRegisterListener() {
			@Override
			public void onFluidsLoad() {
				registerFluids();
			}
		});
		registerFluids();

		osmiridium = new OsmiridiumFluid();
		FluidRegistry.registerFluid(osmiridium);
	}

	private static void registerFluids() {

		pyrogel = CompatFluidRegistry.registerFluid("PYROGEL", PYROGEL_ID, 0xFFA53B, 5, 0, 0, EnumSymbol.NOWATER,
				new ResourceLocation(CursedAddon.MODID, "textures/gui/fluids/pyrogel.png")).setTemp(2250).addTraits(Fluids.LIQUID, Fluids.VISCOUS);

		// The interstage coolant between coolant and cryogel, which is no longer mixed directly
		cryointer = CompatFluidRegistry.registerFluid("CRYOINTER", CRYOINTER_ID, 0x92CABE, 2, 0, 0, EnumSymbol.CROYGENIC,
				new ResourceLocation(CursedAddon.MODID, "textures/gui/fluids/cryointer.png")).setTemp(-90).addTraits(Fluids.LIQUID,
				new FT_Heatable().setEff(HeatingType.PA, 2.5D).setEff(HeatingType.BOILER, 1.0D).addStep(750, 1, Fluids.COOLANT, 1));

		// A reload of the trait config rebuilds the traits of NTM's own fluids, so this is done again every time too
		Fluids.CRYOGEL.addTraits(new FT_Description("Lord bob asked me to$change his horrendous snowball recipe", false));
	}
}
