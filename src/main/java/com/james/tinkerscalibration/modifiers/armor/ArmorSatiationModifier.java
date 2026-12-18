package com.james.tinkerscalibration.modifiers.armor;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

/** 饱足护甲：增强食物恢复 */
public class ArmorSatiationModifier extends Modifier implements TooltipModifierHook {
    public static final TinkerDataCapability.TinkerDataKey<Integer> SAT = TConstruct.createKey("satiation_armor");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
        hookBuilder.addModule(new ArmorLevelModule(SAT, false, null));
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip,
                           TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player == null || tooltipKey != TooltipKey.SHIFT) {
            return;
        }
        TooltipModifierHook.addPercentBoost(modifier.getModifier(),
                Component.translatable("modifier.tinkerscalibration.satiation_armor.restore"),
                0.5F * Math.min(modifier.getLevel(), 2), tooltip);
        TinkerDataCapability.getOptional(player).ifPresent(holder -> {
            int sat = holder.get(SAT, 0);
            int food = holder.get(ArmorFoodTherapyModifier.FOOD, 0);
            int aft = holder.get(ArmorAfterTasteModifier.AFT, 0);
            if (sat * food * aft != 0) {
                tooltip.add(Component.translatable("modifier.tinkerscalibration.trigger_effects")
                        .withStyle(style -> style.withColor(TextColor.fromRgb(15117568))));
            }
        });
    }
}
