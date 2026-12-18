package com.james.tinkerscalibration.client;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.hud.OvershieldHud;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** 客户端事件 */
@EventBusSubscriber(modid = TinkersCalibration.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    /** 注册护盾 HUD，画在生命值上方 */
    @SubscribeEvent
    static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, OvershieldHud.HUD_SHIELD_ID, OvershieldHud::render);
    }
}
