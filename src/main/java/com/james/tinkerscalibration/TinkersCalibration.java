package com.james.tinkerscalibration;

import com.james.tinkerscalibration.contents.*;
import com.james.tinkerscalibration.event.SpaghettiTooltipEvent;
import com.james.tinkerscalibration.hud.RangedDrawHud;
import com.james.tinkerscalibration.library.TinkersCalibrationLootModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(TinkersCalibration.MODID)
public class TinkersCalibration {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String MODID = "tinkerscalibration";

    public TinkersCalibration(IEventBus modEventBus) {
        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::clientSetup);

        TinkersCalibrationFluids.FLUIDS.register(modEventBus);
        TinkersCalibrationBlocks.BLOCKS.register(modEventBus);
        TinkersCalibrationItems.ITEMS.register(modEventBus);
        TinkersCalibrationItems.CREATIVE_TABS.register(modEventBus);
        Utils.MODIFIERS.register(modEventBus);
        Utils.RECIPE_SERIALIZERS.register(modEventBus);
        Utils.MOB_EFFECTS.register(modEventBus);
        TinkersCalibrationArmorModifiers.Init(modEventBus);
        if (ModList.get().isLoaded("twilightforest")) {
            TinkersCalibrationArmorModifiers.InitT(modEventBus);
            LOGGER.info("Found Twilight Forest, armor integration initializing...");
        }
        TinkersCalibrationModule.initRegisters(modEventBus);

        if (ModList.get().isLoaded("tinkers_thinking")) {
            TinkersCalibrationLootModifiers.init(modEventBus);
            LOGGER.info("Found Tinkers' Thinking, spaghetti initializing...");
        }
    }

    private void setup(final FMLCommonSetupEvent event) {
        boolean pe = ModList.get().isLoaded("projecte");
        if (pe) {
            LOGGER.info("Found ProjectE, integration initializing...");
        }
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        NeoForge.EVENT_BUS.register(new RangedDrawHud());
        NeoForge.EVENT_BUS.register(SpaghettiTooltipEvent.class);
    }
}
