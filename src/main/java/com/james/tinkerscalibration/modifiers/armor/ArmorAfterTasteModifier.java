package com.james.tinkerscalibration.modifiers.armor;

import com.james.tinkerscalibration.TinkersCalibrationArmorModifiers;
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

/** 回味护甲 */
public class ArmorAfterTasteModifier extends Modifier implements TooltipModifierHook {
    public static final TinkerDataCapability.TinkerDataKey<Integer> AFT = TConstruct.createKey("aftertaste_armor");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
        hookBuilder.addModule(new ArmorLevelModule(AFT, false, null));
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip,
                           TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player == null || tooltipKey != TooltipKey.SHIFT) {
            return;
        }
        TinkerDataCapability.getOptional(player).ifPresent(holder -> {
            int sat = holder.get(ArmorSatiationModifier.SAT, 0);
            int food = holder.get(ArmorFoodTherapyModifier.FOOD, 0);
            int aft = holder.get(AFT, 0);
            if (sat * food * aft != 0
                    && tool.getModifierLevel(TinkersCalibrationArmorModifiers.satiation.get()) == 0
                    && tool.getModifierLevel(TinkersCalibrationArmorModifiers.food_therapy.get()) == 0) {
                tooltip.add(Component.translatable("modifier.tinkerscalibration.trigger_effects")
                        .withStyle(style -> style.withColor(TextColor.fromRgb(15117568))));
            }
        });
    }
}
